package com.sbstechnologies.groceryapp.deliverypartner.ui.components

import android.graphics.BitmapFactory
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import org.maplibre.android.annotations.IconFactory
import android.graphics.Color
import org.maplibre.android.maps.MapView
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.annotations.MarkerOptions
import org.maplibre.android.geometry.LatLngBounds
import org.maplibre.android.camera.CameraUpdateFactory // <-- IMPORTANT: Use MapLibre, NOT Google
import org.maplibre.android.annotations.PolylineOptions
import com.sbstechnologies.groceryapp.R

@Composable
fun MapLibreTrackingMap(
    driverLocation: LatLng,
    destinationLocation: LatLng
) {
    val context = LocalContext.current

    val driverIcon = remember(context) {
        // Use a safe approach to load the icon
        val bitmap = BitmapFactory.decodeResource(context.resources, org.osmdroid.library.R.drawable.person)
        IconFactory.getInstance(context).fromBitmap(bitmap)
    }

    AndroidView(
        factory = { ctx ->
            MapView(ctx).apply {
                getMapAsync { map ->
                    map.setStyle("https://demotiles.maplibre.org/styles/osm-bright-gl-style/style.json")
                }
            }
        },
        update = { mapView ->
            mapView.getMapAsync { map ->
                map.clear()

                // Draw the path - Added Color.BLUE
                map.addPolyline(
                    PolylineOptions()
                        .add(driverLocation, destinationLocation)
                        .color(Color.BLUE)
                        .width(8f) // Slightly thicker for better visibility
                )

                // Add Custom Driver Marker
                map.addMarker(
                    MarkerOptions()
                        .position(driverLocation)
                        .icon(driverIcon)
                )

                // Add Destination Marker
                map.addMarker(
                    MarkerOptions()
                        .position(destinationLocation)
                        .title("Destination")
                )

                // Camera Adjustment
                val bounds = LatLngBounds.Builder()
                    .include(driverLocation)
                    .include(destinationLocation)
                    .build()

                // Use padding to prevent markers from being under the UI cards
                map.easeCamera(CameraUpdateFactory.newLatLngBounds(bounds, 150))
            }
        },
        modifier = Modifier.fillMaxSize()
    )
}