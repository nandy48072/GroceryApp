package com.sbstechnologies.groceryapp.deliverypartner.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.sbstechnologies.groceryapp.user.ui.theme.secondaryGreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatusToggle(
    currentStatus: String,
    isLoading: Boolean,
    options: List<String>,
    userId: Int,
    onStatusChange: (Int, String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Box(modifier = Modifier.padding(end = 8.dp)) {
        TextButton(onClick = { if (!isLoading) expanded = true }) {
            // This will show "OFFLINE" even if the API failed to load options
            Text(currentStatus, fontWeight = FontWeight.Bold, color = secondaryGreen)
        }

        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            // If the list is empty, show a fallback message
            if (options.isEmpty()) {
                DropdownMenuItem(
                    text = { Text("No status options available") },
                    onClick = { expanded = false }
                )
            } else {
                options.forEach { option ->
                    DropdownMenuItem(
                        text = { Text(option) },
                        onClick = {
                            onStatusChange(userId, option)
                            expanded = false
                        }
                    )
                }
            }
        }
    }
}