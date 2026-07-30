package com.sbstechnologies.groceryapp.user.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.interaction.Interaction
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.automirrored.outlined.ListAlt
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.sbstechnologies.groceryapp.repository.AuthRepository
import com.sbstechnologies.groceryapp.repository.UserPreferencesDataStore
import com.sbstechnologies.groceryapp.viewmodel.AuthViewModel
import kotlinx.coroutines.flow.emptyFlow

data class NavItem(val title: String,
                   val selectedIcon: ImageVector,
                   val unselectedIcon: ImageVector,
                   val badgeCount: Int? = null)

@Composable
fun BottomNavigationBar(navController: NavHostController, authViewModel: AuthViewModel) {

    val wishlistIds by authViewModel.wishlistItems.collectAsStateWithLifecycle()


    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val items = listOf(
    NavItem(
            "Home",
            Icons.Filled.Home,
            Icons.Outlined.Home
        ),
       NavItem(
            "Categories",
            Icons.Filled.GridView,
            Icons.Outlined.GridView
        ),
      NavItem(
            "Wishlist",
            Icons.Filled.Favorite,
            Icons.Outlined.FavoriteBorder,
            badgeCount = wishlistIds.size
        ),
        NavItem(
            "Orders",
            Icons.Filled.List,
            Icons.AutoMirrored.Outlined.ListAlt
        ),
    NavItem(
            "Account",
            Icons.Filled.Person,
            Icons.Outlined.PersonOutline
        )
    )

    fun getRoute(title: String): String = when(title) {
        "Home" -> "home"
        "Categories" -> "categories/1"
        "Wishlist" -> "wishlist"
        "Orders" -> "order_history"
        "Account" -> "profile"
        else -> "home"
    }

    NavigationBar(containerColor = Color.White) {

        items.forEach { item ->

            val itemRoute = getRoute(item.title)

            // Logic to determine if the item is selected, even in sub-routes
            val isSelected = when (item.title) {
                "Categories" -> currentRoute == itemRoute ||
                        (currentRoute?.startsWith("categories") == true)
                else -> currentRoute == itemRoute
            }

            val iconColor by animateColorAsState(
                targetValue = if (isSelected) _root_ide_package_.com.sbstechnologies.groceryapp.user.ui.theme.secondaryGreen else Color.Gray,
                animationSpec = tween(durationMillis = 300), label = ""
            )

            NavigationBarItem(
                selected = isSelected,
                interactionSource = remember { _root_ide_package_.com.sbstechnologies.groceryapp.user.ui.components.CustomMutableInteractionSource() },
                onClick = {
                    navController.navigate(itemRoute) {
                        popUpTo(navController.graph.startDestinationId) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                icon = {
                    // Your existing badge logic remains the same
                    if (item.title == "Wishlist" && (item.badgeCount ?: 0) > 0) {
                        BadgedBox(badge = {
                            Badge(containerColor = Color.Red, contentColor = Color.White) {
                                Text("${item.badgeCount}")
                            }
                        }) {
                            Icon(
                                imageVector = if (isSelected) item.selectedIcon else item.unselectedIcon,
                                contentDescription = item.title,
                                tint = iconColor
                            )
                        }
                    } else {
                        Icon(
                            imageVector = if (isSelected) item.selectedIcon else item.unselectedIcon,
                            contentDescription = item.title,
                            tint = iconColor
                        )
                    }
                },
                label = { Text(text = item.title, color = iconColor) },
                colors = NavigationBarItemDefaults.colors(indicatorColor = Color.White)
            )
        }
//        items.forEach { item ->
//
//            val itemRoute = getRoute(item.title)
//
//            val isSelected = currentRoute == itemRoute
//
//            val iconColor by animateColorAsState(
//                targetValue = if (isSelected) secondaryGreen else Color.Gray,
//                animationSpec = tween(durationMillis = 300), label = ""
//            )
//
//            NavigationBarItem(
//                selected = isSelected,
//                interactionSource = remember { CustomMutableInteractionSource() },
//                onClick = {
//                    navController.navigate(itemRoute) {
//                        popUpTo(navController.graph.startDestinationId) { saveState = true }
//                        launchSingleTop = true
//                        restoreState = true
//                    }
//                },
//                icon = {
//                    if (item.title == "Wishlist" && (item.badgeCount ?: 0) > 0) {
//                        BadgedBox(badge = {
//                            Badge(containerColor = Color.Red, contentColor = Color.White) {
//                                Text("${item.badgeCount}")
//                            }
//                        }) {
//                            Icon(
//                                imageVector = if (isSelected) item.selectedIcon else item.unselectedIcon,
//                                contentDescription = item.title,
//                                tint = iconColor
//                            )
//                        }
//                    } else {
//                        Icon(
//                            imageVector = if (isSelected) item.selectedIcon else item.unselectedIcon,
//                            contentDescription = item.title,
//                            tint = iconColor
//                        )
//                    }
//                },
//                label = { Text(text = item.title, color = iconColor) },
//                colors = NavigationBarItemDefaults.colors(indicatorColor = Color.White)
//            )
//        }
    }
}

@Preview(showBackground = true)
@Composable
fun BottomBarPreview()
{
    val navController = rememberNavController()
    val context = LocalContext.current
    val userPrefs = remember { UserPreferencesDataStore(context) }
    val repository = remember { AuthRepository(userPrefs = userPrefs) }
    val viewModel = remember { AuthViewModel(repository) }
    _root_ide_package_.com.sbstechnologies.groceryapp.user.ui.components.BottomNavigationBar(
        navController,
        viewModel
    )
}

class CustomMutableInteractionSource : MutableInteractionSource {
    override val interactions = emptyFlow<Interaction>()
    override suspend fun emit(interaction: Interaction) {}
    override fun tryEmit(interaction: Interaction): Boolean = true
}

