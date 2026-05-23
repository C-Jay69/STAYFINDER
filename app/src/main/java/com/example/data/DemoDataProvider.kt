package com.example.data

import com.example.model.AccommodationType
import com.example.model.Listing
import kotlin.random.Random

object DemoDataProvider {

    // High quality architectural & interior design Unsplash photos for coil-compose loading
    private val APARTMENT_IMAGES = listOf(
        "https://images.unsplash.com/photo-1522771739844-6a9f6d5f14af?auto=format&fit=crop&w=600&q=80", // Red bedroom
        "https://images.unsplash.com/photo-1502672260266-1c1ef2d93688?auto=format&fit=crop&w=600&q=80", // Modern plant room
        "https://images.unsplash.com/photo-1560448204-e02f11c3d0e2?auto=format&fit=crop&w=600&q=80", // Minimalist apartment
        "https://images.unsplash.com/photo-1484154218962-a197022b5858?auto=format&fit=crop&w=600&q=80", // Light kitchen-living
        "https://images.unsplash.com/photo-1505691938895-1758d7feb511?auto=format&fit=crop&w=600&q=80", // Master suite
        "https://images.unsplash.com/photo-1512917774080-9991f1c4c750?auto=format&fit=crop&w=600&q=80", // Luxury beach house
        "https://images.unsplash.com/photo-1522708323590-d24dbb6b0267?auto=format&fit=crop&w=600&q=80", // Stylish living room
        "https://images.unsplash.com/photo-1502005229762-fc1b2b812ca5?auto=format&fit=crop&w=600&q=80", // Loft designer residence
        "https://images.unsplash.com/photo-1493809842364-78817add7ffb?auto=format&fit=crop&w=600&q=80", // Nordic bright flat
        "https://images.unsplash.com/photo-1560185127-6a2806647f81?auto=format&fit=crop&w=600&q=80", // Contemporary lounge
        "https://images.unsplash.com/photo-1536376072261-38c75010e6c9?auto=format&fit=crop&w=600&q=80", // Glass luxury room
        "https://images.unsplash.com/photo-1507089947368-19c1da9775ae?auto=format&fit=crop&w=600&q=80", // Midcentury apartment
        "https://images.unsplash.com/photo-1554995207-c18c203602cb?auto=format&fit=crop&w=600&q=80", // Designer kitchen
        "https://images.unsplash.com/photo-1501183638710-841dd1904471?auto=format&fit=crop&w=600&q=80", // Bath/spa oasis
        "https://images.unsplash.com/photo-1513694203232-719a280e022f?auto=format&fit=crop&w=600&q=80"  // Sunny studio loft
    )

    fun generateListings(centerLat: Double, centerLng: Double): List<Listing> {
        val listings = mutableListOf<Listing>()
        val random = Random(42) // Constant seed for stable realistic generation

        val sourcesShortTerm = listOf("Airbnb", "Booking.com", "Expedia")
        val shortTermTitles = listOf(
            "Urban Oasis Chic Penthouse",
            "Cozy Midtown Garden Studio",
            "Scandinavian Designed Minimalist Flat",
            "Luxurious Skyline Loft & Spa",
            "Historic Brick Loft with City Views",
            "Sunset Vista High Rise Studio",
            "Stunning Designer Corner Suite",
            "Peaceful Modern Oasis in Arts District",
            "Mid-Century Retro Styled Apartment",
            "Premium Executive Suite with Balcony"
        )

        val longTermTitles = listOf(
            "Spacious Family Suburban House",
            "Comfortable 2BR Townhouse near Metro",
            "Bright Loft Apartment in Quiet Suburb",
            "Modern Condo with Gym & Parking Access",
            "Premium Long-Term Residential Suite"
        )

        val hostNames = listOf(
            "Sarah Connor", "David Miller", "Emma Stone", "Julian Alvarez", "Sophia Loren",
            "Marcus Aurelius", "Linda Carter", "Arthur Pendragon", "Gabriel Vance", "Chloe Benedict"
        )

        // Generate 10 Short-Term Stays (Hotels, Vacation Rentals)
        for (i in 0 until 10) {
            val offsetLat = (random.nextDouble() - 0.5) * 0.04
            val offsetLng = (random.nextDouble() - 0.5) * 0.04
            val bedrooms = random.nextInt(1, 4)
            val price = random.nextInt(85, 380).toDouble()
            val source = sourcesShortTerm[i % sourcesShortTerm.size]
            val imageIndex = i % APARTMENT_IMAGES.size
            val imageUrls = listOf(
                APARTMENT_IMAGES[imageIndex],
                APARTMENT_IMAGES[(imageIndex + 1) % APARTMENT_IMAGES.size],
                APARTMENT_IMAGES[(imageIndex + 2) % APARTMENT_IMAGES.size]
            )

            listings.add(
                Listing(
                    id = "st_$i",
                    title = shortTermTitles[i % shortTermTitles.size],
                    price = price, // Price per night
                    lat = centerLat + offsetLat,
                    lng = centerLng + offsetLng,
                    type = AccommodationType.SHORT_TERM,
                    source = source,
                    imageUrls = imageUrls,
                    description = "Welcome to a fully loaded, beautifully curated space. Experience high-speed internet, premium amenities, a fully automated kitchen, and close access to local landmarks and dining hotspots. Hosted with exceptional care.",
                    bedrooms = bedrooms,
                    hostName = hostNames[i % hostNames.size],
                    bookingUrl = when (source) {
                        "Airbnb" -> "https://www.airbnb.com/rooms/demo_$i"
                        "Booking.com" -> "https://www.booking.com/hotel/demo_$i.html"
                        else -> "https://www.expedia.com/Hotel-Reservation-Demo-$i"
                    }
                )
            )
        }

        // Generate 5 Long-Term Stays (Monthly Leases)
        for (i in 0 until 5) {
            val offsetLat = (random.nextDouble() - 0.5) * 0.05
            val offsetLng = (random.nextDouble() - 0.5) * 0.05
            val bedrooms = random.nextInt(2, 5)
            val price = random.nextInt(1100, 2900).toDouble()
            val source = "Local Broker"
            val imageIndex = (i + 10) % APARTMENT_IMAGES.size
            val imageUrls = listOf(
                APARTMENT_IMAGES[imageIndex],
                APARTMENT_IMAGES[(imageIndex + 1) % APARTMENT_IMAGES.size]
            )

            listings.add(
                Listing(
                    id = "lt_$i",
                    title = longTermTitles[i % longTermTitles.size],
                    price = price, // Price per month
                    lat = centerLat + offsetLat,
                    lng = centerLng + offsetLng,
                    type = AccommodationType.LONG_TERM,
                    source = source,
                    imageUrls = imageUrls,
                    description = "Exceptional long-term leasing option perfect for professionals or families relocatin to the area. This spacious layout offers designated workspace, central heating and air conditioning, secure underground parking, laundry in unit, and customizable leasing periods.",
                    bedrooms = bedrooms,
                    hostName = hostNames[(i + 5) % hostNames.size],
                    bookingUrl = "https://www.zillow.com/homedetails/demo_longterm_$i"
                )
            )
        }

        return listings
    }
}
