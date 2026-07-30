package com.sbstechnologies.groceryapp.viewmodel


import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.sbstechnologies.groceryapp.repository.AuthRepository
import com.sbstechnologies.groceryapp.data.model.usermodel.AddToCartRequest
import com.sbstechnologies.groceryapp.data.model.usermodel.Address
import com.sbstechnologies.groceryapp.data.model.usermodel.CartItem
import com.sbstechnologies.groceryapp.data.model.usermodel.CartResponse
import com.sbstechnologies.groceryapp.data.model.usermodel.CartWrapper
import com.sbstechnologies.groceryapp.data.model.usermodel.Category
import com.sbstechnologies.groceryapp.data.model.usermodel.Coupon
import com.sbstechnologies.groceryapp.data.model.usermodel.CouponInfo
import com.sbstechnologies.groceryapp.data.model.usermodel.CouponValidationResponse
import com.sbstechnologies.groceryapp.data.model.usermodel.OrderHistoryResponse
import com.sbstechnologies.groceryapp.data.model.usermodel.OrderItemRequest
import com.sbstechnologies.groceryapp.data.model.usermodel.OrderRating
import com.sbstechnologies.groceryapp.data.model.usermodel.OrderRequest
import com.sbstechnologies.groceryapp.data.model.usermodel.OrderResponse
import com.sbstechnologies.groceryapp.data.model.usermodel.OrderTrackingResponse
import com.sbstechnologies.groceryapp.data.model.usermodel.PaymentGateway
import com.sbstechnologies.groceryapp.data.model.usermodel.Product
import com.sbstechnologies.groceryapp.data.model.usermodel.ProductRating
import com.sbstechnologies.groceryapp.data.model.usermodel.RatingRequest
import com.sbstechnologies.groceryapp.data.model.usermodel.RegisterRequest
import com.sbstechnologies.groceryapp.data.model.usermodel.UserProfile
import com.sbstechnologies.groceryapp.data.model.usermodel.UserRequest
import com.sbstechnologies.groceryapp.data.model.usermodel.UserSessionDetails
import com.sbstechnologies.groceryapp.data.model.usermodel.WishlistItem
import com.sbstechnologies.groceryapp.utils.LocationUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import java.io.File
import okhttp3.RequestBody.Companion.asRequestBody

// Ensure this is defined exactly like this

sealed class AuthState {
    object Idle : AuthState()
    object Loading : AuthState()

    data class OtpSent(val otp: Int) : AuthState()
    data class NavigateToDashboard(val userId: String) : AuthState()
    object NavigateToRegistration : AuthState() // No parameter needed
    data class Error(val message: String) : AuthState()
}
sealed class RatingState {
    object Idle : RatingState()
    object Loading : RatingState()
    data class Success(val message: String) : RatingState()
    data class Error(val message: String) : RatingState()
}
sealed interface AddressUiState {
    object Loading : AddressUiState
    data class Success(val addresses: List<Address>) : AddressUiState
    data class Error(val message: String) : AddressUiState
}

class AuthViewModel(private val repository: AuthRepository) : ViewModel() {

    val userSession = mutableStateOf<UserSessionDetails?>(null)
    private val _isAppReady = MutableStateFlow(false)
    val isAppReady: StateFlow<Boolean> = _isAppReady.asStateFlow()

    private val _userRole = MutableStateFlow<String?>(null)
    val userRole = _userRole.asStateFlow()

    companion object {
        private const val SERVER_IP = "10.223.123.99"

    }



    //login
    private val _authState = MutableLiveData<AuthState>()
    val authState: LiveData<AuthState> = _authState

    val otp = mutableStateOf(0)

    //address
    private val _uiState = MutableStateFlow<AddressUiState>(AddressUiState.Loading)
    val uiState = _uiState.asStateFlow()

