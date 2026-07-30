package com.sbstechnologies.groceryapp.vendor.ui.screens

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.sbstechnologies.groceryapp.data.network.NetworkConstants
import com.sbstechnologies.groceryapp.user.ui.theme.secondaryGreen
import com.sbstechnologies.groceryapp.viewmodel.VendorViewModel


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrderDetailsScreen(
    vendorNavController: NavController,
    orderId: String,
    vendorViewModel: VendorViewModel
) {
    val order by vendorViewModel.orderDetails.collectAsState()

    var expanded by remember { mutableStateOf(false) }
    val availableStatuses by vendorViewModel.availableStatuses.collectAsState()
    Log.d("STATUS_DEBUG", "Before callUI state availableStatuses: $availableStatuses")

    LaunchedEffect(orderId) {
        vendorViewModel.getOrderDetails(orderId.toInt())

    }

    if (order == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = secondaryGreen)
        }
    } else {
        val data = order!!

        LaunchedEffect(data.orderId) {
            vendorViewModel.fetchStatusOptions(data.orderId)

            Log.d("STATUS_DEBUG", "UI state availableStatuses: $availableStatuses")
        }
        Column(modifier = Modifier.fillMaxSize().background(Color.White)
            .systemBarsPadding()) {
            // Header
//            Box(modifier = Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.CenterStart) {
//                IconButton(onClick = { vendorNavController.popBackStack() }) {
//                    Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = Color.Black)
//                }
//                Text("Order Details", modifier = Modifier.align(Alignment.Center),
//                    color=Color.Black,fontWeight = FontWeight.Bold)
//            }

            LazyColumn(modifier = Modifier.weight(1f).padding(horizontal = 16.dp)) {

                item {
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column {
                            Text(
                                "Order ID: #${data.orderNumber}",
                                fontWeight = FontWeight.SemiBold,
                                color = Color.Black
                            )
                            Text(
                                "Placed on: ${data.createdAt}",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.DarkGray
                            )
                        }
                        Surface(
                            color = secondaryGreen.copy(alpha = 0.1f),
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                data.orderStatus,
                                color = secondaryGreen,
                                modifier = Modifier.padding(6.dp, 4.dp),
                                fontWeight = FontWeight.Medium,
                                style = MaterialTheme.typography.labelSmall,

                            )
                        }
                    }
                    HorizontalDivider(modifier = Modifier.padding(vertical = 16.dp))
                }


                item {
                    SectionTitle("Customer Information")
                    Text(data.customerName, fontWeight = FontWeight.SemiBold, color = Color.Black)
                    Text("Mobile: ${data.customerMobile}", color = Color.Black)
                    Spacer(Modifier.height(16.dp))
                }


                item {
                    SectionTitle("Delivery Address")
                    Text(data.fullAddress, color = Color.Black, fontSize = 14.sp)
                    Spacer(Modifier.height(16.dp))
                }


                item { SectionTitle("Order Items") }
                items(data.items) { item ->
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AsyncImage(
                            model = "${NetworkConstants.BASE_URL}images/stock/${item.imageUrl}",
                            contentDescription = null,
                            modifier = Modifier.size(50.dp)
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                item.productName,
                                fontWeight = FontWeight.Normal,
                                color = Color.Black
                            )
                            Text(
                                "Qty: ${item.quantity} x Rs. ${item.unitPrice}",
                                color = Color.DarkGray
                            )
                        }
                        val calculatedItemTotal = data.items.sumOf { item ->
                            val price = item.unitPrice.toDoubleOrNull() ?: 0.0
                            val qty = item.quantity.toDouble()
                            price * qty
                        }


                        Text("Rs. ${calculatedItemTotal}", fontWeight = FontWeight.Bold,
                            color = Color.Black)
                    }
                }

                // Financials
                item {
                    HorizontalDivider(modifier = Modifier.padding(vertical = 16.dp))

                    Text(
                        text = "BILL DETAILS",
                        fontWeight = FontWeight.Bold,
                        color = Color.Gray,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    PriceRow("Item Total", "Rs. ${"%.2f".format(data.subtotal.toDoubleOrNull() ?: 0.0)}")
                    PriceRow("Discount Amount", "-Rs. ${"%.2f".format(data.discountAmount.toDoubleOrNull() ?: 0.0)}")
                    PriceRow("Taxes & Charges", "Rs. ${data.taxAmount}")
                 //   PriceRow("Grand Total", "Rs. ${data.grandTotal}")
                    PriceRow("Delivery Fee", "Rs. ${data.deliveryCharge}")

                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

                    // 5. Grand Total
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            "Grand Total",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 18.sp,
                            color = Color.Black
                        )
                        Text(
                            "Rs. ${data.grandTotal}",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 18.sp,
                            color = Color.Black
                        )
                    }
                    Spacer(Modifier.height(24.dp))
                }
            }

            val isNewOrder = data.orderStatus.equals("PLACED", ignoreCase = true)
            val isCancelled =data.orderStatus.equals("CANCELLED", ignoreCase = true)

            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                if (isNewOrder) {
                    // --- ACTION: NEW ORDER (Accept/Reject) ---
                    OutlinedButton(
                        onClick = {
                            vendorViewModel.updateOrderStatus(data.orderId, "CANCELLED")
                                  },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Reject", color = Color.Red, fontWeight = FontWeight.Bold)
                    }

                    Button(
                        onClick = {
                            vendorViewModel.updateOrderStatus(data.orderId, "CONFIRMED")
                                  },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = secondaryGreen,
                            contentColor = Color.White)
                    ) {
                        Text("Accept", fontWeight = FontWeight.Bold)
                    }
                } else {//if (availableStatuses.isNotEmpty()) {

                    if(!isCancelled) {
                        Box(modifier = Modifier.fillMaxWidth()) {
                            Button(
                                onClick = { expanded = true },
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = secondaryGreen,
                                    contentColor = Color.White
                                )
                            ) {
                                Text("Update Status")
                            }

                            DropdownMenu(
                                expanded = expanded,
                                onDismissRequest = { expanded = false },
                                modifier = Modifier.fillMaxWidth(0.9f)
                            ) {
                                availableStatuses.forEach { status ->
                                    DropdownMenuItem(
                                        text = { Text(status) },
                                        onClick = {
                                            vendorViewModel.updateOrderStatus(data.orderId, status)
                                            expanded = false

                                            vendorViewModel.getOrderDetails(data.orderId)
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SectionTitle(text: String) = Text(text, fontWeight = FontWeight.SemiBold, fontSize = 12.sp, color = Color.Gray, modifier = Modifier.padding(bottom = 8.dp))
@Composable
fun PriceRow(label: String, value: String) = Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {

    Text(text = label, color = Color.Black, fontSize = 12.sp)
    Text(text = value, color = Color.Black)
}
