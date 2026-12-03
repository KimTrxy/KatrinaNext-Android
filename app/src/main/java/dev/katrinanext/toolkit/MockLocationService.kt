package dev.katrinanext.toolkit

import android.content.Context
import android.location.Criteria
import android.location.Location
import android.location.LocationManager
import android.os.SystemClock

object MockLocationHelper {

    @Suppress("DEPRECATION")
    fun pushMockCoordinate(context: Context, lat: Double, lon: Double) {
        val lm = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
        val provider = LocationManager.GPS_PROVIDER

        runCatching {
            lm.addTestProvider(
                provider, false, false, false, false,
                true, true, true, Criteria.POWER_LOW, Criteria.ACCURACY_FINE
            )
        }
        lm.setTestProviderEnabled(provider, true)

        val mockLoc = Location(provider).apply {
            latitude = lat
            longitude = lon
            altitude = 18.0
            accuracy = 3.5f
            time = System.currentTimeMillis()
            elapsedRealtimeNanos = SystemClock.elapsedRealtimeNanos()
        }
        lm.setTestProviderLocation(provider, mockLoc)
    }
}