package com.sbstechnologies.groceryapp.user.ui.components

import android.content.Context
import android.location.Geocoder
import android.os.StrictMode
import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.sbstechnologies.groceryapp.data.model.usermodel.StructuredAddress
import org.osmdroid.config.Configuration
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.mylocation.GpsMyLocationProvider
import org.osmdroid.views.overlay.mylocation.MyLocationNewOverlay
import java.util.Locale

@Composable
fun EmbeddedMapPicker(
    onLocationChosen: (addressLine: String, city: String,state:String,country:String, pinCode: String) -> Unit,
    onCancel: () -> Unit
) {
    val context = LocalContext.current
    var showManualDistrictInput by remember { mutableStateOf(false) }
    var manualDistrict by remember { mutableStateOf("") }
    LaunchedEffect(Unit) {
        Configuration.getInstance().load(context, context.getSharedPreferences("osm_pref", Context.MODE_PRIVATE))
        val policy = StrictMode.ThreadPolicy.Builder().permitAll().build()
        StrictMode.setThreadPolicy(policy)
    }
    var isAddressAvailable by remember { mutableStateOf(true) }
    var TargetGeoPoint by remember { mutableStateOf(GeoPoint(11.3410, 77.7172)) }
    val mapView = remember { MapView(context) }
    val marker = remember { Marker(mapView) }

    var tempAddressLine by remember { mutableStateOf("") }
    var tempCity by remember { mutableStateOf("") }
    var tempState by remember { mutableStateOf("Tamil nadu") }
    var tempPinCode by remember { mutableStateOf("") }
    var tempCountry by remember { mutableStateOf("India") }

    Box(modifier = Modifier.fillMaxSize()) {
        AndroidView(
            factory = { context ->
                MapView(context).apply {
                    setMultiTouchControls(true)
                    controller.setZoom(16.5)

                    val locationOverlay = MyLocationNewOverlay(GpsMyLocationProvider(context), this)
                    locationOverlay.enableMyLocation()
                    // Remove enableFollowLocation() if you want the user to control the map freely
                    overlays.add(locationOverlay)

                    marker.apply {
                        position = TargetGeoPoint
                        isDraggable = true

                        // CRITICAL: Update TargetGeoPoint only when dragging ends
                        setOnMarkerDragListener(object : Marker.OnMarkerDragListener {
                            override fun onMarkerDrag(marker: Marker) {}
                            override fun onMarkerDragStart(marker: Marker) {}
                            override fun onMarkerDragEnd(marker: Marker) {
                                TargetGeoPoint = marker.position // Update the point to the drop location
                            }
                        })
                    }
                    overlays.add(marker)

                    // Only center on first fix once, then let the user handle it
                    locationOverlay.runOnFirstFix {
                        val myLocation = locationOverlay.myLocation
                        if (myLocation != null) {
                            post {
                                controller.animateTo(myLocation)
                                marker.position = myLocation
                                TargetGeoPoint = myLocation // Set initial drop point
                            }
                        }
                    }
                }
            },
            update = { view ->
                // This runs whenever TargetGeoPoint changes
                marker.position = TargetGeoPoint
                view.invalidate()
            },
            modifier = Modifier.fillMaxSize()
        )


        Row(
            modifier = Modifier.fillMaxWidth().align(Alignment.BottomCenter).padding(24.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Button(onClick = onCancel, colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color.DarkGray), modifier = Modifier.weight(1f).height(50.dp)) { Text("Cancel") }
            Spacer(modifier = Modifier.width(12.dp))
            Button(
                onClick = {
                    val addr =
                        _root_ide_package_.com.sbstechnologies.groceryapp.user.ui.components.fetchStructuredAddress(
                            context,
                            TargetGeoPoint.latitude,
                            TargetGeoPoint.longitude
                        )


                    tempAddressLine = addr.addressLine
                    tempState = addr.state
                    tempPinCode = addr.pinCode
                    tempCountry=addr.country

                    if (!addr.country.contains("India", ignoreCase = true)) {
                        // Note: If you don't have an explicit country field in StructuredAddress,
                        // ensure you fetch it from your Geocoder 'a.countryName'
                        Toast.makeText(context, "Delivery only available in India", Toast.LENGTH_LONG).show()
                    }

                    else if (!addr.state.contains("Tamil Nadu", ignoreCase = true)) {
                        Toast.makeText(context, "Delivery available only in Tamil Nadu", Toast.LENGTH_LONG).show()
                    }

                    else if (!addr.city.contains("Erode", ignoreCase = true)) {

                        showManualDistrictInput = true
}
                    else {
                        onLocationChosen(addr.addressLine, addr.city, addr.state, addr.country,addr.pinCode)
                    }

                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isAddressAvailable) _root_ide_package_.com.sbstechnologies.groceryapp.user.ui.theme.secondaryGreen else Color.Gray
                ),
                modifier = Modifier.weight(1.5f).height(50.dp)
            ) { Text("Confirm Location") }

        }

    }

    if (showManualDistrictInput) {
        AlertDialog(
            onDismissRequest = { showManualDistrictInput = false },
            title = { Text("District Required") },
            text = {
                Column {
                    Text("We couldn't detect your district. Please enter it manually:")
                    OutlinedTextField(
                        value = manualDistrict,
                        onValueChange = { manualDistrict = it },
                        label = { Text("Enter District (e.g., Erode)") }
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    // Return the manually entered district
                            onLocationChosen(tempAddressLine, manualDistrict, tempState, tempCountry,tempPinCode)
                    showManualDistrictInput = false
                }) { Text("Confirm") }
            }
        )
    }
}


