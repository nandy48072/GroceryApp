package com.sbstechnologies.groceryapp.navigation

import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import androidx.navigation.navigation
import com.sbstechnologies.groceryapp.deliverypartner.ui.screens.DeliveryHomeScreen
import com.sbstechnologies.groceryapp.deliverypartner.ui.screens.DeliveryPartnerProfileScreen
import com.sbstechnologies.groceryapp.deliverypartner.ui.screens.EarningsScreen
import com.sbstechnologies.groceryapp.deliverypartner.ui.screens.OrdersScreen
import com.sbstechnologies.groceryapp.deliverypartner.ui.screens.TrackingScreen
import com.sbstechnologies.groceryapp.repository.UserPreferencesDataStore
import com.sbstechnologies.groceryapp.viewmodel.AuthViewModel
import com.sbstechnologies.groceryapp.viewmodel.DeliveryProfileViewModel
import com.sbstechnologies.groceryapp.viewmodel.LocationViewModel


fun NavGraphBuilder.deliveryGraph(
    deliveryNavController: NavHostController,
    rootNavController: NavController,
    authViewModel: AuthViewModel,
    userPrefs: UserPreferencesDataStore,
    locationViewModel: LocationViewModel,
    deliveryProfileViewModel: DeliveryProfileViewModel
) {




    navigation(startDestination = "home", route = "delivery_graph") {


        composable("home") {

            DeliveryHomeScreen(
                viewModel = deliveryProfileViewModel,
                authViewModel = authViewModel,
                onNavigateToOrders = { deliveryNavController.navigate("orders") },
                deliveryNavController
            )
        }

        composable("orders") {

            val rawOrders = deliveryProfileViewModel.allOrders
            val session by authViewModel.userSessionState.collectAsStateWithLifecycle()
            val currentUserId = session?.userId ?: 0
            val context = LocalContext.current
            val safeOrders = remember(rawOrders) {
                rawOrders.filter { it.orderId > 0 && !it.storeName.isNullOrEmpty() }
            }

            OrdersScreen(
                orders = safeOrders,
                selectedTab = deliveryProfileViewModel.selectedTab,
                isLoading = deliveryProfileViewModel.isLoading,
                onTabSelected = { deliveryProfileViewModel.selectedTab = it },
                onAccept = { orderId ->
                    deliveryProfileViewModel.acceptOrder(currentUserId, orderId) { success, message ->
                        if (!success) {

                            android.widget.Toast.makeText(context, message, android.widget.Toast.LENGTH_LONG).show()
                        }
                    }
                },
                {
                        order ->
                    // 1. Get the address from the order object
                    val address = order.fullAddress ?: "No address available"

                    // 2. Encode for URL safety
                    val encodedAddress = Uri.encode(address)

                    // 3. Navigate with both ID and encoded address
                    deliveryNavController.navigate("tracking_screen/${order.orderId}/$encodedAddress")
                },
                deliveryProfileViewModel,
                authViewModel
            )
        }
        composable("profile") {
            DeliveryPartnerProfileScreen(deliveryNavController,authViewModel
            ,rootNavController,deliveryProfileViewModel)
        }

        composable ("earnings")
        {
            EarningsScreen(deliveryProfileViewModel,authViewModel)
        }

        // In your NavHost
        composable(
            route = "tracking_screen/{orderId}/{address}",
            arguments = listOf(
                navArgument("orderId") { type = NavType.StringType },
                navArgument("address") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val orderId = backStackEntry.arguments?.getString("orderId")
            val encodedAddress = backStackEntry.arguments?.getString("address") ?: ""
            val address = Uri.decode(encodedAddress) // Decode back to original string

            TrackingScreen(
                orderId = orderId,
                address = address,
                deliveryProfileViewModel = deliveryProfileViewModel,
                locationViewModel = locationViewModel
            )
        }

    }
}