    val userSessionState = repository.userSessionFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null // Or create a Loading state
        )

    private val _isServiceAvailable = MutableStateFlow<Boolean?>(null) // null = initial, true = yes, false = no
    val isServiceAvailable: StateFlow<Boolean?> = _isServiceAvailable.asStateFlow()

    private val _serviceMessage = MutableStateFlow<String?>(null)
    val serviceMessage: StateFlow<String?> = _serviceMessage.asStateFlow()

    private val _selectedAddress = MutableStateFlow<Address?>(null)
    val selectedAddress: StateFlow<Address?> = _selectedAddress.asStateFlow()
    // Add these at the top of your class
    private val _categoryList = MutableStateFlow<List<Category>>(emptyList())
    val categories = _categoryList.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading = _isLoading.asStateFlow()

    var generatedOtp by mutableStateOf<String?>(null)
        private set

    //products
    private val _products = MutableStateFlow<List<Product>>(emptyList())
    val products: StateFlow<List<Product>> = _products.asStateFlow()

    //cart
    private val _cartResponseState = MutableStateFlow<CartResponse?>(null)
    val cartResponseState: StateFlow<CartResponse?> = _cartResponseState.asStateFlow()

    private val _cartWrappers = MutableStateFlow<List<CartWrapper>>(emptyList())
    val cartWrappers: StateFlow<List<CartWrapper>> = _cartWrappers.asStateFlow()

    //cart

   private val _wishlistItems = MutableStateFlow<List<WishlistItem>>(emptyList())
    val wishlistItems = _wishlistItems.asStateFlow()

    private val _coupons = MutableStateFlow<List<Coupon>>(emptyList())
    val coupons: StateFlow<List<Coupon>> = _coupons

    private val _couponStatus = MutableStateFlow<CouponValidationResponse?>(null)
    val couponStatus: StateFlow<CouponValidationResponse?> = _couponStatus

    private val _paymentOptions = MutableStateFlow<List<PaymentGateway>>(emptyList())
    val paymentOptions: StateFlow<List<PaymentGateway>> = _paymentOptions.asStateFlow()

    private val _isPaymentLoading = MutableStateFlow(false)
    val isPaymentLoading = _isPaymentLoading.asStateFlow()

    private val _appliedCoupon = MutableStateFlow<CouponInfo?>(null)
    val appliedCoupon = _appliedCoupon.asStateFlow()

    var orderHistory by mutableStateOf<List<OrderHistoryResponse>>(emptyList())
        private set

    private val _trackingState = MutableStateFlow<OrderTrackingResponse?>(null)
    val trackingState: StateFlow<OrderTrackingResponse?> = _trackingState.asStateFlow()

    var selectedOrderForRating: OrderHistoryResponse? = null
    private val _ratingState = MutableStateFlow<RatingState>(RatingState.Idle)
    val ratingState = _ratingState.asStateFlow()

    // In ViewModel
    private var searchJob: Job? = null
    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    private val _searchResults = MutableStateFlow<List<Product>>(emptyList())
    val searchResults = _searchResults.asStateFlow()

    private val _userProfile = MutableStateFlow<UserProfile?>(null)
    val userProfile = _userProfile.asStateFlow()


    init {
        viewModelScope.launch {
            userSession.value = repository.getSessionSnapshot()
            _isAppReady.value = true

        }
    }
    fun getFullUrl() = "http://$SERVER_IP/"

    // In your AuthViewModel
    fun getQuantityForProduct(
        storeId: Int,
        productId: Int,
        variantId: Int,
        cartWrappers: List<CartWrapper>
    ): Int {
        Log.d("DEBUG_QTY", "Looking for -> Store: $storeId, Product: $productId, Variant: $variantId")

        val storeCart = cartWrappers.find { it.cartData.storeId == storeId }

        if (storeCart == null) {
            Log.d("DEBUG_QTY", "StoreCart NOT FOUND for ID: $storeId")
            return 0
        }

        // Print all items in this store to see why it isn't matching
        storeCart.items.forEach { item ->
            Log.d("DEBUG_QTY", "Cart Item in Store: ProductID=${item.productId}, VariantID=${item.variantId}, Qty=${item.quantity}")
        }

        val item = storeCart.items.find {
            it.productId == productId && it.variantId == variantId
        }

        val qty = item?.quantity ?: 0
        Log.d("DEBUG_QTY", "Final Match Result: $qty")
        return qty
    }

    fun validateAndCheckService(
        context: Context,
        address: Address,
        onResult: (Boolean, String?) -> Unit
    ) {
        Log.d("DEBUG_SERVICE", "Starting validation for Address ID: ${address.addressId}")

        viewModelScope.launch(Dispatchers.IO) {

            val isErode = address.city.contains("Erode", ignoreCase = true)
            val isErodePincode = address.pinCode.startsWith("638") //

            if (isErode && !isErodePincode) {
                withContext(Dispatchers.Main) {
                    onResult(false, "The Pincode does not match the city of Erode.")
                }
                return@launch
            }
            // 1. Validation Logic
            if (address.city.isBlank() || address.pinCode.length != 6) {
                Log.w("DEBUG_SERVICE", "Local validation failed: City=${address.city}, Pincode=${address.pinCode}")
                withContext(Dispatchers.Main) { onResult(false, "Please fill fields correctly") }
                return@launch
            }
            if (!address.city.contains("Erode", ignoreCase = true)) {
                Log.w("DEBUG_SERVICE", "City validation failed: City is ${address.city}, expected Erode")
                withContext(Dispatchers.Main) { onResult(false, "Delivery available only in Erode") }
                return@launch
            }

            // 2. Serviceability Logic
            val fullAddress = "${address.houseNo}, ${address.street}, ${address.city}, ${address.state}, ${address.pinCode}, ${address.country}"
            Log.d("DEBUG_SERVICE", "Geocoding address: $fullAddress")

            val coords = LocationUtils.getCoordinatesFromAddress(context, fullAddress)
            Log.d("DEBUG_SERVICE", "Coordinates found: Lat=${coords?.first}, Lng=${coords?.second}")

            val response = repository.checkServiceAvailability(coords?.first ?: 0.0, coords?.second ?: 0.0)
            Log.d("DEBUG_SERVICE", "API Response: Status=${response?.status}, Message=${response?.message}")

            withContext(Dispatchers.Main) {
                if (response?.status == true) {
                    Log.d("DEBUG_SERVICE", "Service check successful for address ID: ${address.addressId}")
                    onResult(true, null)
                } else {
                    Log.e("DEBUG_SERVICE", "Service check failed: ${response?.message ?: "Unknown Error"}")
                    onResult(false, response?.message ?: "Service not available in this area.")
                }
            }
        }
    }
    fun resetAuthState() {
        _authState.value = AuthState.Idle // Ensure you have an Idle state
    }

    fun verifyUserRole(userId: Int) {
        viewModelScope.launch {
            val response = repository.checkUserRole(userId)

            if (response?.status == true) {
                val role = response.roleName ?: "user"

                // 1. Update your persistent session object
                val currentSession = userSession.value
                if (currentSession != null) {
                    userSession.value = currentSession.copy(roleName = role)
                }

                // 2. Also keep the separate role flow if your UI observes it
                _userRole.value = role

                Log.d("ROLE_CHECK", "Role updated to: $role")
            } else {
                Log.e("ROLE_CHECK", "Verification failed")
            }
        }
    }
    fun setSelectedAddress(address: Address) {
        _selectedAddress.value = address
    }

    // 1. Triggered from Login screen
    fun sendUserOtp(mobile: String) {

        _authState.value = AuthState.Loading

        viewModelScope.launch {

            val result = repository.sendOtp(mobile)

            result.onSuccess { response ->
                // Notify UI that OTP was sent successfully
                _authState.value = AuthState.OtpSent(response.otp)

                generatedOtp = response.otp.toString()
            }.onFailure {
                _authState.value = AuthState.Error("Failed to send OTP. Please try again.")
            }
        }
    }

    // 2. Existing function to verify OTP
    // Inside AuthViewModel.kt

    fun verifyUserOtp(mobile: String, otp: Int, deviceName: String) {
        viewModelScope.launch {
            _authState.value = AuthState.Loading

            val result = repository.verifyOtp(mobile, otp, deviceName)

            result.onSuccess { response ->
                if (response.isNewUser == true) {
                    _authState.value = AuthState.NavigateToRegistration
                } else {
                    val user = response.user
                    if (user != null) {
                        // FORCE the roleName from the response object
                        val roleNameFromApi = user.roleName ?: "USER"

                        Log.d("AUTH_DEBUG", "Role extracted from API: $roleNameFromApi")

                        userSession.value = UserSessionDetails(
                            token = response.sessionToken ?: "",
                            userId = user.userId,
                            fullName = user.fullName ?: "",
                            mobile = user.mobile ?: "",
                            image = user.imageUrl ?: "",
                            roleId = user.roleId ?: 0,
                            referralCode = user.referralCode ?: "",
                            roleName = roleNameFromApi // Use the extracted variable
                        )

                        _authState.value = AuthState.NavigateToDashboard(user.userId.toString())
                    }
                }
            }.onFailure {
                _authState.value = AuthState.Error("Invalid OTP. Please try again.")
            }
        }
    }
    fun registerUser(fullName: String, mobile: String, email: String, deviceName: String) {
        Log.d("REG_DEBUG", "registerUser called with: $fullName, $mobile, $email")

        if (fullName.isBlank() || email.isBlank()) {
            Log.e("REG_DEBUG", "Fields are empty!")
            _authState.value = AuthState.Error("Please fill all fields")
            return
        }

        viewModelScope.launch {
            _authState.value = AuthState.Loading

            val request = RegisterRequest(fullName, mobile, email, deviceName, "android")

            Log.d("REG_DEBUG", "Calling repository.register...")
            val result = repository.register(request)

            result.onSuccess { session ->
                Log.d("REG_DEBUG", "Registration Success! UserID: ${session.userId}")
                userSession.value = session
                _authState.value = AuthState.NavigateToDashboard(session.userId.toString())
            }.onFailure { e ->
                Log.e("REG_DEBUG", "Registration Failed: ${e.message}")
                _authState.value = AuthState.Error(e.message ?: "Registration failed")
            }
        }
    }
    // Inside AuthViewModel.kt

    fun logout(userId: Int,token:String) {

        viewModelScope.launch {
            _isLoading.value = true // Optional: show a loading spinner

            val success = repository.performLogout(userId,token)


            if (success) {
                Log.d("AuthViewModel", "Logout successful")
                // The UI will automatically react because userSessionState will emit null
            } else {
                Log.d("AuthViewModel", "Logout not successful")
            }

            _isLoading.value = false
        }
    }

