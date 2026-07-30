package com.sbstechnologies.groceryapp.vendor.ui.screens


import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.sbstechnologies.groceryapp.data.model.vendormodel.OrderData
import com.sbstechnologies.groceryapp.user.ui.theme.secondaryGreen
import com.sbstechnologies.groceryapp.viewmodel.VendorViewModel


// Helper to map index to DB statuses
fun getStatusesForTab(index: Int): List<String> {
    return when (index) {
        0 -> listOf("ALL")
        1 -> listOf("PLACED")
        2 -> listOf("CONFIRMED")
        3 -> listOf("PACKING", "READY")
        4 -> listOf("OUT_FOR_DELIVERY")
        else -> emptyList()
    }
}
@Composable
fun OrdersScreen(
    vendorNavController: NavController,
    viewModel: VendorViewModel
) {
    val allOrders by viewModel.orders.collectAsState()
    var selectedTabIndex by remember { mutableIntStateOf(0) }
    val tabs = listOf("All", "New", "Accepted", "Preparing", "Out for Delivery")



    // Filter logic
    val currentTargetStatuses = getStatusesForTab(selectedTabIndex)
    val filteredOrders = if (currentTargetStatuses.contains("ALL")) {
        allOrders
    } else {
        allOrders.filter { it.orderStatus in currentTargetStatuses }
    }

    Column(modifier = Modifier.fillMaxSize().background(Color.White)) {

        val counts = tabs.indices.map { index ->
            val statuses = getStatusesForTab(index)
            if (statuses.contains("ALL")) allOrders.size
            else allOrders.count { it.orderStatus in statuses }
        }

        ScrollableTabRow(
            selectedTabIndex = selectedTabIndex,
            containerColor = Color.Transparent,
            edgePadding = 16.dp,
            indicator = { }
        ) {
            tabs.forEachIndexed { index, title ->
                val isSelected = selectedTabIndex == index
                Tab(
                    selected = isSelected,
                    onClick = { selectedTabIndex = index },
                    text = {
                        Text(
                            text = "$title (${counts[index]})",
                            color = if (isSelected) Color.White else Color.Gray,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier
                                .background(
                                    if (isSelected) secondaryGreen else Color(0xFFF5F5F5),
                                    RoundedCornerShape(24.dp)
                                )
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                )
            }
        }

        // 3. List
        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(filteredOrders) { order ->
                OrderListItem(order, vendorNavController)
            }
        }
    }
}

@Composable
fun OrderListItem(order: OrderData, vendorNavController: NavController) {

    val statusColor = when (order.orderStatus) {
        "PLACED" -> secondaryGreen      // Green
        "CONFIRMED" -> secondaryGreen   // Green
        "PACKING", "READY" -> Color(0xFFEF6C00)     // Orange
        "OUT_FOR_DELIVERY" -> Color(0xFF1565C0) // Blue
        else -> Color.Gray
    }

    // In OrderListItem
    val displayStatus = when (order.orderStatus) {
        "PLACED" -> "New"
        "CONFIRMED" -> "Accepted"
        "PACKING", "READY" -> "Preparing"
        "OUT_FOR_DELIVERY" -> "Out for Delivery"
        else -> order.orderStatus.lowercase().replaceFirstChar { it.uppercase() }
    }
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable {
                vendorNavController.navigate("order_details/${order.orderId}")
                       },
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(16.dp), // Slightly larger radius for a modern feel
        border = BorderStroke(1.dp, Color(0xFFF0F0F0)) // Subtle border for definition
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f)) {
                // 1. Order Number
                Text(
                    text = order.orderNumber,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.Black
                )

                Spacer(modifier = Modifier.height(4.dp))

                // 2. Time and Item Count
                Text(
                    text = "${order.createdAt} • ${order.totalItems} Items",
                    style = MaterialTheme.typography.labelMedium,
                    color = Color.Gray
                )

                Spacer(modifier = Modifier.height(8.dp))

                // 3. Customer Name
                Text(
                    text = order.customerName,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.Black
                )

                Spacer(modifier = Modifier.height(4.dp))

                // 4. Grand Total
                Text(
                    text = "₹${order.grandTotal}",
                    style = MaterialTheme.typography.bodyLarge,
                    color = secondaryGreen,
                    fontWeight = FontWeight.Bold
                )
            }

            Surface(
                color = statusColor.copy(alpha = 0.12f),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    text = displayStatus, // Uppercase labels look more professional in dashboards
                    color = statusColor,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Black
                )
            }
        }
    }
}


//@Preview(showBackground = true)
//@Composable
//fun OrdersScreenPreview()
//{
//
//    OrdersScreen(vendorNavController= rememberNavController(), VendorViewModel(VendorRepository(
//        VendorApiService)))
//
//}