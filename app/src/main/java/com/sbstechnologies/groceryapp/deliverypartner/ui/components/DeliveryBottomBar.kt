package com.sbstechnologies.groceryapp.deliverypartner.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.interaction.Interaction
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import kotlinx.coroutines.flow.emptyFlow

// Define the animated item structure
data class DeliveryNavItem(
    val title: String,
    val route: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

@Composable
fun DeliveryBottomBar(navController: NavHostController) {
    val items = listOf(
        DeliveryNavItem("Home", "home", Icons.Filled.Home, Icons.Outlined.Home),

        DeliveryNavItem("Orders", "orders", Icons.Filled.List, Icons.Outlined.List),
        DeliveryNavItem("Earnings", "earnings", Icons.Filled.AccountBalanceWallet, Icons.Outlined.AccountBalanceWallet),
        DeliveryNavItem("Profile", "profile", Icons.Filled.Person, Icons.Outlined.PersonOutline)
    )

    NavigationBar(containerColor = Color.White) {
        val navBackStackEntry by navController.currentBackStackEntryAsState()
        val currentRoute = navBackStackEntry?.destination?.route

        items.forEach { item ->
            val isSelected = currentRoute == item.route

            // Animation logic
            val iconColor by animateColorAsState(
                targetValue = if (isSelected) Color(0xFF2E7D32) else Color.Gray, // Use your secondaryGreen here
                animationSpec = tween(durationMillis = 300), label = "color"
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

// Reuse this class to remove the "ripple" effect if desired
class CustomMutableInteractionSource : MutableInteractionSource {
    override val interactions = emptyFlow<Interaction>()
    override suspend fun emit(interaction: Interaction) {}
    override fun tryEmit(interaction: Interaction): Boolean = true
}
