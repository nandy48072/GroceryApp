package com.sbstechnologies.groceryapp.user.ui.screens


import android.util.Log
import androidx.activity.compose.BackHandler
import androidx.compose.runtime.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.sbstechnologies.groceryapp.user.ui.components.CheckoutProgressBar
import com.sbstechnologies.groceryapp.viewmodel.AuthViewModel


enum class CheckoutStep {

    Summary,
    Coupon,
    Payment,
    Success;

    fun previous(): CheckoutStep? {
        return when (this) {
            Payment -> Summary
            Summary -> Coupon
            Coupon -> null // Or go back to Address if you uncomment it
            else -> null
        }
    }
}

@Composable
fun CheckoutScreen(
    totalAmount: Double,
    navController: NavHostController,
    viewModel: AuthViewModel,
    userId: String
) {
    val userAddress by viewModel.selectedAddress.collectAsStateWithLifecycle()
    var currentStep by remember { mutableStateOf(CheckoutStep.Coupon) }

    // Observe cart and coupon states
    val cartWrappers by viewModel.cartWrappers.collectAsStateWithLifecycle()
    val appliedCoupon by viewModel.appliedCoupon.collectAsStateWithLifecycle()
    val couponStatus by viewModel.couponStatus.collectAsStateWithLifecycle()

    // Calculate dynamic values
    val discountValue = appliedCoupon?.discountAmount ?: 0.0
    val finalPayableAmount = totalAmount - discountValue

    BackHandler(enabled = true) {
        val prev = currentStep.previous()
        if (prev != null) currentStep = prev else navController.popBackStack()
    }

    // Single source of truth for coupon-based navigation
    LaunchedEffect(couponStatus) {
        couponStatus?.let { response ->
            if (response.status) {
                currentStep = CheckoutStep.Summary
                viewModel.clearCouponMessage()
            }
            // Error handling is now handled by the Snackbar in CouponScreen
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF4F6F8))
            .systemBarsPadding()
    ) {
        CheckoutProgressBar(currentStep = currentStep)

        Box(modifier = Modifier.weight(1f)) {
            when (currentStep) {
                CheckoutStep.Coupon -> {
                    CouponScreen(
                        authViewModel = viewModel,
                        onApplyCoupon = { coupon ->
                            // Just trigger the API call; let LaunchedEffect handle navigation
                            viewModel.validateCoupon(coupon.couponCode, totalAmount)
                        },
                        onNavigateNext = { currentStep = CheckoutStep.Summary }
                    )
                }

                CheckoutStep.Summary -> {
                    SummaryScreen(
                        userAddress = userAddress?.formattedAddress ?: "No address selected",
                        cartWrappers = cartWrappers,
                        onBack = { currentStep = CheckoutStep.Coupon },
                        onNext = { currentStep = CheckoutStep.Payment },
                        viewModel = viewModel
                    )
                }

                CheckoutStep.Payment -> {
                    PaymentScreen(

                        cartWrappers = cartWrappers,
                        onBack = { currentStep = CheckoutStep.Summary },
                        onOrderSuccess = {
                            Log.d("NAV_DEBUG", "onOrderSuccess triggered!")
                            // Navigate away from the entire checkout flow
                            navController.navigate("order_success") {
                                popUpTo("checkout_route") { inclusive = true }
                            }
                        },
                        viewModel = viewModel
                    )
                }

                CheckoutStep.Success -> {

//                    OrderSuccessScreen(
//                        viewModel = viewModel,
//                        navController = navController,
//                        onContinueShopping = {
//                            navController.navigate("home") {
//                                popUpTo(0) { inclusive = true }
//                            }
//                        }
//                    )

                }

            }
        }
    }
}
//@Preview(showBackground=true)
//@Composable
//fun CheckoutScreenPreview()
//{
//
//    val context = LocalContext.current
//    val navController = rememberNavController()
//    val locationViewModel: LocationViewModel = viewModel()
//    val userPrefs = UserPreferences(context)
//    val repository = AuthRepository(userPrefs = userPrefs)
//    val viewModel: AuthViewModel = viewModel(factory = AuthViewModelFactory(repository))
//    CheckoutScreen(0.0,navController,viewModel,"")
//}