package com.sbstechnologies.groceryapp.admin.ui.screens

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.sbstechnologies.groceryapp.data.network.NetworkConstants
import com.sbstechnologies.groceryapp.user.ui.theme.secondaryGreen
import com.sbstechnologies.groceryapp.viewmodel.AdminViewModel

@Composable
fun ApprovalScreen(
    adminViewModel: AdminViewModel
) {

    val inactiveData by adminViewModel.inactiveItems.collectAsStateWithLifecycle()


    LaunchedEffect(Unit) {
        Log.d("ApprovalDebug", "ApprovalScreen: LaunchedEffect triggered (First load)")
        adminViewModel.loadUnauthorizedItems()
    }

    // Debug Log: Monitor changes
    LaunchedEffect(inactiveData) {
        Log.d("ApprovalDebug", "ApprovalScreen: inactiveData updated. Null? ${inactiveData == null}")
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .padding(10.dp)
            .systemBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Text(
            text = "Pending Approvals",
            fontSize= 22.sp,
            fontWeight = FontWeight.Medium,
            color = Color.Black,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            inactiveData?.data?.categories?.let { list ->
                if (list.isNotEmpty()) {
                    item { SectionHeader("Categories") }
                    items(list) { item ->
                        ApprovalRow(name = item.name ,
                            imageUrl = item.imageUrl,
                            folderPath = "categories") {
                            adminViewModel.approveItem("category", item.id)
                        }
                    }
                }
            }

            // 2. Subcategories Section
            inactiveData?.data?.subCategories?.let { list ->

                if (list.isNotEmpty()) {

                    item { SectionHeader("Sub-Categories") }

                    items(list) { item ->
                        ApprovalRow(name = item.name, imageUrl = item.imageUrl,"subcategories") {
                            adminViewModel.approveItem("sub_category", item.id)
                        }
                    }
                }
            }

            // 3. Products Section
            inactiveData?.data?.products?.let { list ->
                if (list.isNotEmpty()) {
                    item { SectionHeader("Products") }
                    items(list) { item ->
                        ApprovalRow(name = item.name, imageUrl = item.imageUrl,"stock") {
                            adminViewModel.approveItem("product", item.id)
                        }
                    }
                }
            }
        }
    }
}

// ... SectionHeader and ApprovalRow functions remain the same as defined previously ...
@Composable
fun SectionHeader(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.SemiBold,
        color = Color.DarkGray,
        modifier = Modifier.padding(vertical = 4.dp)
    )
}

@Composable
fun ApprovalRow(
    name: String,
    imageUrl: String?,
    folderPath: String,
    onApproveClick: () -> Unit
) {

    var showDialog by remember { mutableStateOf(false) }
    val safeImageUrl = imageUrl ?: ""
    val fullImageUrl = "${NetworkConstants.BASE_URL}images/$folderPath/$safeImageUrl"

    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            // Set the background color to White
            containerColor = Color.White,
            title = {
                Text("Confirm Approval", color = Color.Black)
            },
            text = {
                Text("Are you sure you want to approve '$name'?", color = Color.DarkGray)
            },
            confirmButton = {
                TextButton(onClick = {
                    onApproveClick()
                    showDialog = false
                }) {
                    // Use Secondary Green for the text
                    Text("Approve", color = secondaryGreen, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDialog = false }) {
                    Text("Cancel", color = Color.Gray)
                }
            }
        )
    }
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF9F9F9))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Simulated Image placeholder block (Implement Coil AsyncImage here)
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .background(Color.LightGray, RoundedCornerShape(8.dp)),
                contentAlignment = Alignment.Center
            ) {
                AsyncImage(
                    model =fullImageUrl,
                    contentDescription = "Item image",
                    modifier = Modifier
                        .size(50.dp)
                        .background(Color.LightGray, RoundedCornerShape(8.dp)),
                    contentScale = androidx.compose.ui.layout.ContentScale.Crop
                )
            }

            Spacer(modifier = Modifier.width(16.dp))


            Text(
                text = name,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium,
                color = Color.Black,
                modifier = Modifier.weight(1f)
            )

            Button(
                onClick = { showDialog=true },
                colors = ButtonDefaults.buttonColors(containerColor = secondaryGreen),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                shape = RoundedCornerShape(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = "Approve icon",
                    tint = Color.White,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "Approve",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }
    }
}