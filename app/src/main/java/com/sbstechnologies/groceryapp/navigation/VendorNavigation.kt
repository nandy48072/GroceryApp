    package com.sbstechnologies.groceryapp.navigation

    import androidx.compose.runtime.collectAsState
    import androidx.compose.runtime.getValue
    import androidx.compose.ui.platform.LocalContext
    import androidx.lifecycle.compose.collectAsStateWithLifecycle
    import androidx.navigation.NavController
    import androidx.navigation.NavGraphBuilder
    import androidx.navigation.compose.composable
    import androidx.navigation.navigation
    import com.sbstechnologies.groceryapp.repository.UserPreferencesDataStore
    import com.sbstechnologies.groceryapp.vendor.ui.screens.*
    import com.sbstechnologies.groceryapp.viewmodel.*


    fun NavGraphBuilder.vendorGraph(
        vendorNavController : NavController,
        rootNavController: NavController,
        authViewModel: AuthViewModel,
        userPrefs: UserPreferencesDataStore,
        locationViewModel: LocationViewModel,
        vendorViewModel: VendorViewModel
    ) {


        navigation(startDestination = "dashboard", route = "vendor_graph") {

            composable("dashboard") {
                VendorDashboardScreen(vendorViewModel,authViewModel,vendorNavController,rootNavController)
            }

            composable("orders")
            {
                OrdersScreen(vendorNavController,vendorViewModel)
            }

            composable("order_details/{orderId}") { backStackEntry ->

                val orderId = backStackEntry.arguments?.getString("orderId")

                OrderDetailsScreen(vendorNavController,orderId.toString(),vendorViewModel)

            }

            composable("products")
            {
                ProductsScreen({},vendorNavController,vendorViewModel)
            }

            composable("add_products")
            {
                AddProductScreen({},vendorNavController,vendorViewModel,authViewModel)
            }

            composable("inventory")
            {
                InventoryScreen (vendorViewModel)
            }

            composable("delivery_partners")
            {
                DeliveryPartnersScreen(vendorViewModel)
            }
            composable("live_track")
            {
                LiveTrackingScreen()
            }

            composable("earnings")
            {
                EarningsScreen(vendorViewModel)
            }
            composable ("customers"){
                CustomerListScreen(vendorViewModel)
            }
            composable("offers")
            {
                OffersAndPromotionsScreen()
            }
            composable("notifications")
            {
                NotificationsScreen(vendorViewModel)            }
            composable("settings")
            {
                SettingsScreen(vendorNavController,vendorViewModel,authViewModel,rootNavController)
            }
            composable("reports")
            {
                ReportsScreen()
            }

            composable("add_category") {


                val context = LocalContext.current
                val categoryList by vendorViewModel.categoriesList.collectAsState()

                val session = authViewModel.userSessionState.collectAsStateWithLifecycle()

                val userId =session?.value?.userId?:0
                CategoryUploadScreen(
                    categories = categoryList,
                    onSaveCategory = { name, slug, desc, order, uri ->
                        // Call the ViewModel here
                        vendorViewModel.saveCategory(
                            name, slug, desc, order, uri, context,
                            userId = userId
                        )
                    },
                    onSaveSubCategory = { parentId, name, slug,  uri ->
                        vendorViewModel.saveSubCategory(context, parentId, name, slug,  uri)
                    },
                    onBackClick = { /* Handle back navigation */ },
                    vendorViewModel
                )
            }

            composable("vendor_profile")
            {
                VendorProfileScreen(authViewModel,vendorViewModel,rootNavController,vendorNavController)
            }

            composable("business_hours")
            {
                BusinessHoursScreen(vendorNavController)
            }

        }
    }