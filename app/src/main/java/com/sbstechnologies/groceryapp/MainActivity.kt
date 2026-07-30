package com.sbstechnologies.groceryapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.rememberNavController
import com.sbstechnologies.groceryapp.data.network.RetrofitClient
import com.sbstechnologies.groceryapp.navigation.AppNavigation
import com.sbstechnologies.groceryapp.repository.*
import com.sbstechnologies.groceryapp.user.ui.theme.GroceryAppTheme
import com.sbstechnologies.groceryapp.viewmodel.AuthViewModel
import com.sbstechnologies.groceryapp.viewmodel.AuthViewModelFactory
import com.sbstechnologies.groceryapp.viewmodel.LocationViewModel
import org.maplibre.android.MapLibre

class MainActivity : ComponentActivity() {


    private val adminRepository by lazy {
        AdminRepository(RetrofitClient.adminApi)
    }
    private val deliveryRepository by lazy {
        DeliveryPartnerRepository(RetrofitClient.deliveryApi)
    }

    private val vendorRepository by lazy {
        VendorRepository(RetrofitClient.vendorApi)
    }


    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)
        val userPrefs = UserPreferencesDataStore(this)
        val repository = AuthRepository(userPrefs = userPrefs)


        enableEdgeToEdge()

        setContent {

         GroceryAppTheme {
                val navController =
                    rememberNavController() // Fix for "Unresolved reference 'navController'"
                val locationViewModel: LocationViewModel = viewModel()

                val viewModel: AuthViewModel = viewModel(factory = AuthViewModelFactory(repository))

                AppNavigation(
                    navController = navController,
                    userPrefs = userPrefs,
                    authViewModel = viewModel,
                    locationViewModel = locationViewModel,
                    deliveryRepository,
                    vendorRepository,
                    adminRepository
                )

             MapLibre.getInstance(this)
            }
        }
    }
}
