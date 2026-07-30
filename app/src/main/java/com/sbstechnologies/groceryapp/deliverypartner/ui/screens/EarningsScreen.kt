package com.sbstechnologies.groceryapp.deliverypartner.ui.screens


import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sbstechnologies.groceryapp.data.model.deliverypartnermodel.EarningsData
import com.sbstechnologies.groceryapp.viewmodel.AuthViewModel
import com.sbstechnologies.groceryapp.viewmodel.DeliveryProfileViewModel

@Composable
fun EarningsScreen(
    deliveryProfileViewModel: DeliveryProfileViewModel,
    authViewModel: AuthViewModel
) {
    val session by authViewModel.userSessionState.collectAsStateWithLifecycle()
    val userId = session?.userId ?: 0

    LaunchedEffect(Unit) {

        deliveryProfileViewModel.fetchEarnings(userId)

    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(0.dp)
            .background(Color.White),
        contentAlignment = Alignment.TopCenter
    )
    {
        if (deliveryProfileViewModel.isLoading) {

            CircularProgressIndicator(modifier = Modifier.padding(top = 50.dp))
        }
        else if (deliveryProfileViewModel.earnings != null) {

            Column(modifier = Modifier.fillMaxWidth()) {

                EarningsDashboardCard(earnings = deliveryProfileViewModel.earnings!!)

            }
        }
    }
}

@Composable
fun EarningsDashboardCard(earnings: EarningsData) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(24.dp)) {

            EarningsItem("Today's Earnings",  earnings.todayEarnings,true)

            Spacer(modifier = Modifier.height(30.dp))

            HorizontalDivider(color = Color(0xFFEEEEEE), thickness = 1.dp)

            Spacer(modifier = Modifier.height(30.dp))

            EarningsItem("This Week", earnings.weekEarnings,true)

            Spacer(modifier = Modifier.height(30.dp))

            HorizontalDivider(color = Color(0xFFEEEEEE), thickness = 1.dp)

            Spacer(modifier = Modifier.height(30.dp))

            EarningsItem("This Month", earnings.monthEarnings, true)

            Spacer(modifier = Modifier.height(30.dp))

            HorizontalDivider(color = Color(0xFFEEEEEE), thickness = 1.dp)

            Spacer(modifier = Modifier.height(30.dp))

            EarningsItem("Completed Orders", earnings.completedOrders.toDouble(), false)
        }
    }
}

@Composable
fun EarningsItem(label: String, value: Double, isCurrency: Boolean = true) {

    val formattedValue = if (isCurrency) {
        "Rs. " + String.format("%.2f", value)
    } else {
        value.toInt().toString() // Keeps "Completed Orders" as an integer
    }

    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = Color.Gray
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = formattedValue,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.SemiBold,
            color = Color.Black
        )
    }
}
