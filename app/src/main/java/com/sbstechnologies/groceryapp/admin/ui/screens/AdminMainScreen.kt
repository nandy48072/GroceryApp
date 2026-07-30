package com.sbstechnologies.groceryapp.admin.ui.screens


import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.sbstechnologies.groceryapp.navigation.adminGraph
import com.sbstechnologies.groceryapp.admin.ui.components.AdminBottomBar // Assuming you create this
import com.sbstechnologies.groceryapp.admin.ui.components.AdminTopAppBar
import com.sbstechnologies.groceryapp.repository.*
import com.sbstechnologies.groceryapp.viewmodel.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminMainScreen(
    rootNavController: NavHostController,
    authViewModel: AuthViewModel,
    adminRepository: AdminRepository // Ensure you have this repository
) {
    val adminNavController = rememberNavController()

    // Replace with your specific AdminViewModel
    val adminViewModel: AdminViewModel = viewModel(
        factory = AdminViewModelFactory(adminRepository)
    )

    val navBackStackEntry by adminNavController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val title = when (currentRoute) {
        "admin_dashboard" -> "Admin Dashboard"
        "user_management" -> "User Management"
        "store_approvals" -> "Store Approvals"
        "admin_settings" -> "Admin Settings"
        else -> "Admin Portal"
    }

    val hideTopBar =listOf("admin_dashboard","user_management","store_approvals","products")
    Scaffold(
        topBar = {
            if(currentRoute !in hideTopBar) {
                AdminTopAppBar(
                    title = title,
                    currentRoute = currentRoute

                )
            }
        },
        bottomBar = {
            AdminBottomBar(adminNavController)
        },
        contentWindowInsets = WindowInsets(0)
    ) { innerPadding ->
        NavHost(
            navController = adminNavController,
            startDestination = "admin_graph",
            modifier = Modifier.padding(innerPadding)
        ) {
            adminGraph(
                adminNavController,
                rootNavController,
                authViewModel,
                adminViewModel
            )
        }
    }
}