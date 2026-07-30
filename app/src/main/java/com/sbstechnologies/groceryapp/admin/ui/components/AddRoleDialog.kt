package com.sbstechnologies.groceryapp.admin.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sbstechnologies.groceryapp.data.model.adminmodel.UserDetails
import com.sbstechnologies.groceryapp.user.ui.theme.secondaryGreen


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddRoleDialog(
    allUsers: List<UserDetails>,
    targetRole: String, // Pass the role (e.g., "VENDOR")
    onDismiss: () -> Unit,
    onConfirm: (UserDetails) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    var selectedUser by remember { mutableStateOf<UserDetails?>(null) }


    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
        title = {
            Text("Give Access as $targetRole", color = secondaryGreen, fontWeight = FontWeight.SemiBold,fontSize=16.sp)
        },
        text = {
            Column {
                Text("Select a user to upgrade to $targetRole:",
                    color=Color.DarkGray,style = MaterialTheme.typography.bodyMedium)
                Spacer(modifier = Modifier.height(16.dp))

                ExposedDropdownMenuBox(
                    expanded = expanded,
                    onExpandedChange = { expanded = !expanded }
                ) {
                    OutlinedTextField(
                        value = selectedUser?.let { "${it.fullName} (${it.mobile})" } ?: "Select User",
                        onValueChange = {},
                        readOnly = true,
                        modifier = Modifier.menuAnchor().fillMaxWidth(),
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = secondaryGreen,
                            unfocusedBorderColor = Color.LightGray,
                            focusedLabelColor = secondaryGreen,
                            focusedTextColor = Color.Black,
                            unfocusedTextColor = Color.Black,
                            focusedContainerColor = Color.White, // Ensures the text field interior is white
                            unfocusedContainerColor = Color.White
                        )
                    )
                    ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false },
                        containerColor = Color.White) {
                        allUsers.forEach { user ->
                            DropdownMenuItem(
                                text = {
                                    Column(modifier=Modifier.background(Color.White)) {
                                        Text(user.fullName, fontWeight = FontWeight.Bold,color=Color.Black)
                                        Text(user.mobile, style = MaterialTheme.typography.bodySmall,color=Color.DarkGray)
                                    }

                                },
                                onClick = {
                                    selectedUser = user
                                    expanded = false
                                }
                            )

                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { selectedUser?.let { onConfirm(it) } },
                enabled = selectedUser != null,
                colors = ButtonDefaults.buttonColors(containerColor = secondaryGreen)
            ) {
                Text("Confirm", color = Color.White)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = Color.Gray)
            }
        }
    )
}