//fetch address

    fun fetchAddresses(userId: Int) {
        viewModelScope.launch {

            _uiState.value = AddressUiState.Loading
            Log.d("AuthViewModel", "Fetching addresses for user: $userId")
            try {
                val data = repository.fetchAddresses(userId)
                _uiState.value = AddressUiState.Success(data)
            } catch (e: Exception) {
                // Handle different exceptions (IOException for network, etc.)
                _uiState.value = AddressUiState.Error("Network failure. Please try again.{$e}")
            }
        }
    }

    // 2. Add New Address
    fun addAddress(
        userId: Int, type: String, contactName: String, mobile: String,
        houseNo: String, street: String, landmark: String?, city: String,
        state: String,country:String, pin: String, lat: Double, lng: Double
    ) {
        Log.d("AuthViewModel", "addAddress called for user $userId")
        viewModelScope.launch {
            val isSuccess = repository.insertAddress(
                userId, type, contactName, mobile, houseNo, street, landmark, city, state, country,pin, lat, lng
            )

            if (isSuccess) {
                Log.d("AuthViewModel", "Insertion successful. Refreshing...")
                fetchAddresses(userId)
            } else {
                Log.e("AuthViewModel", "Insertion failed for user: $userId")
            }
        }
    }

// 3. Update Existing Address
    fun updateAddress(
        addressId: Int, userId: Int, type: String, contactName: String, mobile: String,
        houseNo: String, street: String, landmark: String?, city: String,
        state: String,country:String, pin: String, lat: Double, lng: Double
    ) {

    Log.d("AuthViewModel", "updateAddress called for user $userId")

        viewModelScope.launch {
            val isSuccess = repository.updateAddress(
                addressId, userId, type, contactName, mobile, houseNo, street, landmark, city, state, country,pin, lat, lng
            )
            if (isSuccess) {
                Log.d("AuthViewModel", "Update successful. Refreshing...")
                fetchAddresses(userId)
            } else {
                Log.e("AuthViewModel", "Update failed for addressId: $addressId")
            }
        }
    }

