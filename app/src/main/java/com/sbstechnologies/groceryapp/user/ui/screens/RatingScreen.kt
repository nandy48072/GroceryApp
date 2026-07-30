package com.sbstechnologies.groceryapp.user.ui.screens


import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material3.* // Ensure you are using Material3
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import com.sbstechnologies.groceryapp.data.model.usermodel.OrderCartItem
import com.sbstechnologies.groceryapp.data.model.usermodel.OrderHistoryResponse
import com.sbstechnologies.groceryapp.data.model.usermodel.OrderRating
import com.sbstechnologies.groceryapp.data.model.usermodel.ProductRating
import com.sbstechnologies.groceryapp.data.model.usermodel.RatingRequest
import com.sbstechnologies.groceryapp.data.network.NetworkConstants
import com.sbstechnologies.groceryapp.user.ui.theme.secondaryGreen
import com.sbstechnologies.groceryapp.viewmodel.AuthViewModel
import com.sbstechnologies.groceryapp.viewmodel.RatingState
import kotlinx.coroutines.delay


@Composable
fun RatingScreen(
    order: OrderHistoryResponse,
    onSaveClick: (RatingRequest) -> Unit,
    authViewModel: AuthViewModel,
    navController: NavHostController
) {

    val session by authViewModel.userSessionState.collectAsStateWithLifecycle()

    val userId= session?.userId ?: 0

    val ratingState by authViewModel.ratingState.collectAsStateWithLifecycle()

    val isLoading = ratingState is RatingState.Loading

    LaunchedEffect(ratingState) {

        if (ratingState is RatingState.Success) {

            delay(2000)

            navController.navigate("home") {
                popUpTo(0) { inclusive = true }
            }

            authViewModel.resetRatingState()
        }
    }


    Scaffold(
        containerColor = Color.White
    ) { padding ->

        var orderRating by remember { mutableIntStateOf(0) }
        var orderComment by remember { mutableStateOf("") }
        val productRatings = remember { mutableStateMapOf<Int, Triple<Int, Int, String>>() }
        val storeIds = remember { mutableStateMapOf<Int, Int>() }

        if (ratingState is RatingState.Success) {

            Box(
                modifier = Modifier.fillMaxSize().background(Color.White),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = Color(0xFF2E7D32),
                        modifier = Modifier.size(64.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Review Submitted!", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Text("Thank you for your feedback.")
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(16.dp)
            ) {
                item {
                    Text("Overall Experience", fontSize = 16.sp, fontWeight = FontWeight.Medium)
                    Spacer(modifier = Modifier.height(16.dp))
//                    StarRatingBar(rating = orderRating) { orderRating = it }
//                    OutlinedTextField(
//                        value = orderComment,
//                        onValueChange = { orderComment = it },
//                        label = { Text("How was the delivery/service?") },
//                        modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
//                        colors = OutlinedTextFieldDefaults.colors(
//                            focusedTextColor = Color.Black,
//                            unfocusedTextColor = Color.Black,
//
//                            // Border colors
//                            focusedBorderColor = secondaryGreen,
//                            unfocusedBorderColor = Color.Gray,
//
//                            // Label colors (optional)
//                            focusedLabelColor = secondaryGreen,
//                            unfocusedLabelColor = Color.Gray
//                        )
//                    )
                    Spacer(modifier = Modifier.height(16.dp))
                }

                items(order.items ?: emptyList()) { item ->
                    storeIds[item.variantId] = item.storeId
                    ProductRatingItem(item = item) { rating, comment ->
                        productRatings[item.variantId] = Triple(item.productId, rating, comment)
                    }
                }

                item {
                    Box(
                        modifier = Modifier.fillMaxWidth().padding(top = 24.dp),
                        contentAlignment = Alignment.Center,

                        ) {
                        Button(
                            onClick = {
                                val request = RatingRequest(
                                    orderId = order.orderId,
                                    userId = userId,
                                    productRatings = productRatings.map { (pId, data) ->
                                        ProductRating(
                                            productId = pId,
                                            rating = data.first,
                                            comment = data.second.toString()
                                        )
                                    }
                                )
                                onSaveClick(request)
                            },
                            enabled = !isLoading,
                            modifier = Modifier.height(50.dp).padding(horizontal = 16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = secondaryGreen,
                                contentColor = Color.White),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            if (isLoading) {
                                CircularProgressIndicator(
                                    color = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                            } else {
                                Text("Submit Review")
                            }
                        }
                    }
                }
            }
        }
    }
}


@Composable
fun StarRatingBar(rating: Int, onRatingSelected: (Int) -> Unit) {
    Row {
        for (i in 1..5) {
            Icon(
                imageVector = if (i <= rating) Icons.Filled.Star else Icons.Outlined.Star,
                contentDescription = null,

                tint = if (i <= rating) Color(0xFF2E7D32) else Color.LightGray,
                modifier = Modifier
                    .size(40.dp) // Larger for better touch target
                    .clickable { onRatingSelected(i) }
            )
        }
    }
}

@Composable
fun ProductRatingItem(item: OrderCartItem, onRatingChanged: (Int, String) -> Unit) {
    var rating by remember { mutableIntStateOf(0) }
    var comment by remember { mutableStateOf("") }
    var showComment by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color(0xFFEEEEEE))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // 1. Product Image
                AsyncImage(
                    model = "${NetworkConstants.BASE_URL}images/stock/${item.imageUrl}",
                    contentDescription = null,
                    modifier = Modifier
                        .size(60.dp)
                        .clip(RoundedCornerShape(8.dp)),
                    contentScale = ContentScale.Crop
                )

                Spacer(modifier = Modifier.width(16.dp))

                StarRatingBar(rating = rating) { newRating ->
                    rating = newRating
                    showComment = true
                    onRatingChanged(rating, comment)
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ){
                Text(
                    text = item.productName,
                    modifier = Modifier
                        .weight(1f) // Ensures text takes available space
                        .padding(horizontal = 4.dp),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Normal,
                    maxLines = 2, // Allows name to wrap to second line instead of collapsing
                    overflow = TextOverflow.Ellipsis
                )
            }
            // 4. Comment Section - Aligned with the start of the image/text block
            if (showComment) {
                OutlinedTextField(
                    value = comment,
                    onValueChange = { comment = it; onRatingChanged(rating, comment) },
                    label = { Text("What did you think?") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.Black,
                        unfocusedTextColor = Color.Black,

                        // Border colors
                        focusedBorderColor = secondaryGreen,
                        unfocusedBorderColor = Color.Gray,

                        // Label colors (optional)
                        focusedLabelColor = secondaryGreen,
                        unfocusedLabelColor = Color.Gray
                    )
                )
            }
        }
    }
}
