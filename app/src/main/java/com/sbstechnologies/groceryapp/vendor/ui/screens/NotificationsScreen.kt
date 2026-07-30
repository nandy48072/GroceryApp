package com.sbstechnologies.groceryapp.vendor.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import com.sbstechnologies.groceryapp.data.model.vendormodel.NotificationItem
import com.sbstechnologies.groceryapp.viewmodel.VendorViewModel

@Composable
fun NotificationsScreen(viewModel: VendorViewModel) {

    val notifications by viewModel.notificationState.collectAsState()
    val storeId = viewModel.store.value?.storeId?:0

    LaunchedEffect(storeId) {
        viewModel.loadNotifications(storeId)
    }

    // Set full screen background to white
    Column(modifier = Modifier.fillMaxSize().background(Color.White).padding(16.dp)) {
        LazyColumn(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            items(notifications ?: emptyList()) { item ->
                NotificationRow(item)
            }
        }
    }
}

@Composable
fun NotificationRow(item: NotificationItem) {

    val parts = item.created_at.split(" ")
    val time = if (parts.size >= 2) "${parts[1]} ${parts.getOrNull(2) ?: ""}" else ""
    val date = if (parts.size >= 1) parts[0] else ""


    val (iconBgColor, iconColor, icon) = when (item.type) {
        "ORDER" -> Triple(Color(0xFFFFF4E6), Color(0xFFFF9800), Icons.Default.LocalShipping)
        "DELIVERY" -> Triple(Color(0xFFE8F0FE), Color(0xFF2196F3), Icons.Default.LocalShipping)
        "STOCK" -> Triple(Color(0xFFFFEBEE), Color(0xFFF44336), Icons.Default.Warning)
        "PAYMENT" -> Triple(Color(0xFFE8F5E9), Color(0xFF4CAF50), Icons.Default.Payments)
        "REVIEW" -> Triple(Color(0xFFE8F5E9), Color(0xFF4CAF50), Icons.Default.Star)
        else -> Triple(Color(0xFFF5F5F5), Color(0xFF757575), Icons.Default.Inventory)
    }

    Row(
        modifier = Modifier.fillMaxWidth().background(Color.White),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .background(iconBgColor, RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconColor,
                modifier = Modifier.size(24.dp)
            )
        }

        Spacer(modifier = Modifier.width(16.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(item.title, fontWeight = FontWeight.Medium,color=Color.Black, fontSize = 14.sp)
            Text(item.message, style = MaterialTheme.typography.bodySmall, color = Color.Gray)
        }

        // Stacked Column for date and time as per notifications_2.png
        Column(horizontalAlignment = Alignment.End) {
            Text(time.trim(), style = MaterialTheme.typography.bodySmall, color = Color.Gray)
            Text(date, style = MaterialTheme.typography.bodySmall, color = Color.Gray)
        }
    }
}