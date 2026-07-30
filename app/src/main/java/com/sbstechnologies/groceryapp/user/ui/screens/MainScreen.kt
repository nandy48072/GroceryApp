package com.sbstechnologies.groceryapp.user.ui.screens

import android.util.Log
import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.sbstechnologies.groceryapp.navigation.userGraph
import com.sbstechnologies.groceryapp.user.ui.components.*
import com.sbstechnologies.groceryapp.repository.UserPreferencesDataStore
import com.sbstechnologies.groceryapp.viewmodel.AuthViewModel
import com.sbstechnologies.groceryapp.viewmodel.LocationViewModel
import kotlinx.coroutines.launch


@Composable
fun MainScreen(
    rootNavController: NavHostController,
    authViewModel: AuthViewModel,
    userPrefs: UserPreferencesDataStore,
    locationViewModel: LocationViewModel
) {
    val userSession by authViewModel.userSessionState.collectAsStateWithLifecycle()
    val userId by remember(userSession) { derivedStateOf { userSession?.userId ?: 0 } }
    val scope = rememberCoroutineScope()
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)

    val userNavController = rememberNavController()
    val navBackStackEntry by userNavController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route


    val cartResponse by authViewModel.cartResponseState.collectAsStateWithLifecycle()
    val showBottomBar = currentRoute in
            listOf("home", "categories", "cart",
                "orders", "profile","wishlist")||(currentRoute?.startsWith("categories") == true)
            ||(currentRoute?.startsWith("product_details/") == true)
    val cartWrappers by authViewModel.cartWrappers.collectAsStateWithLifecycle()
    val cartBarRoutes = currentRoute in listOf("home", "categories", "wishlist")||(currentRoute?.startsWith("categories/") == true)
            ||(currentRoute?.startsWith("product_details/") == true)
    val showCartBar = cartBarRoutes && (cartResponse?.globalTotalItems ?: 0) > 0
    val screensWithDrawer = listOf("home", "wishlist", "order_history", "categories", "cart")
    val isDrawerEnabled = currentRoute in screensWithDrawer
    val mobileNo = userSession?.mobile ?: "Not Available"
    val token =userSession?.token?:""
    val userLocation by locationViewModel.userLocation.collectAsState()
    val screenTitle = getTitleForRoute(currentRoute)

    var searchQuery by remember { mutableStateOf("") }
    val searchResults by authViewModel.searchResults.collectAsStateWithLifecycle()

    LaunchedEffect(userId) {

        if (userId > 0) {
            Log.d("Debug_flow", "Initiating loads for UserID: $userId")

            // Trigger parallel loads
            authViewModel.loadWishlist(userId)
            authViewModel.loadCarts(userId.toString())
            authViewModel.fetchAddresses(userId)
            authViewModel.loadProfile(userId)
            authViewModel.fetchOrderHistory(userId)
            val currentSize = authViewModel.categories.value.size
            Log.d("DEBUG_FLOW", "Current category size: $currentSize")

            if (currentSize == 0) {
                Log.d("DEBUG_FLOW", "Categories empty, calling loadCategories()...")
                authViewModel.loadCategories(userId)
            } else {
                Log.d("DEBUG_FLOW", "Data already exists, skipping load.")
            }
            authViewModel.loadPaymentOptions(userId)


            Log.d("INIT_LOAD", "Load requests dispatched.")
        } else {
            Log.w("INIT_LOAD", "UserID is 0, skipping initial data loads.")
        }
    }
    LaunchedEffect(currentRoute, cartWrappers.size) {
        Log.d("CART_DEBUG", "Current Route: $currentRoute")
        Log.d("CART_DEBUG", "Cart Items Size: ${cartWrappers.size}")
        Log.d("CART_DEBUG", "Is cartBarRoutes:")
    }

