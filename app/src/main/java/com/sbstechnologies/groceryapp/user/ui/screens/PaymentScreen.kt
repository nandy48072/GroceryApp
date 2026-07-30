    package com.sbstechnologies.groceryapp.user.ui.screens

    import android.widget.Toast
    import androidx.compose.foundation.clickable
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
    import androidx.compose.ui.unit.dp
    import androidx.compose.ui.unit.sp
    import androidx.lifecycle.compose.collectAsStateWithLifecycle
    import coil.compose.AsyncImage
    import com.sbstechnologies.groceryapp.data.model.usermodel.CartWrapper
    import com.sbstechnologies.groceryapp.data.model.usermodel.OrderRequest
    import com.sbstechnologies.groceryapp.data.network.NetworkConstants
    import com.sbstechnologies.groceryapp.user.ui.theme.secondaryGreen
    import com.sbstechnologies.groceryapp.viewmodel.AuthViewModel
    import kotlinx.coroutines.launch

    @Composable
    fun PaymentScreen(
        viewModel: AuthViewModel,
        onOrderSuccess: () -> Unit,
        cartWrappers: List<CartWrapper>,
        onBack: () -> Unit
    ) {
        val context = LocalContext.current
        val scope = rememberCoroutineScope()

        // UI States
        var selectedOption by remember { mutableStateOf<String?>("COD") }
        val paymentOptions by viewModel.paymentOptions.collectAsStateWithLifecycle()
        val isLoading by viewModel.isPaymentLoading.collectAsStateWithLifecycle()

        // Data States
        val session by viewModel.userSessionState.collectAsStateWithLifecycle()
        val cartResponse by viewModel.cartResponseState.collectAsStateWithLifecycle()
        val selectedAddress by viewModel.selectedAddress.collectAsStateWithLifecycle()
        val appliedCoupon by viewModel.appliedCoupon.collectAsStateWithLifecycle()

        val userId = session?.userId ?: 0
        val cartData = cartResponse?.data?.firstOrNull()?.cartData

        if (isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            Scaffold(
                containerColor = Color(0xFFF9F9F9),
                bottomBar = {
                    Button(
                        onClick = {
                            // NEW: Simplified Request (No client-side math)
                            val orderRequest = OrderRequest(
                                userId = userId,
                                cartId = cartData?.cartId ?: 0,
                                addressId = selectedAddress?.addressId ?: 0,
                                paymentMethod = selectedOption ?: "COD",
                                paymentStatus = if (selectedOption == "COD") "PENDING" else "PAID",
                                transactionId = if (selectedOption == "COD") "N/A" else "TXN_TEMP",
                                couponDetails = appliedCoupon
                            )

                            scope.launch {
                                viewModel.placeOrder(orderRequest, userId.toString()) { success ->
                                    if (success) {
                                        onOrderSuccess()
                                    } else {
                                        Toast.makeText(context, "Order failed", Toast.LENGTH_SHORT).show()
                                    }
                                }
                            }
                        },
                        enabled = selectedOption != null,
                        modifier = Modifier.fillMaxWidth().padding(16.dp).height(50.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = secondaryGreen),
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        Text("Place Order", color = Color.White)
                    }
                }
            ) { padding ->
                Column(modifier = Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(16.dp)) {
                    Text("Select Payment Method", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(16.dp))

                    paymentOptions.forEach { gateway ->
                        PaymentOptionItem(
                            name = gateway.name,
                            iconUrl = gateway.iconUrl,
                            isSelected = selectedOption == gateway.shortName,
                            onClick = { selectedOption = gateway.shortName }
                        )
                    }
                }
            }
        }
    }

    @Composable
    fun PaymentOptionItem(name: String, iconUrl: String, isSelected: Boolean, onClick: () -> Unit) {
        Row(
            modifier = Modifier.fillMaxWidth().clickable { onClick() }.padding(vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = "${NetworkConstants.BASE_URL}images/money/$iconUrl",
                contentDescription = null,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(16.dp))
            Text(name, modifier = Modifier.weight(1f))
            RadioButton(selected = isSelected, onClick = onClick)
        }
    }