//package com.sbstechnologies.groceryapp.deliverypartner.ui.screens
//
//import androidx.compose.foundation.layout.fillMaxSize
//import androidx.compose.runtime.*
//import androidx.compose.ui.Modifier
//import androidx.compose.ui.graphics.Color
//import androidx.lifecycle.compose.collectAsStateWithLifecycle
//import com.google.android.gms.maps.CameraUpdateFactory
//import com.google.android.gms.maps.model.BitmapDescriptorFactory
//import com.google.android.gms.maps.model.CameraPosition
//import org.maplibre.android.geometry.LatLng
//import org.maplibre.android.geometry.LatLngBounds
//import com.google.maps.android.compose.*
//import com.sbstechnologies.groceryapp.viewmodel.DeliveryProfileViewModel
//
//@Composable
//fun LiveTrackingMap(
//    driverLocation: LatLng,
//    destinationLocation: LatLng,
//    deliveryProfileViewModel: DeliveryProfileViewModel
//) {
//
//    val driverLoc by deliveryProfileViewModel.driverLocation.collectAsStateWithLifecycle()
//
//    var isMapLoaded by remember { mutableStateOf(false) }
//
//    val cameraPositionState = rememberCameraPositionState {
//        // Fallback to a default if driverLoc isn't ready
//        position = CameraPosition.fromLatLngZoom(
//            if (driverLoc.latitude != 0.0) driverLoc else destinationLocation,
//            15f
//        )
//    }
//
//    val markerState = remember(driverLocation) {
//        MarkerState(position = driverLocation)
//    }
//
//    val destinationMarkerState = remember(destinationLocation) {
//        MarkerState(position = destinationLocation)
//    }
//    // Automatically adjust camera to show both points
//    LaunchedEffect(driverLocation) {
//        cameraPositionState.animate(
//            update = CameraUpdateFactory.newLatLngBounds(
//                LatLngBounds.Builder()
//                    .include(driverLocation)
//                    .include(destinationLocation)
//                    .build(), 100
//            )
//        )
//    }
//
//    GoogleMap(
//        modifier = Modifier.fillMaxSize(),
//        cameraPositionState = cameraPositionState,
//        onMapLoaded = {
//            isMapLoaded = true // Mark that the map is ready
//        }
//    ) {
//        // Driver Marker
//        Marker(
//            state = markerState,
//            title = "Driver",
//            icon = BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_GREEN)
//        )
//
//        // Destination Marker
//        Marker(
//            state = destinationMarkerState,
//            title = "Destination"
//        )
//
//        // Route Line
//        Polyline(
//            points = listOf(driverLocation, destinationLocation),
//            color = Color.Blue,
//            width = 10f
//        )
//    }
//
//    LaunchedEffect(isMapLoaded, driverLocation) {
//        if (isMapLoaded) {
//            val bounds = LatLngBounds.Builder()
//                .include(driverLocation)
//                .include(destinationLocation)
//                .build()
//
//            cameraPositionState.animate(
//                update = CameraUpdateFactory.newLatLngBounds(bounds, 100)
//            )
//        }
//    }
//}