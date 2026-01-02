package com.hafidz.smartrecorder

import android.content.Context
import com.google.android.gms.location.LocationServices

class LocationHelper(private val context: Context) {

    private val client = LocationServices.getFusedLocationProviderClient(context)

    fun getLocation(callback: (String) -> Unit) {
        client.lastLocation.addOnSuccessListener {
            if (it != null) {
                callback("${it.latitude}, ${it.longitude}")
            } else {
                callback("Unknown Location")
            }
        }
    }
}
