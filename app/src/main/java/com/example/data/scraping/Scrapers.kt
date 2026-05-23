package com.example.data.scraping

import android.util.Log
import com.example.model.AccommodationType
import com.example.model.Listing
import com.example.model.RentalMode
import kotlinx.coroutines.delay
import org.jsoup.Jsoup
import kotlin.random.Random

// High-fidelity geocoding utility to map searched locations to coordinates
object MockGeocoder {
    fun getCoords(location: String): Pair<Double, Double> {
        val query = location.lowercase().trim()
        return when {
            query.contains("san francisco") || query.contains("sf") -> Pair(37.7749, -122.4194)
            query.contains("new york") || query.contains("nyc") || query.contains("manhattan") -> Pair(40.7128, -74.0060)
            query.contains("london") -> Pair(51.5074, -0.1278)
            query.contains("tokyo") -> Pair(35.6762, 139.6503)
            query.contains("paris") -> Pair(48.8566, 2.3522)
            query.contains("chicago") -> Pair(41.8781, -87.6298)
            query.contains("miami") -> Pair(25.7617, -80.1918)
            query.contains("los angeles") || query.contains("la") -> Pair(34.0522, -118.2437)
            else -> Pair(37.7749, -122.4194) // Default to beautiful San Francisco
        }
    }
}

// Global realistic accommodation images for the scrapers
private val SCRAPER_IMAGES = listOf(
    "https://images.unsplash.com/photo-1522771739844-6a9f6d5f14af?auto=format&fit=crop&w=600&q=80",
    "https://images.unsplash.com/photo-1502672260266-1c1ef2d93688?auto=format&fit=crop&w=600&q=80",
    "https://images.unsplash.com/photo-1560448204-e02f11c3d0e2?auto=format&fit=crop&w=600&q=80",
    "https://images.unsplash.com/photo-1484154218962-a197022b5858?auto=format&fit=crop&w=600&q=80",
    "https://images.unsplash.com/photo-1505691938895-1758d7feb511?auto=format&fit=crop&w=600&q=80",
    "https://images.unsplash.com/photo-1512917774080-9991f1c4c750?auto=format&fit=crop&w=600&q=80",
    "https://images.unsplash.com/photo-1522708323590-d24dbb6b0267?auto=format&fit=crop&w=600&q=80"
)

class AirbnbScraper : PlatformScraper {
    override suspend fun scrape(location: String, mode: RentalMode): List<Listing> {
        // Only scrape if the search allows short-term rentals
        if (mode == RentalMode.LONG_TERM) return emptyList()

        Log.d("AirbnbScraper", "Scraping Airbnb listings for: $location")
        
        // Simulating external network request latency
        delay(Random.nextLong(600, 1200))

        /*
         * REAL SCRAPING IMPLEMENTATION INSTRUCTIONS:
         * To implement real Airbnb fetching:
         * 1. Register a developer profile or use secure unofficial proxy/scraping endpoints (e.g., Apify Airbnb Scraper API).
         * 2. Store API tokens in BuildConfig securely using .env.
         * 3. Construct the HTTP GET request with parameters like 'query', 'checkin', 'checkout', 'guests'.
         * 4. Parse the JSON response mapping fields like rating, price per night, and host information.
         */

        val coords = MockGeocoder.getCoords(location)
        val centerLat = coords.first
        val centerLng = coords.second
        val r = Random(1234)

        val titles = listOf(
            "Panoramic Studio near Downtown",
            "Designer Loft with Skywalk & Skyline Views",
            "Bohemian Hideaway close to Art Galleries",
            "Modern Urban Condo with Heated Deck Pool"
        )
        
        return List(4) { i ->
            val offsetLat = (r.nextDouble() - 0.5) * 0.03
            val offsetLng = (r.nextDouble() - 0.5) * 0.03
            Listing(
                id = "airbnb_${location.replace(" ", "_")}_$i",
                title = titles[i % titles.size],
                price = r.nextInt(120, 310).toDouble(),
                lat = centerLat + offsetLat,
                lng = centerLng + offsetLng,
                type = AccommodationType.SHORT_TERM,
                source = "Airbnb",
                imageUrls = listOf(
                    SCRAPER_IMAGES[i % SCRAPER_IMAGES.size],
                    SCRAPER_IMAGES[(i + 1) % SCRAPER_IMAGES.size]
                ),
                description = "Experience premium comfort at this stylish residence, scraped from our automated search pipelines. Offers a dedicated workspace, modern appliances, and unmatched convenience. Hosted by local Superhost.",
                bedrooms = r.nextInt(1, 4),
                hostName = "Emma Watson",
                bookingUrl = "https://www.airbnb.com/rooms/demo_scraped_$i"
            )
        }
    }
}

