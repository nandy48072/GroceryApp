package com.sbstechnologies.groceryapp.vendor.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.*
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sbstechnologies.groceryapp.data.model.vendormodel.EarningsData
import com.sbstechnologies.groceryapp.data.model.vendormodel.EarningsValue
import com.sbstechnologies.groceryapp.data.model.vendormodel.Payout
import com.sbstechnologies.groceryapp.viewmodel.VendorViewModel



@Composable
fun EarningsScreen(viewModel: VendorViewModel) {
    val earnings by viewModel.earnings.collectAsStateWithLifecycle()
    val payouts by viewModel.payouts.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle() // Observe this!
    val storeId = viewModel.store.value?.storeId?:0

    LaunchedEffect(storeId) {
        viewModel.fetchAllVendorData(storeId)
    }

    EarningsContent(earnings = earnings, payouts = payouts, isLoading = isLoading)
}

@Composable
fun EarningsContent(earnings: EarningsData?, payouts: List<Payout>,
                    isLoading: Boolean) {
    Column(modifier = Modifier.fillMaxSize()
        .padding(0.dp)
        .background(Color.White)
        .systemBarsPadding()) {


        if (isLoading) {
            // Show Loader
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else if (earnings == null) {

            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("No earnings data available.")
            }
        } else {
            // Show Data
            EarningsCard("Today's Earnings", earnings.today)
            EarningsCard("This Week", earnings.week)
            EarningsCard("This Month", earnings.month)
        }

        Spacer(modifier = Modifier.height(24.dp))
        Row(modifier=Modifier.padding(10.dp)){

            Text("Payout History",color=Color.Black, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }


        LazyColumn(modifier = Modifier.weight(1f)) {
            items(payouts) { payout ->
                PayoutRow(payout)
            }
        }
    }
}
val LightGreenBg = Color(0xFFE8F5E9)
val DarkGreenText = Color(0xFF2E7D32)
@Composable
fun EarningsCard(label: String, data: EarningsValue) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp, horizontal = 10.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        // Use a slight border or subtle elevation to match the screenshot style
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(label, style = MaterialTheme.typography.bodySmall, color=Color.Black)
            Row(verticalAlignment = Alignment.CenterVertically) {

                Text("Rs. ${data.value.toInt()}",color=Color.Black, fontSize = 22.sp, fontWeight = FontWeight.SemiBold)
                Spacer(modifier = Modifier.width(8.dp))

                val isPositive = data.growth >= 0
                val growthColor = if (isPositive) Color(0xFF388E3C) else Color.Red
                val icon = if (isPositive) "▲" else "▼"

                // Box for the growth indicator to match the clean look
                Surface(
                    color = if (isPositive) Color(0xFFE8F5E9) else Color(0xFFFFEBEE),
                    shape = RoundedCornerShape(4.dp)
                ) {
                    Text(
                        "$icon ${kotlin.math.abs(data.growth)}%",
                        color = growthColor,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }
        }
    }
}

@Composable
fun PayoutRow(payout: Payout) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp, horizontal = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(payout.date, style = MaterialTheme.typography.bodyMedium,color=Color.Black)
        Text(text = "₹${payout.amount}", fontWeight = FontWeight.SemiBold,color=Color.Black)

        // Match the "Paid" label style
        Box(
            modifier = Modifier
                .background(Color(0xFFE8F5E9), RoundedCornerShape(4.dp))
                .padding(horizontal = 12.dp, vertical = 4.dp)
        ) {
            Text(payout.status, color = Color(0xFF388E3C), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
        }
    }
}
@Preview(showBackground = true)
@Composable
fun EarningsPreview() {
    EarningsContent(
        earnings = EarningsData(
            today = EarningsValue(5680.0, 12.5),
            week = EarningsValue(32450.0, 15.3),
            month = EarningsValue(125680.0, -5.2)
        ),
        payouts = listOf(
            Payout("20 May 2024", "5680.0", "Paid"),
            Payout("19 May 2024", "4320.0", "Paid")
        ),
        true
    )
}