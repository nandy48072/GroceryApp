package com.sbstechnologies.groceryapp.vendor.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.sbstechnologies.groceryapp.data.model.vendormodel.ChartItem

@Composable
fun LineChart(chartData: List<ChartItem>, modifier: Modifier = Modifier) {
    if (chartData.isEmpty()) return

    val path = Path()
    val areaPath = Path()
    val maxTotal = chartData.maxOf { it.total }.toFloat()

    Canvas(modifier = modifier.padding(16.dp)) {
        val canvasWidth = size.width
        val canvasHeight = size.height
        val spacingX = canvasWidth / (chartData.size - 1)

        chartData.forEachIndexed { index, item ->
            val x = index * spacingX
            val y = canvasHeight - (item.total.toFloat() / maxTotal * canvasHeight)

            if (index == 0) {
                path.moveTo(x, y)
                areaPath.moveTo(x, canvasHeight)
                areaPath.lineTo(x, y)
            } else {
                path.lineTo(x, y)
                areaPath.lineTo(x, y)
            }
        }

        // Draw the area fill
        areaPath.lineTo((chartData.size - 1) * spacingX, canvasHeight)
        areaPath.close()
        drawPath(
            path = areaPath,
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFFE8F5E9), Color.Transparent)
            )
        )

        // Draw the line
        drawPath(
            path = path,
            color = Color(0xFF4CAF50), // Your secondaryGreen
            style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
        )
    }
}