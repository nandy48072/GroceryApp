package com.sbstechnologies.groceryapp.admin.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.sbstechnologies.groceryapp.admin.ui.components.AddRoleDialog
import com.sbstechnologies.groceryapp.data.model.adminmodel.UserDetails
import com.sbstechnologies.groceryapp.data.network.NetworkConstants
import com.sbstechnologies.groceryapp.user.ui.theme.secondaryGreen
import com.sbstechnologies.groceryapp.viewmodel.AdminViewModel

@Composable
fun UserManagementScreen(viewModel: AdminViewModel) {

    var tabIndex by remember { mutableStateOf(0) }

    val tabs = listOf("Users", "Vendors", "Delivery")


    val allUsers by viewModel.users.collectAsStateWithLifecycle()

    val rolesList by viewModel.roles.collectAsStateWithLifecycle()


    var showAddDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.loadAllUsers()
        viewModel.loadRoles() // Ensure roles are fetched
    }
    // 2. Add a Log to verify when data updates
    LaunchedEffect(allUsers) {
        android.util.Log.d("UserManagement", "Data received: ${allUsers.size} users.")
    }


    Scaffold(
        floatingActionButton = {
            // Only show FAB for Vendors and Delivery tabs (index 1 and 2)
            if (tabIndex != 0) {
                FloatingActionButton(
                    onClick = { showAddDialog = true },
                    containerColor = secondaryGreen
                ) {
                    Text("+", color = Color.White, style = MaterialTheme.typography.headlineMedium)
                }
            }
        },
        contentWindowInsets = WindowInsets.safeDrawing
    ) { paddingValues ->
        Column(Modifier.fillMaxSize().background(Color(0xFFF9F9F9)).padding(paddingValues)
          ) {
            TabRow(
                selectedTabIndex = tabIndex,
                containerColor = Color.White,
                contentColor = secondaryGreen,
                indicator = {}
            ) {
                tabs.forEachIndexed { index, title ->

                    val isSelected = tabIndex == index

                    Tab(


                        selected = isSelected,
                        onClick = { tabIndex = index },
                        text = { Text(title, fontWeight = FontWeight.SemiBold, fontSize = 14.sp,
                            color= if(isSelected) Color.White else secondaryGreen) },
                        modifier = Modifier
                            .padding(2.dp) // Spacing between tabs
                            .clip(CircleShape) // Rounded corners for professional look
                            .background(if (isSelected) secondaryGreen else Color.Transparent),
                    )
                }
            }

            val filteredList = remember(tabIndex, allUsers) {
                when (tabIndex) {
                    0 -> allUsers.filter { it.roleName == "USER" }
                    1 -> allUsers.filter { it.roleName == "VENDOR" }
                    else -> allUsers.filter { it.roleName == "DELIVERY PARTNER" }
                }
            }

            LazyColumn(modifier = Modifier.fillMaxSize().padding(horizontal = 8.dp)) {
                items(filteredList) { user ->
                    UserListItem(user)
                }
            }
        }

        if (showAddDialog) {
            val role = if (tabIndex == 1) "VENDOR" else "DELIVERY PARTNER"

            val selectedRole = rolesList.find { it.roleName == role }

            AddRoleDialog(
                allUsers = allUsers.filter { it.roleName == "USER" },
                targetRole = role,
                onDismiss = { showAddDialog = false },
                onConfirm = { user ->
                    // Call the ViewModel function using the dynamic role ID
                    selectedRole?.let {
                        viewModel.updateUserRole(user.userId.toLong(), it.roleId)
                    }
                    showAddDialog = false
                }
            )
        }
    }
}

@Composable
fun UserListItem(user: UserDetails) {

    val baseUrl = "${NetworkConstants.BASE_URL}images/user/"

    val imageUrl = user.profileImage?.let { baseUrl + it }

    android.util.Log.d("UserManagement", "Data received: ${imageUrl} users.")

    Card(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {



            UserProfileAvatar(
                fullName = user.fullName,
                imageUrl = imageUrl,
                modifier = Modifier.size(50.dp)
            )




            Column(modifier = Modifier.weight(1f).padding(start = 12.dp)) {
                Text(user.fullName, fontWeight = FontWeight.Bold, color = Color.Black)
                Text(
                    text = "Member Since: ${user.createdAt.take(10)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray
                )
            }

//            Column(horizontalAlignment = Alignment.End) {
//                Text("Orders", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
//                // Note: Replace "12" with user.orderCount if your model supports it
//                Text("12", fontWeight = FontWeight.Bold, color = secondaryGreen)
//            }
        }
    }
}


@Composable
fun UserProfileAvatar(
    fullName: String,
    imageUrl: String?,
    modifier: Modifier = Modifier
) {
    if (imageUrl.isNullOrBlank()) {
        // Fallback: Light Green Circle with Initials
        val initials = fullName.take(2).uppercase()
        Box(
            modifier = modifier
                .clip(CircleShape)
                .background(Color(0xFFC8E6C9)), // Light Green shade
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = initials,
                color = Color(0xFF2E7D32), // Darker green for contrast
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleMedium
            )
        }
    } else {
        // Actual Image
        AsyncImage(
            model = imageUrl,
            contentDescription = "Profile",
            modifier = modifier.clip(CircleShape),
            contentScale = ContentScale.Crop
        )
    }
}