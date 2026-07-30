package com.sbstechnologies.groceryapp.navigation



import androidx.compose.runtime.*
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.sbstechnologies.groceryapp.admin.ui.screens.AdminMainScreen
import com.sbstechnologies.groceryapp.deliverypartner.ui.screens.DeliveryPartnerMainScreen
import com.sbstechnologies.groceryapp.repository.AdminRepository
import com.sbstechnologies.groceryapp.repository.DeliveryPartnerRepository
import com.sbstechnologies.groceryapp.repository.UserPreferencesDataStore
import com.sbstechnologies.groceryapp.repository.VendorRepository
import com.sbstechnologies.groceryapp.user.ui.screens.*
import com.sbstechnologies.groceryapp.vendor.ui.screens.VendorMainScreen
import com.sbstechnologies.groceryapp.viewmodel.AuthViewModel
import com.sbstechnologies.groceryapp.viewmodel.LocationViewModel


@Composable
fun AppNavigation(
    navController: NavHostController,
    userPrefs: UserPreferencesDataStore,
    authViewModel: AuthViewModel,
    locationViewModel: LocationViewModel,
    deliveryRepository: DeliveryPartnerRepository,
    vendorRepository: VendorRepository,
    adminRepository: AdminRepository,
) {

    NavHost(navController=navController,
        startDestination = "splash"
    )
    {
        composable("splash") {
           SplashScreen(
                navController,
                authViewModel,
               userPrefs
            )
        }

        composable("login")
        {
           LoginRegisterScreen(
                navController,
                authViewModel
            )
        }


        composable("otp/{mobile}") { backStackEntry ->
            val mobile = backStackEntry.arguments?.getString("mobile") ?: ""
                    OtpVerificationScreen(
                navController = navController,
                authViewModel = authViewModel,
                mobile = mobile
            )
        }
        composable("register/{mobile}") { backStackEntry ->
            val mobile = backStackEntry.arguments?.getString("mobile") ?: ""
            RegistrationScreen(
                navController = navController,
                authViewModel = authViewModel,
                mobileNumber = mobile
            )
        }


        composable("user_dashboard")
        {
            MainScreen(navController,authViewModel,userPrefs,locationViewModel)
        }


        composable("delivery_dashboard")
        {
            DeliveryPartnerMainScreen(navController,authViewModel,userPrefs,locationViewModel, deliveryRepository)
        }

        composable("vendor_dashboard")
        {
            VendorMainScreen(navController,authViewModel,userPrefs,locationViewModel, vendorRepository)
        }
        composable("admin"){
            AdminMainScreen(navController,authViewModel,
                adminRepository)
        }

        composable ("help_support")
        {

          HelpSupportScreen(
                navController
            )
        }
        composable ("app_info")
        {

        AppInfoScreen(
                navController
            )
        }

    }


}

