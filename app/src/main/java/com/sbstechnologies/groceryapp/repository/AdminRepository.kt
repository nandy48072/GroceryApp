package com.sbstechnologies.groceryapp.repository

import com.sbstechnologies.groceryapp.data.model.adminmodel.*
import com.sbstechnologies.groceryapp.data.model.vendormodel.DashboardData
import com.sbstechnologies.groceryapp.data.model.adminmodel.VendorApprovalRequest
import com.sbstechnologies.groceryapp.data.network.AdminApiService
import retrofit2.Response

// Define this request class


class AdminRepository(private val apiService: AdminApiService) {

    suspend fun getAllStores(): List<AdminStore> {
        return try {
            val request = AdminRequest(action = "get_all_stores")
            val response = apiService.getAllStores(request)
            if (response.status) response.data else emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }
    suspend fun getAdminDashboard(storeId: Int, range: String): DashboardData? {
        return try {
            val request = AdminDashboardRequest("dashboard", storeId, range)
            val response = apiService.getAdminDashboard(request)
            if (response.status) response.data else null
        } catch (e: Exception) { null }
    }

    suspend fun fetchAllUsers(): Result<List<UserDetails>> {
        return try {
            val response = apiService.getAllUsers()
            if (response.status) {
                Result.success(response.data)
            } else {
                Result.failure(Exception("Failed to fetch users"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }


    suspend fun fetchRoles(): Response<RoleResponse> {
        return apiService.getRoles("get_roles")
    }

    suspend fun updateUserRole(userId: Long, roleId: String): Response<GenericResponse> {
        return apiService.updateUserRole(userId = userId, roleId = roleId)
    }

    suspend fun fetchProducts(storeId: Int): List<Product> {
        val request = StoreRequest(storeId = storeId)
        val response = apiService.getStoreProducts(request)

        return if (response.status) {
            response.productList
        } else {
            emptyList()
        }
    }

    // In your AdminRepository.kt
    suspend fun fetchUnauthorizedItems(): Result<UnauthorizedResponse> {
        return try {
            val request = VendorApprovalRequest(action = "fetch_unauthorized")
            val response = apiService.fetchUnauthorizedItems(request)
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun approveItem(type: String, id: Int): Result<Boolean> {
        return try {
            val request = VendorApprovalRequest(
                action = "approve_item",
                itemType = type,
                itemId = id
            )
            apiService.approveItem(request)
            Result.success(true)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }


    // In AdminRepository.kt
    // AdminRepository.kt
    suspend fun searchProducts(query: String): List<SearchProduct> {
        return try {

            val response = apiService.searchProducts(SearchRequest(query = query))

            android.util.Log.e("AdminRepository", "{$response}")
            response.data ?: emptyList()
        } catch (e: retrofit2.HttpException) {
            // This stops the crash when you get a 404
            android.util.Log.e("AdminRepository", "Search failed: Server returned 404. Check your API URL.")
            emptyList()
        } catch (e: Exception) {
            android.util.Log.e("AdminRepository", "Search failed: ${e.message}")
            emptyList()
        }
    }

//    suspend fun updateProductStatus(productId: Int, newStatus: String): Boolean {
//        // Assuming your API returns a simple status: true/false
//        val response = apiService.updateProductStatus(productId, newStatus)
//        return response.status
//    }
}