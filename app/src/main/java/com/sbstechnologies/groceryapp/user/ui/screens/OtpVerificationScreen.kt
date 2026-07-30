package com.sbstechnologies.groceryapp.user.ui.screens

import android.util.Log
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.sbstechnologies.groceryapp.user.ui.theme.primaryGreen
import com.sbstechnologies.groceryapp.user.ui.theme.secondaryGreen
import com.sbstechnologies.groceryapp.repository.AuthRepository
import com.sbstechnologies.groceryapp.repository.UserPreferencesDataStore
import com.sbstechnologies.groceryapp.utils.DeviceUtils
import com.sbstechnologies.groceryapp.viewmodel.AuthState
import com.sbstechnologies.groceryapp.viewmodel.AuthViewModel
import kotlinx.coroutines.delay

@Composable
fun OtpVerificationScreen(
    navController: NavHostController,
    authViewModel: AuthViewModel,
    mobile: String
) {

    val authState by authViewModel.authState.observeAsState(initial = null)

    var otp by remember { mutableStateOf("") }
    val context = LocalContext.current
    val deviceName= DeviceUtils.getDeviceName()

    val keyboardController = LocalSoftwareKeyboardController.current

    // Ensure you have collected the session state at the top of your composable:
    val session by authViewModel.userSessionState.collectAsStateWithLifecycle()

    LaunchedEffect(authState) {
        Log.d("AUTH_NAVIGATION", "State changed to: $authState")

        // DEBUG: Check what is currently in your session store
        Log.d("AUTH_DEBUG", "Current Session Object: $session")
        Log.d("AUTH_DEBUG", "Current Session Role: ${session?.roleName}")

        delay(1000)
        when (val state = authState) {
            is AuthState.NavigateToDashboard -> {
                // Check the role being used for the logic
                val role = session?.roleName ?: "CUSTOMER"
                Log.d("AUTH_DEBUG", "Decision Logic - Role determined as: $role")

                val destination = when (role.trim().uppercase()) { // Added trim()
                    "ADMIN" -> "admin" // Ensure this matches your route
                    "DELIVERY PARTNER" -> "delivery_dashboard"
                    "VENDOR" -> "vendor_dashboard"
                    else -> "user_dashboard"
                }

                Log.d("AUTH_NAVIGATION", "Routing to $destination for Role: $role")

                navController.navigate(destination) {
                    popUpTo(0) { inclusive = true }
                    launchSingleTop = true
                }
                authViewModel.resetAuthState()
            }

            is AuthState.NavigateToRegistration -> {

                Log.d("AUTH_NAVIGATION", "Navigating to registration screen")

                navController.navigate("register/$mobile") {
                    popUpTo("login") { inclusive = true }
                }
                authViewModel.resetAuthState()
            }

            is AuthState.Error -> {
                Log.e("AUTH_NAVIGATION", "Auth Error: ${state.message}")
                android.widget.Toast.makeText(context, state.message, android.widget.Toast.LENGTH_SHORT).show()
                authViewModel.resetAuthState()
            }

            else -> {
                Log.d("AUTH_NAVIGATION", "Current state is: $authState")
            }
        }
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(26.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = "OTP Verification", style = MaterialTheme.typography.titleLarge)
        Spacer(modifier = Modifier.height(30.dp))

        Text(
            text = "DEBUG OTP: ${authViewModel.generatedOtp ?: "N/A"}",
            color = Color.Red,
            style = MaterialTheme.typography.bodyMedium
        )


        OutlinedTextField(
            value = otp,
            onValueChange = { if (it.length <= 6) otp = it },
            label = { Text("Enter 6-Digit OTP") },
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = Color.Black,
                unfocusedTextColor = Color.Black,
                focusedBorderColor = secondaryGreen,
                focusedLabelColor = secondaryGreen
            )
        )

        Spacer(modifier = Modifier.height(50.dp))

        Button(
            onClick = {

                keyboardController?.hide()
                authViewModel.verifyUserOtp(mobile, otp.toIntOrNull() ?: 0,deviceName)
            },
            enabled = otp.length == 6 && authState !is AuthState.Loading,
            modifier = Modifier.height(50.dp),
            colors = ButtonDefaults.buttonColors(containerColor = primaryGreen, contentColor = Color.White)
        ) {
            if (authState is AuthState.Loading) {
                CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
            } else {
                Text("Verify & Continue")
            }
        }

        if (authState is AuthState.Error) {
            val errorMessage = (authState as AuthState.Error).message
            Text(errorMessage, color = Color.Red, modifier = Modifier.padding(top = 10.dp))
        }
    }
}
@Preview(showBackground = true)
@Composable
fun OtpScreenPreview() {

    val navController = rememberNavController()
    val context = LocalContext.current
    val userPrefs = remember { UserPreferencesDataStore(context) }
    val repository = remember { AuthRepository(userPrefs = userPrefs) }
    val viewModel = remember { AuthViewModel(repository) }

    OtpVerificationScreen(navController, viewModel,"")
}