// Use the exact value from the API response
    val totalAmount = remember(cartWrappers) {
        cartWrappers.flatMap { it.items }.sumOf { item ->
            item.finalPrice.toDoubleOrNull() ?: 0.0
        }
    }
    val totalItems = cartResponse?.globalTotalItems ?: 0
    LaunchedEffect(cartResponse) {
        Log.d("CART_DEBUG_FLOW", "CartResponse updated: TotalItems=${cartResponse?.globalTotalItems}, GrandTotal=${cartResponse?.globalGrandTotal}")
    }


//
//        ModalNavigationDrawer(
//            drawerState = drawerState,
//            scrimColor = Color.Black.copy(alpha = 0.32f),
//            drawerContent = {
//                if(isDrawerEnabled)
//                {
//                ModalDrawerSheet(
//                    modifier = Modifier.width(220.dp), // Slightly wider for better text fit
//                    drawerContainerColor = Color.White,
//                    drawerTonalElevation = 0.dp
//                ) {
//                    Spacer(modifier = Modifier.height(32.dp))
//
//                    TextButton(
//                        onClick = {
//                            scope.launch {
//                                drawerState.close()
//                                userNavController.navigate("order_history") {
//                                    popUpTo(0) { inclusive = true }
//                                    launchSingleTop = true
//                                }
//
//                            }
//                        },
//                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
//                    ) {
//                        Text("My Orders", color = Color.Black)
//                    }
//                    TextButton(
//                        onClick = {
//                            scope.launch {
//                                authViewModel.logout(userId,token)
//                                rootNavController.navigate("login") {
//                                    popUpTo(0) { inclusive = true }
//                                    launchSingleTop = true
//                                }
//                            }
//                        },
//                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
//                    ) {
//                        Text("Logout", color = Color.Black)
//                    }
//
//                    HorizontalDivider(
//                        modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp),
//                        thickness = 0.5.dp,
//                        color = Color.LightGray
//                    )
//
//                }
//            } }
//        ) {

            Scaffold(
                containerColor = Color.White,
                contentWindowInsets = WindowInsets(0.dp),
                topBar = {
                    Column(modifier = Modifier.statusBarsPadding()) {
                        when (currentRoute) {
                            "home" ->
                                HeaderSection(
                                    username = userSession?.fullName?:"",
                                    userLocation = userLocation,
                                    modifier = Modifier,
                                    onMenuClick = { scope.launch { drawerState.open() } },
                                    searchQuery = searchQuery,
                                    onSearchQueryChange = { newQuery ->
                                        searchQuery = newQuery        // 1. Update local state
                                        authViewModel.updateSearchQuery(newQuery) // 2. Trigger ViewModel logic
                                    },
                                    onSearch = { query -> authViewModel.updateSearchQuery(query) }
                                )

                            "wishlist", "order_history", "categories", "cart" -> SimpleHeader(
                                title = screenTitle,
                                onBackClick = { userNavController.popBackStack() },
                               // onMenuClick = { scope.launch { drawerState.open() } }
                            )
                        }
                    }
                },
                bottomBar = {
                    if (showBottomBar) BottomNavigationBar(userNavController, authViewModel)
                }
            ) { innerPadding ->

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .background(Color.White )
                ) {

                    NavHost(
                        navController = userNavController,
                        startDestination = "user_graph"
                    ) {
                        userGraph(userNavController, authViewModel, userPrefs, locationViewModel,userId,rootNavController)
                    }
                    AnimatedVisibility(
                        visible = showCartBar,
                        enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
                        exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
                        modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 16.dp)
                    ) {
                        // Flatten the items to get the total count and all images
                        val allItems = cartWrappers.flatMap { it.items }

                        CartBottomBar(
                            itemCount = totalItems,
                            totalPrice = totalAmount,
                            imageUrls = allItems.map { it.imageUrl },
                            onClick = {
                                userNavController.navigate("cart")
                            },
                            authViewModel = authViewModel
                        )
                    }
                }
            }
        }
  //  }





fun getTitleForRoute(route: String?): String {
    return when (route) {
        "home" -> "Grocery Store"
        "cart" -> "My Cart"
        "wishlist" -> "My Wishlist"
        "order_history" -> "My Orders"
        "categories" -> "Categories"
        else -> "Grocery App"
    }
}