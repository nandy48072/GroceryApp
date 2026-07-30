package com.sbstechnologies.groceryapp.user.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog

@Composable
fun LocationPermissionDialog(
    onEnableClick: () -> Unit,
    onManualSelectClick: () -> Unit,
    onDismissRequest: () -> Unit
) {
    Dialog(onDismissRequest = onDismissRequest) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            shape = MaterialTheme.shapes.extraLarge,
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Icon placeholder (Use an Icon composable with a location resource)
                Text(
                    text = "📍", // Replace with your Icon
                    style = MaterialTheme.typography.displayMedium
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Location permission not enabled",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Please enable location permission for a better delivery experience",
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center,
                    color = Color.DarkGray
                )

                Spacer(modifier = Modifier.height(24.dp))
                HorizontalDivider(Modifier, DividerDefaults.Thickness, color = Color.LightGray)

                TextButton(
                    onClick = onEnableClick,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Enable device location", color = Color(0xFF2E7D32)) // Green color
                }

                HorizontalDivider(Modifier, DividerDefaults.Thickness, color = Color.LightGray)

                TextButton(
                    onClick = onManualSelectClick,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    // Text("Select location manually", color = Color.Gray)
                }
            }
        }
    }
}