package com.sbstechnologies.groceryapp.vendor.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.sbstechnologies.groceryapp.data.model.vendormodel.ChartItem

@Composable
fun SmoothAreaChart(chartData: List<ChartItem>,currentRange:String, modifier: Modifier = Modifier) {
    val displayData = chartData.ifEmpty { listOf(ChartItem("0", 0.0), ChartItem("0", 0.0)) }
    val maxTotal = (displayData.maxOfOrNull { it.total }?.coerceAtLeast(10.0) ?: 10.0).toFloat()
    val darkGray = Color.DarkGray

    Column(modifier = modifier) {
        Row(modifier = Modifier.weight(1f).fillMaxWidth()) {
            // Y-Axis Labels
            Column(
                modifier = Modifier.width(45.dp).fillMaxHeight(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // 1. Define distinct percentage steps
                val percentages = listOf(1.0f, 0.75f, 0.5f, 0.25f, 0.0f)

                // 2. Map to values, format them, and take only distinct strings to avoid repeats
                percentages
                    .map { it * maxTotal }
                    .map { formatYAxisValue(it) }
                    .distinct() // This prevents "1k" or "100" from appearing twice
                    .forEach { label ->
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.DarkGray
                        )
                    }
            }

            // Canvas Chart
            Canvas(modifier = Modifier.weight(1f).fillMaxHeight()) {
                val width = size.width
                val height = size.height
                val sizeX = (displayData.size - 1).coerceAtLeast(1)
                val spacingX = width / sizeX

                val path = Path()
                val areaPath = Path()

                displayData.forEachIndexed { index, item ->
                    val x = index * spacingX
                    val y = height - ((item.total.toFloat() / maxTotal) * height)

                    if (index == 0) {
                        path.moveTo(x, y)
                        areaPath.moveTo(x, height)
                        areaPath.lineTo(x, y)
                    } else {
                        val prevX = (index - 1) * spacingX
                        val prevY = height - ((displayData[index - 1].total.toFloat() / maxTotal) * height)
                        path.cubicTo(prevX + (spacingX / 2), prevY, x - (spacingX / 2), y, x, y)
                        areaPath.cubicTo(prevX + (spacingX / 2), prevY, x - (spacingX / 2), y, x, y)
                    }
                }

                // 1. Draw Shaded Area
                areaPath.lineTo((displayData.size - 1) * spacingX, height)
                areaPath.close()
                drawPath(areaPath, Brush.verticalGradient(listOf(Color(0xFFC8E6C9), Color.Transparent)))

                // 2. Draw Line
                drawPath(path, Color(0xFF4CAF50), style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round))

                // 3. Draw Dots
                displayData.forEachIndexed { index, item ->
                    val x = index * spacingX
                    val y = height - ((item.total.toFloat() / maxTotal) * height)
                    drawCircle(color = Color(0xFF4CAF50), radius = 5.dp.toPx(), center = androidx.compose.ui.geometry.Offset(x, y))
                }
            }
        }

        // X-Axis Labels
        Row(modifier = Modifier.fillMaxWidth().padding(start = 45.dp), horizontalArrangement = Arrangement.SpaceBetween) {
            displayData.forEach { item ->
                val label = formatXAxisLabel(item.date, currentRange)
                if (label.isNotEmpty()) {
                    Text(text = label, style = MaterialTheme.typography.labelSmall, color = darkGray)
                }
            }
        }
    }
}


fun formatYAxisValue(value: Float): String {
    return when {
        value >= 1000 -> "${(value / 1000).toInt()}k"
        value >= 500 -> "500"
        value > 0 -> value.toInt().toString()
        else -> "0"
    }
}
fun formatXAxisLabel(date: String, range: String): String {
    // 1. If date is already just a number (like hour or day), return it directly
    // 2. If it's a full string (2026-06-30), extract just the day or hour
    val cleanDate = when {
        date.length >= 10 -> date.substring(8, 10) // Extracts "30" from "2026-06-30"
        else -> date
    }

    return when (range) {
        "today" -> "${cleanDate}:00"
        "week" -> cleanDate // Just the day number (e.g., "23")
        "month" -> if (cleanDate.toIntOrNull()?.let { it % 5 == 0 } == true) cleanDate else ""
        else -> cleanDate
    }
}