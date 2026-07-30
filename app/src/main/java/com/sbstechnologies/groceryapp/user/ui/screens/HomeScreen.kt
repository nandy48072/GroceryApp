package com.sbstechnologies.groceryapp.user.ui.screens


import android.Manifest
import android.content.pm.PackageManager
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.sbstechnologies.groceryapp.data.model.usermodel.Category
import com.sbstechnologies.groceryapp.user.ui.components.*
import com.sbstechnologies.groceryapp.data.model.usermodel.Product
import com.sbstechnologies.groceryapp.repository.AuthRepository
import com.sbstechnologies.groceryapp.repository.UserPreferencesDataStore
import com.sbstechnologies.groceryapp.viewmodel.AuthViewModel
import com.sbstechnologies.groceryapp.viewmodel.LocationViewModel


@Composable
fun HomeScreen(
    navController: NavHostController,
    authViewModel: AuthViewModel,
    userPrefs: UserPreferencesDataStore,
    locationViewModel: LocationViewModel,
    searchQuery: String,          // Add this
    searchResults: List<Product>
) {

    val context =LocalContext.current
    val userSession by authViewModel.userSessionState.collectAsStateWithLifecycle()
    val userId = userSession?.userId ?: 0

    val cartItems by authViewModel.cartWrappers.collectAsStateWithLifecycle()
    val wishlistItems by authViewModel.wishlistItems.collectAsStateWithLifecycle()
    val categories by authViewModel.categories.collectAsStateWithLifecycle()


    var selectedCategoryId by remember { mutableIntStateOf(0) }

    var showLocationDialog by remember { mutableStateOf(false) }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        showLocationDialog = false
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        onDispose {
            authViewModel.clearSearch()
        }
    }

    LaunchedEffect(Unit) {
        val permissionCheck = ContextCompat.checkSelfPermission(
            context, Manifest.permission.ACCESS_FINE_LOCATION
        )
        if (permissionCheck != PackageManager.PERMISSION_GRANTED) {
            showLocationDialog = true
        }
    }

    val allTab = remember(categories) {
        Category(
            categoryId = selectedCategoryId.toString(),
            categoryName = "All",
            imageUrl = "all.png",
            subCategories = categories.flatMap { it.subCategories }
        )
    }
    val displayCategories = remember(categories) { listOf(allTab) + categories }
    val selectedCategory = displayCategories.find { it.categoryId.toInt()== selectedCategoryId }
    val subCategories = selectedCategory?.subCategories ?: emptyList()


    LocationPermissionWrapper(mainViewModel = locationViewModel) {

        if (searchQuery.isNotEmpty()) {
            LaunchedEffect(searchResults) {
                Log.d("SEARCH_DEBUG", "Results size: ${searchResults.size}")
            }
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(8.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(searchResults) { product: Product ->
                    val currentCartItem = cartItems.flatMap { it.items }
                        .find { it.productId == product.productId }

                    var selectedVariant by remember(product) { mutableStateOf(product.variants.firstOrNull()) }
                    ProductItem(
                        item = product,
                        navController = navController,
                        cartItems = cartItems,
                        currentCartItem = currentCartItem,
                        wishlistItems = wishlistItems,
                        onToggleWishlist = {
                            authViewModel.toggleWishlist(
                                userId = userId,
                                productId = product.productId,
                                variantId = selectedVariant?.variantId ?: 0, // Ensure variantId is passed
                                storeId = product.storeId                    // Ensure storeId is passed
                            )
                        },
                        authViewModel = authViewModel,
                        userId = userId,
                        selectedVariant = product.variants.firstOrNull(),
                        onVariantSelected = {}
                    )
                }
            }
        }
        else {

            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(horizontal = 10.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp), // Shrink space between items (e.g., 4.dp instead of 10.dp)
                contentPadding = PaddingValues(vertical = 5.dp)
            ) {

                item {
                    Text(
                        text = "Shop by category",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(16.dp)
                    )
                    if (categories.isEmpty()) {

                        Box(
                            modifier = Modifier.fillMaxSize(), // Makes the box take the full screen
                            contentAlignment = Alignment.Center // Centers the content
                        ) {
                            CircularProgressIndicator(
                                color = Color.Red,
                                modifier = Modifier.size(50.dp) // Set a size for visibility
                            )
                        }

                    } else {

                        CategoryRow(
                            categories = displayCategories, // Pass the list containing the "All" tab
                            selectedId = selectedCategoryId,
                            onCategorySelected = { id -> selectedCategoryId = id },
                            port = authViewModel.getFullUrl()
                        )
                    }
                }

                items(subCategories.chunked(3)) { rowItems ->
                    Row(modifier = Modifier.fillMaxWidth()) {
                        for (subCat in rowItems) {
                            SubCategoryItem(
                                subCategory = subCat, modifier = Modifier.weight(1f),
                                onClick = {
                                    navController.navigate("categories/${subCat.subCategoryId}")
                                })
                        }
                        repeat(3 - rowItems.size) { Spacer(modifier = Modifier.weight(1f)) }
                    }
                }

            }
        }

            // Location Dialog
            if (showLocationDialog) {
                LocationPermissionDialog(
                    onEnableClick = {
                        permissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
                    },
                    onManualSelectClick = {
                        showLocationDialog = false
                    },
                    onDismissRequest = { showLocationDialog = false }
                )
            }

        }


}

@Preview(showBackground = true)
@Composable
fun HomeScreenPreview() {
    val navController = rememberNavController()
    val context = LocalContext.current

    val userPrefs = remember { UserPreferencesDataStore(context) }
    val repository = remember { AuthRepository(userPrefs = userPrefs) }
    val viewModel = remember { AuthViewModel(repository) }
    val locationViewModel: LocationViewModel = viewModel()

    // We pass empty/default states to the screen
    MaterialTheme {
        HomeScreen(
            navController = navController,
            authViewModel = viewModel,
            userPrefs = userPrefs,
            locationViewModel = locationViewModel,
            searchQuery = "" ,// Provide empty string for preview,
            searchResults = emptyList()
        )
    }
}