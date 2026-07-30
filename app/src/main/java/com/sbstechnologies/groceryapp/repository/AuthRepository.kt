package com.sbstechnologies.groceryapp.repository


import android.util.Log
import com.google.gson.Gson
import com.sbstechnologies.groceryapp.data.model.usermodel.AddToCartRequest
import com.sbstechnologies.groceryapp.data.model.usermodel.Address
import com.sbstechnologies.groceryapp.data.model.usermodel.AddressActionRequest
import com.sbstechnologies.groceryapp.data.model.usermodel.AuthUserResponse
import com.sbstechnologies.groceryapp.data.model.usermodel.CartItemRequest
import com.sbstechnologies.groceryapp.data.model.usermodel.CartResponse
import com.sbstechnologies.groceryapp.data.model.usermodel.Category
import com.sbstechnologies.groceryapp.data.model.usermodel.Coupon
import com.sbstechnologies.groceryapp.data.model.usermodel.CouponRequest
import com.sbstechnologies.groceryapp.data.model.usermodel.CouponValidationRequest
import com.sbstechnologies.groceryapp.data.model.usermodel.CouponValidationResponse
import com.sbstechnologies.groceryapp.data.model.usermodel.DeleteAddressRequest
import com.sbstechnologies.groceryapp.data.model.usermodel.LocationRequest
import com.sbstechnologies.groceryapp.data.model.usermodel.LogoutRequest
import com.sbstechnologies.groceryapp.data.model.usermodel.OrderActionRequest
import com.sbstechnologies.groceryapp.data.model.usermodel.OrderActionResponse
import com.sbstechnologies.groceryapp.data.model.usermodel.OrderRequest
import com.sbstechnologies.groceryapp.data.model.usermodel.OrderResponse
import com.sbstechnologies.groceryapp.data.model.usermodel.OrderTrackingResponse
import com.sbstechnologies.groceryapp.data.model.usermodel.PaymentGateway
import com.sbstechnologies.groceryapp.data.model.usermodel.Product
import com.sbstechnologies.groceryapp.data.model.usermodel.ProfileRequest
import com.sbstechnologies.groceryapp.data.model.usermodel.RatingRequest
import com.sbstechnologies.groceryapp.data.model.usermodel.RegisterRequest
import com.sbstechnologies.groceryapp.data.model.usermodel.RemoveItemRequest
import com.sbstechnologies.groceryapp.data.model.usermodel.SearchRequest
import com.sbstechnologies.groceryapp.data.model.usermodel.SendOtpRequest
import com.sbstechnologies.groceryapp.data.model.usermodel.SendOtpResponse
import com.sbstechnologies.groceryapp.data.model.usermodel.ServiceResponse
import com.sbstechnologies.groceryapp.data.model.usermodel.ToggleWishlistResponse
import com.sbstechnologies.groceryapp.data.model.usermodel.UserProfile
import com.sbstechnologies.groceryapp.data.model.usermodel.UserRequest
import com.sbstechnologies.groceryapp.data.model.usermodel.UserRoleResponse
import com.sbstechnologies.groceryapp.data.model.usermodel.UserSessionDetails
import com.sbstechnologies.groceryapp.data.model.usermodel.VerifyOtpRequest
import com.sbstechnologies.groceryapp.data.model.usermodel.VerifyOtpResponse
import com.sbstechnologies.groceryapp.data.model.usermodel.WishlistRequest
import com.sbstechnologies.groceryapp.data.network.LocalApi
import com.sbstechnologies.groceryapp.data.network.RetrofitClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.ResponseBody.Companion.toResponseBody
import retrofit2.Response


