package com.sbstechnologies.groceryapp.user.ui.screens

import android.util.Log
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.sbstechnologies.groceryapp.data.model.usermodel.CartWrapper
import com.sbstechnologies.groceryapp.data.network.NetworkConstants
import com.sbstechnologies.groceryapp.user.ui.theme.secondaryGreen
import com.sbstechnologies.groceryapp.viewmodel.AuthViewModel


@Composable
fun SummaryScreen(
    userAddress: String,
    cartWrappers: List<CartWrapper>,
    onBack: () -> Unit,
    onNext: () -> Unit,
    viewModel: AuthViewModel
) {

    LaunchedEffect(cartWrappers) {
        cartWrappers.forEachIndexed { index, wrapper ->
            Log.d("CART_DATA", "CartWrapper #$index: $wrapper")
            // If you have a toString() method in your models, the line above is enough.
            // If not, log specific fields:
            Log.d("CART_DATA", "Subtotal: ${wrapper.cartData.subtotal}")
            Log.d("CART_DATA", "Items Count: ${wrapper.items.size}")
        }
    }
    val allItems = cartWrappers.flatMap { it.items }


    // Extracting raw values directly from the API response objects
    val firstCart = cartWrappers.firstOrNull()?.cartData
    val subtotal = cartWrappers.sumOf { it.cartData.subtotal }
    val itemTotal = firstCart?.itemTotalWithoutDiscount ?:0.0
    val taxAmount = firstCart?.taxAmount ?: 0.0
    val deliveryCharge = if ((firstCart?.itemTotalWithoutDiscount ?: 0.0) >= 200.0) 0.00 else 20.00
    val totalItemDiscount = cartWrappers.sumOf { it.cartData.discountAmount }


    // Observe Coupon from ViewModel
    val appliedCoupon = viewModel.appliedCoupon.collectAsStateWithLifecycle().value
    val appliedDiscount = appliedCoupon?.discountAmount ?: 0.0
    val isCouponValid = appliedCoupon != null

    // Final Calculation: (Subtotal - ItemDiscounts - CouponDiscount) + Tax + Delivery
    val finalPayableAmount = (itemTotal - totalItemDiscount - appliedDiscount) + taxAmount + deliveryCharge

    androidx.activity.compose.BackHandler { onBack() }

    Scaffold(containerColor = Color(0xFFF9F9F9)) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
            contentPadding = PaddingValues(bottom = 80.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, Color.LightGray.copy(alpha = 0.2f)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text("DELIVERY ADDRESS", fontWeight = FontWeight.Bold, color = Color.Gray, fontSize = 11.sp)
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 8.dp)) {
                            Text(userAddress, fontSize = 14.sp, modifier = Modifier.weight(1f))
                            TextButton(onClick = {}) { Text("CHANGE", color = secondaryGreen, fontWeight = FontWeight.Bold, fontSize = 12.sp) }
                        }

                        HorizontalDivider(modifier = Modifier.padding(vertical = 16.dp))

                        Text("ORDERS SUMMARY", fontWeight = FontWeight.Bold, color = Color.Gray, fontSize = 11.sp)
                        Spacer(modifier = Modifier.height(12.dp))

                        allItems.forEach { item ->
                            Column {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    AsyncImage(
                                        model = "${NetworkConstants.BASE_URL}images/stock/${item.imageUrl}",
                                        contentDescription = null,
                                        modifier = Modifier.size(36.dp),
                                        contentScale = ContentScale.Fit
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text(
                                        item.productName,
                                        fontSize = 14.sp,
                                        modifier = Modifier.weight(1f)
                                    )

                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text(
                                        "Rs. ${"%.2f".format(item.priceAsDouble)}",
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 14.sp
                                    )
                                }
                                Text(
                                    "Qty: ${item.quantity}",
                                    fontSize = 12.sp,
                                    color = Color.DarkGray
                                )


                            }
                        }

                        HorizontalDivider(modifier = Modifier.padding(vertical = 16.dp))

                        Text("BILL DETAILS", fontWeight = FontWeight.Bold, color = Color.Gray, fontSize = 11.sp, modifier = Modifier.padding(bottom = 8.dp))

                        PriceRow("Item Total", "Rs. ${"%.2f".format(itemTotal)}")
                        PriceRow("Discount Amount", "-Rs. ${"%.2f".format(totalItemDiscount)}", color = secondaryGreen)

                        if (isCouponValid) {
                            PriceRow("Coupon Discount", "-Rs. ${"%.2f".format(appliedDiscount)}", color = secondaryGreen)
                        }

                        PriceRow("Taxes & Charges", "Rs. ${"%.2f".format(taxAmount)}")
                        PriceRow("Delivery Fee", if (deliveryCharge > 0) "Rs. ${"%.2f".format(deliveryCharge)}" else "FREE", color = if (deliveryCharge > 0) Color.Black else secondaryGreen)

                        HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), thickness = 1.5.dp)

                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Grand Total", fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                            Text("Rs. ${"%.2f".format(finalPayableAmount)}", fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                        }
                    }
                }
            }

            item {
                Button(
                    onClick = { onNext() },
                    modifier = Modifier.fillMaxWidth().height(50.dp).padding(top = 16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = secondaryGreen),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Text("Choose Payment", fontWeight = FontWeight.SemiBold, color = Color.White)
                }
            }
        }
    }
}
@Composable
fun PriceRow(label: String, value: String, color: Color = Color.Black, isBold: Boolean = false) {
    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, fontWeight = if (isBold) FontWeight.Bold else FontWeight.Normal, fontSize = 14.sp)
        Text(value, color = color, fontWeight = if (isBold) FontWeight.Bold else FontWeight.Normal, fontSize = 14.sp)
    }
}



