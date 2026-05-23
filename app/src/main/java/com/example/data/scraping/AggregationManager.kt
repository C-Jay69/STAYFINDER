package com.example.data.scraping

import android.util.Log
import com.example.data.local.ListingDao
import com.example.data.local.toEntity
import com.example.model.Listing
import com.example.model.RentalMode
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext

class AggregationManager(
    private val listingDao: ListingDao,
    private val scrapers: List<PlatformScraper> = listOf(
        AirbnbScraper(),
        BookingScraper(),
        ExpediaScraper(),
        LocalRentalScraper()
    )
) {
    /**
     * Executes all registered scrapers in parallel, compiles the results, 
     * and caches them in the local Room database.
     */
    suspend fun aggregateAndCache(
        location: String,
        mode: RentalMode,
        enabledAirbnb: Boolean = true,
        enabledBooking: Boolean = true,
        enabledExpedia: Boolean = true,
        enabledLocal: Boolean = true
    ): Result<List<Listing>> = coroutineScope {
        try {
            Log.d("AggregationManager", "Aggregating listings in parallel for location '$location' (${mode.name})")
            
            val activeScrapers = scrapers.filter { scraper ->
                when (scraper.javaClass.simpleName) {
                    "AirbnbScraper" -> enabledAirbnb
                    "BookingScraper" -> enabledBooking
                    "ExpediaScraper" -> enabledExpedia
                    "LocalRentalScraper" -> enabledLocal
                    else -> true
                }
            }

            // Trigger all active scrapers in parallel using async on the IO dispatcher
            val jobs = activeScrapers.map { scraper ->
                async(Dispatchers.IO) {
                    try {
                        scraper.scrape(location, mode)
                    } catch (e: Exception) {
                        Log.e("AggregationManager", "Scraper ${scraper.javaClass.simpleName} failed to execute", e)
                        emptyList()
                    }
                }
            }

            // Combine all results as they complete
            val aggregatedListings = jobs.flatMap { it.await() }

            Log.d("AggregationManager", "Scrape completed. Consumed ${aggregatedListings.size} total items.")

            // Under standard behavior, caching to Room is executed under IO execution threads
            if (aggregatedListings.isNotEmpty()) {
                withContext(Dispatchers.IO) {
                    listingDao.clearAllListings() // Clear old caches for new location scope
                    val freshCacheEntities = aggregatedListings.map { it.toEntity(cachedAt = System.currentTimeMillis()) }
                    listingDao.insertListings(freshCacheEntities)
                }
            }

            Result.success(aggregatedListings)
        } catch (e: Exception) {
            Log.e("AggregationManager", "Fail to compile and aggregate platforms", e)
            Result.failure(e)
        }
    }
}
