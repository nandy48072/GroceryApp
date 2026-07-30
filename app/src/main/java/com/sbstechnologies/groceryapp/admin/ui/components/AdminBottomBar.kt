package com.sbstechnologies.groceryapp.admin.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Color
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.sbstechnologies.groceryapp.vendor.ui.components.CustomMutableInteractionSource

import androidx.compose.ui.graphics.vector.ImageVector
import com.sbstechnologies.groceryapp.user.ui.theme.secondaryGreen

data class AdminNavItem(
    val title: String,
    val route: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

@Composable
fun AdminBottomBar(navController: NavHostController) {

    val items = listOf(
        AdminNavItem("Dashboard", "admin_dashboard", Icons.Filled.Dashboard, Icons.Outlined.Dashboard),
        AdminNavItem("Users", "user_management", Icons.Filled.People, Icons.Outlined.People),
        AdminNavItem("Approvals", "store_approvals", Icons.Filled.VerifiedUser, Icons.Outlined.VerifiedUser),
        AdminNavItem("Inventory", "products", Icons.Filled.Inventory, Icons.Outlined.Inventory)
    )

    NavigationBar(containerColor = Color.White) {
        val navBackStackEntry by navController.currentBackStackEntryAsState()
        val currentRoute = navBackStackEntry?.destination?.route

        items.forEach { item ->
            val isSelected = currentRoute == item.route
            val iconColor by animateColorAsState(
                targetValue = if (isSelected) secondaryGreen else Color.Gray, // Blue for Admin
                animationSpec = tween(durationMillis = 300), label = "admin_color"
            )

            NavigationBarItem(
                selected = isSelected,
                interactionSource = remember { CustomMutableInteractionSource() },
                onClick = {
                    navController.navigate(item.route) {
                        popUpTo(navController.graph.startDestinationId) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                icon = {
                    Icon(
                        imageVector = if (isSelected) item.selectedIcon else item.unselectedIcon,
                        contentDescription = item.title,
                        tint = iconColor
                    )
                },
                label = { Text(text = item.title, color = iconColor) },
                colors = NavigationBarItemDefaults.colors(indicatorColor = Color.White)
            )
        }
    }
}