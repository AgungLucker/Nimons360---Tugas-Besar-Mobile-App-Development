package com.example.myapplication.ws

import android.content.Context
import android.location.Location
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.BatteryManager
import com.example.myapplication.SharedDataManager
import com.google.gson.JsonObject

object PresencePayloadFactory {
    fun build(context: Context, location: Location?, phoneRotation: Double): UpdatePresencePayload? {
        val name = SharedDataManager.get().getString("fullname", " ")?.takeIf { it.isNotBlank() } ?: "Unknown"
        val loc = location ?: return null

        return UpdatePresencePayload(
            name,
            latitude = loc.latitude,
            longitude = loc.longitude,
            phoneRotation.coerceIn(0.0, 360.0),
            batteryLevel = getBatteryLevel(context),
            isCharging = isCharging(context),
            internetStatus = getInternetStatus(context),
            metadata = JsonObject().apply {
                addProperty("source", "android")
                addProperty("provider", loc.provider ?: "unknown")
                addProperty("accuracy", loc.accuracy.toDouble())
            }
        )
    }

    private fun getBatteryLevel(context: Context): Int{
        val batteryManager = context.getSystemService(Context.BATTERY_SERVICE) as BatteryManager
        val level = batteryManager.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)
        return level
    }

    private fun isCharging(context: Context): Boolean{
        val intent = context.registerReceiver(
            null,
            android.content.IntentFilter(android.content.Intent.ACTION_BATTERY_CHANGED)
        )

        val status = intent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1

        return status == BatteryManager.BATTERY_STATUS_CHARGING || status == BatteryManager.BATTERY_STATUS_FULL
    }

    private fun getInternetStatus(context: Context): String {
        val connectivityManager =
            context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager

        val network = connectivityManager.activeNetwork ?: return "mobile"
        val capabilities = connectivityManager.getNetworkCapabilities(network) ?: return "mobile"

        return when {
            capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> "wifi"
            capabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> "mobile"
            else -> "mobile"
        }
    }


}