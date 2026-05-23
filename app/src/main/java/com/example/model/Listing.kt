package com.example.model

import androidx.annotation.Keep

@Keep
enum class AccommodationType {
    SHORT_TERM,
    LONG_TERM
}

@Keep
enum class RentalMode {
    SHORT_TERM,
    LONG_TERM,
    BOTH
}

@Keep
data class Listing(
    val id: String,
    val title: String,
    val price: Double,
    val lat: Double,
    val lng: Double,
    val type: AccommodationType,
    val source: String,
    val imageUrls: List<String>,
    val description: String,
    val bedrooms: Int,
    val hostName: String,
    val bookingUrl: String
)

@Keep
data class FilterOptions(
    val searchQuery: String = "",
    val minPrice: Double? = null,
    val maxPrice: Double? = null,
    val type: AccommodationType? = null,
    val bedrooms: Int? = null,
    val selectedSources: Set<String> = emptySet()
)
