package com.sbstechnologies.groceryapp.user.ui.screens


import android.util.Log
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.sbstechnologies.groceryapp.R
import com.sbstechnologies.groceryapp.repository.AuthRepository
import com.sbstechnologies.groceryapp.repository.UserPreferencesDataStore
import com.sbstechnologies.groceryapp.viewmodel.AuthViewModel
import com.sbstechnologies.groceryapp.viewmodel.LocationViewModel


@Composable
fun SplashScreen(
    navController: NavController,
    authViewModel: AuthViewModel,
    userPrefs: UserPreferencesDataStore
) {

    val isReady by authViewModel.isAppReady.collectAsStateWithLifecycle()
    val session by authViewModel.userSessionState.collectAsStateWithLifecycle()
    val userId = session?.userId?:0
    val userRole = session?.roleName ?: "CUSTOMER"

    // In SplashScreen.kt
    Log.d("SPLASH_DEBUG", "State: isReady=$isReady, currentRole=$userRole, session=${session?.userId}")

    LaunchedEffect(isReady, session) {
        if (!isReady) return@LaunchedEffect

        if (session == null) {
            Log.d("SPLASH_DEBUG", "No session found, navigating to login.")
            navController.navigate("login") {
                popUpTo("splash") { inclusive = true }
            }
        } else {

            Log.d("SPLASH_DEBUG", "Session found: UserID=${session?.userId}, RoleName=${session?.roleName}, RoleID=${session?.roleId}")

            val roleName = session?.roleName ?: "CUSTOMER"
            val roleId = session?.roleId ?: 0


            val destination = when {
                roleName.uppercase() == "DELIVERY PARTNER" ->"delivery_dashboard"
                roleName.uppercase() == "VENDOR" -> "vendor_dashboard"
                roleName.uppercase() == "ADMIN" ->"admin"
                else -> "user_dashboard"
            }

            Log.d("SPLASH_DEBUG", "Routing to: $destination based on RoleName: $roleName and RoleID: $roleId")

            navController.navigate(destination) {
                popUpTo("splash") { inclusive = true }
            }
        }
    }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White),
        contentAlignment = Alignment.Center
    ) {

        Image(
            painter = painterResource(id = R.drawable.app_image),
            contentDescription = "App Logo",
            modifier = Modifier.size(120.dp)
        )

    }
}

@Preview(showBackground = true)
@Composable
fun SplashScreenPreview()
{

    val navController = rememberNavController()
    val context = LocalContext.current
    val userPrefs = remember { UserPreferencesDataStore(context) }
    val repository = remember { AuthRepository(userPrefs = userPrefs) }
    val viewModel = remember { AuthViewModel(repository) }
    val locationViewModel: LocationViewModel = viewModel()
    SplashScreen(navController =navController, viewModel,userPrefs)

}