// 4. Delete Address

    fun deleteAddress(addressId: Int, userId: Int) {
        viewModelScope.launch {
            // Now 'success' will be a Boolean, matching the 'if' condition
            val success = repository.deleteAddress(userId, addressId)
            if (success) {
                fetchAddresses(userId)
            } else {
                Log.e("AuthViewModel", "Delete failed for addressId: $addressId")
            }
        }
    }
//load categories
    fun loadCategories(userId: Int) {
        if (_categoryList.value.isNotEmpty()) return // Don't reload if we already have data

        viewModelScope.launch {
            _isLoading.value = true
            try {
                val response = repository.fetchCategories(userId) // Assuming this calls your API
                if (response != null) {
                    _categoryList.value = response
                }
            } catch (e: Exception) {
                Log.e("API_ERROR", "Failed to load categories: ${e.message}")
            } finally {
                _isLoading.value = false
            }
        }
    }


    //load products by category
    fun loadProducts(addressId: Int, subCategoryId: Int) {
        viewModelScope.launch {
            Log.e("API_CRASH", "Enters in scope")
            _isLoading.value = true
            try {
                val fetchedList = repository.fetchProductsById(addressId, subCategoryId)

                // ADD THE DEBUG LOG HERE
                Log.d("API_CRASH", "First item name: ${fetchedList.firstOrNull()?.productName ?: "List is empty"}")

                // Assign to the StateFlow
                _products.value = fetchedList

                Log.e("API_CRASH", "in try block: ")
            } catch (e: Exception) {
                Log.e("API_CRASH", "Error mapping data: ${e.message}", e)
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun loadWishlist(userId: Int) {
        viewModelScope.launch {
            try {
                val response = repository.fetchWishlist(userId)
                if (response.isSuccessful) {
                    // This value change is what triggers the UI update
                    _wishlistItems.value = response.body()?.data ?: emptyList()
                    Log.d("WISHLIST_DEBUG", "Wishlist loaded: ${_wishlistItems.value.size} items")
                } else {
                    Log.e("WISHLIST_ERROR", "API Error: ${response.code()}")
                }
            } catch (e: Exception) {
                Log.e("WISHLIST_ERROR", "Exception: ${e.message}")
            }
        }
    }



    fun toggleWishlist(userId: Int, productId: Int, variantId: Int, storeId: Int) {
        Log.d("wishlist_debug", "Attempting toggleWishlist: userId=$userId, productId=$productId, variantId=$variantId, storeId=$storeId")

        viewModelScope.launch {
            try {
                // Perform the action
                repository.toggleWishlist(userId, productId, variantId, storeId)
                Log.d("wishlist_debug", "Successfully toggled wishlist item.")

                // Refresh state
                loadWishlist(userId)
                Log.d("wishlist_debug", "Wishlist refreshed successfully.")

            } catch (e: Exception) {
                Log.e("wishlist_debug", "Error toggling wishlist: ${e.message}", e)
                // Optional: Update a UI state to show an error message to the user
                // _uiState.value = UiState.Error("Failed to update wishlist")
            }
        }
    }




    // In AuthViewModel.kt
    fun loadCarts(userId: String) {

        viewModelScope.launch {

            _isLoading.value = true
            try {

                val request = UserRequest(userId.toInt())
                val response = repository.fetchAllActiveCarts(request)

                if (response.isSuccessful) {
                    // 1. Get the actual CartResponse object from the response body
                    val body = response.body()

                    // 2. Check if body is not null and access the 'data' property
                    if (body != null) {
                        _cartResponseState.value = body
                        _cartWrappers.value = body.data
                        Log.d("CART_UI_DEBUG", "Assigned ${body.data.size} wrappers to flow")

                    } else {

                        Log.e("CART_UI_DEBUG", "Response body was null")
                        _cartWrappers.value = emptyList()
                    }
                } else {

                    _cartWrappers.value = emptyList()
                }
            } catch (e: Exception) {

                Log.e("CART_UI_DEBUG", "Error: ${e.message}")
                _cartWrappers.value = emptyList()

            } finally {

                _isLoading.value = false

            }
        }
    }

    // In AuthViewModel
    fun addToCart(userId: Int, productId: Int, variantId: Int, storeId: Int, quantity: Int) {
        val request = AddToCartRequest(userId, productId, variantId, storeId, quantity)

        viewModelScope.launch {
            val result = repository.addToCart(request)
            result.onSuccess {
                // Success: Trigger a refresh of the cart list
                loadCarts(userId.toString())
            }.onFailure { e ->
                Log.e("CART_ERROR", "Error adding item: ${e.message}")
            }
        }
    }

    fun decrementItem(cartId: Int, cartItemId: Int, userId: Int) {
        viewModelScope.launch {
            val success = repository.decrementQuantity(cartId, cartItemId)
            if (success) {
                // THEN fetch the fresh data
                loadCarts(userId.toString())
            }
        }
    }

    fun removeProductFromCart(cartId: Int, cartItemId: Int, variantId: Int, userId: Int) {
        viewModelScope.launch {
            if (repository.removeItem(cartId, cartItemId, variantId)) {
                loadCarts(userId.toString()) // Refresh cart
            }
        }
    }

    fun loadCoupons() {

        viewModelScope.launch {

            try {
                _coupons.value = repository.fetchCoupons()
            } catch (e: Exception) {
                _coupons.value = emptyList()
                Log.d("otpdebug", "Received response: Status=${e.message}")

            }
        }
    }
    fun validateCoupon(code: String, amount: Double) {
        viewModelScope.launch {
            Log.d("CouponDebug", "Sending request: Code=$code, Amount=$amount")
            try {
                val response = repository.validateCoupon(code, amount)
                Log.d("CouponDebug", "Received response: Status=${response.status}, Message=${response.message}")

                _couponStatus.value = response

                if (response.status) {
                    // Map the successful API response to your CouponInfo class
                    _appliedCoupon.value = CouponInfo(
                        name = code,
                        type = response.discountType ?: "FLAT", // Defaulting to FLAT if null
                        value = response.discountValue ?: 0.0,
                        discountAmount = response.discountAmount?.toDoubleOrNull() ?: 0.0
                    )
                }
            } catch (e: Exception) {
                Log.e("CouponDebug", "Error in validation", e)
                _couponStatus.value = CouponValidationResponse(
                    status = false,
                    message = "Network Error: ${e.message}"
                )
            }
        }
    }
    fun clearCouponMessage() {
        _couponStatus.value = null
    }
    fun loadPaymentOptions(userId: Int) {
        viewModelScope.launch {
            _isPaymentLoading.value = true
            try {
                // Repository call now uses the POST method implemented earlier
                val data = repository.getPaymentOptions(userId)
                _paymentOptions.value = data
                Log.d("PAYMENT_DEBUG", "Loaded ${data.size} payment gateways")
            } catch (e: Exception) {
                Log.e("PAYMENT_ERROR", "Error fetching payment options: ${e.message}")
                _paymentOptions.value = emptyList()
            } finally {
                _isPaymentLoading.value = false
            }
        }
    }

    // In your AuthViewModel.kt
    fun placeOrder(request: OrderRequest, userId: String, onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            try {
                // Update loading state
                _isPaymentLoading.value = true

                val response = repository.placeOrder(request)

                // Log the response to see if it actually succeeds
                Log.d("PAYMENT_DEBUG", "API Response: ${response.body()}")

                if (response.isSuccessful && response.body()?.status == true) {
                    // IMPORTANT: Ensure you call this on success
                    loadCarts(userId)
                    onResult(true)
                } else {
                    onResult(false)
                }
            } catch (e: Exception) {
                Log.e("PAYMENT_DEBUG", "Error: ${e.message}")
                onResult(false)
            } finally {
                _isPaymentLoading.value = false
            }
        }
    }
    var lastOrderDetails by mutableStateOf<OrderResponse?>(null)
    fun fetchLastOrder(userId: String) {
        viewModelScope.launch {
            try {
                Log.d("ORDER_DEBUG", "Fetching last order for user: $userId")
                val response = repository.getLastOrder(userId)

                if (response.isSuccessful) {
                    Log.d("ORDER_DEBUG", "API Success. Data received: ${response.body()}")
                    lastOrderDetails = response.body() // Ensure this is mutableStateOf
                } else {
                    Log.e("ORDER_DEBUG", "API Error: ${response.code()} - ${response.message()}")
                }
            } catch (e: Exception) {
                Log.e("ORDER_DEBUG", "Exception: ${e.localizedMessage}")
            }
        }
    }

   fun fetchOrderHistory(userId: Int) { // Change to Int
        viewModelScope.launch {
            val response = repository.getOrderHistory(userId)
            orderHistory = response?.data ?: emptyList()
        }
    }

    fun handleCancelOrder(userId: Int, orderId: Int) {
        viewModelScope.launch {
            val response = repository.cancelOrder(userId, orderId)
            if (response?.status == true) {
                // Refresh the list after successful cancellation
                fetchOrderHistory(userId)
            }
        }
    }

    fun fetchTrackingDetails(orderId: Int) {
        viewModelScope.launch {
            try {
                val response = repository.getTrackingDetails(orderId)
                if (response != null) {
                    _trackingState.value = response
                } else {
                    Log.e("TRACKING_DEBUG", "Response was null")
                    // Handle empty state
                }
            } catch (e: Exception) {
                Log.e("TRACKING_DEBUG", "Network error: ${e.message}")
                // Optional: Update a separate _errorState to show a Snackbar in the UI
            }
        }
    }

    fun submitOrderRating(
        orderId: Int,
        userId: Int,
        productRatings: List<ProductRating>,
       // orderRating: OrderRating
    ) {
        viewModelScope.launch {
            _ratingState.value = RatingState.Loading

            val request = RatingRequest(orderId, userId, productRatings)
            val response = repository.sendRating(request)

            if (response?.status == true) {
                _ratingState.value = RatingState.Success(response.message ?: "Review submitted successfully! Thank you!")
            } else {
                _ratingState.value = RatingState.Error("Failed to submit. Please try again.")
            }
        }
    }

    // Inside your AuthViewModel
    fun resetRatingState() {
        _ratingState.value = RatingState.Idle
    }


    fun updateSearchQuery(newQuery: String) {
        _searchQuery.value = newQuery

        if (newQuery.length >= 2) {
            viewModelScope.launch {
                // This now triggers the POST request defined above
                _searchResults.value = repository.searchProducts(newQuery)
            }
        } else {
            _searchResults.value = emptyList()
        }
    }

    fun clearSearch() {
        _searchQuery.value = ""
    }
    fun loadProfile(userId: Int) {
        if (userId <= 0) {
            Log.e("ProfileVM", "Invalid UserID provided: $userId")
            return
        }

        viewModelScope.launch {
            Log.d("ProfileVM", "Fetching profile for user: $userId")
            try {
                val profile = repository.getProfile(userId)
                if (profile != null) {
                    Log.d("ProfileVM", "Profile fetched successfully: ${profile.name},${profile.profileImage},{${profile.mobile},{${profile.email},${profile.userStatus},${profile.referralCode},${profile.roleName}")
                    _userProfile.value = profile
                } else {
                    Log.w("ProfileVM", "Profile returned null from API")
                }
            } catch (e: Exception) {
                Log.e("ProfileVM", "API Exception: ${e.localizedMessage}")
            }
        }
    }

    fun updateName(newName: String, userId: Int) {
        viewModelScope.launch {
            val success = repository.updateProfileData(userId, newName, null)
            if (success) {  loadProfile(userId) }
        }
    }

    // Function to handle image uploads
    fun uploadImage(uri: Uri, context: Context, userId: Int, currentName: String) {
        viewModelScope.launch {
            try {
                val file = uriToFile(uri, context)
                val requestFile = file.asRequestBody("image/*".toMediaTypeOrNull())
                val imagePart = MultipartBody.Part.createFormData("profile_image", file.name, requestFile)

                val success = repository.updateProfileData(userId, currentName, imagePart)

                if (file.exists()) file.delete()

                if (success) {
                    loadProfile(userId)
                } else {
                    Log.e("AuthViewModel", "Upload failed on server side")
                }
            } catch (e: Exception) {
                Log.e("AuthViewModel", "Upload Exception: ${e.localizedMessage}")
                // Handle error (e.g., show a Toast to the user)
            }
        }
    }

    // Helper to convert URI to File
    private fun uriToFile(uri: Uri, context: Context): File {
        Log.d("UploadDebug", "Starting uriToFile for: $uri")
        val inputStream = context.contentResolver.openInputStream(uri)
            ?: throw Exception("Could not open input stream from URI")

        val file = File(context.cacheDir, "upload_image_${System.currentTimeMillis()}.jpg")
        inputStream.use { input ->
            file.outputStream().use { output ->
                input.copyTo(output)
            }
        }
        Log.d("UploadDebug", "File created at: ${file.absolutePath}, Size: ${file.length()}")
        return file
    }
}



fun CartItem.toOrderItemRequest(): OrderItemRequest {

    val rawTotal = this.priceAsDouble * this.quantity

    val calculatedDiscount = rawTotal - this.totalAsDouble
    return OrderItemRequest(
        productId = this.productId,
        variantId = this.variantId,
        qty = this.quantity,
        price = this.priceAsDouble,
        discount = if (calculatedDiscount > 0) calculatedDiscount else 0.0,
        total = this.totalAsDouble
    )


}

class AuthViewModelFactory(private val repository: AuthRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return AuthViewModel(repository) as T
    }
}
