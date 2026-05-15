package com.nammayantra.share

data class Machine(
    val firestoreId: String = "",
    val ownerId: String = "",
    val type: String = "", // Tractor, Harvester, etc.
    val emoji: String = "🚜",
    val brand: String = "",
    val ownerName: String = "",
    val hourlyRate: Int = 0,
    val dailyRate: Int = 0,
    val conditionRating: Int = 3, // 1-5
    val lastServiceDate: Long = 0L,
    val isAvailable: Boolean = true,
    val lat: Double = 0.0,
    val lng: Double = 0.0,
    val distanceKm: Double = 0.0,
    val photos: List<String> = emptyList() // Storage URLs
)

data class BookingRequest(
    val firestoreId: String = "",
    val machineId: String = "",
    val renterId: String = "",
    val ownerId: String = "",
    val renterName: String = "",
    val machineName: String = "",
    val machineEmoji: String = "🚜",
    val date: String = "",
    val hours: Int = 0,
    val totalPrice: Int = 0,
    val status: String = "Pending", // Pending, Accepted, Declined, Completed
    val renterNote: String = "",
    val ownerMessage: String = "",
    val timestamp: Long = 0L
)

// We can use BookingRequest for both MyRequest and BookingRequest usages.
// Let's create a typealias for MyRequest so we don't break too much immediately.
typealias MyRequest = BookingRequest