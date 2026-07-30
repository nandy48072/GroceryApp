package com.sbstechnologies.groceryapp.user.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun SimpleHeader(
    title: String,
    onBackClick: () -> Unit
) {
    // We use a Box with fillMaxWidth and White background
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White) // Sets the white background
            .padding(horizontal = 8.dp, vertical = 4.dp), // Added small vertical padding
        contentAlignment = Alignment.Center
    ) {
        // Back Button aligned to the start
        IconButton(
            onClick = onBackClick,
            modifier = Modifier.align(Alignment.CenterStart)
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Back"
            )
        }

        // Title centered in the Box
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
    }
}