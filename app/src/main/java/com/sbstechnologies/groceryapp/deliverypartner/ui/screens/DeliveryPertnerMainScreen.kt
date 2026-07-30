    package com.sbstechnologies.groceryapp.deliverypartner.ui.screens

    import android.util.Log
    import androidx.compose.foundation.layout.padding
    import androidx.compose.material.icons.Icons
    import androidx.compose.material.icons.automirrored.filled.ArrowBack
    import androidx.compose.material3.*
    import androidx.compose.runtime.*
    import androidx.compose.ui.Modifier
    import androidx.compose.ui.graphics.Color
    import androidx.lifecycle.ViewModel
    import androidx.lifecycle.compose.collectAsStateWithLifecycle
    import androidx.lifecycle.viewmodel.compose.viewModel
    import androidx.navigation.NavHostController
    import androidx.navigation.compose.NavHost
    import androidx.navigation.compose.currentBackStackEntryAsState
    import androidx.navigation.compose.rememberNavController
    import com.sbstechnologies.groceryapp.deliverypartner.ui.components.DeliveryBottomBar
    import com.sbstechnologies.groceryapp.navigation.deliveryGraph
    import com.sbstechnologies.groceryapp.repository.DeliveryPartnerRepository
    import com.sbstechnologies.groceryapp.repository.UserPreferencesDataStore
    import com.sbstechnologies.groceryapp.viewmodel.AuthViewModel
    import androidx.lifecycle.ViewModelProvider
    import com.sbstechnologies.groceryapp.deliverypartner.ui.components.StatusToggle
    import com.sbstechnologies.groceryapp.user.ui.components.LocationPermissionWrapper
    import com.sbstechnologies.groceryapp.viewmodel.DeliveryProfileViewModel
    import com.sbstechnologies.groceryapp.viewmodel.LocationViewModel

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    fun DeliveryPartnerMainScreen(
        rootNavController: NavHostController,
        authViewModel: AuthViewModel,
        userPrefs: UserPreferencesDataStore,
        locationViewModel: LocationViewModel,
        deliveryRepository: DeliveryPartnerRepository
    ) {
        val deliveryNavController = rememberNavController()

        val deliveryProfileViewModel: DeliveryProfileViewModel = viewModel(
            factory = DeliveryViewModelFactory(deliveryRepository)
        )

        val status = deliveryProfileViewModel.currentStatus

        val navBackStackEntry by deliveryNavController.currentBackStackEntryAsState()

        val currentRoute = navBackStackEntry?.destination?.route

        val session by authViewModel.userSessionState.collectAsStateWithLifecycle()

        val userId = session?.userId ?:0

        SideEffect {
            Log.d("MainScreen", "Recomposing with userId: $userId")
        }

        // In your DeliveryPartnerMainScreen
        LaunchedEffect(userId) {
            Log.d("MainScreen", "LaunchedEffect triggered for userId: $userId")

            if (userId > 0) {
                // Access the current value of the StateFlow directly
                val lastKnownLoc = locationViewModel.currentLatLng.value

                deliveryProfileViewModel.initializeDeliveryPartner(
                    userId,
                    lastKnownLoc.latitude, // Use the properties of the LatLng object
                    lastKnownLoc.longitude
                )

                deliveryProfileViewModel.loadTabData(userId, 1)
                deliveryProfileViewModel.fetchStatusOptions(userId)
                deliveryProfileViewModel.loadProfile(userId
                )

            } else {
                Log.w("MainScreen", "Skipping load: Invalid userId ($userId)")
            }
        }

        val title = when (currentRoute) {

            "orders" -> "New Orders"

            "live_navigation" -> "Navigation"

            "earnings" ->"Earnings"// Example for your sub-screen

            else->""
        }

        Scaffold(

            topBar = {

                if (currentRoute != "profile" && currentRoute!="home"
                    ) {

                    TopAppBar(

                        title = { Text(title,color=Color.Black) },
                        navigationIcon = {
                            // Show back icon if we are not on the main tabs
                            if (currentRoute != "orders") {
                                IconButton(onClick = { deliveryNavController.popBackStack() }) {
                                    Icon(
                                        Icons.AutoMirrored.Filled.ArrowBack,
                                        contentDescription = "Back"
                                    )
                                }
                            }
                        },
                        actions = {
                            StatusToggle(
                                currentStatus = status,
                                isLoading = deliveryProfileViewModel.isLoading, // Pass the loading state
                                options = deliveryProfileViewModel.statusOptions, // Pass the list
                                userId = userId,
                                onStatusChange = { id, newStatus ->
                                    deliveryProfileViewModel.updateStatus(id, newStatus)
                                }
                            )
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = Color.White,       // White background
                            titleContentColor = Color.Black,    // Title text in Black
                            navigationIconContentColor = Color.Black, // Back icon in Black
                            actionIconContentColor = Color.Black      // Status toggle icon in Black
                        )
                    )
                } },

            bottomBar = {

                DeliveryBottomBar(deliveryNavController)
            }
        ) { innerPadding ->

            LocationPermissionWrapper(mainViewModel = locationViewModel) {

                NavHost(
                    navController = deliveryNavController,
                    startDestination = "delivery_graph",
                    modifier = Modifier.padding(innerPadding)
                ) {
                    deliveryGraph(
                        deliveryNavController,
                        rootNavController,
                        authViewModel,
                        userPrefs,
                        locationViewModel,
                        deliveryProfileViewModel
                    )
                }
            }
        }
    }


    class DeliveryViewModelFactory(private val repository: DeliveryPartnerRepository) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(DeliveryProfileViewModel::class.java)) {
                @Suppress("UNCHECKED_CAST")
                return DeliveryProfileViewModel(repository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }