package com.sbstechnologies.groceryapp.deliverypartner.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sbstechnologies.groceryapp.R // Ensure this import matches your package structure
import com.sbstechnologies.groceryapp.user.ui.theme.secondaryGreen
import com.sbstechnologies.groceryapp.viewmodel.AuthViewModel
import com.sbstechnologies.groceryapp.viewmodel.DeliveryProfileViewModel

@Composable
fun GoOnlineScreen(

    onSlideOnline: () -> Unit,
    authViewModel: AuthViewModel,
    viewModel: DeliveryProfileViewModel
) {

    val session by authViewModel.userSessionState.collectAsStateWithLifecycle()

    val totalEarnings by viewModel.totalEarnings.collectAsStateWithLifecycle()
    val completedOrdersCount by viewModel.completedOrdersCount.collectAsStateWithLifecycle()
    val userId = session?.userId?:0

    LaunchedEffect(Unit) {
        // userId 4 is your user
        viewModel.loadTabData(userId, 2)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(secondaryGreen) // Green background for the top
    ) {
        // 1. TOP SECTION (Occupies available space to push Surface down)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 60.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("You are Offline", color = Color.White, style = MaterialTheme.typography.headlineSmall)
            Spacer(modifier = Modifier.height(10.dp))
            Text("Go online to start\nreceiving orders", color = Color.White.copy(alpha = 0.9f), textAlign = TextAlign.Center)
            Spacer(modifier = Modifier.height(30.dp))
            Image(painter = painterResource(id = R.drawable.delivery_person), contentDescription = null, modifier = Modifier.size(240.dp))
        }

        // 2. BOTTOM SURFACE (White background, stays at the bottom)
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter), // Pins it to the bottom
            color = Color.White,
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(24.dp)
                    .padding(bottom = 20.dp), // Padding for the bottom nav
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Button(
                    onClick = onSlideOnline,
                    modifier = Modifier.fillMaxWidth().height(60.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = secondaryGreen),
                    shape = CircleShape
                ) {
                    Text("SLIDE TO GO ONLINE", color = Color.White, fontWeight = FontWeight.Bold)
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Card - Now clearly visible because it is inside the Surface
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceAround
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Today's Earnings", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                            Text("₹${"%.2f".format(totalEarnings)}", fontWeight = FontWeight.Bold, color = Color.Black)
                        }
                        VerticalDivider(modifier = Modifier.height(30.dp), color = Color.LightGray)
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Orders Completed", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                            Text("$completedOrdersCount", fontWeight = FontWeight.Bold, color = Color.Black)
                        }
                    }
                }
            }
        }

    }
}