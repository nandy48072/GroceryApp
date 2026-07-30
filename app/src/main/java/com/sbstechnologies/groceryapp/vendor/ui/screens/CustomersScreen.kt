package com.sbstechnologies.groceryapp.vendor.ui.screens

import android.net.Network
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.sbstechnologies.groceryapp.data.model.vendormodel.Customer
import com.sbstechnologies.groceryapp.data.network.NetworkConstants
import com.sbstechnologies.groceryapp.viewmodel.VendorViewModel

@Composable
fun CustomerListScreen(viewModel: VendorViewModel) {

    val customers by viewModel.customers.collectAsState()

    val storeId = viewModel.store.value?.storeId?:0

    LaunchedEffect(storeId) {
        viewModel.fetchCustomers(storeId)
    }

    CustomerListContent(customers = customers)
}

@Composable
fun CustomerListContent(customers: List<Customer>) {

    var searchQuery by remember { mutableStateOf("") }

    val filteredCustomers by remember(customers, searchQuery) {
        derivedStateOf {
            if (searchQuery.isEmpty()) {
                customers
            } else {
                customers.filter {
                    it.fullName.contains(searchQuery, ignoreCase = true) ||
                            it.mobile.contains(searchQuery)
                }
            }
        }
    }

    Column(modifier = Modifier.fillMaxSize().background(Color(0xFFF5F5F5)).padding(16.dp)) {

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Search customers...") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(focusedContainerColor = Color.White, unfocusedContainerColor = Color.White)
        )
        Spacer(modifier = Modifier.height(16.dp))

        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.weight(1f)) {

            items(filteredCustomers) { customer ->

                CustomerRow(customer)
            }
        }
    }
}

@Composable
fun CustomerRow(customer: Customer) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Loading dynamic image from API
            AsyncImage(
                model = "${NetworkConstants.BASE_URL}images/user/${customer.profileImage}",
                contentDescription = "Profile",
                modifier = Modifier.size(50.dp).clip(CircleShape),
                contentScale = ContentScale.Crop
            )
            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(customer.fullName, color=Color.Black,fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodyLarge)
                Text(customer.mobile, style = MaterialTheme.typography.bodyMedium, color = Color.Gray)
            }

            Badge(containerColor = Color(0xFFE8F5E9)) {
                Text("${customer.totalOrders} Orders", color = Color(0xFF388E3C), modifier = Modifier.padding(4.dp))
            }
        }
    }
}
@Preview(showBackground = true)
@Composable
fun CustomerScreenPreview() {

    val dummyCustomers = listOf(
        Customer(1, "Rahul Sharma", "9876543210", null, 12),
        Customer(2, "Priya Verma", "9123456780", null, 8),
        Customer(3, "Amit Kumar", "9958776655", null, 15),
        Customer(4, "Sneha Patel", "9090909090", null, 6),
        Customer(5, "Vikram Singh", "8888888888", null, 10)
    )


    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {

        CustomerListContent(customers = dummyCustomers)
    }
}