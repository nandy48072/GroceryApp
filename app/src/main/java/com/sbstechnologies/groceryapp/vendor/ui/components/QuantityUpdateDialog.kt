package com.sbstechnologies.groceryapp.vendor.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import com.sbstechnologies.groceryapp.user.ui.theme.secondaryGreen

@Composable
fun QuantityUpdateDialog(
    currentQty: Int,
    onDismiss: () -> Unit,
    onConfirm: (Int) -> Unit
) {
    var amount by remember { mutableIntStateOf(0) }
    val newTotal = currentQty + amount
    val isError = newTotal < 0

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Update Stock") },
        text = {
            Column {
                Text("Current Stock: $currentQty", style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.height(16.dp))

                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center, modifier = Modifier.fillMaxWidth()) {
                    // Remove Button
                    IconButton(onClick = { amount-- }) {
                        Icon(Icons.Default.Remove, "Remove", tint = if (isError) Color.Red else secondaryGreen)
                    }

                    Text(amount.toString(), fontWeight = FontWeight.Bold, fontSize = 20.sp, modifier = Modifier.padding(horizontal = 24.dp))

                    // Add Button
                    IconButton(onClick = { amount++ }) {
                        Icon(Icons.Default.Add, "Add", tint = secondaryGreen)
                    }
                }

                Spacer(Modifier.height(8.dp))

                Text(
                    text = "New Total: $newTotal",
                    color = if (isError) Color.Red else Color.Black,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )
            }
        },
        confirmButton = {
            Button(
                enabled = !isError,
                onClick = { onConfirm(amount) },
                colors = ButtonDefaults.buttonColors(containerColor = secondaryGreen)
            ) {
                Text("Update", color = Color.White)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = secondaryGreen)
            }
        }
    )
}