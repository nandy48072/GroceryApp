package com.sbstechnologies.groceryapp.vendor.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import com.sbstechnologies.groceryapp.user.ui.theme.secondaryGreen
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.sbstechnologies.groceryapp.data.model.vendormodel.ChartItem


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SalesOverviewSection(
    currentRange: String,
    chartData: List<ChartItem>, // Pass the data here
    onRangeSelected: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val options = listOf("today", "week", "month")



    Column(modifier = Modifier.fillMaxWidth()) {
        // Header Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "Sales Overview",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )

            // Range Selector Dropdown
            Box {
                TextButton(onClick = { expanded = true }) {
                    Text(
                        text = currentRange.replaceFirstChar { it.uppercase() },
                        fontWeight = FontWeight.Bold,
                        color = secondaryGreen
                    )
                }
                DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                    options.forEach { range ->
                        DropdownMenuItem(
                            text = { Text(range.replaceFirstChar { it.uppercase() }) },
                            onClick = {
                                onRangeSelected(range)
                                expanded = false
                            }
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Box(modifier = Modifier.fillMaxWidth().height(200.dp)) {

            SmoothAreaChart(
                chartData = chartData,
                currentRange = currentRange,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}


@Composable
fun DashboardChart(chartData: List<ChartItem>) {
    if (chartData.isEmpty()) {
        Box(modifier = Modifier.fillMaxWidth().height(200.dp), contentAlignment = Alignment.Center) {
            Text("No sales data available for this period.")
        }
        return
    }

    val maxTotal = chartData.maxOfOrNull { it.total } ?: 1.0

    Column(modifier = Modifier.padding(16.dp)) {
        Text("Sales Overview", style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth().height(200.dp),
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            chartData.forEach { item ->
                val barHeight = ((item.total / maxTotal) * 150).dp // Scale to 150dp max

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .width(40.dp)
                            .height(barHeight)
                            .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
                            .background(MaterialTheme.colorScheme.primary)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = item.date.substring(8, 10), // Short date format
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}