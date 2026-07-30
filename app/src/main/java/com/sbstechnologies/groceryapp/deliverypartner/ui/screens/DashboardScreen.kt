package com.sbstechnologies.groceryapp.deliverypartner.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sbstechnologies.groceryapp.user.ui.theme.secondaryGreen
import com.sbstechnologies.groceryapp.viewmodel.DeliveryProfileViewModel
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.* // Import standard icons
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.sbstechnologies.groceryapp.viewmodel.AuthViewModel

@Composable
fun DashboardScreen(
    viewModel: DeliveryProfileViewModel,
    onNavigateToOrders: () -> Unit,
    authViewModel: AuthViewModel,
    deliveryNavController: NavHostController
) {

    val totalEarnings by viewModel.totalEarnings.collectAsStateWithLifecycle()

    val completedOrders by viewModel.completedOrdersCount.collectAsStateWithLifecycle()

    val dashboardData by viewModel.dashboardState.collectAsStateWithLifecycle()

    val session by authViewModel.userSessionState.collectAsStateWithLifecycle()

    val userId =session?.userId?:0

    val profile =viewModel.userProfile

    val DeliveryPartnerName = profile.value?.fullName?:""

    val referralId = profile.value?.referralCode?:""

    LaunchedEffect(Unit) {

        viewModel.fetchDashboard(userId)

        viewModel.loadProfile(userId)
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF9F9F9))
            .padding(24.dp)
    ) {

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {

            Column {

                Text("Hello,${DeliveryPartnerName} 👋",color=Color.Black, fontSize = 22.sp, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)

                Text("#${referralId}", color = Color.Gray, style = MaterialTheme.typography.bodySmall)
            }
           // Icon(Icons.Default.Notifications, contentDescription = "Notifications")
        }

        Spacer(modifier = Modifier.height(24.dp))
        // Earnings Card
        Card(
            modifier = Modifier.fillMaxWidth().height(200.dp),
            colors = CardDefaults.cardColors(containerColor = secondaryGreen),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {

                Spacer(modifier = Modifier.height(20.dp))

                Text("Today's Earnings", color = Color.White.copy(alpha = 0.8f))

                Spacer(modifier = Modifier.height(8.dp))

                Text("₹${"%.2f".format(totalEarnings)}", style = MaterialTheme.typography.headlineMedium, color = Color.White, fontWeight = FontWeight.Bold)

                Spacer(modifier = Modifier.height(8.dp))


            }
        }

        Spacer(modifier = Modifier.height(24.dp))


        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            StatCard("${dashboardData?.newOrdersCount ?: 0}", "New Orders", Icons.Default.LocationOn, Color(0xFF673AB7), Modifier.weight(1f),
                deliveryNavController)

            StatCard(
                "${dashboardData?.activeOrdersCount ?: 0}",
                "Active Orders",
                Icons.Default.Person,
                Color(0xFFE67E22),
                Modifier.weight(1f),
                deliveryNavController
            )

            StatCard(
                "${dashboardData?.todayCompletedOrders ?: 0}",
                "Completed",
                Icons.Default.List,
                Color(0xFF2E7D32),
                Modifier.weight(1f),
                deliveryNavController
            )      }

            Spacer(modifier = Modifier.height(24.dp))


        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {

            Column(modifier = Modifier.padding(16.dp)) {

                Text("Today's Progress",color=Color.Black, fontWeight = FontWeight.Bold)

                Spacer(modifier = Modifier.height(4.dp))

                val todayCompleted = dashboardData?.todayCompletedOrders ?: 0

                Text("Completed $todayCompleted / 20 Orders", style = MaterialTheme.typography.bodySmall, color = Color.Gray)

                Spacer(modifier = Modifier.height(12.dp))

                LinearProgressIndicator(
                    progress = (todayCompleted / 20f).coerceIn(0f, 1f),
                    modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                    color = secondaryGreen,
                    trackColor = Color.LightGray.copy(alpha = 0.3f)
                )
            }
        }
    }
}

@Composable
fun StatCard(
    count: String,
    label: String,
    icon: ImageVector,
    iconColor: Color,
    modifier: Modifier,
    deliveryNavController: NavHostController
) {

    Card(
        modifier = modifier.clickable{

            deliveryNavController.navigate("orders")
        },
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {

        Column(
            modifier = Modifier.padding(vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Icon(imageVector = icon, contentDescription = null, tint = iconColor, modifier = Modifier.size(24.dp))

            Spacer(modifier = Modifier.height(4.dp))

            Text(count, color=Color.Black, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)

            Text(label, style = MaterialTheme.typography.bodySmall, color = Color.DarkGray, textAlign = TextAlign.Center)
        }
    }
}