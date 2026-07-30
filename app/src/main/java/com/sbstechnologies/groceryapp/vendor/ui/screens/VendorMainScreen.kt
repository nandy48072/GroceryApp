package com.sbstechnologies.groceryapp.vendor.ui.screens


import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.sbstechnologies.groceryapp.navigation.vendorGraph
import com.sbstechnologies.groceryapp.repository.*
import com.sbstechnologies.groceryapp.vendor.ui.components.SimpleHeader
import com.sbstechnologies.groceryapp.vendor.ui.components.VendorBottomBar
import com.sbstechnologies.groceryapp.viewmodel.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VendorMainScreen(
    rootNavController: NavHostController,
    authViewModel: AuthViewModel,
    userPrefs: UserPreferencesDataStore,
    locationViewModel: LocationViewModel,
    vendorRepository:  VendorRepository
) {
    val vendorNavController = rememberNavController()

    val vendorProfileViewModel: VendorViewModel = viewModel(
        factory = VendorViewModelFactory(vendorRepository)
    )

    val navBackStackEntry by vendorNavController.currentBackStackEntryAsState()

    val currentRoute = navBackStackEntry?.destination?.route

    val session by authViewModel.userSessionState.collectAsStateWithLifecycle()

    val userId = session?.userId ?: 0


    LaunchedEffect(session?.mobile) {
        session?.mobile?.let { vendorProfileViewModel.fetchStoreDetails(it)
        }
    }

    val title = when (currentRoute) {
        "inventory" -> "Inventory"
        "reports" -> "Reports"
        "settings" -> "Settings"
        "add_products"->"Add Products"
        "notifications"->"Notifications"
        "customers"->"Customers"
        "offers"->"Offers"
        "delivery_partners"->"Delivery Partners"
        "live_track"->"Live Track"
        "earnings"->"Earnings"
        "products"->"Products"
        "orders"->"Orders"
        "business_hours"-> "Business hours"
        "add_category"->"Add Category"
        else -> "Vendor Portal"


    }

    Scaffold(
        topBar = {

            val hideHeaderRoutes = listOf("dashboard","delivery_partners","products"
                ,"vendor_profile","orders_details" +
                        "")

            val shouldHideHeader = hideHeaderRoutes.any { hiddenRoute ->
                currentRoute?.startsWith(hiddenRoute) == true
            }
            if (!shouldHideHeader) {

                SimpleHeader(
                    title = title,
                    onBackClick = { vendorNavController.popBackStack() }
                )

            }
        },
        bottomBar = {

           VendorBottomBar(vendorNavController)

        },
        contentWindowInsets = WindowInsets()
    ) { innerPadding ->

        NavHost(
            navController = vendorNavController,
            startDestination = "vendor_graph",
            modifier = Modifier.padding(innerPadding)
        ) {

            vendorGraph(
                vendorNavController,
                rootNavController,
                authViewModel,
                userPrefs,
                locationViewModel,vendorProfileViewModel
            )
        }
    }
}