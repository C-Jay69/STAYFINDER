package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.model.AccommodationType
import com.example.model.Listing

@Entity(tableName = "listings")
data class ListingEntity(
    @PrimaryKey val id: String,
    val title: String,
    val price: Double,
    val lat: Double,
    val lng: Double,
    val type: String,
    val source: String,
    val imageUrls: String, // Comma-separated or serialized
    val description: String,
    val bedrooms: Int,
    val hostName: String,
    val bookingUrl: String,
    val cachedAt: Long = System.currentTimeMillis()
) {
    fun toDomain(): Listing {
        return Listing(
            id = id,
            title = title,
            price = price,
            lat = lat,
            lng = lng,
            type = try {
                AccommodationType.valueOf(type)
            } catch (e: Exception) {
                AccommodationType.SHORT_TERM
            },
            source = source,
            imageUrls = if (imageUrls.isEmpty()) emptyList() else imageUrls.split(","),
            description = description,
            bedrooms = bedrooms,
            hostName = hostName,
            bookingUrl = bookingUrl
        )
    }
}

fun Listing.toEntity(cachedAt: Long = System.currentTimeMillis()): ListingEntity {
    return ListingEntity(
        id = id,
        title = title,
        price = price,
        lat = lat,
        lng = lng,
        type = type.name,
        source = source,
        imageUrls = imageUrls.joinToString(","),
        description = description,
        bedrooms = bedrooms,
        hostName = hostName,
        bookingUrl = bookingUrl,
        cachedAt = cachedAt
    )
}
