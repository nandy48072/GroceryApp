package com.sbstechnologies.groceryapp.vendor.ui.components



import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.sbstechnologies.groceryapp.data.model.vendormodel.ChartItem

@Composable
fun SmoothLineChart(chartData: List<ChartItem>, modifier: Modifier = Modifier) {
    // Handle "Today" or single data point case
    val processedData = if (chartData.size == 1) {
        listOf(ChartItem(date = "", total = 0.0)) + chartData + listOf(ChartItem(date = "", total = 0.0))
    } else chartData

    val maxTotal = (processedData.maxOfOrNull { it.total } ?: 1.0).toFloat()

    Row(modifier = modifier.padding(16.dp)) {
        // Y-Axis Labels
        Column(modifier = Modifier.width(40.dp), verticalArrangement = Arrangement.SpaceBetween) {
            Text("${(maxTotal.toInt() / 1000)}k", style = MaterialTheme.typography.labelSmall)
            Text("0", style = MaterialTheme.typography.labelSmall)
        }

        // Chart Area
        Canvas(modifier = Modifier.weight(1f).fillMaxHeight()) {
            val spacingX = size.width / (processedData.size - 1).coerceAtLeast(1)
            val path = Path()

            processedData.forEachIndexed { index, item ->
                val x = index * spacingX
                val y = size.height - (item.total.toFloat() / maxTotal * size.height)
                if (index == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }

            // Draw Area
            drawPath(path, Color(0xFF4CAF50), style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round))

            // Draw Dots at each point
            processedData.forEachIndexed { index, item ->
                val x = index * spacingX
                val y = size.height - (item.total.toFloat() / maxTotal * size.height)
                drawCircle(Color(0xFF4CAF50), radius = 4.dp.toPx(), center = Offset(x, y))
            }
        }
    }
}