//package com.sbstechnologies.groceryapp.ui.screens
//
//import androidx.compose.foundation.BorderStroke
//import androidx.compose.foundation.layout.*
//import androidx.compose.foundation.lazy.LazyColumn
//import androidx.compose.foundation.shape.RoundedCornerShape
//import androidx.compose.material3.*
//import androidx.compose.runtime.*
//import androidx.compose.ui.Alignment
//import androidx.compose.ui.Modifier
//import androidx.compose.ui.graphics.Color
//import androidx.compose.ui.layout.ContentScale
//import androidx.compose.ui.text.font.FontWeight
//import androidx.compose.ui.unit.dp
//import androidx.compose.ui.unit.sp
//import androidx.lifecycle.compose.collectAsStateWithLifecycle
//import coil.compose.AsyncImage
//import com.sbstechnologies.groceryapp.data.model.usermodel.CartWrapper
//import com.sbstechnologies.groceryapp.ui.theme.secondaryGreen
//import com.sbstechnologies.groceryapp.viewmodel.AuthViewModel
//
//@Composable
//fun SummaryScreen(
//    userAddress: String,
//    cartWrappers: List<CartWrapper>,
//    totalAmount: Double,
//    onBack: () -> Unit,
//    onNext: () -> Unit,
//    viewModel: AuthViewModel,
//    discountValue: Double,
//    finalPayableAmount: Double
//) {
//    val allItems = cartWrappers.flatMap { it.items }
//    val firstCart = cartWrappers.firstOrNull()
//    val taxAmount = firstCart?.cartData?.taxAmount ?: 0.0
//    // Observe the applied coupon state from ViewModel
//    val appliedCoupon by viewModel.appliedCoupon.collectAsStateWithLifecycle()
//    val isCouponValid = appliedCoupon != null
//    val appliedDiscount = appliedCoupon?.discountAmount ?: 0.0
//    val totalOriginalPrice = allItems.sumOf { it.unitPrice.toDouble() * it.quantity }
//    val totalItemDiscount = allItems.sumOf { it.discount.toDouble() * it.quantity }
//
//    val deliveryCharge = if (totalAmount < 300) 40.0 else 0.0
//    val calculatedFinalAmount = (totalAmount + taxAmount + deliveryCharge) - appliedDiscount
//
//    androidx.activity.compose.BackHandler { onBack() }
//
//    Scaffold(containerColor = Color(0xFFF9F9F9)) { padding ->
//        LazyColumn(
//            modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
//            contentPadding = PaddingValues(bottom = 80.dp),
//            verticalArrangement = Arrangement.spacedBy(16.dp)
//        ) {
//            item {
//                Card(
//                    shape = RoundedCornerShape(16.dp),
//                    colors = CardDefaults.cardColors(containerColor = Color.White),
//                    border = BorderStroke(1.dp, Color.LightGray.copy(alpha = 0.2f)),
//                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
//                ) {
//                    Column(modifier = Modifier.padding(20.dp)) {
//                        Text("DELIVERY ADDRESS", fontWeight = FontWeight.Bold, color = Color.Gray, fontSize = 11.sp)
//                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 8.dp)) {
//                            Text(userAddress, fontSize = 14.sp, modifier = Modifier.weight(1f))
//                            TextButton(onClick = {}) { Text("CHANGE", color = secondaryGreen, fontWeight = FontWeight.Bold, fontSize = 12.sp) }
//                        }
//
//                        HorizontalDivider(modifier = Modifier.padding(vertical = 16.dp))
//
//                        Text("ORDERS SUMMARY", fontWeight = FontWeight.Bold, color = Color.Gray, fontSize = 11.sp)
//                        Spacer(modifier = Modifier.height(12.dp))
//
//                        allItems.forEach { item ->
//                            Row(modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
//                                AsyncImage(
//                                    model = "http://10.207.189.99/quick_commerce/images/stock/${item.imageUrl}",
//                                    contentDescription = null,
//                                    modifier = Modifier.size(36.dp),
//                                    contentScale = ContentScale.Fit
//                                )
//                                Spacer(modifier = Modifier.width(12.dp))
//                                Text(item.productName, fontSize = 14.sp, modifier = Modifier.weight(1f))
//                                Text("Rs. ${item.unitPrice.toDouble().toInt()}", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
//                            }
//                        }
//
//                        HorizontalDivider(modifier = Modifier.padding(vertical = 16.dp))
//
//                        Text("BILL DETAILS", fontWeight = FontWeight.Bold, color = Color.Gray, fontSize = 11.sp, modifier = Modifier.padding(bottom = 8.dp))
//                        PriceRow("Item Total", "Rs.${"%.2f".format()}")
//
//                        if (isCouponValid) {
//                            PriceRow("Coupon Discount", "-Rs. ${"%.2f".format(appliedDiscount)}", color = secondaryGreen)
//                        } else {
//                            PriceRow("Coupon Discount", "Rs. 0.0")
//                        }
//
//                        PriceRow("Taxes & Charges", "Rs. $taxAmount")
//                        PriceRow("Delivery Fee", if (totalAmount < 300) "Rs. $deliveryCharge" else "FREE", color = if (deliveryCharge > 0) Color.Black else secondaryGreen)
//
//                        HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), thickness = 1.5.dp)
//
//                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
//                            Text("Grand Total", fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
//                            Text("Rs. ${"%.2f".format(calculatedFinalAmount)}", fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
//                        }
//                    }
//                }
//            }
//
//            item {
//                Button(
//                    onClick = { onNext() },
//                    modifier = Modifier.fillMaxWidth().height(50.dp).padding(top = 16.dp),
//                    colors = ButtonDefaults.buttonColors(containerColor = secondaryGreen),
//                    shape = RoundedCornerShape(20.dp)
//                ) {
//                    Text("Choose Payment", fontWeight = FontWeight.SemiBold, color = Color.White)
//                }
//            }
//        }
//    }
//}
//
//@Composable
//fun PriceRow(label: String, value: String, color: Color = Color.Black, isBold: Boolean = false) {
//    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
//        Text(label, fontWeight = if (isBold) FontWeight.Bold else FontWeight.Normal, fontSize = 14.sp)
//        Text(value, color = color, fontWeight = if (isBold) FontWeight.Bold else FontWeight.Normal, fontSize = 14.sp)
//    }
//}
//
//
////package com.sbstechnologies.groceryapp.ui.screens
////
////import androidx.compose.foundation.BorderStroke
////import androidx.compose.foundation.layout.*
////import androidx.compose.foundation.lazy.LazyColumn
////import androidx.compose.foundation.shape.RoundedCornerShape
////import androidx.compose.material3.*
////import androidx.compose.runtime.*
////import androidx.compose.ui.Alignment
////import androidx.compose.ui.Modifier
////import androidx.compose.ui.graphics.Color
////import androidx.compose.ui.layout.ContentScale
////import androidx.compose.ui.text.font.FontWeight
////import androidx.compose.ui.unit.dp
////import androidx.compose.ui.unit.sp
////import androidx.lifecycle.compose.collectAsStateWithLifecycle
////import coil.compose.AsyncImage
////import com.sbstechnologies.groceryapp.data.model.usermodel.CartWrapper
////import com.sbstechnologies.groceryapp.ui.theme.secondaryGreen
////import com.sbstechnologies.groceryapp.viewmodel.AuthViewModel
////
////@Composable
////fun SummaryScreen(
////    userAddress: String,
////    cartWrappers: List<CartWrapper>,
////    totalAmount: Double,
////    discountValue: Double,
////    onBack: () -> Unit,
////    onNext: () -> Unit,
////    viewModel: AuthViewModel,
////    finalPayableAmount: Double
////) {
////    val allItems = cartWrappers.flatMap { it.items }
////    val firstCart = cartWrappers.firstOrNull()
////    val taxAmount = firstCart?.cartData?.taxAmount ?: 0.0
////    val deliveryCharge = firstCart?.cartData?.deliveryCharge ?: 0.0
////
////    // Only observe the applied coupon state, not the validation status
////    val appliedCoupon by viewModel.appliedCoupon.collectAsStateWithLifecycle()
////    val isCouponValid = appliedCoupon != null
////    val appliedDiscount = appliedCoupon?.discountAmount ?: 0.0
////
////    val finalPayableAmount = (totalAmount + taxAmount + deliveryCharge) - appliedDiscount
////
////    androidx.activity.compose.BackHandler { onBack() }
////
////    Scaffold(containerColor = Color(0xFFF9F9F9)) { padding ->
////        LazyColumn(
////            modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
////            contentPadding = PaddingValues(bottom = 80.dp),
////            verticalArrangement = Arrangement.spacedBy(16.dp)
////        ) {
////            item {
////                Card(
////                    shape = RoundedCornerShape(16.dp),
////                    colors = CardDefaults.cardColors(containerColor = Color.White),
////                    border = BorderStroke(1.dp, Color.LightGray.copy(alpha = 0.2f)),
////                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
////                ) {
////                    Column(modifier = Modifier.padding(20.dp)) {
////                        Text("DELIVERY ADDRESS", fontWeight = FontWeight.Bold, color = Color.Gray, fontSize = 11.sp)
////                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 8.dp)) {
////                            Text(userAddress, fontSize = 14.sp, modifier = Modifier.weight(1f))
////                            TextButton(onClick = {}) { Text("CHANGE", color = secondaryGreen, fontWeight = FontWeight.Bold, fontSize = 12.sp) }
////                        }
////
////                        HorizontalDivider(modifier = Modifier.padding(vertical = 16.dp))
////
////                        Text("ORDERS SUMMARY", fontWeight = FontWeight.Bold, color = Color.Gray, fontSize = 11.sp)
////                        Spacer(modifier = Modifier.height(12.dp))
////
////                        allItems.forEach { item ->
////                            Row(modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
////                                AsyncImage(
////                                    model = "http://10.207.189.99/quick_commerce/images/stock/${item.imageUrl}",
////                                    contentDescription = null,
////                                    modifier = Modifier.size(36.dp),
////                                    contentScale = ContentScale.Fit
////                                )
////                                Spacer(modifier = Modifier.width(12.dp))
////                                Text(item.productName, fontSize = 14.sp, modifier = Modifier.weight(1f))
////                                Text("Rs. ${item.finalPrice.toDouble().toInt()}", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
////                            }
////                        }
////
////                        HorizontalDivider(modifier = Modifier.padding(vertical = 16.dp))
////
////                        // BILL DETAILS Section
////                        Text("BILL DETAILS", fontWeight = FontWeight.Bold, color = Color.Gray, fontSize = 11.sp, modifier = Modifier.padding(bottom = 8.dp))
////                        PriceRow("Item Total", "Rs. $totalAmount")
////
////                        // Show discount only if valid
////                        if (isCouponValid) {
////                            PriceRow("Coupon Discount", "-Rs. $appliedDiscount", color = secondaryGreen)
////                        } else {
////                            PriceRow("Coupon Discount", "Rs. 0.0")
////                        }
////
////                        PriceRow("Taxes & Charges", "Rs. $taxAmount")
////                        PriceRow("Delivery Fee", if (deliveryCharge > 0) "Rs. $deliveryCharge" else "FREE", color = if (deliveryCharge > 0) Color.Black else secondaryGreen)
////
////                        HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), thickness = 1.5.dp)
////
////                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
////                            Text("Grand Total", fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
////                            Text("Rs. ${"%.2f".format(finalPayableAmount)}", fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
////                        }
////                    }
////                }
////            }
////
////            item {
////                Button(
////                    onClick = { onNext() },
////                    modifier = Modifier.fillMaxWidth(0.8f).height(50.dp).padding(top = 16.dp).
////                    fillParentMaxWidth(0.8f),
////                    colors = ButtonDefaults.buttonColors(containerColor = secondaryGreen),
////                    shape = RoundedCornerShape(20.dp)
////                ) {
////                    Text("Choose Payment", fontWeight = FontWeight.SemiBold, color = Color.White)
////                }
////            }
////        }
////    }
////}
////
////@Composable
////fun PriceRow(label: String, value: String, color: Color = Color.Black, isBold: Boolean = false) {
////    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
////        Text(label, fontWeight = if (isBold) FontWeight.Bold else FontWeight.Normal, fontSize = 14.sp)
////        Text(value, color = color, fontWeight = if (isBold) FontWeight.Bold else FontWeight.Normal, fontSize = 14.sp)
////    }
////}