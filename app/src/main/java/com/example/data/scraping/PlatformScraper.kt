package com.example.data.scraping

import com.example.model.Listing
import com.example.model.RentalMode

interface PlatformScraper {
    /**
     * Scrapes listings from the respective platform based on a search location and rental mode.
     */
    suspend fun scrape(location: String, mode: RentalMode): List<Listing>
}
