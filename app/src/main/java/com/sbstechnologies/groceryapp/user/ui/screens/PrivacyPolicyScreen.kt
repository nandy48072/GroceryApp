package com.sbstechnologies.groceryapp.user.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

@Composable
fun PrivacyPolicyScreen()
{

    Column(modifier = Modifier
        .fillMaxSize()
        .padding(4.dp)

        .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.Start) {

        Spacer(modifier = Modifier.height(8.dp))

        Text("Last Updated: June 12, 2026", style = MaterialTheme.typography.bodySmall)
        Spacer(modifier = Modifier.height(16.dp))

        Text("1. Data Collection", fontWeight = FontWeight.Bold)
        Text("We are committed to your privacy. This application collects minimal information required for core functionality, such as user authentication and app performance analytics.")

        Spacer(modifier = Modifier.height(12.dp))

        Text("2. How We Use Your Data", fontWeight = FontWeight.Bold)
        Text("Information collected is used solely to provide, maintain, and improve our services. We do not sell your personal data to third parties.")

        Spacer(modifier = Modifier.height(12.dp))

        Text("3. Data Security", fontWeight = FontWeight.Bold)
        Text("We implement industry-standard security measures to protect your information from unauthorized access, alteration, or destruction.")

        Spacer(modifier = Modifier.height(12.dp))

        Text("4. Third-Party Services", fontWeight = FontWeight.Bold)
        Text("Our app may include advertisements or analytics tools provided by third-party partners. These services may collect data according to their own privacy policies.")

        Spacer(modifier = Modifier.height(12.dp))

        Text("5. Contact Us", fontWeight = FontWeight.Bold)
        Text("If you have questions or concerns regarding this policy, please contact our support team at support@yourappdomain.com.")
    }
}


@Preview(showBackground = true)
@Composable
fun PrivacyScreenPreview()
{
    PrivacyPolicyScreen()
}
