package com.sbstechnologies.groceryapp.deliverypartner.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.sbstechnologies.groceryapp.data.model.deliverypartnermodel.Order
import com.sbstechnologies.groceryapp.deliverypartner.ui.components.StatusTimeline
import com.sbstechnologies.groceryapp.user.ui.theme.secondaryGreen


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UpdateStatusScreen(
    order: Order,
    availableOptions: List<String>,
    onDismiss: () -> Unit,
    onUpdate: (String) -> Unit
) {
    // FIX: Initialize state correctly with order's existing status
    var selectedStatus by remember { mutableStateOf(order.assignmentStatus ?: "ASSIGNED") }


    Surface(modifier = Modifier.fillMaxSize(), color = Color.White) {
        Scaffold(
            containerColor = Color.White, // Scaffold white
            topBar = {
                TopAppBar(
                    title = { Text("Update Order Status", color = Color.Black) },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White),
                    navigationIcon = {
                        IconButton(onClick = onDismiss) {
                            Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.Black)
                        }
                    }
                )
            }
        ) { padding ->
            Column(modifier = Modifier.padding(padding)
                .fillMaxSize().padding(24.dp)) {
                Text(
                    text = "Order ID: #${order.orderNumber}",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.Black
                )

                Spacer(modifier = Modifier.height(32.dp))
                StatusTimeline(
                    currentStatus = selectedStatus,
                    options = availableOptions,
                    onStatusSelected = { selectedStatus = it }
                )

                Spacer(modifier = Modifier.weight(1f))

                Button(
                    onClick = { onUpdate(selectedStatus) },
                    modifier = Modifier.fillMaxWidth().height(50.dp)
                        .padding(bottom = 16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = secondaryGreen)
                ) {
                    Text("Update Status")
                }
            }
        }
    }
}