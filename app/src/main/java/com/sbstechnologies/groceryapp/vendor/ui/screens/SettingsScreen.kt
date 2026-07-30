package com.sbstechnologies.groceryapp.vendor.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.sbstechnologies.groceryapp.data.model.usermodel.UserSessionDetails
import com.sbstechnologies.groceryapp.data.model.vendormodel.Store
import com.sbstechnologies.groceryapp.user.ui.theme.secondaryGreen
import com.sbstechnologies.groceryapp.viewmodel.AuthViewModel
import com.sbstechnologies.groceryapp.viewmodel.VendorViewModel


data class SettingItem(
    val title: String,
    val icon: ImageVector,
    val route: String? = null, // Route for navigation
    val isLogout: Boolean = false
)

@Composable
fun SettingsScreen(
    vendorNavController: NavController,
    vendorViewModel: VendorViewModel,
    authViewModel: AuthViewModel,
    rootNavController: NavController
) {
    val session = authViewModel.userSessionState.collectAsStateWithLifecycle()
    val userId = session.value?.userId ?: 0
    val store = vendorViewModel.store
    val storeName = store.value?.storeName ?: "Unknown"
    val referralCode = session.value?.referralCode ?: ""
    val token = session.value?.token ?: ""

    val menuItems = listOf(
        SettingItem("Store Profile", Icons.Default.Person, "vendor_profile"),
        SettingItem("Business Hours", Icons.Default.DateRange, "business_hours"),
        SettingItem("Notifications", Icons.Default.Notifications, "notifications"),
        SettingItem("Help & Support", Icons.Default.Info, "help_support"),
        SettingItem("Logout", Icons.Default.ExitToApp, isLogout = true)
    )

    // Ensure the entire screen background is white
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White) // This sets the background color
            .padding(16.dp)
    ) {
        // Title Header
//        Text(
//            text = "Settings",
//            style = MaterialTheme.typography.headlineSmall,
//            fontWeight = FontWeight.Bold,
//            modifier = Modifier.padding(bottom = 16.dp)
//        )

        // 1. Store Header
        Row(verticalAlignment = Alignment.CenterVertically) {

            Box(
                modifier = Modifier
                    .size(60.dp)
                    .background(secondaryGreen
                        , RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center // Centers the icon inside the box
            ) {
                Icon(
                    imageVector = Icons.Default.Storefront, // Shop icon
                    contentDescription = "Store Icon",
                    tint = Color.White,
                    modifier = Modifier.size(32.dp)
                )
            }

            Spacer(Modifier.width(16.dp))

           Column {

                Text(storeName, fontWeight = FontWeight.Bold, color = Color.Black, style = MaterialTheme.typography.titleMedium)

                Text(referralCode, style = MaterialTheme.typography.bodySmall,color = Color.DarkGray)
            }
        }

        Spacer(Modifier.height(24.dp))

        // 2. Menu Items
        LazyColumn {
            items(menuItems.size) { index ->
                val item = menuItems[index]
                ListItem(
                    headlineContent = {
                        Text(item.title, color = if (item.isLogout) Color.Red else Color.Black)
                    },
                    leadingContent = {
                        Icon(item.icon, contentDescription = null, tint = if (item.isLogout) Color.Red else Color.Gray)
                    },
                    trailingContent = {
                        if (!item.isLogout) Icon(Icons.Default.KeyboardArrowRight, contentDescription = null)
                    },
                    modifier = Modifier.clickable {
                        if (item.isLogout) {
                            authViewModel.logout(userId, token)
                            rootNavController.navigate("login") { popUpTo(0) { inclusive = true } }
                        } else if (item.route == "help_support") {
                            rootNavController.navigate(item.route)
                        } else if (item.route != null) {
                            vendorNavController.navigate(item.route)
                        }
                    },
                    colors = ListItemDefaults.colors(containerColor = Color.White) // Ensures individual items are also white
                )
            }
        }
    }
}
