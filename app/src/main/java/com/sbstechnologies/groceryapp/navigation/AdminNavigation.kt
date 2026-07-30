package com.sbstechnologies.groceryapp.navigation


import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.navigation
import com.sbstechnologies.groceryapp.admin.ui.screens.*
import com.sbstechnologies.groceryapp.user.ui.screens.ProfileScreen
import com.sbstechnologies.groceryapp.viewmodel.AdminViewModel
import com.sbstechnologies.groceryapp.viewmodel.AuthViewModel

fun NavGraphBuilder.adminGraph(
    adminNavController: NavController,
    rootNavController: NavController,
    authViewModel: AuthViewModel,
    adminViewModel: AdminViewModel
) {
    navigation(startDestination = "admin_dashboard", route = "admin_graph") {

        composable("admin_dashboard") {
            AdminDashboardScreen(adminViewModel,adminNavController,authViewModel,rootNavController)
        }

        composable("user_management") {
            UserManagementScreen(adminViewModel)
        }

        composable("products") {
            ProductsScreen({},adminNavController,adminViewModel)
        }

        composable("store_approvals") {

            ApprovalScreen(adminViewModel)
        }
    }
}