package com.sbstechnologies.groceryapp.deliverypartner.ui.components

import android.annotation.SuppressLint
import android.content.Context
import android.os.Looper
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.sbstechnologies.groceryapp.viewmodel.DeliveryProfileViewModel

class LocationManager(
    private val context: Context,
    private val viewModel: DeliveryProfileViewModel
) {
    private val fusedLocationClient = LocationServices.getFusedLocationProviderClient(context)

    @SuppressLint("MissingPermission")
    fun startTracking() {
        val request = LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 5000L).build()

        fusedLocationClient.requestLocationUpdates(request, object : LocationCallback() {
            override fun onLocationResult(locationResult: LocationResult) {
                locationResult.lastLocation?.let { location ->
                    // THIS IS WHERE YOU CALL THE FUNCTION
                    viewModel.updateDriverLocation(location.latitude, location.longitude)
                }
            }
        }, Looper.getMainLooper())
    }
}