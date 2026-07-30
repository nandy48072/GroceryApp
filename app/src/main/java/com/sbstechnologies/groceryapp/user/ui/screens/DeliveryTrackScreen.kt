package com.sbstechnologies.groceryapp.user.ui.screens


import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Email
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController // Essential import
import com.sbstechnologies.groceryapp.user.ui.theme.secondaryGreen
import com.sbstechnologies.groceryapp.viewmodel.AuthViewModel

@OptIn(ExperimentalMaterial3Api::class) // Required for TopAppBar
@Composable
fun TrackOrderScreen(
    orderId: Int,
    viewModel: AuthViewModel,
    navController: NavHostController,
    orderNumber: String
) {
    val trackingData by viewModel.trackingState.collectAsState()

    LaunchedEffect(orderId) {
        viewModel.fetchTrackingDetails(orderId)
    }

    if (trackingData == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = Color(0xFF2E7D32))
        }
    } else {
        val data = trackingData!!
        val status = data.orderStatus.uppercase()

        Scaffold(
            containerColor = Color.White,
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            "Order Tracking",
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp // Reduced text size
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = { navController.popBackStack() }, modifier = Modifier.size(40.dp)) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint=Color.Black)
                        }
                    },
                    // Set background to white
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.White,
                        titleContentColor = Color.Black
                    ),
                    // Use a custom modifier to reduce the height
                    modifier = Modifier.height(56.dp)
                )
            }
        ) { padding ->
            Column(modifier = Modifier.fillMaxSize().background(Color.White).padding(padding).padding(all=16.dp)) {
                // Header section
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column {
                        Text(text = "Order ID: #$orderNumber", fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                        Text(text = "Status: $status", fontSize = 14.sp, color = Color.Gray)
                    }
                    Surface(color = Color(0xFFE8F5E9), shape = RoundedCornerShape(8.dp)) {
                        Text(
                            text = "Total: ₹${data.grandTotal}",
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            color = Color(0xFF2E7D32),
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
                TimelineStepper(status = status)
                Spacer(modifier = Modifier.weight(1f))

                if (status == "OUT FOR DELIVERY") {
                    data.partner?.let { partner ->
                        DeliveryPartnerCard(name = partner.fullName, mobile = partner.mobile)
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = { /* Launch Maps */ },
                        modifier = Modifier.fillMaxWidth().height(55.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32))
                    ) {
                        Text("Live Tracking", fontSize = 16.sp)
                    }
                }
            }
        }
    }
}
@Composable
fun DeliveryPartnerCard(name: String, mobile: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF4F6F8)),
        border = BorderStroke(1.dp, Color.LightGray)
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.size(45.dp).background(Color.Gray, CircleShape))

            Column(modifier = Modifier.padding(start = 12.dp).weight(1f)) {
                Text(text = "Delivery Partner", fontSize = 12.sp, color = Color.Gray)
                Text(text = name, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }

            IconButton(onClick = { /* Dial intent */ }) {
                Icon(Icons.Default.Call, contentDescription = "Call", tint = Color(0xFF2E7D32))
            }
            IconButton(onClick = { /* Message intent */ }) {
                Icon(Icons.Default.Email, contentDescription = "Message", tint = Color(0xFF2E7D32))
            }
        }
    }
}

@Composable
fun TimelineStepper(status: String) {
    val steps = listOf("PLACED", "CONFIRMED", "PACKING", "OUT FOR DELIVERY", "DELIVERED")

    // Normalize: Treat "READY" as "PACKING"
    val normalizedStatus = when (status.trim().uppercase()) {
        "READY" -> "PACKING"
        else -> status.trim().uppercase()
    }

    val currentStepIndex = steps.indexOf(normalizedStatus)

    Column(modifier = Modifier.padding(horizontal = 8.dp)) {
        steps.forEachIndexed { index, step ->
            val isCompleted = index <= currentStepIndex
            val isActive = index == currentStepIndex
            val color = if (isCompleted) secondaryGreen else Color.LightGray

            Row(verticalAlignment = Alignment.Top, modifier = Modifier.height(IntrinsicSize.Min)) {
                // Circle and Line Column
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    // Circle
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .background(if (isCompleted) secondaryGreen else Color.Transparent, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isCompleted) {
                            Text("✓", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        } else {
                            // Empty circle for future steps
                            Box(modifier = Modifier.size(20.dp).background(Color.White, CircleShape),
                                contentAlignment = Alignment.Center) {
                                Box(modifier = Modifier.size(8.dp).background(Color.LightGray, CircleShape))
                            }
                        }
                    }
                    // Vertical Line
                    if (index < steps.lastIndex) {
                        Box(modifier = Modifier.width(2.dp).weight(1f).background(color).padding(vertical = 4.dp))
                    }
                }

                // Step Labels
                Column(modifier = Modifier.padding(start = 16.dp, bottom = 24.dp)) {
                    Text(
                        text = step.lowercase().replaceFirstChar { it.uppercase() },
                        fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium,
                        color = if (isCompleted) Color.Black else Color.Gray
                    )
                   // Text(text = "20 May, 10:30 AM", fontSize = 12.sp, color = Color.Gray)
                }
            }
        }
    }
}