package com.sbstechnologies.groceryapp.vendor.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import org.maplibre.android.geometry.LatLng
import com.sbstechnologies.groceryapp.R
import com.sbstechnologies.groceryapp.deliverypartner.ui.components.MapLibreTrackingMap

@Composable
fun LiveTrackingScreen() {
    // These should ideally come from your ViewModel
    val startLocation = LatLng(13.0827, 80.2707)
    val endLocation = LatLng(13.0600, 80.2500)

    Box(modifier = Modifier.fillMaxSize()) {
        // Use the MapLibre tracking component
        MapLibreTrackingMap(
            driverLocation = startLocation,
            destinationLocation = endLocation
        )

        DeliveryPartnerCard(
            name = "Arjun Singh",
            rating = "4.8",
            status = "Your order is on the way",
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }
}

@Composable
fun DeliveryPartnerCard(
    name: String,
    rating: String,
    status: String,
    modifier: Modifier = Modifier // Add this parameter
) {
    Card(
        modifier = modifier // Apply the modifier passed from the parent
            .fillMaxWidth()
            .padding(16.dp),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                // Partner Image
                Image(
                    painter = painterResource(id = R.drawable.app_image), // Add your image
                    contentDescription = "Partner",
                    modifier = Modifier.size(50.dp).clip(CircleShape)
                )
                Spacer(modifier = Modifier.width(12.dp))
                // Name and Status
                Column {
                    Text(text = name, fontWeight = FontWeight.Bold)
                    Text(text = status, style = MaterialTheme.typography.bodySmall)
                }
                Spacer(modifier = Modifier.weight(1f))
                // Rating
                Text(text = "★ $rating", color = Color.Yellow)
            }
        }
    }
}

