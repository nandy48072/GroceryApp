package com.sbstechnologies.groceryapp.vendor.ui.screens


import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

data class ProductReport(val name: String, val amount: String)

@Composable
fun ReportsScreen() {
    val topProducts = listOf(
        ProductReport("Tomato (1 kg)", "₹8,650"),
        ProductReport("Potato (1 kg)", "₹6,250"),
        ProductReport("Milk (1 Ltr)", "₹4,230"),
        ProductReport("Onion (1 kg)", "₹3,120")
    )

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        // Dropdowns (Simplified for UI layout)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = {}) { Text("Sales Report") }
            OutlinedButton(onClick = {}) { Text("This Week") }
        }

        Spacer(modifier = Modifier.height(16.dp))
        Text("Total Sales", color = Color.Gray)
        Text("₹32,450", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold)
        Text("▲ 15.3%", color = Color(0xFF2D9358), fontWeight = FontWeight.Bold)

        // Bar Chart Placeholder
        Spacer(modifier = Modifier.height(24.dp))
        Row(
            modifier = Modifier.fillMaxWidth().height(150.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.Bottom
        ) {
            val bars = listOf(0.4f, 0.6f, 0.3f, 0.8f, 0.5f, 0.9f, 0.6f)
            bars.forEach { height ->
                Box(Modifier.width(20.dp).fillMaxHeight(height).background(Color(0xFF2D9358), RoundedCornerShape(4.dp)))
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
        Text("Top Products", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)

        Spacer(modifier = Modifier.height(12.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(topProducts) { product ->
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(product.name)
                    Text(product.amount, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ReportScreenPreview()
{
    ReportsScreen()
}