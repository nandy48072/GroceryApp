package com.sbstechnologies.groceryapp.user.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sbstechnologies.groceryapp.data.model.usermodel.Coupon
import com.sbstechnologies.groceryapp.repository.AuthRepository
import com.sbstechnologies.groceryapp.repository.UserPreferencesDataStore
import com.sbstechnologies.groceryapp.user.ui.theme.secondaryGreen
import com.sbstechnologies.groceryapp.viewmodel.AuthViewModel
import com.sbstechnologies.groceryapp.viewmodel.AuthViewModelFactory

@Composable
fun CouponScreen(
    authViewModel: AuthViewModel,
    onApplyCoupon: (Coupon) -> Unit,
    onNavigateNext: () -> Unit
) {
    val coupons by authViewModel.coupons.collectAsStateWithLifecycle()
    val couponStatus by authViewModel.couponStatus.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) { authViewModel.loadCoupons() }

    LaunchedEffect(couponStatus) {
        couponStatus?.let { response ->
            if (response.status) {
                // Success: Navigate to the next screen
                onNavigateNext()
            } else {
                // Error: Show the specific API error message via Snackbar
                // We use .showSnackbar which handles its own suspension
                snackbarHostState.showSnackbar(
                    message = response.message ?: "Invalid Coupon Code",
                    duration = SnackbarDuration.Short
                )
            }
            // Always clear the message to reset the state for the next interaction
            authViewModel.clearCouponMessage()
        }
    }
    Scaffold(snackbarHost = { SnackbarHost(snackbarHostState) }) { padding ->
        Surface(modifier = Modifier.fillMaxSize().padding(padding), color = Color(0xFFF5F5F5)) {
            // Using a single scrollable container
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Text("Apply Coupon", fontSize = 20.sp,
                    color=Color.Black,fontWeight = FontWeight.Medium, modifier = Modifier.padding(bottom = 16.dp))

                // REPLACED LazyColumn WITH A SIMPLE COLUMN ITERATION
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    coupons.forEach { coupon ->
                        CouponCard(coupon = coupon, onApply = { onApplyCoupon(coupon) })
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                TextButton(
                    onClick = onNavigateNext,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("CONTINUE WITHOUT COUPON", color = Color.Red)
                }

                // Add extra spacer to ensure bottom button isn't clipped
                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }
}
@Composable
fun CouponCard(coupon: Coupon, onApply: () -> Unit) {
    Card(
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header: Code and Icon
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(
                    text = coupon.couponCode,
                    color = secondaryGreen,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
                Text(
                    text = coupon.discountType,
                    fontSize = 12.sp,
                    color = Color.Gray
                )
            }

            Spacer(modifier = Modifier.height(4.dp))
            Text(coupon.couponName, fontSize = 14.sp, color = Color.DarkGray)
            Text("Min Order: ₹${coupon.minOrderAmount.toInt()}", fontSize = 12.sp, color = Color.Gray)

            HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp),color=Color.Gray)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Valid till: ${coupon.validTo.take(10)}", fontSize = 11.sp, color = Color.DarkGray)

                TextButton(
                    onClick = onApply,
                    colors = ButtonDefaults.textButtonColors(contentColor = secondaryGreen)
                ) {
                    Text("APPLY", fontWeight = FontWeight.Bold)
                }
            }
        }

    }
}



@Preview(showBackground = true)
@Composable
fun CouponScreenPreview() {

    val context = LocalContext.current
    val userPrefs = UserPreferencesDataStore(context)
    val repository = AuthRepository(userPrefs = userPrefs)
    val viewModel: AuthViewModel = viewModel(factory = AuthViewModelFactory(repository))


    MaterialTheme {
        CouponScreen(
            authViewModel = viewModel,
            onApplyCoupon = {},
            onNavigateNext = {}
        )
    }
}