package com.sbstechnologies.groceryapp.deliverypartner.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn // Added for tracking
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sbstechnologies.groceryapp.data.model.deliverypartnermodel.Order
import com.sbstechnologies.groceryapp.deliverypartner.ui.components.OrderCard
import com.sbstechnologies.groceryapp.user.ui.theme.secondaryGreen
import com.sbstechnologies.groceryapp.viewmodel.AuthViewModel
import com.sbstechnologies.groceryapp.viewmodel.DeliveryProfileViewModel

@Composable
fun OrdersScreen(
    orders: List<Order>,
    selectedTab: Int, // The current tab index from your parent
    isLoading: Boolean,
    onTabSelected: (Int) -> Unit, // Callback to update the ViewModel state
    onAccept: (Int) -> Unit,
    onTrackOrder: (Order) -> Unit, // Added callback to navigate to live track screen
    deliveryProfileViewModel: DeliveryProfileViewModel,
    authViewModel: AuthViewModel
) {
    val tabs = listOf("All Orders", "Active", "Delivered")
    val session by authViewModel.userSessionState.collectAsStateWithLifecycle()
    val currentUserId = session?.userId ?: 0

    var showUpdateDialog by remember { mutableStateOf(false) }
    var selectedOrderForUpdate by remember { mutableStateOf<Order?>(null) }

    LaunchedEffect(selectedTab, currentUserId) {

        if (currentUserId != 0) {

            deliveryProfileViewModel.loadTabData(currentUserId, selectedTab)

            deliveryProfileViewModel.fetchStatusOptions(currentUserId)
        }
    }

    Column(modifier = Modifier.fillMaxSize().background(Color(0xFFF5F5F5))) {

        val displayedOrders = when (selectedTab) {
            1 -> deliveryProfileViewModel.activeOrders
            2 -> deliveryProfileViewModel.deliveredOrders
            else -> deliveryProfileViewModel.allOrders // Default to "All" (Tab 0)
        }

        // Tab Navigation
        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = Color.White,
            indicator = { tabPositions ->
                if (selectedTab < tabPositions.size) {
                    TabRowDefaults.SecondaryIndicator(
                        Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                        color = secondaryGreen
                    )
                }
            }
        ) {
            tabs.forEachIndexed { index, title ->
                Tab(
                    selected = selectedTab == index,
                    onClick = { onTabSelected(index) },
                    text = {
                        Text(
                            text = title,
                            color = if (selectedTab == index) secondaryGreen else Color.Black,
                            fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                )
            }
        }

        // Order List Logic
        Box(Modifier.fillMaxSize()) {
            when {
                isLoading -> {
                    CircularProgressIndicator(Modifier.align(Alignment.Center))
                }
                displayedOrders.isEmpty() -> { // Fixed check to target displayedOrders
                    Text("No orders available.", Modifier.align(Alignment.Center), color = Color.Gray)
                }
                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp)
                    ) {

                        items(displayedOrders) { order ->

                            val amount = order.grandTotal.toDoubleOrNull() ?: 0.0
                            val charge = order.deliveryCharge.toDoubleOrNull() ?: 0.0

                            Box(modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)) {

                                OrderCard(
                                    orderId = order.orderNumber,
                                    distance = "${"%.2f".format(order.distance ?: 0.0)} km",
                                    customerName = order.customerName ?: "Unknown",
                                    customerAddress = order.fullAddress,
                                    amount = "%.2f".format(amount),
                                    deliveryCharge = "%.2f".format(charge),
                                    onAccept = if (selectedTab == 0) {
                                        { onAccept(order.orderId) }
                                    } else {
                                        {}
                                    },
                                    onReject = if (selectedTab == 0) {
                                        { /* Reject logic */ }
                                    } else {
                                        {}
                                    },
                                    isLocked = selectedTab != 0,
                                    onUpdateStatus = if (selectedTab == 1) {
                                        {
                                            selectedOrderForUpdate = order
                                            showUpdateDialog = true
                                        }
                                    } else {
                                        null
                                    },
                                    onTrackOrder = if (selectedTab == 1) {
                                        { onTrackOrder(order) } // Pass the full order object
                                    } else {
                                        null
                                    },
                                    showDistance = (selectedTab == 0 || selectedTab == 1),
                                    paymentMethod = order.paymentMethod ?: "N/A",
                                    paymentStatus = order.paymentStatus ?: "N/A",
                                    orderStatus = order.orderStatus?.ifBlank { "ASSIGNED" },
                                    storeName = order.storeName ?: "Unknown Store",
                                    storeAddress = order.storeAddress ?: "Address not available"
                                )

                                // Add the floating free floating tracking action inside active tab overlaying layout
                                if (selectedTab == 1) {
                                    IconButton(
                                        onClick = { onTrackOrder(order) },
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(top = 12.dp, end = 12.dp)
                                            .background(
                                                color = secondaryGreen.copy(alpha = 0.15f),
                                                shape = MaterialTheme.shapes.small
                                            )
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.LocationOn,
                                            contentDescription = "Track Order Map",
                                            tint = secondaryGreen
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

    if (showUpdateDialog && selectedOrderForUpdate != null) {
        UpdateStatusScreen(
            order = selectedOrderForUpdate!!,
            availableOptions = deliveryProfileViewModel.assignmentStatusOptions,
            onDismiss = { showUpdateDialog = false },
            onUpdate = { newStatus ->
                deliveryProfileViewModel.updateOrderStatus(currentUserId, selectedOrderForUpdate!!.orderId, newStatus)
                showUpdateDialog = false
            }
        )
    }
}