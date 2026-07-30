package com.sbstechnologies.groceryapp.user.ui.screens


import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.sbstechnologies.groceryapp.data.model.usermodel.CartItem
import com.sbstechnologies.groceryapp.data.network.NetworkConstants
import com.sbstechnologies.groceryapp.viewmodel.AuthViewModel


@Composable
fun CartScreen(navController: NavController, authViewModel: AuthViewModel) {


    val isLoading by authViewModel.isLoading.collectAsStateWithLifecycle()


    val cartWrappers by authViewModel.cartWrappers.collectAsStateWithLifecycle()
    val cartResponse by authViewModel.cartResponseState.collectAsStateWithLifecycle()
//    val totalAmount = cartWrappers.flatMap { it.items }.sumOf { item ->
//        (item.unitPrice.toDoubleOrNull() ?: 0.0) * item.quantity
//    }
    val totalAmount = remember(cartWrappers) {
        cartWrappers.flatMap { it.items }.sumOf { item ->
            item.finalPrice.toDoubleOrNull() ?: 0.0
        }
    }
    val primaryGreen = Color(0xFF2E7D32)
    val session by authViewModel.userSessionState.collectAsStateWithLifecycle()

    val userId = session?.userId?:0
    // Load data when session exists
    LaunchedEffect(session?.userId) {

        session?.userId?.let { authViewModel.loadCarts(userId.toString()) }

    }
    LaunchedEffect(cartWrappers) {
        Log.d("CART_UI_DEBUG", "Wrappers count: ${cartWrappers.size}")
        if (cartWrappers.isNotEmpty()) {
            Log.d("CART_UI_DEBUG", "First wrapper items: ${cartWrappers[0].items.size}")
        }
    }
    Box(modifier = Modifier.fillMaxSize().background(Color.White)) {
        // 1. The Main Content
        Column(modifier = Modifier.fillMaxSize().padding(top = 2.dp)) {

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(cartWrappers) { wrapper ->

                    val storeName = wrapper.cartData.storeName
                    val cartId = wrapper.cartData.cartId
                    wrapper.items.forEach { item ->
                        CartRowItem(
                            product = item,
                            storeName=storeName,
                            onDecrement = {
                                if (item.quantity > 1) {
                                    authViewModel.decrementItem(cartId, item.cartItemId, userId)

                                } else {
                                    authViewModel.removeProductFromCart(cartId, item.cartItemId, item.variantId, userId)

                                }
                            },
                            onRemove = { authViewModel.removeProductFromCart(cartId, item.cartItemId, item.variantId, userId) },
                            onIncrement = {

                                authViewModel.addToCart(userId, item.productId,
                                    item.variantId, wrapper.cartData.storeId, 1)

                            }
                        )

                    }


                }
            }

            // Checkout Bar
            if (cartWrappers.isNotEmpty()) {

                Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {


                    Row(
                        modifier = Modifier
                            .padding(16.dp)
                            .fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text (text="Grand total", fontWeight = FontWeight.Medium, fontSize = 18.sp)
                        Text(
                            text = "Rs. ${"%.2f".format(totalAmount)}",
                            color=Color.Black,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Medium,
                            fontSize = 18.sp

                        )
                    }
                    Button(
                        onClick = { navController.navigate("checkout/$totalAmount/1") },
                        modifier = Modifier.wrapContentWidth().height(50.dp)
                            .align(Alignment.CenterHorizontally),
                        colors = ButtonDefaults.buttonColors(containerColor = primaryGreen),
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        Text("Proceed to Checkout", fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
            }
        }

        if (isLoading) {

            Box(
                modifier = Modifier.fillMaxSize().background(Color.White.copy(alpha = 0.7f)),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = primaryGreen)
            }

        }
    }
}
@Composable
fun CartRowItem(
    product: CartItem,
    storeName: String,
    onDecrement: () -> Unit,
    onRemove: () -> Unit,
    onIncrement: () -> Unit
) {

    val subTotal = (product.unitPrice.toDoubleOrNull() ?: 0.0) * product.quantity

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(8.dp),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Row(modifier = Modifier.padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
            // Product Image
            AsyncImage(
                model = "${NetworkConstants.BASE_URL}/images/stock/${product.imageUrl.trim()}",
                contentDescription = product.productName,
                modifier = Modifier.size(70.dp).clip(RoundedCornerShape(8.dp))
            )

            // Name and Unit Price
            Column(modifier = Modifier.weight(1f).padding(horizontal = 12.dp)) {
                Text(text = product.productName, fontWeight = FontWeight.Medium, fontSize = 14.sp, color = Color.Black)
                Text(
                    text = product.variantName,
                    fontSize = 12.sp,
                    color = Color.Gray
                )
                Text(
                    text = storeName,
                    fontSize = 12.sp,
                    color = Color.Gray
                )
            }
            IconButton(
                onClick = { onRemove() },
                modifier = Modifier.size(24.dp) // Reduced size to fit column better
            ) {
                Icon(Icons.Default.Delete, contentDescription = "Remove", tint = Color.Red)
            }
            Spacer(modifier=Modifier.width(10.dp))
            // Column-wise controls
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                // Subtotal
                Text(
                    text = "Rs. ${"%.2f".format(subTotal)}",
                    fontWeight = FontWeight.Medium,
                    fontSize = 14.sp,
                    color = Color(0xFF2E7D32)
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.border(1.dp, Color.LightGray, RoundedCornerShape(4.dp))
                ) {
                    Text("-", modifier = Modifier.padding(horizontal = 10.dp, vertical = 2.dp).clickable { onDecrement() })
                    Text("${product.quantity}", fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 4.dp))
                    Text("+", modifier = Modifier.padding(horizontal = 10.dp, vertical = 2.dp).clickable { onIncrement() })
                }


            }
        }
    }
}