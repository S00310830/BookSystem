package com.example.booksystem.data

import android.location.Location

/**
 * Represents a local library branch shown on the Libraries screen.
 */
data class LibraryInfo(
    val id: String,
    val name: String,
    val address: String,
    val openingHours: String,
    val phone: String,
    val availableSeats: Int,
    val latitude: Double,
    val longitude: Double,
    val distanceKm: Double? = null
)

/**
 * Creates a sample data set of libraries in the area with latitudes and longitudes for
 * each of them enabling the sort by distance feature below
 */
class LibrariesRepository {

    private val baseLibraries = listOf(
        LibraryInfo(
            id = "atu_galway",
            name = "ATU Galway City Library",
            address = "Dublin Road, Galway, H91 T8NW",
            openingHours = "Mon–Fri 08:30–21:00, Sat 10:00–17:00",
            phone = "+353 91 742 100",
            availableSeats = 42,
            latitude = 53.2775,
            longitude = -9.0103
        ),
        LibraryInfo(
            id = "galway_city",
            name = "Galway City Library",
            address = "St Augustine Street, Galway, H91 D934",
            openingHours = "Tue–Sat 09:30–17:30",
            phone = "+353 91 509 094",
            availableSeats = 18,
            latitude = 53.2724,
            longitude = -9.0519
        ),
        LibraryInfo(
            id = "westside",
            name = "Westside Public Library",
            address = "Seamus Quirke Road, Galway, H91 C99K",
            openingHours = "Tue–Sat 10:00–17:00",
            phone = "+353 91 520 616",
            availableSeats = 14,
            latitude = 53.2782,
            longitude = -9.0764
        ),
        LibraryInfo(
            id = "oranmore",
            name = "Oranmore Library",
            address = "Main Street, Oranmore, Co. Galway",
            openingHours = "Tue–Sat 10:00–17:00",
            phone = "+353 91 792 117",
            availableSeats = 11,
            latitude = 53.2690,
            longitude = -8.9288
        ),
        LibraryInfo(
            id = "ballinasloe",
            name = "Ballinasloe Library",
            address = "Society Street, Ballinasloe, Co. Galway",
            openingHours = "Tue–Sat 10:00–17:30",
            phone = "+353 90 964 3464",
            availableSeats = 9,
            latitude = 53.3292,
            longitude = -8.2215
        )
    )

    // Gets and lists all libraries and allows sorting of libraries by distance using
    // location services
    fun getLibraries(userLatitude: Double?, userLongitude: Double?): List<LibraryInfo> {
        if (userLatitude == null || userLongitude == null) {
            return baseLibraries
        }
        return baseLibraries.map { library ->
            val results = FloatArray(1)
            Location.distanceBetween(
                userLatitude,
                userLongitude,
                library.latitude,
                library.longitude,
                results
            )
            library.copy(distanceKm = results[0] / 1000.0)
        }.sortedBy { it.distanceKm ?: Double.MAX_VALUE }
    }
}
