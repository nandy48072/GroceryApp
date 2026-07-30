package com.sbstechnologies.groceryapp.navigation


import androidx.navigation.NavGraphBuilder
import androidx.navigation.navigation
import androidx.compose.runtime.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.google.gson.Gson
import com.sbstechnologies.groceryapp.data.model.usermodel.Product
import com.sbstechnologies.groceryapp.repository.UserPreferencesDataStore
import com.sbstechnologies.groceryapp.user.ui.screens.*
import com.sbstechnologies.groceryapp.viewmodel.AuthViewModel
import com.sbstechnologies.groceryapp.viewmodel.LocationViewModel
import java.net.URLDecoder
import java.nio.charset.StandardCharsets

fun NavGraphBuilder.userGraph(
    userNavController: NavHostController,
    authViewModel: AuthViewModel,
    userPrefs: UserPreferencesDataStore,
    locationViewModel: LocationViewModel,
    userId: Int,
    rootNavController: NavHostController
) {

    navigation(startDestination = "address/$userId", route = "user_graph") {


        composable(
            route = "address/{userId}",
            arguments = listOf(
                navArgument("userId") { type = NavType.IntType }
            )
        ) { backStackEntry ->

            val user = backStackEntry.arguments?.getInt("userId") ?: 0

            AddressScreen(

                userNavController = userNavController,
                viewModel = authViewModel,
                userId = user,
                rootNavController = rootNavController

                )
        }

        composable("home") {

            val searchQuery by authViewModel.searchQuery.collectAsStateWithLifecycle()
            val searchResults by authViewModel.searchResults.collectAsStateWithLifecycle()

           HomeScreen(
                navController = userNavController,
                authViewModel = authViewModel,
                userPrefs = userPrefs,
                locationViewModel = locationViewModel,
                searchQuery = searchQuery,     // Pass this
                searchResults = searchResults  // Pass this
            )
        }

        composable(
            "categories/{subCategoryId}",
            arguments = listOf(navArgument("subCategoryId") { type = NavType.StringType })
        ) { backStackEntry ->
            val subId = backStackEntry.arguments?.getString("subCategoryId") ?: ""
            _root_ide_package_.com.sbstechnologies.groceryapp.user.ui.screens.CategoryDetailScreen(
                userNavController,
                authViewModel,
                initialSubCategoryId = subId
            )
        }

        composable(
            route = "product_details/{productJson}",
            arguments = listOf(navArgument("productJson") { type = NavType.StringType })
        ) { backStackEntry ->
            val encodedJson = backStackEntry.arguments?.getString("productJson") ?: ""
            val json = URLDecoder.decode(encodedJson, StandardCharsets.UTF_8.toString())
            val product = Gson().fromJson(json, Product::class.java)

            // Now pass this 'product' to your screen
            _root_ide_package_.com.sbstechnologies.groceryapp.user.ui.screens.ProductDetailsScreen(
                product = product,
                authViewModel
            )
        }

        composable("wishlist")
        {
            WishlistScreen(
                userNavController,
                authViewModel
            )
        }
        composable("cart")
        {
           CartScreen(
                userNavController,
                authViewModel
            )
        }

        composable("profile")
        {
           ProfileScreen(
                userNavController,
                authViewModel,
               rootNavController
            )
        }

        composable("order_success") {
       OrderSuccessScreen(
                viewModel = authViewModel,
                navController = userNavController,
                onContinueShopping = {
                    userNavController.navigate("home") {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }
        composable("order_history")
        {
           OrderHistoryScreen(
                authViewModel,
                userNavController
            )
        }


        // Track Order Screen
        composable(
            route = "track_order/{orderId}/{orderNumber}",
            arguments = listOf(
                navArgument("orderId") { type = NavType.IntType },
                navArgument("orderNumber") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val orderId = backStackEntry.arguments?.getInt("orderId") ?: 0
            val orderNumber = backStackEntry.arguments?.getString("orderNumber") ?: ""

            // Pass these to your screen
            _root_ide_package_.com.sbstechnologies.groceryapp.user.ui.screens.TrackOrderScreen(
                orderId = orderId, orderNumber = orderNumber,
                viewModel = authViewModel,
                navController = userNavController
            )
        }

        composable(
            route = "checkout/{totalAmount}/{userId}",
            arguments = listOf(
                navArgument("totalAmount") { type = NavType.FloatType },
                navArgument("userId") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val amount = backStackEntry.arguments?.getFloat("totalAmount")?.toDouble() ?: 0.0
            val user = backStackEntry.arguments?.getString("userId") ?: ""

            _root_ide_package_.com.sbstechnologies.groceryapp.user.ui.screens.CheckoutScreen(
                totalAmount = amount,
                navController = userNavController,
                viewModel = authViewModel,
                userId = user,

                )
        }

        // In your NavHost definition
        // In your NavHost definition
        composable("rate_order") {
            // Get the object from the ViewModel
            val order = authViewModel.selectedOrderForRating

            if (order != null) {
                _root_ide_package_.com.sbstechnologies.groceryapp.user.ui.screens.RatingScreen(
                    order = order,
                    onSaveClick = { request ->
                        authViewModel.submitOrderRating(
                            orderId = request.orderId,
                            userId = request.userId,
                            productRatings = request.productRatings
                          //  orderRating = request.orderRating
                        )
                    },
                    authViewModel,
                    userNavController
                )
            }
        }


    }


}

