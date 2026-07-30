package com.sbstechnologies.groceryapp.user.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.*
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import androidx.navigation.NavController
import com.sbstechnologies.groceryapp.user.ui.theme.secondaryGreen



@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HelpSupportScreen(navController: NavController) {
    val context = LocalContext.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Help & Support", color = Color.Black) }, // Set title to black
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White), // White bar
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
            Text("Need Assistance?", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.Black)
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Our support team is available from 9 AM to 6 PM to help you with any issues regarding your orders, payments, or account settings.",
                fontSize = 14.sp,
                color = Color.Black // Set to black
            )
            Spacer(modifier = Modifier.height(24.dp))

            Text("Get in touch", fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = Color.Black)
            Spacer(modifier = Modifier.height(8.dp))

            SupportItem(Icons.Default.Email, "Email Us", "support@quickcommerce.com") {
                val intent = Intent(Intent.ACTION_SENDTO).apply {
                    data = Uri.parse("mailto:nandhinithamodharan9889@gmail.com")
                }
                context.startActivity(Intent.createChooser(intent, "Send Email"))
            }

            SupportItem(Icons.Default.Phone, "Call Us", "one to one talk") {
                val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:+919943462102"))
                context.startActivity(intent)
            }
        }
    }
}

@Composable
fun SupportItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .clickable { onClick() },
        // Set card background to white and add a light border or shadow if needed
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, tint = secondaryGreen)
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(title, fontWeight = FontWeight.SemiBold, color = Color.Black)
                Text(subtitle, fontSize = 14.sp, color = Color.DarkGray)
            }
        }
    }
}