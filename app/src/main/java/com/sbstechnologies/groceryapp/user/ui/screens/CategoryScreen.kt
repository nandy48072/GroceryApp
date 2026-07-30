package com.sbstechnologies.groceryapp.user.ui.screens



import android.util.Log
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import com.sbstechnologies.groceryapp.data.network.NetworkConstants
import com.sbstechnologies.groceryapp.user.ui.components.ProductItem
import com.sbstechnologies.groceryapp.user.ui.theme.mildGreen
import com.sbstechnologies.groceryapp.user.ui.theme.secondaryGreen
import com.sbstechnologies.groceryapp.viewmodel.AuthViewModel
import com.sbstechnologies.groceryapp.R

@Composable
fun CategoryDetailScreen(
    navController: NavHostController,
    authViewModel: AuthViewModel,
    initialSubCategoryId: String
) {
    val categories by authViewModel.categories.collectAsStateWithLifecycle()
    val wishlistItems by authViewModel.wishlistItems.collectAsStateWithLifecycle()
    val selectedAddress by authViewModel.selectedAddress.collectAsStateWithLifecycle()
    val productList by authViewModel.products.collectAsStateWithLifecycle()
    val cartWrappers by authViewModel.cartWrappers.collectAsStateWithLifecycle()
    var activeSubId by remember { mutableStateOf(initialSubCategoryId) }

    val allSubCategories = remember(categories) {
        categories.flatMap { it.subCategories }
    }
    val session by authViewModel.userSessionState.collectAsStateWithLifecycle()
    val userId = session?.userId ?: 0


    LaunchedEffect(activeSubId, selectedAddress) {

        val addressId = selectedAddress?.addressId

        if (addressId != null) {

            authViewModel.loadProducts(addressId, activeSubId.toInt())

        } else {

            Log.e("DEBUG_UI", "No address selected!")

        }

    }


    Row(modifier = Modifier.fillMaxSize()) {

        LazyColumn(
            modifier = Modifier.width(90.dp).fillMaxHeight().background(Color(0xFFF9F9F9))
        ) {

            items(allSubCategories) { subCat ->
                val isSelected = subCat.subCategoryId == activeSubId

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { activeSubId = subCat.subCategoryId } // Fix: Added .subCategoryId
                        .background(if (isSelected) Color.White else Color(0xFFF9F9F9))
                ) {
                    AnimatedVisibility(
                        visible = isSelected,
                        enter = expandVertically(expandFrom = Alignment.Top) + fadeIn(),
                        exit = shrinkVertically(shrinkTowards = Alignment.Top) + fadeOut()
                    ) {
                        Box(modifier = Modifier.width(4.dp).fillMaxHeight().background(secondaryGreen))
                    }
                    if (isSelected) {
                        Box(modifier = Modifier.width(4.dp).fillMaxHeight().background(secondaryGreen))
                    } else {
                        Spacer(modifier = Modifier.width(4.dp))
                    }

                    val animatedBackground by animateColorAsState(
                        targetValue = if (isSelected) mildGreen else Color.White,
                        animationSpec = tween(durationMillis = 300)
                    )
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(vertical = 14.dp, horizontal = 4.dp).fillMaxWidth()
                            .background(animatedBackground)
                    ) {
                        val borderColor by animateColorAsState(
                            targetValue = if (isSelected) secondaryGreen else Color.Transparent,
                            animationSpec = tween(durationMillis = 300)
                        )
                        val scale by animateFloatAsState(targetValue = if (isSelected) 1.1f else 1.0f)
                        AsyncImage(

                            //${NetworkConstants.IMAGE_BASE_URL}/categories/${subCat.imageUrl}
                         //   "/quickcommerce/uploads/categories/category_1783330530_9cdb11c6.jpg"
                            model = "https://sbstechnologies.in/quickcommerce/uploads/categories/category_1783330530_9cdb11c6.jpg",
                            contentDescription = null,
                            error = painterResource(id = R.drawable.app_image),
                            placeholder = painterResource(id = R.drawable.app_image),
                            modifier = Modifier.size(38.dp)
                                .clip(CircleShape)
                                .border(
                                    width = if (isSelected) 2.dp else 0.dp,
                                    color = borderColor,
                                    shape = CircleShape
                                )
                                .graphicsLayer(scaleX = scale, scaleY = scale),

                            contentScale = ContentScale.Crop
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = subCat.subCategoryName, // Fix: Ensure this matches model
                            fontSize = 12.sp,
                            textAlign = TextAlign.Center,
                            color = if (isSelected) secondaryGreen else Color.Black,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                }
            }
        }

        Column(modifier = Modifier.fillMaxSize().padding(2.dp)) {

            val currentSubCat = allSubCategories.find { it.subCategoryId == activeSubId }

            Text(
                text = currentSubCat?.subCategoryName ?: "Products",
                style = MaterialTheme.typography.titleMedium
            )

            LaunchedEffect(productList) {
                Log.d("DEBUG_UI", "Product List Size: ${productList.size}")
                productList.forEach {
                    Log.d("DEBUG_UI", "Found Product: ${it.productName}")
                }
            }

            if (productList.isNullOrEmpty()) {

                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Sorry fort the inconvenience\nNo products found ")
                }

            } else {

                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    modifier = Modifier.fillMaxSize()
                ) {

                    items(
                        items = productList,
                        key = { product -> "${product.productId}_${product.storeId}" }
                    ) { product ->

                        var selectedVariant by remember { mutableStateOf(product.variants.firstOrNull()) }

                        val currentCartItem = remember(cartWrappers, product.productId, selectedVariant?.variantId) {
                            cartWrappers.flatMap { it.items }
                                .find { it.productId == product.productId && it.variantId == selectedVariant?.variantId }
                        }

                        ProductItem(
                            item = product,
                            selectedVariant = selectedVariant, // Pass the active variant
                            onVariantSelected = { variant ->
                                selectedVariant = variant
                            },
                            currentCartItem = currentCartItem,
                            navController = navController,
                            authViewModel = authViewModel,
                            cartItems = cartWrappers,
                            wishlistItems = wishlistItems,
                            onToggleWishlist = {
                                authViewModel.toggleWishlist(
                                    userId = userId,
                                    productId = product.productId,
                                    variantId = product.variants.firstOrNull()?.variantId ?: 0,
                                    storeId = product.storeId
                                )
                            },
                            userId =userId
                        )
                    }
                }

            }
        }
    }
}