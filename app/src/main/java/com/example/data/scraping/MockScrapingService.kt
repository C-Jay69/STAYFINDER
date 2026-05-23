package com.example.data.scraping

import com.example.model.Listing
import com.example.model.RentalMode

class MockScrapingService(
    private val airbnbScraper: AirbnbScraper = AirbnbScraper(),
    private val bookingScraper: BookingScraper = BookingScraper(),
    private val expediaScraper: ExpediaScraper = ExpediaScraper(),
    private val localRentalScraper: LocalRentalScraper = LocalRentalScraper()
) : PlatformScraper {

    /**
     * Executes all sub-scrapers sequentially under the general MockScrapingService pattern,
     * compiling them into a single consolidated result list.
     */
    override suspend fun scrape(location: String, mode: RentalMode): List<Listing> {
        val aggregatedResults = mutableListOf<Listing>()
        
        // Accumulate parsed/scraped listings across all sub-scrapers
        aggregatedResults.addAll(airbnbScraper.scrape(location, mode))
        aggregatedResults.addAll(bookingScraper.scrape(location, mode))
        aggregatedResults.addAll(expediaScraper.scrape(location, mode))
        aggregatedResults.addAll(localRentalScraper.scrape(location, mode))
        
        return aggregatedResults
    }
}
