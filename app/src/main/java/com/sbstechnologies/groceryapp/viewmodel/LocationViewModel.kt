package com.sbstechnologies.groceryapp.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.google.android.gms.maps.model.LatLng
import kotlinx.coroutines.flow.*
class LocationViewModel(application: Application) : AndroidViewModel(application) {

    // Keep the address for UI display
    private val _userLocation = MutableStateFlow("Detecting location...")
    val userLocation: StateFlow<String> = _userLocation.asStateFlow()

    // Add this to store the actual coordinates for the map
    private val _currentLatLng = MutableStateFlow(LatLng(0.0, 0.0))
    val currentLatLng: StateFlow<LatLng> = _currentLatLng.asStateFlow()

    fun updateLocation(address: String, lat: Double, lng: Double) {
        _userLocation.value = address
        _currentLatLng.value = LatLng(lat, lng) // Update both
    }
}