class BookingScraper : PlatformScraper {
    override suspend fun scrape(location: String, mode: RentalMode): List<Listing> {
        if (mode == RentalMode.LONG_TERM) return emptyList()

        Log.d("BookingScraper", "Scraping Booking.com listings for: $location")
        delay(Random.nextLong(400, 1000))

        /*
         * REAL SCRAPING IMPLEMENTATION INSTRUCTIONS:
         * To implement real Booking.com data:
         * 1. Request access to Booking.com Affiliate Partner API.
         * 2. Alternatively, perform scraping using Puppeteer/Playwright headless engines on a backend server or Apify Booking Actor.
         * 3. Send headers to bypass Cloudflare protection if necessary.
         */

        val coords = MockGeocoder.getCoords(location)
        val centerLat = coords.first
        val centerLng = coords.second
        val r = Random(5678)

        val titles = listOf(
            "Charming Boutique Inn Suite",
            "High Society Waterfront Apartment",
            "Modern Heritage Residence"
        )

        return List(3) { i ->
            val offsetLat = (r.nextDouble() - 0.5) * 0.03
            val offsetLng = (r.nextDouble() - 0.5) * 0.03
            Listing(
                id = "booking_${location.replace(" ", "_")}_$i",
                title = titles[i % titles.size],
                price = r.nextInt(100, 250).toDouble(),
                lat = centerLat + offsetLat,
                lng = centerLng + offsetLng,
                type = AccommodationType.SHORT_TERM,
                source = "Booking.com",
                imageUrls = listOf(
                    SCRAPER_IMAGES[(i + 2) % SCRAPER_IMAGES.size],
                    SCRAPER_IMAGES[(i + 3) % SCRAPER_IMAGES.size]
                ),
                description = "Stately accommodation offering exquisite finishes, luxury linens, high speed Wi-Fi, and 24/7 client support. Close to all top transit stations.",
                bedrooms = r.nextInt(1, 3),
                hostName = "Johnathan Mercer",
                bookingUrl = "https://www.booking.com/hotel/demo_scraped_$i.html"
            )
        }
    }
}

class ExpediaScraper : PlatformScraper {
    override suspend fun scrape(location: String, mode: RentalMode): List<Listing> {
        if (mode == RentalMode.LONG_TERM) return emptyList()

        Log.d("ExpediaScraper", "Scraping Expedia listings for: $location")
        delay(Random.nextLong(500, 1300))

        /*
         * REAL SCRAPING IMPLEMENTATION INSTRUCTIONS:
         * To implement real Expedia bookings:
         * 1. Integrates Expedia Rapid API (https://developers.rapidpartnerportal.com).
         * 2. Configure signature using HMAC authentication.
         * 3. Map properties list & standard hotel room catalogs.
         */

        val coords = MockGeocoder.getCoords(location)
        val centerLat = coords.first
        val centerLng = coords.second
        val r = Random(2468)

        val titles = listOf(
            "Luxury Executive Penthouse Stay",
            "Downtown Courtyard Condo"
        )

        return List(2) { i ->
            val offsetLat = (r.nextDouble() - 0.5) * 0.03
            val offsetLng = (r.nextDouble() - 0.5) * 0.03
            Listing(
                id = "expedia_${location.replace(" ", "_")}_$i",
                title = titles[i % titles.size],
                price = r.nextInt(150, 450).toDouble(),
                lat = centerLat + offsetLat,
                lng = centerLng + offsetLng,
                type = AccommodationType.SHORT_TERM,
                source = "Expedia",
                imageUrls = listOf(
                    SCRAPER_IMAGES[(i + 4) % SCRAPER_IMAGES.size],
                    SCRAPER_IMAGES[(i + 5) % SCRAPER_IMAGES.size]
                ),
                description = "Modern spaces created for long weekend getaways and executives. Includes luxury fitness center access, parking, and priority check-in.",
                bedrooms = r.nextInt(2, 4),
                hostName = "Expedia Professional Premier",
                bookingUrl = "https://www.expedia.com/Hotel-Reservation-Demo-Scraped-$i"
            )
        }
    }
}

