package com.sbstechnologies.groceryapp.deliverypartner.ui.components


import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.sbstechnologies.groceryapp.user.ui.theme.secondaryGreen


@Composable
fun OrderCard(

    orderId: String,
    distance: String,
    customerName: String,
    customerAddress: String,
    paymentMethod: String?,
    paymentStatus: String?,
    storeName: String,
    storeAddress: String,
    amount: String,
    deliveryCharge :String,
    showDistance: Boolean = true,
    orderStatus: String?,
    onAccept: () -> Unit,
    onReject: () -> Unit,
    isLocked: Boolean,
    onUpdateStatus: (() -> Unit)? = null,
    onTrackOrder: (() -> Unit)? = null
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(5.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Smaller, professional text styles



            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Order #$orderId", style = MaterialTheme.typography.labelMedium, color = Color.Black)


                if (orderStatus != null) {
                    Text(orderStatus, style = MaterialTheme.typography.labelSmall, color = secondaryGreen, fontWeight = FontWeight.Bold)
                }
            }

            // Customer Details
            Text(customerName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold,color=Color.Black)
            Text("Delivery to: $customerAddress", style = MaterialTheme.typography.bodySmall,color=Color.Black)

            Spacer(modifier = Modifier.height(8.dp))

            // Store Details
            Text("Pickup from: $storeName", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold, color = Color.DarkGray)
            
            Text(storeAddress, style = MaterialTheme.typography.bodySmall, color = Color.DarkGray)

            Spacer(modifier = Modifier.height(8.dp))

            // Financials
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {

                Text("₹$amount", style = MaterialTheme.typography.titleMedium, color = secondaryGreen, fontWeight = FontWeight.Bold)

                Text("Method: $paymentMethod", style = MaterialTheme.typography.bodySmall,color=Color.DarkGray)
            }
            if (showDistance) {

                Text("$distance away", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                if (onUpdateStatus != null) {

                    if (onTrackOrder != null) {
                        IconButton(onClick = onTrackOrder) {
                            Icon(Icons.Default.LocationOn, contentDescription = "Track", tint = secondaryGreen)
                        }
                    }
                    // Active Tab Buttons
                    TextButton(onClick = {  }, modifier = Modifier.wrapContentWidth()) {

                        Text("Navigate", color = Color.Blue, textDecoration = TextDecoration.Underline)
                    }
                    Spacer(modifier=Modifier.weight(1f))

                    Button(onClick = onUpdateStatus, modifier = Modifier.wrapContentWidth(), colors = ButtonDefaults.buttonColors(containerColor = secondaryGreen,
                        contentColor = Color.White)) {

                        Text("Update Status")
                    }
                } else if (!isLocked) {

                    OutlinedButton(onClick = onReject, modifier = Modifier.weight(1f), colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.Red)) {
                        Text("Reject")
                    }
                    Button(onClick = onAccept, modifier = Modifier.weight(1f).wrapContentWidth(), colors = ButtonDefaults.buttonColors(containerColor = secondaryGreen
                    , contentColor = Color.White)) {
                        Text("Accept")
                    }
                }
            }
        }


    }
}