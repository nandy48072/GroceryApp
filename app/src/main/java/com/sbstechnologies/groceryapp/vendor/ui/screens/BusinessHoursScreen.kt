package com.sbstechnologies.groceryapp.vendor.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BusinessHoursScreen(navController: NavController) {
    val daysOfWeek = listOf("Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday")

    // Brand Color
    val brandColor = Color(0xFF2D9358)


        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.White)
                .padding(0.dp)

        ) {
            Text(
                "Set your operational hours for each day",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.Gray,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(daysOfWeek.size) { index ->
                    DayHourRow(day = daysOfWeek[index], brandColor = brandColor)
                }
            }

            Spacer(Modifier.weight(1f))

            Button(
                onClick = { /* Save Logic */ },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                colors = ButtonDefaults.buttonColors(containerColor = brandColor),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Save Changes", color = Color.White, fontWeight = FontWeight.Bold)
            }
        }

}

@Composable
fun DayHourRow(day: String, brandColor: Color) {
    var isOpen by remember { mutableStateOf(true) }

    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF9F9F9)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(day, fontWeight = FontWeight.Bold, color = Color.Black)
                Text(if (isOpen) "09:00 AM - 10:00 PM" else "Closed",
                    color = if (isOpen) brandColor else Color.Red,
                    style = MaterialTheme.typography.bodySmall)
            }

            Switch(
                checked = isOpen,
                onCheckedChange = { isOpen = it },
                colors = SwitchDefaults.colors(checkedThumbColor = brandColor, checkedTrackColor = brandColor.copy(alpha = 0.3f))
            )
        }
    }
}