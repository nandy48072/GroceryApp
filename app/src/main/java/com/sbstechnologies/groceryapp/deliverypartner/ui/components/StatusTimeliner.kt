package com.sbstechnologies.groceryapp.deliverypartner.ui.components

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp


@Composable
fun StatusTimeline(
    currentStatus: String,
    options: List<String>,
    onStatusSelected: (String) -> Unit
) {
    // Find the index of the currently active/selected status
    val currentIndex = options.indexOf(currentStatus)

    Column(modifier = Modifier.padding(16.dp)) {
        options.forEachIndexed { index, status ->

            // Logic: Is this specific step finished or active?
            val isCompletedOrActive = index <= currentIndex
            val isCurrentlySelected = (index == currentIndex)

            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {

                    // The Circle
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(30.dp)
                            .background(
                                color = if (isCompletedOrActive) Color(0xFF2E7D32) else Color.Transparent,
                                shape = CircleShape
                            )
                            .border(
                                width = 2.dp,
                                color = if (isCompletedOrActive) Color(0xFF2E7D32) else Color.LightGray,
                                shape = CircleShape
                            )
                            .clickable { onStatusSelected(status) }
                    ) {
                        // Only show checkmark if it's completed
                        if (isCompletedOrActive) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = "Checked",
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    // The Vertical Line (Make it green if the next step is also completed)
                    if (index < options.size - 1) {
                        Divider(
                            modifier = Modifier.width(2.dp).height(30.dp),
                            color = if (index < currentIndex) Color(0xFF2E7D32) else Color.LightGray
                        )
                    }
                }

                // The Text
                Text(
                    text = status.replace("_", " "),
                    modifier = Modifier.padding(start = 16.dp, bottom = 30.dp),
                    color = if (isCompletedOrActive) Color(0xFF2E7D32) else Color.Gray,
                    fontWeight = if (isCurrentlySelected) FontWeight.Bold else FontWeight.Normal,
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        }
    }
}