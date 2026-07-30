package com.sbstechnologies.groceryapp.user.ui.screens


import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.*
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import androidx.navigation.NavController
import com.sbstechnologies.groceryapp.user.ui.theme.secondaryGreen



@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppInfoScreen(navController: NavController) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("App Info", color = Color.Black) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White),
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = secondaryGreen)
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .background(Color.White)
                .padding(16.dp)
        ) {
            // App Logo/Header Area
            Box(modifier = Modifier.fillMaxWidth().padding(vertical = 32.dp), contentAlignment = Alignment.Center) {
                Icon(Icons.Default.ShoppingCart, "App Logo", tint = secondaryGreen, modifier = Modifier.size(80.dp))
            }

            Text("SBS Grocery App", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color.Black)
            Text("Version 1.0.0", fontSize = 14.sp, color = Color.Gray)

            Spacer(modifier = Modifier.height(24.dp))

            // Display Info Rows
            InfoRow("Developer", "SBS Technologies")
            InfoRow("Website", "www.sbstechnologies.com")
            InfoRow("Contact", "support@sbstechnologies.com")

            Spacer(modifier = Modifier.height(24.dp))

            Text("App Privacy", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = secondaryGreen)
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                "This application is designed to provide seamless grocery shopping. We prioritize your privacy and data security.",
                fontSize = 13.sp,
                color = Color.DarkGray
            )
        }
    }
}

@Composable
fun InfoRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp)) {
        Text(label, fontSize = 15.sp, color = Color.Gray, modifier = Modifier.weight(1f))
        Text(value, fontSize = 15.sp, fontWeight = FontWeight.Medium, color = Color.Black)
    }
}