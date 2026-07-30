package com.sbstechnologies.groceryapp.deliverypartner.ui.screens

import android.util.Log
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sbstechnologies.groceryapp.deliverypartner.ui.components.LocationManager
import org.maplibre.android.geometry.LatLng
//import org.maplibre.android.geometry.LatLng
import com.sbstechnologies.groceryapp.deliverypartner.ui.components.MapLibreTrackingMap
import com.sbstechnologies.groceryapp.viewmodel.DeliveryProfileViewModel
import com.sbstechnologies.groceryapp.viewmodel.LocationViewModel

@Composable
fun TrackingScreen(
    orderId: String?,
    deliveryProfileViewModel: DeliveryProfileViewModel,
    locationViewModel: LocationViewModel,
    address: String
) {
    val context = LocalContext.current
    val driverLocation by deliveryProfileViewModel.driverLocation.collectAsStateWithLifecycle()
    val destination = LatLng(13.0827, 80.2707) // Your Chennai coordinates


    val driverLoc by deliveryProfileViewModel.driverLocation.collectAsStateWithLifecycle()
    val userLoc by locationViewModel.currentLatLng.collectAsStateWithLifecycle()


    LaunchedEffect(driverLoc, userLoc) {
        Log.d("LocationDebug", "--- Location Comparison ---")
        Log.d("LocationDebug", "Delivery VM: Lat=${driverLoc.latitude}, Lng=${driverLoc.longitude}")
        Log.d("LocationDebug", "General VM: Lat=${userLoc.latitude}, Lng=${userLoc.longitude}")
    }
    // Start location tracking when screen enters
    LaunchedEffect(Unit) {
        val helper = LocationManager(context, deliveryProfileViewModel)
        helper.startTracking()
    }

    Box(modifier = Modifier.fillMaxSize()) {

        // 1. Draw the map first (this is the bottom layer)
        MapLibreTrackingMap(
            driverLocation = driverLocation,
            destinationLocation = destination
        )

        // 2. Draw the Address Card (this will now be on top of the map)
        Card(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(16.dp)
                .fillMaxWidth(),
            elevation = CardDefaults.cardElevation(8.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Delivery Address",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.Gray
                )
                Text(
                    text = address,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // 3. Draw the bottom UI Card (this will also be on top of the map)
        Card(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(16.dp)
                .fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Order #$orderId", fontWeight = FontWeight.Bold)
                Text("Delivery Partner is on the way")
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }
        }
    }
}