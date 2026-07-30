package com.sbstechnologies.groceryapp.vendor.ui.screens


import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.*
import coil.compose.AsyncImage
import com.sbstechnologies.groceryapp.data.model.vendormodel.DeliveryPartner
import com.sbstechnologies.groceryapp.data.model.vendormodel.DeliverySummary
import com.sbstechnologies.groceryapp.data.network.NetworkConstants
import com.sbstechnologies.groceryapp.user.ui.theme.secondaryGreen
import com.sbstechnologies.groceryapp.viewmodel.VendorViewModel


@Composable
fun DeliveryPartnersScreen(viewModel: VendorViewModel) {
    // Collect the full response (summary + riders)
    val deliveryData by viewModel.deliveryData.collectAsState()
    val storeId = viewModel.store.value?.storeId?:0

    LaunchedEffect(storeId) {
        viewModel.fetchDeliveryPartners(storeId)
    }

    // Default values if data is null
    val summary = deliveryData?.summary
    val riders = deliveryData?.riders ?: emptyList()


    Column(modifier = Modifier.fillMaxSize().background(Color.White).padding(all=10.dp)) {

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(secondaryGreen)
                .padding(top=30.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth()
                    .padding(horizontal = 10.dp).padding(top=20.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {

                StatColumn("Total Riders", summary?.totalRiders ?: "0")

                StatColumn("Online", summary?.online ?: "0")

                StatColumn("On Delivery", summary?.onDelivery ?: "0")
            }
        }

       
        Column(modifier = Modifier.padding(16.dp)) {

            Text("Riders",
                color=Color.Black,
                style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 16.dp))

            LazyColumn(verticalArrangement = Arrangement.spacedBy(16.dp)) {

                items(riders) { rider ->
                    RiderItem(rider)
                }
            }
        }
    }

}
@Composable
fun StatColumn(label: String, value: String) {

    Column(horizontalAlignment = Alignment.CenterHorizontally) {


        Text(label, color = Color.White.copy(alpha = 0.8f), style = MaterialTheme.typography.labelMedium)

        Text(value, color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun RiderItem(rider: DeliveryPartner) {

    val lightGreen = Color(0xFFC8E6C9)

    val context = LocalContext.current

    Row(
        modifier = Modifier.fillMaxWidth().clickable {},
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Placeholder for profile image or vehicle icon
        if (!rider.profileImage.isNullOrEmpty()) {
            AsyncImage(
                model = "${NetworkConstants.BASE_URL}images/users/${rider.profileImage}",
                contentDescription = "Profile Picture",
                modifier = Modifier
                    .size(50.dp)
                    .clip(RoundedCornerShape(25.dp))
                    .background(Color(0xFFE0E0E0)),
                contentScale = ContentScale.Crop
            )
        } else {
            // Placeholder box with light green background
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .background(lightGreen, RoundedCornerShape(25.dp)),
                contentAlignment = Alignment.Center
            ) {
                // Optional: Add a text initial or icon here
                Text(
                    text = rider.fullName.take(1).uppercase(),
                    color = secondaryGreen,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        Column(modifier = Modifier.padding(start = 12.dp).weight(1f)) {
            Text(rider.fullName, fontWeight = FontWeight.Bold)

            // Display Status + Vehicle details
            Text(
                text = "${rider.onlineStatus} • ${rider.vehicleType} (${rider.vehicleNumber})",
                color = when(rider.onlineStatus) {
                    "ONLINE" -> secondaryGreen
                    "BUSY" -> Color.Blue
                    else -> Color.Gray
                },
                style = MaterialTheme.typography.bodySmall
            )
        }

        IconButton(onClick = {
            val intent = Intent(Intent.ACTION_DIAL).apply {
                data = Uri.parse("tel:${rider.mobile}") // Ensure your DeliveryPartner model has a phoneNumber field
            }
            context.startActivity(intent)
        }) {
            Icon(Icons.Default.Call, contentDescription = "Call", tint = secondaryGreen)
        }
    }
}

@Preview(showBackground = true)
@Composable
fun DeliveryPartnerScreenPreview() {
    // Mock Data to visualize the UI
    val mockSummary = DeliverySummary(
        totalRiders = "3",
        online = "3",
        onDelivery = "0"
    )

    val mockRiders = listOf(
        DeliveryPartner("Ravi Kumar", "ONLINE", "BIKE","","", "TN-01-AB-1234"),
        DeliveryPartner("Thamodharan", "ONLINE", "SCOOTER","","", "TN-86-9826"),
        DeliveryPartner("Dany", "ONLINE", "BIKE", "","","TN-01-AB-1234")
    )

    // Layout simulation
    Column(modifier = Modifier.fillMaxSize().background(Color.White)) {
        // Mocking the screen structure
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF388E3C)) // secondaryGreen
                .padding(vertical = 24.dp, horizontal = 16.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {

                StatColumn("Total Riders", mockSummary.totalRiders)

                StatColumn("Online", mockSummary.online)

                StatColumn("On Delivery", mockSummary.onDelivery)
            }
        }

        Column(modifier = Modifier.padding(16.dp)) {
            Text("Riders", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(16.dp))

            LazyColumn(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                items(mockRiders) { rider ->
                    RiderItem(rider)
                }
            }
        }
    }
}