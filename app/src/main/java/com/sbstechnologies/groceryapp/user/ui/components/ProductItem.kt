package com.sbstechnologies.groceryapp.user.ui.components

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import android.graphics.RenderEffect
import android.graphics.Shader
import android.os.Build
import android.util.Log
import androidx.compose.material.icons.filled.Star
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.graphicsLayer
import com.google.gson.Gson
import java.net.URLEncoder
import java.nio.charset.StandardCharsets
import coil.compose.AsyncImage
import com.sbstechnologies.groceryapp.data.model.usermodel.CartItem
import com.sbstechnologies.groceryapp.data.model.usermodel.CartWrapper
import com.sbstechnologies.groceryapp.data.model.usermodel.Product
import com.sbstechnologies.groceryapp.data.model.usermodel.Variant
import com.sbstechnologies.groceryapp.data.model.usermodel.WishlistItem
import com.sbstechnologies.groceryapp.data.network.NetworkConstants
import com.sbstechnologies.groceryapp.user.ui.theme.secondaryGreen
import com.sbstechnologies.groceryapp.viewmodel.AuthViewModel


@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ProductItem(
    item: Product,
    navController: NavHostController,
    cartItems: List<CartWrapper>,
    currentCartItem: CartItem?,
    wishlistItems: List<WishlistItem>,
    onToggleWishlist: () -> Unit,
    authViewModel: AuthViewModel,
    userId: Int,
    selectedVariant: Variant?,
    onVariantSelected: (Variant) -> Unit

    ) {


    val baseUrl = NetworkConstants.BASE_URL
    val currentQty = remember(cartItems, item.productId, selectedVariant?.variantId, item.storeId) {
        authViewModel.getQuantityForProduct(
            storeId = item.storeId,
            productId = item.productId,
            variantId = selectedVariant?.variantId ?: 0,
            cartWrappers = cartItems
        )
    }
    val isWishlisted = wishlistItems.any {
        it.productId == item.productId && it.storeId == item.storeId
    }

    LaunchedEffect(cartItems, item.productId) {
        Log.d("CART_DEBUG", "Checking Product: ${item.productName} (ID: ${item.productId})")
        Log.d("CART_DEBUG", "CartItems structure: $cartItems") // See if the list is actually populated
        Log.d("CART_DEBUG", "Calculated Qty: $currentQty")
    }

    val navigateToDetails = {
        val productJson = Gson().toJson(item)
        val encodedJson = URLEncoder.encode(productJson, StandardCharsets.UTF_8.toString())
        navController.navigate("product_details/$encodedJson")
    }

    Card(
        modifier = Modifier
            .padding(8.dp)
            .fillMaxWidth()
            .then(
                if (item.isOpen) {
                    Modifier.clickable { navigateToDetails() }
                } else {
                    Modifier // No click action for closed items
                }
            ),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {

        Column(modifier = Modifier.padding(10.dp)) {

            Box(modifier = Modifier.fillMaxWidth().height(120.dp)) {

                AsyncImage(
                    model = "${baseUrl}images/stock/${item.productImage}",
                    contentDescription = item.productName,
                    modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(8.dp))
                        .graphicsLayer {
                            // Apply blur only on Android 12+
                            if (!item.isOpen && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                                alpha = 0.5f
                                renderEffect = RenderEffect.createBlurEffect(
                                    10f,
                                    10f,
                                    Shader.TileMode.DECAL
                                ).asComposeRenderEffect()
                            }
                        },
                    contentScale = ContentScale.Crop
                )

                // Wishlist Icon (Top Right)
                Icon(
                    imageVector = if (isWishlisted) Icons.Filled.Favorite else Icons.Default.FavoriteBorder,
                    contentDescription = "Wishlist",
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(0.dp)
                        .size(24.dp)
                        .clickable {
                            onToggleWishlist()
                        },
                    tint = if (isWishlisted) Color.Red else Color.Gray
                )

                Box(modifier = Modifier.align(Alignment.BottomEnd).padding(4.dp)) {

                    if (!item.isOpen) {

                        Surface(
                            color = Color.Black.copy(alpha = 0.6f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = "Closed",
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                fontSize = 12.sp
                            )
                        }
                    } else if (currentQty > 0) {
                        // Counter Row (Enabled)
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .background(secondaryGreen, RoundedCornerShape(20.dp))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text("-", color = Color.White,
                                modifier = Modifier.padding(horizontal = 8.dp)
                                    .clickable {
                                        currentCartItem?.let {
                                            // Use the data from the found cart item
                                            authViewModel.decrementItem(
                                                cartId = it.cartId,
                                                cartItemId = it.cartItemId, // Ensure this matches your model property
                                                userId = userId
                                            )

                                            authViewModel.loadCarts(userId.toString())
                                        }
                                    })
                            Text(text = "$currentQty", color = Color.White, fontWeight = FontWeight.Bold)
                            Text("+", color = Color.White, modifier = Modifier.
                            padding(horizontal = 8.dp).
                            clickable {
                                authViewModel.addToCart(
                                userId = userId,
                                productId = item.productId,
                                variantId = selectedVariant?.variantId ?: 0,
                                storeId = item.storeId,
                                quantity = 1 // Or your counter state
                            )
                            authViewModel.loadCarts(userId.toString()
                            )})
                        }
                    } else {
                        // "+" Button (Enabled)
                        Button(
                            onClick = {
                                authViewModel.addToCart(
                                    userId = userId,
                                    productId = item.productId,
                                    variantId = selectedVariant?.variantId ?: 0,
                                    storeId = item.storeId,
                                    quantity = 1 // Or your counter state
                                )
                                authViewModel.loadCarts(userId.toString())
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = secondaryGreen),
                            shape = CircleShape,
                            modifier = Modifier.size(32.dp),
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            Text("+", fontSize = 16.sp, color = Color.White)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row {
                Text(
                    text = item.productName,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.Black
                )

                if ((selectedVariant?.avgRating ?: 0.0) > 0) {
                    StarRatingBar(rating = selectedVariant?.avgRating ?: 0.0)
                }
            }
            if(item.storeName!="")
            {
                Text(text = "Sold by: ${item.storeName}", fontSize = 11.sp, color = Color.Gray, maxLines = 1)

            }

            Text(text = selectedVariant?.variantName ?: "", fontSize = 11.sp, color = Color.DarkGray)

            Row {
                Text(
                    text = "Rs. ${String.format("%.2f", selectedVariant?.sellingPrice ?: 0.0)}",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.Black
                )
                Spacer(modifier=Modifier.width(2.dp))

            }
        }
    }
}


@Composable
fun StarRatingBar(rating: Double, modifier: Modifier = Modifier) {
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {

        if (rating > 0) {
            Icon(
                imageVector = Icons.Filled.Star,
                contentDescription = "Rating",
                tint = Color(0xFFFFC107), // Amber color
                modifier = Modifier.size(14.dp)
            )
            Spacer(modifier = Modifier.width(2.dp))
            Text(
                text = rating.toString(),
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )
        }
    }
}