class AuthRepository(
    private val apiService: LocalApi = RetrofitClient.localApi,
    private val userPrefs: UserPreferencesDataStore
) {

    val userSessionFlow = userPrefs.userSessionFlow

    suspend fun getSessionSnapshot(): UserSessionDetails? {
        return userPrefs.getDataStore().data.map { prefs ->
            val isLoggedIn = prefs[UserPreferencesDataStore.IS_LOGGED_IN] ?: false
            if (isLoggedIn) {
                UserSessionDetails(
                    userId = prefs[UserPreferencesDataStore.USER_ID_KEY] ?: 0,
                    fullName = prefs[UserPreferencesDataStore.FULL_NAME_KEY] ?: "",
                    token = prefs[UserPreferencesDataStore.TOKEN_KEY] ?: "",
                    mobile = prefs[UserPreferencesDataStore.MOBILE_KEY] ?: "",
                    image = prefs[UserPreferencesDataStore.IMAGE_KEY] ?: "",
                    roleId = prefs[UserPreferencesDataStore.ROLE_ID] ?: 0,
                    referralCode = prefs[UserPreferencesDataStore.REFERRAL_CODE] ?: "",
                    roleName = prefs[UserPreferencesDataStore.ROLE_NAME] ?: ""
                )
            } else null
        }.firstOrNull()
    }

    suspend fun checkUserRole(userId: Int): UserRoleResponse? {
        return try {
            val request = UserRequest(userId)
            val response = apiService.checkUserRole(request) // Assuming this returns Response<UserRoleCheckResponse>

            if (response.isSuccessful) {
                response.body()
            } else {
                Log.e("AuthRepository", "API Error: ${response.code()}")
                null
            }
        } catch (e: Exception) {
            Log.e("AuthRepository", "Exception: ${e.message}")
            null
        }
    }
    suspend fun performLogout(userId: Int, token: String): Boolean {
        return try {
            // Convert Int to String here to match your data class:
            // data class LogoutRequest(val userId: String)
            // Ensure you have this function

            val request = LogoutRequest(
                userId = userId.toString(),
                accessToken = token
            )

            val response = apiService.logout(request)

            if (response.isSuccessful && response.body()?.status == true) {
                userPrefs.clearSession()
                true
            } else {
                // Log the error code for debugging
                Log.e("AuthRepository", "Logout failed with code: ${response.code()}")
                false
            }
        } catch (e: Exception) {
            Log.e("AuthRepository", "Logout Exception: ${e.message}")
            false
        }
    }

    suspend fun sendOtp(mobile: String): Result<SendOtpResponse> {
        return try {
            val response = apiService.sendOtp(SendOtpRequest(mobile = mobile))

            if (response.isSuccessful) {
                val body = response.body()
                if (body?.status == true) {
                    Result.success(body)
                } else {
                    Log.e("AuthRepository", "API Error: ${body?.message ?: "Unknown status error"}")
                    Result.failure(Exception(body?.message ?: "Server rejected request"))
                }
            } else {
                // Log the HTTP error code (e.g., 401, 500)
                Log.e(
                    "AuthRepository",
                    "HTTP Error: ${response.code()} - ${response.errorBody()?.string()}"
                )
                Result.failure(Exception("Server error: ${response.code()}"))
            }
        } catch (e: Exception) {
            Log.e("AuthRepository", "Network Exception: ${e.message}")
            Result.failure(e)
        }
    }

    suspend fun register(request: RegisterRequest): Result<UserSessionDetails> {
        return try {
            val response = apiService.registerUser(request)
            val body = response.body()

            if (response.isSuccessful && body != null && body.status) {
                val userData = body.user

                if (userData != null) {

                    val session = UserSessionDetails(
                        userId = userData.userId,
                        fullName = userData.fullName,
                        mobile = userData.mobile,
                        image = userData.imageUrl,
                        token = body.token,
                        roleId = userData.roleId,
                        referralCode = userData.referralCode,
                        roleName = userData.roleName
                    )

                    // 2. Use your existing saveUserSession method
                    userPrefs.saveUserSession(
                        body.token?:"",
                        userData.userId,
                        userData.fullName,
                        userData.mobile,
                        userData.imageUrl ?: "",
                        userData.roleId,
                        userData.referralCode ?: "",
                        userData.roleName ?: "USER"
                    )

                    Result.success(session)
                } else {
                    Result.failure(Exception("User data missing in response"))
                }
            } else {
                val errorMessage = body?.message ?: "Unknown Error"
                Log.e("REG_DEBUG", "API Error Message: $errorMessage")
                Result.failure(Exception(errorMessage))

            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    // 2. Verify OTP and Save Session
    suspend fun verifyOtp(mobile: String, otp: Int, deviceName: String): Result<VerifyOtpResponse> {
        return try {
            val request = VerifyOtpRequest("verify", mobile, otp, deviceName)
            val response = apiService.verifyOtp(request)

            if (response.isSuccessful && response.body()?.status == true) {
                val body = response.body()!!

                // If it's an existing user, save session immediately
                if (body.sessionToken != null && body.user != null) {
                    userPrefs.saveUserSession(
                        body.sessionToken,
                        body.user.userId,
                        body.user.fullName,
                        body.user.mobile,
                        body.user.imageUrl ?: "",
                        body.user.roleId?:0,
                        body.user.referralCode?:"",
                        body.user.roleName?:"USER"
                    )
                }
                Result.success(body)
            } else {
                Result.failure(Exception("Verification failed"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // 1. FETCH: Uses performAddressAction (Returns List<Address>)
    suspend fun fetchAddresses(userId: Int): List<Address> {

        val request = AddressActionRequest(action = "fetch", userId = userId)
        Log.d("DEBUG_PAYLOAD", "Sending to API: ${Gson().toJson(request)}")
        return try {
            val response = apiService.performAddressAction(request)
            response.body()?.data ?: emptyList()
        } catch (e: Exception) {
            emptyList()

        }
    }

    // 2. INSERT: Uses performSimpleAction (Returns Status)
    suspend fun insertAddress(
        userId: Int,
        type: String,
        contact: String,
        mobile: String,
        house: String,
        street: String,
        landmark: String?,
        city: String,
        state: String,
        country: String,
        pin: String,
        lat: Double,
        lng: Double
    ): Boolean {
        val request = AddressActionRequest(
            action = "insert",
            userId = userId,
            addressType = type,
            contactName = contact,
            mobile = mobile,
            houseNo = house,
            street = street,
            landmark = landmark,
            city = city,
            state = state,
            country = country,
            pincode = pin,
            latitude = lat,
            longitude = lng
        )
        Log.d("DEBUG_PAYLOAD", "Sending to API: ${Gson().toJson(request)}")
        return apiService.performSimpleAction(request).body()?.status == true
    }

    // 3. UPDATE: Uses performSimpleAction (Returns Status)
    suspend fun updateAddress(
        addressId: Int, userId: Int, type: String, contactName: String, mobile: String,
        houseNo: String, street: String, landmark: String?, city: String,
        state: String, country: String, pin: String, lat: Double, lng: Double
    ): Boolean {
        val request = AddressActionRequest(
            action = "update",
            userId = userId,
            addressId = addressId, // REQUIRED for Update
            addressType = type,
            contactName = contactName,
            mobile = mobile,
            houseNo = houseNo,
            street = street,
            landmark = landmark,
            city = city,
            state = state,
            country = country,
            pincode = pin,
            latitude = lat,
            longitude = lng
        )
        Log.d("DEBUG_PAYLOAD", "Sending to API: ${Gson().toJson(request)}")
        return apiService.performSimpleAction(request).body()?.status == true
    }

    // DELETE: Uses performSimpleAction (Returns Status)

    suspend fun deleteAddress(userId: Int, addressId: Int): Boolean {
        return try {
            val request = DeleteAddressRequest(userId = userId, addressId = addressId)
            val response = apiService.deleteAddress(request)
            // Check if the response body exists and status is true
            response.body()?.status == true
        } catch (e: Exception) {
            Log.e("AuthRepository", "Delete Exception: ${e.message}")
            false // Return false if an exception occurs
        }
    }

    // service check
    suspend fun checkServiceAvailability(lat: Double, lng: Double): ServiceResponse? {
        return try {
            val request = LocationRequest(lat, lng)
            val response = apiService.checkServiceAvailability(request)

            if (response.isSuccessful) {
                val body = response.body()
                if (body == null) {
                    Log.e("API_DEBUG", "Success status, but body is null!")
                }
                body
            } else {
                // CRITICAL: Log the actual error from the server
                val errorJson = response.errorBody()?.string()
                Log.e("API_DEBUG", "Server Error Code: ${response.code()}")
                Log.e("API_DEBUG", "Error Body: $errorJson")
                null
            }
        } catch (e: Exception) {
            Log.e("API_DEBUG", "Exception: ${e.message}")
            null
        }
    }

    suspend fun fetchCategories(userId: Int): List<Category> {
        return try {
            val request = UserRequest(userId) // The ID goes here
            val response = apiService.getCategories(request)
            Log.d("CategoryRepo", "Response received, isSuccessful: ${response.isSuccessful}") // ADD THIS

            if (response.isSuccessful) {
                val list = response.body()?.data ?: emptyList()
                Log.d("CategoryRepo", "Data size: ${list.size}")
                list
            } else {
                Log.e("CategoryRepo", "API call failed: ${response.code()}")
                emptyList()
            }
        } catch (e: Exception) {
            Log.e("CategoryRepo", "Error fetching categories: ${e.message}")
            e.printStackTrace() // ADD THIS to see the full crash/error stack
            emptyList()
        }
    }
    suspend fun fetchProductsById(addressId: Int, subCategoryId: Int): List<Product> {
        val request = mapOf(
            "address_id" to addressId,
            "sub_category_id" to subCategoryId
        )
        return apiService.getProductsByCategory(request).data
    }


    suspend fun searchProducts(query: String): List<Product> {
        return try {
            val request = SearchRequest(query = query)
            val response = apiService.searchProducts(request)

            // Log the entire response object to see what's happening
            Log.d("SEARCH_DEBUG", "Full Response Object: $response")

            if (response.status && response.data != null) {
                response.data
            } else {
                Log.e("SEARCH_DEBUG", "Status is false or data is null")
                emptyList()
            }
        } catch (e: Exception) {
            Log.e("SEARCH_DEBUG", "Error: ${e.message}")
            emptyList()
        }
    }
    //wishlist
    suspend fun fetchWishlist(userId: Int) =
        apiService.getWishlist(mapOf("user_id" to userId))

    suspend fun toggleWishlist(
        userId: Int,
        productId: Int,
        variantId: Int,
        storeId: Int
    ): Response<ToggleWishlistResponse> {
        val request = WishlistRequest(
            userId = userId,
            productId = productId,
            variantId = variantId,
            storeId = storeId
        )
        return apiService.toggleWishlist(request)
    }

    suspend fun fetchAllActiveCarts(request: UserRequest): Response<CartResponse> {
        return apiService.fetchAllActiveCarts(request)
    }

    suspend fun addToCart(request: AddToCartRequest): Result<Boolean> {
        return try {
            val response = apiService.addToCart(request)
            // Assuming your response has a 'status' field
            if (response.status) {
                Result.success(true)
            } else {
                Result.failure(Exception("Server error: ${response.message}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun decrementQuantity(cartId: Int, itemId: Int): Boolean {
        return try {
            val response = apiService.decrementCartItem(CartItemRequest(cartId, itemId))
            response.status
        } catch (e: Exception) {
            false
        }
    }

    suspend fun removeItem(cartId: Int, itemId: Int, variantId: Int): Boolean {
        return try {
            val response = apiService.removeCartItem(RemoveItemRequest(cartId, itemId, variantId))
            response.status
        } catch (e: Exception) {
            false
        }
    }


    suspend fun fetchCoupons(): List<Coupon> {

        val response = apiService.getCoupons(CouponRequest(action = "list"))
        return if (response.status) response.data else emptyList()
    }

    suspend fun validateCoupon(couponCode: String, orderAmount: Double): CouponValidationResponse {
        return withContext(Dispatchers.IO) {
            try {
                // Update to use the specific keys expected by your backend
                val request = CouponValidationRequest(
                    action = "validate",
                    code = couponCode, // Matches @SerializedName("coupon_code")
                    amount = orderAmount // Matches @SerializedName("order_amount")
                )

                val response = apiService.validateCoupon(request)

                if (response.isSuccessful && response.body() != null) {
                    response.body()!!
                } else {
                    CouponValidationResponse(
                        status = false,
                        message = "Error: ${response.code()}",
                        discountAmount = "0.0",
                        finalAmount = 0.0
                    )
                }
            } catch (e: Exception) {
                CouponValidationResponse(
                    status = false,
                    message = "Connection failed: ${e.message}",
                    discountAmount = "0.0",
                    finalAmount = 0.0
                )
            }
        }
    }
    suspend fun getPaymentOptions(userId: Int): List<PaymentGateway> {
        return try {
            // Sending userId in case you later want to hide/show gateways based on user
            val response = apiService.fetchPaymentOptions(UserRequest(userId))
            if (response.isSuccessful) {
                response.body()?.data ?: emptyList()
            } else {
                emptyList()
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun placeOrder(request: OrderRequest): Response<OrderResponse> {
        return try {
            apiService.placeOrder(request)
        } catch (e: Exception) {
            Log.e("AuthRepository", "Place Order Exception: ${e.message}")
            // Return an error response if the request fails
            Response.error(500, "Order failed".toResponseBody(null))
        }
    }
    suspend fun getLastOrder(userId: String): Response<OrderResponse> {
        val requestBody = mapOf("user_id" to userId)
        return apiService.getLastOrder(requestBody)
    }

    // fetch , cancel order
    suspend fun getOrderHistory(userId: Int): OrderActionResponse? {
        val request = OrderActionRequest(action = "fetch", userId = userId)
        val response = apiService.orderAction(request)
        return if (response.isSuccessful) response.body() else null
    }

    suspend fun cancelOrder(userId: Int, orderId: Int): OrderActionResponse? {
        val request = OrderActionRequest(action = "cancel", userId = userId, orderId = orderId)
        val response = apiService.orderAction(request)
        return if (response.isSuccessful) response.body() else null
    }

    // Inside AuthRepository.kt
    suspend fun getTrackingDetails(orderId: Int): OrderTrackingResponse? {
        // Note: userId is not needed for tracking based on your PHP
        val request = OrderActionRequest(action = "track", userId = 0, orderId = orderId)
        val response = apiService.trackOrder(request)
        return response.body()
    }

    suspend fun sendRating(request: RatingRequest): OrderActionResponse? {
        return try {
            val response = apiService.submitRating(request)
            if (response.isSuccessful) response.body() else null
        } catch (e: Exception) {
            null
        }
    }


    suspend fun getProfile(userId: Int): UserProfile? {
        val response = apiService.fetchProfile(ProfileRequest("fetch", userId))
        return if (response.status) response.user else null
    }

    suspend fun updateProfileData(userId: Int, name: String, imagePart: MultipartBody.Part?): Boolean {
        return try {
            val idPart = userId.toString().toRequestBody("text/plain".toMediaType())
            val namePart = name.toRequestBody("text/plain".toMediaType())

            // apiService.updateProfile no longer needs an 'action' parameter
            val response = apiService.updateProfile(idPart, namePart, imagePart)
            response.isSuccessful
        } catch (e: Exception) {
            Log.e("AuthRepository", "Error: ${e.message}")
            false
        }
    }

}


// This extension function maps the API user object to your Storage model
fun AuthUserResponse.toSessionDetails(token: String): UserSessionDetails {
    return UserSessionDetails(
        userId = this.userId,
        fullName = this.fullName,
        mobile = this.mobile,
        image = this.imageUrl,
        token = token,
        roleId = this.roleId,
        referralCode = this.referralCode,
        roleName = this.roleName
    )
}