private fun fetchStructuredAddress(context: Context, lat: Double, lng: Double): StructuredAddress {
    return try {
        val geocoder = Geocoder(context, Locale.getDefault())
        val addresses = geocoder.getFromLocation(lat, lng, 1)

        if (!addresses.isNullOrEmpty()) {
            val a = addresses[0]
            val rawLine = a.getAddressLine(0) ?: ""

            // 1. Get components correctly
            // FIX: Pass the address line string, not a.toString()
            val city =
                _root_ide_package_.com.sbstechnologies.groceryapp.user.ui.components.extractDistrictFromAddressLine(
                    rawLine
                )
            val admin = (a.adminArea ?: "").lowercase()
            val pinCode = a.postalCode ?: "000000"
            val state = a.adminArea ?: "Tamil Nadu"
            val countryName  = a.countryName ?:""
            // 2. Validation logic
            val fullAddressData = "$admin $rawLine".lowercase()
            val isTamilNadu = admin.contains("tamil nadu")
            val isErode = fullAddressData.contains("erode")
            val isIndia = countryName.equals("India", ignoreCase = true)
            val isAvailable = isTamilNadu && isErode && isIndia
            Log.d("MAP_PICKER_DEBUG", "full: $fullAddressData")
            Log.d("MAP_PICKER_DEBUG", """
            Validation Log:
            Admin (Lower): $admin
            State Variable: $state
            PinCode: $pinCode
            City:$city
            Country:$countryName
            FullAddressData: $fullAddressData
            Check: isTamilNadu = $isTamilNadu, isErode = $isErode
            Final Availability: $isAvailable
        """.trimIndent())

            var cleanedAddressLine = rawLine
                .replace(city, "", ignoreCase = true)
                .replace(state, "", ignoreCase = true)
                .replace(pinCode, "", ignoreCase = true)
                .replace(countryName, "", ignoreCase = true) // Remove "India" too

            val parts = cleanedAddressLine.split(",")
                .map { it.trim() }
                .filter { it.isNotEmpty() }

            cleanedAddressLine = parts.joinToString(", ")

            // Log for verification
            Log.d("MAP_PICKER_DEBUG", "Cleaned: $cleanedAddressLine, City: $city, Available: $isAvailable")

            StructuredAddress(
                addressLine = cleanedAddressLine,
                city =if (isErode) "Erode" else "",
                pinCode = pinCode,
                state = state,
                country=countryName,
                isAvailable = isAvailable
            )
        } else {
            StructuredAddress("Location not found", "Unknown", "000000", "", "",false)
        }
    } catch (e: Exception) {
        StructuredAddress("Error", "Unknown", "000000", "", "",false)
    }
}
private fun extractDistrictFromAddressLine(addressLine: String?): String {
    if (addressLine.isNullOrBlank()) return "Unknown"


    val parts = addressLine.split(",").map { it.trim() }


    // In your example: "9M7M+M48", "Periya Semur", "Erode", "Tamil Nadu 638004", "India"
    val targetDistricts = listOf("Erode", "Coimbatore", "Salem") // Add your delivery districts here

    for (part in parts) {
        for (district in targetDistricts) {
            if (part.contains(district, ignoreCase = true)) {
                return district
            }
        }
    }
    return "Unknown"
}