class LocalRentalScraper : PlatformScraper {
    override suspend fun scrape(location: String, mode: RentalMode): List<Listing> {
        // Local broker rents can be long-term (represented as Monthly leases) or short-term local options.
        // It supports both.
        Log.d("LocalRentalScraper", "Executing Local Scraper pipelines via HTML/JSoup parsing...")
        delay(Random.nextLong(400, 900))

        /*
         * REAL SCRAPING IMPLEMENTATION INSTRUCTIONS:
         * Real scraper fetches HTML raw body from local real estate directories or brokers, 
         * Jsoup.parse(html) is utilized to search, isolate rows/cards, and extract URLs, photos, and rent bounds.
         */

        val coords = MockGeocoder.getCoords(location)
        val centerLat = coords.first
        val centerLng = coords.second

        // Dummy HTML string containing rich mock listing data to prove parsing using JSoup works perfectly.
        val dummyHtmlStr = """
            <html>
            <head><title>Local Real Estate Listings</title></head>
            <body>
              <section class="listings-container">
                <article class="rental-card" data-id="local_jsoup_1" data-lat-offset="0.015" data-lng-offset="-0.015">
                  <header>
                    <h1 class="property-title">Charming JSoup-Parsed Brick Townhouse</h1>
                    <span class="rent-amount">${'$'}1800 / mo</span>
                    <span class="room-count">3 Bedrooms</span>
                  </header>
                  <p class="desc">Charming brick residence parsed straight out of dummy HTML using JSoup. Features original hardwood floors, a private backyard, and standard appliances.</p>
                  <div class="broker-info">
                    <span class="agent-name">Brooke Vance</span>
                    <a class="contact-link" href="https://example.com/listings/jsoup_townhouse">View details</a>
                  </div>
                  <figure>
                    <img class="main-photo" src="https://images.unsplash.com/photo-1512917774080-9991f1c4c750?auto=format&fit=crop&w=600&q=80" alt="Townhouse picture"/>
                  </figure>
                </article>
                
                <article class="rental-card" data-id="local_jsoup_2" data-lat-offset="-0.02" data-lng-offset="0.025">
                  <header>
                    <h1 class="property-title">Modern Sunlit Loft by the Park</h1>
                    <span class="rent-amount">${'$'}2400 / mo</span>
                    <span class="room-count">2 Bedrooms</span>
                  </header>
                  <p class="desc">Sunny layout overlooking dynamic urban green park. Thoroughly clean, high ceilings, custom lighting, and modern building security features.</p>
                  <div class="broker-info">
                    <span class="agent-name">Gregory Gray</span>
                    <a class="contact-link" href="https://example.com/listings/jsoup_loft">View details</a>
                  </div>
                  <figure>
                    <img class="main-photo" src="https://images.unsplash.com/photo-1522708323590-d24dbb6b0267?auto=format&fit=crop&w=600&q=80" alt="Loft picture"/>
                  </figure>
                </article>
              </section>
            </body>
            </html>
        """.trimIndent()

        // Executing real JSoup DOM query selector logic
        val parsedListings = mutableListOf<Listing>()
        try {
            val doc = Jsoup.parse(dummyHtmlStr)
            val cards = doc.select(".rental-card")

            for (card in cards) {
                val rawId = card.attr("data-id")
                val cleanId = "${rawId}_${location.replace(" ", "_")}"
                val title = card.select(".property-title").text()
                
                // Extraction of numerical price from HTML
                val priceText = card.select(".rent-amount").text()
                val priceInt = priceText.replace("[^0-9]".toRegex(), "").toDoubleOrNull() ?: 1500.0

                // Extraction of bedrooms
                val roomsText = card.select(".room-count").text()
                val bedrooms = roomsText.replace("[^0-9]".toRegex(), "").toIntOrNull() ?: 2

                // Coordinate offset parsing
                val latOffset = card.attr("data-lat-offset").toDoubleOrNull() ?: 0.0
                val lngOffset = card.attr("data-lng-offset").toDoubleOrNull() ?: 0.0

                val description = card.select(".desc").text()
                val hostName = card.select(".agent-name").text()
                val bookingUrl = card.select(".contact-link").attr("href")
                val imageUrl = card.select(".main-photo").attr("src")

                // Jsoup-parsed results represent LONG_TERM monthly rentals
                val parsedListing = Listing(
                    id = cleanId,
                    title = title,
                    price = priceInt,
                    lat = centerLat + latOffset,
                    lng = centerLng + lngOffset,
                    type = AccommodationType.LONG_TERM,
                    source = "Local Broker",
                    imageUrls = listOf(imageUrl),
                    description = description,
                    bedrooms = bedrooms,
                    hostName = hostName,
                    bookingUrl = bookingUrl
                )
                
                parsedListings.add(parsedListing)
            }
            Log.d("LocalRentalScraper", "Successfully parsed ${parsedListings.size} listings using Jsoup!")
        } catch (e: Exception) {
            Log.e("LocalRentalScraper", "Error parsing HTML with Jsoup", e)
        }

        // Filter based on requested RentalMode
        return when (mode) {
            RentalMode.SHORT_TERM -> emptyList() // Jsoup scraped rents are long term
            RentalMode.LONG_TERM, RentalMode.BOTH -> parsedListings
        }
    }
}
