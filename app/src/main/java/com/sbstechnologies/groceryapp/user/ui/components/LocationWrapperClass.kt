package com.sbstechnologies.groceryapp.user.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.lifecycle.*
import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Geocoder
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationServices
import android.content.Intent
import android.location.LocationManager
import android.provider.Settings
import android.util.Log
import java.util.Locale
import kotlinx.coroutines.*
import com.google.android.gms.location.CurrentLocationRequest
import com.google.android.gms.location.Priority
import com.sbstechnologies.groceryapp.viewmodel.LocationViewModel


@Composable
fun LocationPermissionWrapper(
    mainViewModel: LocationViewModel, // Pass your ViewModel
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var showDialog by remember { mutableStateOf(false) }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            showDialog = false
            // After permission is granted, fetch the actual location
            _root_ide_package_.com.sbstechnologies.groceryapp.user.ui.components.fetchLocation(
                context,
                mainViewModel
            )
        }
    }

    // This detects when the user returns from Settings
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
                val isGpsEnabled = locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)
                val hasPermission = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED

                if (hasPermission && isGpsEnabled) {
                    showDialog = false
                    fetchLocation(context, mainViewModel)
                } else {
                    showDialog = true
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        content()
        if (showDialog) {
            LocationPermissionDialog(
                onEnableClick = {
                    val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
                    if (!locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
                        context.startActivity(Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS))
                    } else {
                        permissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
                    }
                },
                onManualSelectClick = { showDialog = false },
                onDismissRequest = { showDialog = false }
            )
        }
    }
}

fun fetchLocation(context: Context, viewModel: LocationViewModel) {
    Log.d("LocationDebug", "Attempting to fetch current location...")
    val fusedLocationClient = LocationServices.getFusedLocationProviderClient(context)

    try {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {

            val request = CurrentLocationRequest.Builder()
                .setPriority(Priority.PRIORITY_BALANCED_POWER_ACCURACY)
                .build()

            fusedLocationClient.getCurrentLocation(request, null).addOnSuccessListener { location ->
                if (location != null) {
                    // Capture coordinates here
                    val lat = location.latitude
                    val lng = location.longitude

                    CoroutineScope(Dispatchers.IO).launch {
                        try {
                            val geocoder = Geocoder(context, Locale.getDefault())
                            val addresses = geocoder.getFromLocation(lat, lng, 1)
                            val addressName = addresses?.firstOrNull()?.getAddressLine(0) ?: "Unknown Location"

                            withContext(Dispatchers.Main) {
                                // PASS ALL THREE PARAMETERS HERE
                                viewModel.updateLocation(addressName, lat, lng)
                            }
                        } catch (e: Exception) {
                            Log.e("LocationDebug", "Geocoder failed", e)
                            withContext(Dispatchers.Main) {
                                // Pass 0.0 or handle errors as needed
                                viewModel.updateLocation("Address lookup failed", lat, lng)
                            }
                        }
                    }
                } else {
                    Log.d("LocationDebug", "Location is null.")
                    viewModel.updateLocation("Location signal weak", 0.0, 0.0)
                }
            }.addOnFailureListener { e ->
                Log.e("LocationDebug", "Failed to get current location", e)
                viewModel.updateLocation("Failed to get location", 0.0, 0.0)
            }
        }
    } catch (e: SecurityException) {
        Log.e("LocationDebug", "Security Exception: ${e.message}")
    }
}