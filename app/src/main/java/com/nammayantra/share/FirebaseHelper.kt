package com.nammayantra.share

import android.net.Uri
import android.util.Log
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import com.google.firebase.storage.ktx.storage
import kotlinx.coroutines.tasks.await
import java.util.UUID

object FirebaseHelper {

    private val db = Firebase.firestore
    private val storage = Firebase.storage
    private const val TAG = "FirebaseHelper"

    // ─── MACHINES ───────────────────────────

    suspend fun addMachine(
        machine: Machine,
        imageUris: List<Uri>
    ): Boolean {
        return try {
            // Upload images first
            val photoUrls = mutableListOf<String>()
            for (uri in imageUris) {
                try {
                    val fileName = UUID.randomUUID().toString()
                    val ref = storage.reference.child("machines/${machine.ownerId}/$fileName")
                    ref.putFile(uri).await()
                    val downloadUrl = ref.downloadUrl.await()
                    photoUrls.add(downloadUrl.toString())
                } catch (e: Exception) {
                    Log.e(TAG, "Failed to upload image $uri: ${e.message}")
                }
            }

            val data = hashMapOf(
                "ownerId" to machine.ownerId,
                "type" to machine.type,
                "emoji" to machine.emoji,
                "brand" to machine.brand,
                "ownerName" to machine.ownerName,
                "hourlyRate" to machine.hourlyRate,
                "dailyRate" to machine.dailyRate,
                "conditionRating" to machine.conditionRating,
                "lastServiceDate" to machine.lastServiceDate,
                "isAvailable" to machine.isAvailable,
                "lat" to machine.lat,
                "lng" to machine.lng,
                "distanceKm" to 0.0,
                "photos" to photoUrls
            )
            Log.d(TAG, "Saving machine: $data")
            db.collection("machines").add(data).await()
            Log.d(TAG, "Machine saved successfully!")
            true
        } catch (e: Exception) {
            Log.e(TAG, "Error saving machine: ${e.message}")
            false
        }
    }

