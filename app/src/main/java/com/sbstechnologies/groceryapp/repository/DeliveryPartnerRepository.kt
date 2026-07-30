package com.sbstechnologies.groceryapp.repository

import android.util.Log
import com.sbstechnologies.groceryapp.data.model.deliverypartnermodel.AcceptOrderRequest
import com.sbstechnologies.groceryapp.data.model.deliverypartnermodel.DashboardData
import com.sbstechnologies.groceryapp.data.model.deliverypartnermodel.DashboardRequest
import com.sbstechnologies.groceryapp.data.model.deliverypartnermodel.EarningsData
import com.sbstechnologies.groceryapp.data.model.deliverypartnermodel.Order
import com.sbstechnologies.groceryapp.data.model.deliverypartnermodel.OrderStatusUpdateRequest
import com.sbstechnologies.groceryapp.data.model.deliverypartnermodel.OrdersRequest
import com.sbstechnologies.groceryapp.data.model.deliverypartnermodel.ProfileData
import com.sbstechnologies.groceryapp.data.model.deliverypartnermodel.StatusOptionsResponse
import com.sbstechnologies.groceryapp.data.model.deliverypartnermodel.StatusRequest
import com.sbstechnologies.groceryapp.data.model.deliverypartnermodel.StatusResponse
import com.sbstechnologies.groceryapp.data.model.deliverypartnermodel.ToggleOptionsRequest
import com.sbstechnologies.groceryapp.data.model.deliverypartnermodel.ToggleUpdateRequest
import com.sbstechnologies.groceryapp.data.network.DeliveryApiService
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody

class DeliveryPartnerRepository(private val apiService: DeliveryApiService) {

    suspend fun getProfile(userId: Int): ProfileData? {
        return try {
            val response = apiService.fetchProfile(userId)
            // Access the 'data' field inside the wrapper
            if (response.isSuccessful && response.body()?.status == true) {
                response.body()?.data
            } else {
                null
            }
        } catch (e: Exception) {
            null
        }
    }

    suspend fun updateProfileData(
        userId: Int,
        name: String?,
        vType: String?,
        vNum: String?,
        imagePart: MultipartBody.Part?
    ): Boolean {
        return try {
            val idPart = userId.toString().toRequestBody("text/plain".toMediaType())

            // Only convert to RequestBody if the value is not null
            val namePart = name?.toRequestBody("text/plain".toMediaType())
            val typePart = vType?.toRequestBody("text/plain".toMediaType())
            val numPart = vNum?.toRequestBody("text/plain".toMediaType())

            val response = apiService.updateProfile(idPart, namePart, typePart, numPart, imagePart)
            response.isSuccessful
        } catch (e: Exception) {
            false
        }
    }

    suspend fun getVehicleTypes(userId: Int): List<String> {
        return try {
            val response = apiService.fetchVehicleTypes(userId)

            Log.d("ProfileDebug", "Raw Response Body: ${response.body()}")
            Log.d("ProfileDebug", "Response Successful: ${response.isSuccessful}")

            if (response.isSuccessful && response.body()?.status == true) {
                response.body()?.data ?: emptyList()
            } else {
                emptyList()
            }
        } catch (e: Exception) {

            Log.e("ProfileDebug", "Exception: ${e.message}")
            emptyList()
        }
    }

    suspend fun fetchStatusOptions(userId: Int): List<String> {
        return try {
            val request = ToggleOptionsRequest(userId = userId)
            val response = apiService.getToggleOptions(request)

            Log.d("DeliveryRepo", "API response status: ${response.status}")

            // Use the response data directly
            val optionsList = response.options ?: emptyList()

            Log.d("DeliveryRepo", "Fetched options: $optionsList")

            optionsList // Return the list we just defined
        } catch (e: Exception) {
            Log.e("DeliveryRepo", "Parsing Error: ${e.message}")
            emptyList()
        }
    }
    suspend fun toggleStatus(userId: Int, newStatus: String): Boolean {
        Log.d("DeliveryRepo", "Toggling status to $newStatus for user: $userId")
        return try {
            val request = ToggleUpdateRequest(userId = userId, newStatus = newStatus)
            val response = apiService.toggleStatus(request)
            Log.d("DeliveryRepo", "Toggle success: ${response.status}")
            response.status
        } catch (e: Exception) {
            Log.e("DeliveryRepo", "Error toggling status: ${e.message}", e)
            false
        }
    }

    suspend fun fetchOrders(action: String, userId: Int): List<Order> {
        return try {
            // Here, 'action' is dynamic ("get_orders", "get_active_orders", etc.)
            val request = OrdersRequest(action = action, userId = userId)
            val response = apiService.getOrders(request)
            Log.e("Repository", "Error fetching orders for action: ${response.orders}")
            response.orders ?: emptyList()
        } catch (e: Exception) {
            Log.e("Repository", "Error fetching orders for action: $action", e)
            emptyList()
        }
    }

    // In DeliveryPartnerRepository.kt

    suspend fun acceptOrder(userId: Int, orderId: Int): StatusResponse {
        return try {
            // Create the specific request object
            val request = AcceptOrderRequest(
                orderId = orderId,
                userId = userId
            )

            // Execute the API call
            apiService.acceptOrder(request)
        } catch (e: Exception) {

            Log.e("DeliveryRepository", "Error accepting order ID $orderId for User $userId: ${e.message}", e)
            // Catch network exceptions and return a failure response
            StatusResponse(status = false, message = "Network Error: ${e.localizedMessage}")

        }
    }

    // 2. New function to fetch the status ENUM values
    suspend fun getStatusOptions(userId: Int): StatusOptionsResponse {
        val request = StatusRequest(
            action = "get_status_options",
            userId = userId
        )
        return try {
            apiService.getStatusOptions(request)
        } catch (e: Exception) {
            // Return empty list and status false on failure
            StatusOptionsResponse(status = false, options = emptyList())
        }
    }

    suspend fun updateOrderStatus(userId: Int, orderId: Int, newStatus: String): StatusResponse {
        val request = OrderStatusUpdateRequest(
            userId = userId,
            orderId = orderId,
            newStatus = newStatus
        )
        return try {
            apiService.updateOrderStatus(request)
        } catch (e: Exception) {
            StatusResponse(status = false, message = e.localizedMessage ?: "Unknown Error")
        }
    }

    suspend fun fetchEarnings(partnerId: Int): EarningsData? {
        return try {
            val request = StatusRequest(action = "get_earnings", userId = partnerId)
            val response = apiService.getEarnings(request)

            if (response.status) {
                response.data
            } else {
                null
            }
        } catch (e: Exception) {
            Log.e("Repository", "Error fetching earnings: ${e.message}")
            null
        }
    }

    suspend fun getDashboardData(userId: Int): DashboardData? {


        Log.e("dashboard data", "check  $userId")
        return try {

            val response = apiService.getDashboard(DashboardRequest(user_id = userId))

            if (response.isSuccessful && response.body()?.status == true) {

                Log.e("dashboard data", "API {$response}")

                response.body()?.data
            } else null

        } catch (e: Exception) {

            null
        }
    }


}