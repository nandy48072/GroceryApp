package com.sbstechnologies.groceryapp.user.ui.screens

import android.util.Log
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.sbstechnologies.groceryapp.R
import com.sbstechnologies.groceryapp.user.ui.theme.secondaryGreen
import com.sbstechnologies.groceryapp.viewmodel.AuthState
import com.sbstechnologies.groceryapp.viewmodel.AuthViewModel
import kotlinx.coroutines.delay


@Composable
fun RegistrationScreen(
    navController: NavHostController,
    authViewModel: AuthViewModel,
    mobileNumber: String // Renamed from 'mobile' to avoid conflict
) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }

    // 1. Observe the auth state from the ViewModel
    val authState by authViewModel.authState.observeAsState(initial = AuthState.Idle)
    val session by authViewModel.userSessionState.collectAsStateWithLifecycle()
    var errorMessage by remember { mutableStateOf<String?>(null) }
    // 2. Navigation Logic triggered by state change
    // Change this to observe both!
    LaunchedEffect(authState, session) {
        // Only proceed if we have a destination signal AND the session is loaded
        if (authState is AuthState.NavigateToDashboard && session != null) {

            val role = session?.roleName?.trim()?.uppercase() ?: "CUSTOMER"
            Log.d("REG_NAV", "Navigating. Determined Role: $role")

            val destination = when (role) {
                "DELIVERY PARTNER" -> "delivery_dashboard"
                "VENDOR" -> "vendor_dashboard"
                "ADMIN" -> "admin_dashboard"
                else -> "user_dashboard"
            }

            navController.navigate(destination) {
                popUpTo(0) { inclusive = true }
            }
            authViewModel.resetAuthState()
        }
    }
    // We use the parameter passed into the screen directly


    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(40.dp))

        Image(
            painter = painterResource(id = R.drawable.app_image),
            contentDescription = "App Logo",
            modifier = Modifier.size(100.dp).padding(top = 20.dp)
        )

        Text(
            text = "Create Account",
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            color = secondaryGreen
        )

        Spacer(modifier = Modifier.height(30.dp))

        // Name Field
        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Full Name") },
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = Color.Black,
                unfocusedTextColor = Color.Black,
                focusedBorderColor = secondaryGreen,
                focusedLabelColor = secondaryGreen
            )
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Email Field
        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Email Address") },
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = Color.Black,
                unfocusedTextColor = Color.Black,
                focusedBorderColor = secondaryGreen,
                focusedLabelColor = secondaryGreen
            ),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = mobileNumber,
            onValueChange = {  },
            label = { Text("Mobile Number") },
            prefix = { Text("+91 ") },
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = Color.DarkGray,
                unfocusedTextColor = Color.DarkGray,
                focusedBorderColor = secondaryGreen,
                focusedLabelColor = secondaryGreen
            ),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone)
        )
        if (errorMessage != null) {
            Text(
                text = errorMessage!!,
                color = Color.Red,
                fontSize = 12.sp,
                modifier = Modifier.padding(bottom = 8.dp)
            )
        }

        Spacer(modifier = Modifier.height(32.dp))

        Button(
            onClick = {

                errorMessage = null
                Log.d("REG_DEBUG", "Register clicked! Name: $name, Mobile: $mobileNumber")
                val isEmailValid = email.isNotBlank() && email.endsWith("@gmail.com", ignoreCase = true)

                errorMessage = null

                     // 2. Update the state based on validation
                when {
                    name.isBlank() -> {
                        errorMessage = "Please enter your full name"
                    }
                    !isEmailValid -> {
                        errorMessage = "Please enter a valid @gmail.com address"
                    }
                    else -> {
                        Log.d("REG_DEBUG", "Register clicked! Validating...")
                        authViewModel.registerUser(
                            fullName = name.trim(),
                            mobile = mobileNumber,
                            email = email.trim(),
                            deviceName = android.os.Build.MODEL
                        )
                    }
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(55.dp),
            colors = ButtonDefaults.buttonColors(containerColor = secondaryGreen,
                contentColor=Color.White),
            shape = MaterialTheme.shapes.medium
        ) {
            Text("CompleteRegistration", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}
