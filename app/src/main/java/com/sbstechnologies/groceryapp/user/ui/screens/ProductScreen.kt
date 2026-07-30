package com.sbstechnologies.groceryapp.user.ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.sbstechnologies.groceryapp.data.model.usermodel.Product
import com.sbstechnologies.groceryapp.data.model.usermodel.Variant
import com.sbstechnologies.groceryapp.data.network.NetworkConstants
import com.sbstechnologies.groceryapp.repository.AuthRepository
import com.sbstechnologies.groceryapp.repository.UserPreferencesDataStore
import com.sbstechnologies.groceryapp.user.ui.theme.secondaryGreen
import com.sbstechnologies.groceryapp.viewmodel.AuthViewModel
import com.sbstechnologies.groceryapp.viewmodel.AuthViewModelFactory

@Composable
fun ProductDetailsScreen(product: Product, authViewModel: AuthViewModel) {


    val cartItems by authViewModel.cartWrappers.collectAsState()
    val wishlistItems by authViewModel.wishlistItems.collectAsState()
    val session by authViewModel.userSessionState.collectAsStateWithLifecycle()
    val userId = session?.userId?:0
    val selectedVariant = product.variants.firstOrNull()

    val isWishlisted = remember(wishlistItems, product.productId) {
        wishlistItems.any { it.productId == product.productId && it.storeId == product.storeId }
    }

    val currentCartItem = remember(cartItems, product.productId, selectedVariant?.variantId) {
        cartItems.flatMap { it.items }
            .find { it.productId == product.productId && it.variantId == (selectedVariant?.variantId ?: 0) }
    }

    val currentQty = remember(cartItems, product.productId, selectedVariant?.variantId) {
        authViewModel.getQuantityForProduct(
            storeId = product.storeId,
            productId = product.productId,
            variantId = selectedVariant?.variantId ?: 0,
            cartWrappers = cartItems
        )
    }

    Column(modifier = Modifier.fillMaxSize()
        .padding(16.dp)
        .background(Color.White)
        .verticalScroll(rememberScrollState())) {

        Box(modifier = Modifier.fillMaxWidth().height(250.dp)) {

            AsyncImage(
                model = "${NetworkConstants.BASE_URL}images/stock/${product.productImage}",
                contentDescription = product.productName,
                modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(8.dp)
                ).padding(4.dp),
                contentScale = ContentScale.Crop
            )

        }
        Spacer(modifier = Modifier.height(24.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Title and Store
            Text(text = product.productName, fontSize = 18.sp, fontWeight = FontWeight.Medium,color=Color.Black, fontFamily = FontFamily.SansSerif)

            IconButton(
                onClick = {
                    authViewModel.toggleWishlist(
                        userId = userId,
                        productId = product.productId,
                        variantId = product.variants.firstOrNull()?.variantId ?: 0,
                        storeId = product.storeId
                    )
                },

            ) {
                Icon(
                    imageVector = if (isWishlisted) Icons.Filled.Favorite else Icons.Default.FavoriteBorder,
                    contentDescription = "Wishlist",
                    tint = if (isWishlisted) Color.Red else Color.Gray
                )
            }
            Box(modifier = Modifier.padding(2.dp)
                .wrapContentWidth()) {

                if (currentQty > 0) {

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.background(secondaryGreen, RoundedCornerShape(20.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp)

                    ) {
                        Text("-", color = Color.White, modifier = Modifier.clickable {

                            currentCartItem?.let {
                                // Use the data from the found cart item
                                authViewModel.decrementItem(
                                    cartId = it.cartId,
                                    cartItemId = it.cartItemId, // Ensure this matches your model property
                                    userId = userId
                                )
                                authViewModel.loadCarts(userId.toString())
                            }
                            // Adjust to your VM methods
                        }.padding(8.dp))

                        Text(text = "$currentQty", color = Color.White, fontWeight = FontWeight.Medium)

                        Text("+", color = Color.White, modifier = Modifier.clickable {
                            authViewModel.addToCart(userId, product.productId, selectedVariant?.variantId ?: 0, product.storeId, 1)
                        }.padding(8.dp))
                    }
                } else {
                    Button(
                        onClick = {
                            authViewModel.addToCart(
                                userId = userId,
                                productId = product.productId,
                                variantId = selectedVariant?.variantId ?: 0,
                                storeId = product.storeId,
                                quantity = 1
                            )
                            authViewModel.loadCarts(userId.toString())
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = secondaryGreen),
                        shape = RoundedCornerShape(5.dp),
                        modifier = Modifier.wrapContentWidth()
                           ,
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        Text("Add", fontSize = 16.sp, color = Color.White)
                    }
                }
            }
        }

        Text(
            text = selectedVariant?.variantName ?: "",
            fontSize = 12.sp,
            color = Color.Gray,
            fontWeight = FontWeight.Normal
        )
        Text(text = product.storeName ?: "", color = Color.DarkGray, fontSize = 16.sp)

        Spacer(modifier = Modifier.height(16.dp))

        // Price Row (Using dynamic variant data)
        Row(verticalAlignment = Alignment.CenterVertically) {

            Text(
                text = "Rs. ${String.format("%.2f", selectedVariant?.sellingPrice ?: 0.0)}",
                fontSize = 18.sp,
                color= Color.Red,
                fontWeight = FontWeight.SemiBold
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(text = "Description", fontWeight = FontWeight.Medium, fontSize = 16.sp)

        Spacer(modifier = Modifier.height(4.dp))

        Text(text = product.description ?: "No description available", color = Color.DarkGray, fontSize = 14.sp)

        Spacer(modifier=Modifier.height(10.dp))

        HorizontalDivider(
            modifier = Modifier.padding(vertical = 8.dp),
            thickness = 1.dp,
            color = Color.LightGray.copy(alpha = 0.5f) // Subtle, professional look
        )
        Spacer(modifier = Modifier.height(10.dp))

        Text(text = "Related Products", fontWeight = FontWeight.Medium, fontSize = 16.sp)

    }
}
@Preview(showBackground = true)
@Composable
fun ProductScreenPreview() {
    // Create dummy data
    val dummyProduct = Product(
        productId = 1,
        productName = "Fresh Apples",
        productImage = "", // Add a filename if you want to test images
        storeName = "Green Valley Grocery",
        storeId = 101,
        isOpen = true,
        description = "Crisp, organic red apples freshly picked from the orchard.",
        variants = listOf(
            Variant(variantId = 1, variantName = "1kg", sellingPrice = 150.0,mrp=0.0, stockQty = 3)
        ),

    )
    val context = LocalContext.current
    val userPrefs = UserPreferencesDataStore(context)
    val repository = AuthRepository(userPrefs = userPrefs)
    val viewModel: AuthViewModel = viewModel(factory = AuthViewModelFactory(repository))
    // Pass the dummy data to the screen
    ProductDetailsScreen(product = dummyProduct, authViewModel = viewModel)
}