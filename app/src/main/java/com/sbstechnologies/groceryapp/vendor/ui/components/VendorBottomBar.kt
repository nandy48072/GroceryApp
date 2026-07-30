package com.sbstechnologies.groceryapp.vendor.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.interaction.Interaction
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ListAlt
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.sbstechnologies.groceryapp.deliverypartner.ui.components.DeliveryNavItem
import com.sbstechnologies.groceryapp.user.ui.components.NavItem
import kotlinx.coroutines.flow.emptyFlow

data class VendorNavItem(
    val title: String,
    val route: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

@Composable
fun VendorBottomBar(navController: NavHostController) {

    val items = listOf(

        VendorNavItem("Dashboard",
            "dashboard",
            Icons.Filled.Home, Icons.Outlined.Home),

        VendorNavItem("Orders", "orders", Icons.Filled.List, Icons.AutoMirrored.Outlined.ListAlt),

        VendorNavItem(
            title = "Products",
            route = "products",
            selectedIcon = Icons.Filled.Inventory,
            unselectedIcon = Icons.Outlined.Inventory
        ),
        VendorNavItem(
            title = "Settings",
            route = "settings",
            selectedIcon = Icons.Filled.Settings,
            unselectedIcon = Icons.Outlined.Settings
        ))

    NavigationBar(containerColor = Color.White) {

        val navBackStackEntry by navController.currentBackStackEntryAsState()

        val currentRoute = navBackStackEntry?.destination?.route

        items.forEach { item ->

            val isSelected = currentRoute == item.route


            val iconColor by animateColorAsState(

                targetValue = if (isSelected) Color(0xFF2E7D32) else Color.Gray,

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


class CustomMutableInteractionSource : MutableInteractionSource {
    override val interactions = emptyFlow<Interaction>()
    override suspend fun emit(interaction: Interaction) {}
    override fun tryEmit(interaction: Interaction): Boolean = true
}
