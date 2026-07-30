package com.sbstechnologies.groceryapp.user.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.sbstechnologies.groceryapp.data.model.usermodel.CartItem
import com.sbstechnologies.groceryapp.data.model.usermodel.Product
import com.sbstechnologies.groceryapp.data.model.usermodel.Variant
import com.sbstechnologies.groceryapp.data.model.usermodel.WishlistItem
import com.sbstechnologies.groceryapp.user.ui.components.ProductItem
import com.sbstechnologies.groceryapp.viewmodel.AuthViewModel




@Composable
fun WishlistScreen(
    navController: NavHostController,
    authViewModel: AuthViewModel

) {
    // 1. Observe state
    val wishlistItems by authViewModel.wishlistItems.collectAsStateWithLifecycle()
    val cartItems by authViewModel.cartWrappers.collectAsStateWithLifecycle()
    val session by authViewModel.userSessionState.collectAsStateWithLifecycle()
    val isLoading by authViewModel.isLoading.collectAsStateWithLifecycle()
    val cartWrappers by authViewModel.cartWrappers.collectAsStateWithLifecycle()
    val userId = session?.userId?:0

    // 2. Fetch list when screen loads
    LaunchedEffect(userId) {
        if (userId > 0) {
            authViewModel.loadWishlist(userId)
        }
    }
    if (userId == 0 || isLoading) {
        // Show spinner centered on screen
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
    } else {

    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        contentPadding = PaddingValues(top = 16.dp, start = 8.dp, end = 8.dp),
        modifier = Modifier.fillMaxSize().background(Color.White)
    ) {
        items(wishlistItems) { wishlistItem ->

            val product = mapWishlistToProduct(wishlistItem)

            var selectedVariant by remember { mutableStateOf(product.variants.firstOrNull()) }

            val currentCartItem: CartItem? = remember(cartWrappers, product.productId, selectedVariant?.variantId) {

                cartWrappers.flatMap { it.items }.find { item ->
                    item.productId == product.productId && item.variantId == selectedVariant?.variantId
                }
            }
            ProductItem(
                item = mapWishlistToProduct(wishlistItem),
                navController = navController,
                cartItems = cartItems,
                wishlistItems = wishlistItems,
                onToggleWishlist = {
                    authViewModel.toggleWishlist(
                        userId = userId,
                        productId = wishlistItem.productId,
                        variantId = wishlistItem.variantId,
                        storeId = wishlistItem.storeId
                    )
                },
                authViewModel = authViewModel,
                userId = userId,
                selectedVariant = selectedVariant,
                onVariantSelected = { variant ->
                    selectedVariant = variant
                },
                currentCartItem = currentCartItem
            )
        }
    }
    }
}

fun mapWishlistToProduct(item: WishlistItem): Product {
    val variant = Variant(
        variantId = item.variantId,
        variantName = item.variantName,
        sellingPrice = item.sellingPrice,
        mrp = item.sellingPrice,
        stockQty = 0,
        avgRating = item.avgRating
    )

    return Product(
        productId = item.productId,
        productName = item.productName,
        productImage = item.productImage,
        storeId = item.storeId,
        storeName = "Store Details Unavailable", // Default placeholder
        description = "No description available for this product.",
        isOpen = true,
        variants = listOf(variant),
        sellingPrice = item.sellingPrice,
        stockQty = 0
    )
}