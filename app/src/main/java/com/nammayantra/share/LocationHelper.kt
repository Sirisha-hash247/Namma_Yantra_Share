package com.nammayantra.share

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationServices
import kotlinx.coroutines.tasks.await
import kotlin.math.*

object LocationHelper {

    fun calculateDistance(
        lat1: Double, lon1: Double,
        lat2: Double, lon2: Double
    ): Double {
        val earthRadius = 6371.0
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = sin(dLat / 2) * sin(dLat / 2) +
                cos(Math.toRadians(lat1)) *
                cos(Math.toRadians(lat2)) *
                sin(dLon / 2) * sin(dLon / 2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        val raw = earthRadius * c
        return Math.round(raw * 10.0) / 10.0
    }

    suspend fun getCurrentLocation(
        context: Context
    ): android.location.Location? {
        return try {
            val hasPermission = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED

            if (!hasPermission) return null

            val fusedClient = LocationServices
                .getFusedLocationProviderClient(context)

            // Use await() from kotlinx-coroutines-play-services
            fusedClient.lastLocation.await()
        } catch (e: Exception) {
            null
        }
    }
}