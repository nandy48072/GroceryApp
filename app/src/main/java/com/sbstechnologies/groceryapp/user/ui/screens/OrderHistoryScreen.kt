package com.sbstechnologies.groceryapp.user.ui.screens


import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import com.sbstechnologies.groceryapp.data.model.usermodel.OrderHistoryResponse
import com.sbstechnologies.groceryapp.data.network.NetworkConstants
import com.sbstechnologies.groceryapp.viewmodel.AuthViewModel


@Composable
fun OrderHistoryScreen(
    viewModel: AuthViewModel,
    navController: NavHostController
) {
    val session by viewModel.userSessionState.collectAsStateWithLifecycle()
    val userId = session?.userId ?: 0

    // State to manage the cancellation dialog
    var showCancelDialog by remember { mutableStateOf(false) }
    var orderToCancel by remember { mutableStateOf<Int?>(null) }

    LaunchedEffect(Unit) {
        viewModel.fetchOrderHistory(userId)
    }

    val orders = viewModel.orderHistory

    if (orders.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("No orders found.", color = Color.Gray)
        }
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(orders) { order ->
                OrderRowItem(
                    order = order,
                    onViewDetailsClick = {
                        navController.navigate("order_details/${it}")
                                         },
                    onTrackClick = {
                        navController.navigate("track_order/${order.orderId}/${order.orderNumber}")
                                   },
                    onRateClick = { order ->
                            // Cache the specific order object for the RatingScreen to read
                            viewModel.selectedOrderForRating = order
                            navController.navigate("rate_order")
                        },
                    onCancelClick = {
                        orderToCancel = it
                        showCancelDialog = true
                    }
                )
            }
        }
    }

    if (showCancelDialog && orderToCancel != null) {
        AlertDialog(
            onDismissRequest = { showCancelDialog = false },
            title = { Text("Cancel Order") },
            text = { Text("Are you sure you want to cancel this order?") },
            confirmButton = {

                TextButton(onClick = {

                    viewModel.handleCancelOrder(userId, orderToCancel!!)

                    orderToCancel = null
                    showCancelDialog = false
                }) {
                    Text("Yes, Cancel", color = Color.Red)
                }
            },
            dismissButton = {
                TextButton(onClick = { showCancelDialog = false }) {
                    Text("No")
                }
            }
        )
    }
}
@Composable
fun OrderRowItem(
    order: OrderHistoryResponse,
    onViewDetailsClick: (Int) -> Unit,
    onTrackClick: (Int) -> Unit,
    onRateClick: (OrderHistoryResponse) -> Unit,
    onCancelClick: (Int) -> Unit
) {

     Card(
        modifier = Modifier.fillMaxWidth().alpha(if (order.orderStatus.equals("CANCELLED", true)) 0.6f else 1.0f),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.5.dp), // Subtle
        border = BorderStroke(0.5.dp, Color(0xFFE0E0E0))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header: Order ID and Status/Track
            // Inside your Row header (Order ID and Status)
            Row(modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween)
            {
                Text(text = "Order #${order.orderNumber}", fontWeight = FontWeight.SemiBold, fontSize = 16.sp, color = Color.Black)

                when {
                    // Case 1: Order is DELIVERED
                    order.orderStatus.equals("DELIVERED", ignoreCase = true) -> {
                        Text(

                            text = "Delivered",

                            color = Color(0xFF2E7D32),

                            fontWeight = FontWeight.Normal,

                            style = TextStyle(

                                shadow = Shadow(

                                    color = Color(0xFFA5D6A7), // Light green color

                                    offset = Offset(3f, 4f), // Slightly offset for depth

                                    blurRadius = 4f // Softens the shadow

                                )
                            )
                        )
                    }

                    // Case 2: Order is CANCELLED
                    order.orderStatus.equals("CANCELLED", ignoreCase = true) -> {
                        Text(

                            text = "Cancelled",

                            color = Color.Red,

                            fontWeight = FontWeight.Normal,

                            style = TextStyle(

                                shadow = Shadow(

                                    color = Color(0xFFEF9A9A), // Light green color

                                    offset = Offset(3f, 4f), // Slightly offset for depth

                                    blurRadius = 4f // Softens the shadow

                                )
                            )
                        )
                    }

                    // Default: Show Track Order button
                    else -> {
                        TextButton(
                            onClick = { onTrackClick(order.orderId) },
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp), // Tighter padding
                            colors = ButtonDefaults.textButtonColors(contentColor = Color(0xFF2E7D32))
                        ) {
                            Text(
                                text = "Track Order",
                                fontWeight = FontWeight.Bold,
                                style = TextStyle(
                                    shadow = Shadow(
                                        color = Color(0xFFA5D6A7), // Light green shadow to match "Delivered"
                                        offset = Offset(2f, 3f),
                                        blurRadius = 3f
                                    )
                                )
                            )
                        }
                    }
                }
            }

            order.items?.let { productList ->
                Spacer(modifier = Modifier.height(8.dp))

                productList.forEach { item ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp), // Increased vertical padding for better readability
                        verticalAlignment = Alignment.CenterVertically // Center items vertically
                    ) {
                        // 1. Fixed size image
                        AsyncImage(
                            model = "${NetworkConstants.BASE_URL}images/stock/${item.imageUrl}",
                            contentDescription = null,
                            modifier = Modifier
                                .size(45.dp) // Slightly larger for better visibility
                                .clip(CircleShape)
                                .background(Color.LightGray),
                            contentScale = ContentScale.Crop
                        )

                        Spacer(modifier = Modifier.width(12.dp))

                        // 2. Text takes up available space
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = item.productName,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,

                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "Qty: ${item.qty}",
                                fontSize = 12.sp,
                                color = Color.Gray
                            )
                        }

                        // 3. Price anchored to the right
                        Text(
                            text = "₹${item.totalPrice}",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(start = 8.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.Start // Start-aligned for the total
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, Color(0xFF2E7D32)),
                    color = Color.Transparent
                ) {
                    Text(
                        text = "Total: ₹${order.grandTotal}",
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF2E7D32)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

// 2. Status and Action Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Payment Status: Weighted to take remaining space
                Text(
                    text = "Payment: ${order.paymentStatus}",
                    fontSize = 13.sp,
                    color = Color.Gray,
                    modifier = Modifier.weight(1f)
                )

                // Action Buttons: Clustered at the end
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp) // Adds gap between buttons
                ) {
                    val status = order.orderStatus.trim().uppercase()
                    val cancellable = listOf("PLACED", "CONFIRMED", "PACKING", "READY").contains(status)

                    if (cancellable) {
                        TextButton(
                            onClick = { onCancelClick(order.orderId) },
                            colors = ButtonDefaults.textButtonColors(contentColor = Color.Red)
                        ) {
                            Text("Cancel")
                        }
                    }

                    if (order.orderStatus.equals("DELIVERED", ignoreCase = true)) {
                        TextButton(onClick = { onRateClick(order) }) {

                            Text("Rate & Review", color = Color.Blue, textDecoration = TextDecoration.Underline)

                        }
                    }
                }
            }
        }
    }
}