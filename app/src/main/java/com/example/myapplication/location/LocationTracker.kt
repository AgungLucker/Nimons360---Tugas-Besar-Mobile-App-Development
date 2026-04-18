package com.example.myapplication.location

import android.content.Context
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Looper

class LocationTracker(private val context: Context) {
    private val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager

    private var callback: ((Location?) -> Unit)? = null

    private val listener = object: LocationListener{
        override fun onLocationChanged(p0: Location) {
            callback?.invoke(p0)
        }

        override fun onProviderEnabled(provider: String) = Unit

        override fun onProviderDisabled(provider: String) = Unit
    }

    fun start(onLocationChanged: (Location?) -> Unit){
        callback = onLocationChanged

        val provider = LocationManager.GPS_PROVIDER

        try{
            locationManager.requestLocationUpdates(
                provider,
                1000L,
                0f,
                listener,
                Looper.getMainLooper()
            )
        } catch (_: SecurityException){
            callback?.invoke(null)
        }

        try {
            locationManager.getLastKnownLocation(provider)?.let { callback?.invoke(it) }
        } catch (_: SecurityException) {
            callback?.invoke(null)
        }
    }

    fun stop() {
        try {
            locationManager.removeUpdates(listener)
        } catch (_: Exception) {
        }
        callback = null
    }


}