    suspend fun getMachines(): List<Machine> {
        return try {
            Log.d(TAG, "Fetching machines from Firebase...")
            val result = db.collection("machines").get().await()
            Log.d(TAG, "Got ${result.documents.size} machines")
            result.documents.map { doc ->
                Machine(
                    firestoreId = doc.id,
                    ownerId = doc.getString("ownerId") ?: "",
                    type = doc.getString("type") ?: "Unknown",
                    emoji = doc.getString("emoji") ?: "🚜",
                    brand = doc.getString("brand") ?: "",
                    ownerName = doc.getString("ownerName") ?: "Unknown",
                    hourlyRate = (doc.getLong("hourlyRate") ?: 0).toInt(),
                    dailyRate = (doc.getLong("dailyRate") ?: 0).toInt(),
                    conditionRating = (doc.getLong("conditionRating") ?: 3).toInt(),
                    lastServiceDate = doc.getLong("lastServiceDate") ?: 0L,
                    isAvailable = doc.getBoolean("isAvailable") ?: true,
                    lat = doc.getDouble("lat") ?: 0.0,
                    lng = doc.getDouble("lng") ?: 0.0,
                    distanceKm = doc.getDouble("distanceKm") ?: 0.0,
                    photos = (doc.get("photos") as? List<String>) ?: emptyList()
                )
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error fetching machines: ${e.message}")
            emptyList()
        }
    }

    suspend fun getOwnerMachines(ownerId: String): List<Machine> {
        return try {
            val result = db.collection("machines")
                .whereEqualTo("ownerId", ownerId)
                .get().await()
            result.documents.map { doc ->
                Machine(
                    firestoreId = doc.id,
                    ownerId = doc.getString("ownerId") ?: "",
                    type = doc.getString("type") ?: "Unknown",
                    emoji = doc.getString("emoji") ?: "🚜",
                    brand = doc.getString("brand") ?: "",
                    ownerName = doc.getString("ownerName") ?: "Unknown",
                    hourlyRate = (doc.getLong("hourlyRate") ?: 0).toInt(),
                    dailyRate = (doc.getLong("dailyRate") ?: 0).toInt(),
                    conditionRating = (doc.getLong("conditionRating") ?: 3).toInt(),
                    lastServiceDate = doc.getLong("lastServiceDate") ?: 0L,
                    isAvailable = doc.getBoolean("isAvailable") ?: true,
                    lat = doc.getDouble("lat") ?: 0.0,
                    lng = doc.getDouble("lng") ?: 0.0,
                    distanceKm = doc.getDouble("distanceKm") ?: 0.0,
                    photos = (doc.get("photos") as? List<String>) ?: emptyList()
                )
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error: ${e.message}")
            emptyList()
        }
    }

    suspend fun updateMachineAvailability(firestoreId: String, isAvailable: Boolean) {
        try {
            db.collection("machines").document(firestoreId)
                .update("isAvailable", isAvailable).await()
        } catch (e: Exception) {
            Log.e(TAG, "Error: ${e.message}")
        }
    }

    // ─── BOOKINGS ────────────────────────────

    suspend fun addBooking(request: BookingRequest): Boolean {
        return try {
            val data = hashMapOf(
                "machineId" to request.machineId,
                "renterId" to request.renterId,
                "ownerId" to request.ownerId,
                "renterName" to request.renterName,
                "machineName" to request.machineName,
                "machineEmoji" to request.machineEmoji,
                "date" to request.date,
                "hours" to request.hours,
                "totalPrice" to request.totalPrice,
                "status" to "Pending",
                "renterNote" to request.renterNote,
                "ownerMessage" to "",
                "timestamp" to System.currentTimeMillis()
            )
            db.collection("bookings").add(data).await()
            Log.d(TAG, "Booking saved!")
            true
        } catch (e: Exception) {
            Log.e(TAG, "Error saving booking: ${e.message}")
            false
        }
    }

    suspend fun getMyBookings(renterId: String): List<BookingRequest> {
        return try {
            val result = db.collection("bookings")
                .whereEqualTo("renterId", renterId)
                .get().await()
            result.documents.map { doc ->
                BookingRequest(
                    firestoreId = doc.id,
                    machineId = doc.getString("machineId") ?: "",
                    renterId = doc.getString("renterId") ?: "",
                    ownerId = doc.getString("ownerId") ?: "",
                    renterName = doc.getString("renterName") ?: "",
                    machineName = doc.getString("machineName") ?: "",
                    machineEmoji = doc.getString("machineEmoji") ?: "🚜",
                    date = doc.getString("date") ?: "",
                    hours = (doc.getLong("hours") ?: 0).toInt(),
                    totalPrice = (doc.getLong("totalPrice") ?: 0).toInt(),
                    status = doc.getString("status") ?: "Pending",
                    renterNote = doc.getString("renterNote") ?: "",
                    ownerMessage = doc.getString("ownerMessage") ?: "",
                    timestamp = doc.getLong("timestamp") ?: 0L
                )
            }.sortedByDescending { it.timestamp }
        } catch (e: Exception) {
            Log.e(TAG, "Error fetching bookings: ${e.message}")
            emptyList()
        }
    }

    suspend fun getOwnerBookings(ownerId: String): List<BookingRequest> {
        return try {
            val result = db.collection("bookings")
                .whereEqualTo("ownerId", ownerId)
                .get().await()
            result.documents.map { doc ->
                BookingRequest(
                    firestoreId = doc.id,
                    machineId = doc.getString("machineId") ?: "",
                    renterId = doc.getString("renterId") ?: "",
                    ownerId = doc.getString("ownerId") ?: "",
                    renterName = doc.getString("renterName") ?: "",
                    machineName = doc.getString("machineName") ?: "",
                    machineEmoji = doc.getString("machineEmoji") ?: "🚜",
                    date = doc.getString("date") ?: "",
                    hours = (doc.getLong("hours") ?: 0).toInt(),
                    totalPrice = (doc.getLong("totalPrice") ?: 0).toInt(),
                    status = doc.getString("status") ?: "Pending",
                    renterNote = doc.getString("renterNote") ?: "",
                    ownerMessage = doc.getString("ownerMessage") ?: "",
                    timestamp = doc.getLong("timestamp") ?: 0L
                )
            }.sortedByDescending { it.timestamp }
        } catch (e: Exception) {
            Log.e(TAG, "Error: ${e.message}")
            emptyList()
        }
    }

    suspend fun updateBookingStatus(firestoreId: String, newStatus: String, message: String = "") {
        try {
            db.collection("bookings")
                .document(firestoreId)
                .update(
                    mapOf(
                        "status" to newStatus,
                        "ownerMessage" to message
                    )
                )
                .await()
            Log.d(TAG, "Status updated to $newStatus")
        } catch (e: Exception) {
            Log.e(TAG, "Error updating status: ${e.message}")
        }
    }

    // Auth Simulation helpers
    suspend fun saveUser(uid: String, name: String, village: String, role: String) {
        val data = mapOf(
            "name" to name,
            "village" to village,
            "role" to role
        )
        db.collection("users").document(uid).set(data).await()
    }
}
