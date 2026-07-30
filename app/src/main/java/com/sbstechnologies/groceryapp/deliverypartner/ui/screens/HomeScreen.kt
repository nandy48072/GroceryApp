package com.sbstechnologies.groceryapp.deliverypartner.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.sbstechnologies.groceryapp.viewmodel.AuthViewModel
import com.sbstechnologies.groceryapp.viewmodel.DeliveryProfileViewModel

@Composable
fun DeliveryHomeScreen(
    viewModel: DeliveryProfileViewModel,
    authViewModel: AuthViewModel,
    onNavigateToOrders: () -> Unit,
    deliveryNavController: NavHostController
) {
    // 1. Observe the profile state from your ViewModel
    val profile by viewModel.userProfile.collectAsStateWithLifecycle()
    val session by authViewModel.userSessionState.collectAsStateWithLifecycle()
    val userId = session?.userId ?: 0

    // 2. Fetch data when screen launches (Pattern: LaunchedEffect)
    LaunchedEffect(userId) {
        if (userId > 0) {
            viewModel.initializeDeliveryPartner(userId,)
            viewModel.loadProfile(userId)
        }
    }


    Box(modifier = Modifier.fillMaxSize()) {
        if (profile?.vehicleNumber == null) {

            CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
        } else {

            val status = profile?.onlineStatus ?: "OFFLINE"

            when (status) {
                "OFFLINE" -> GoOnlineScreen(
                    onSlideOnline = {
                    viewModel.updateStatus(userId, "ONLINE")
                },
                    authViewModel,
                    viewModel)

                "ONLINE", "BUSY" -> DashboardScreen(
                    viewModel = viewModel,
                    onNavigateToOrders = onNavigateToOrders,
                    authViewModel,
                    deliveryNavController
                )
            }
        }
    }
}