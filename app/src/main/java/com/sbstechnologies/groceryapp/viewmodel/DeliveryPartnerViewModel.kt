package com.sbstechnologies.groceryapp.viewmodel

import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sbstechnologies.groceryapp.data.model.deliverypartnermodel.DashboardData
import org.maplibre.android.geometry.LatLng
import com.sbstechnologies.groceryapp.data.model.deliverypartnermodel.EarningsData
import com.sbstechnologies.groceryapp.data.model.deliverypartnermodel.Order
import com.sbstechnologies.groceryapp.data.model.deliverypartnermodel.ProfileData
import com.sbstechnologies.groceryapp.repository.DeliveryPartnerRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import java.io.File
import org.maplibre.android.geometry.*

class DeliveryProfileViewModel(private val repository: DeliveryPartnerRepository) : ViewModel() {


    private val _userProfile = MutableStateFlow<ProfileData?>(null)
    val userProfile = _userProfile.asStateFlow()

    private val _currentStatusState = MutableStateFlow("OFFLINE")
    val currentStatusState = _currentStatusState.asStateFlow()
    private val _vehicleTypes = MutableStateFlow<List<String>>(emptyList())
    val vehicleTypes = _vehicleTypes.asStateFlow()


    var selectedTab by mutableIntStateOf(0)


    var statusOptions by mutableStateOf<List<String>>(emptyList())


    var currentStatus by mutableStateOf("OFFLINE")
    var isLoading by mutableStateOf(false)

    var allOrders by mutableStateOf<List<Order>>(emptyList())
    var activeOrders by mutableStateOf<List<Order>>(emptyList())
    var deliveredOrders by mutableStateOf<List<Order>>(emptyList())
    private val _orders = MutableStateFlow<List<Order>>(emptyList())
    val orders: StateFlow<List<Order>> = _orders.asStateFlow()

    var assignmentStatusOptions by mutableStateOf<List<String>>(emptyList())

    var earnings by mutableStateOf<EarningsData?>(null)
        private set

    private val _driverLocation = MutableStateFlow(LatLng(0.0, 0.0))
    val driverLocation = _driverLocation.asStateFlow()

    private val _dashboardState = MutableStateFlow<DashboardData?>(null)
    val dashboardState = _dashboardState.asStateFlow()

    val completedOrdersCount = orders.map { list ->
        list.count { it.orderStatus == "DELIVERED" }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val totalEarnings: StateFlow<Double> = _orders
        .map { list ->
            list.filter { it.orderStatus == "DELIVERED" }
                .sumOf { order -> order.grandTotal.toDouble() }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = 0.0
        )


    fun initializeDeliveryPartner(userId: Int, initialLat: Double = 0.0, initialLng: Double = 0.0) {
        viewModelScope.launch {
            isLoading = true

            // 1. Update location immediately if available
            if (initialLat != 0.0 || initialLng != 0.0) {
                updateDriverLocation(initialLat, initialLng)
            }

            Log.d("InitFlow", "Step 1: Fetching options for user $userId")
            val fetchedOptions = repository.fetchStatusOptions(userId)
            statusOptions = fetchedOptions
            currentStatus = if (statusOptions.isNotEmpty()) statusOptions[0] else "OFFLINE"

            Log.d("InitFlow", "Step 4: Loading orders...")
            loadTabData(userId, 0)
            loadTabData(userId, 1)
            loadTabData(userId, 2)
            loadProfile(userId)

            isLoading = false
            Log.d("InitFlow", "Step 5: Initialization complete.")
        }
    }
    // Filter these based on status logic
    //val activeOrders = allOrders.map { it.filter { o -> /* logic for active */ } }
    //val deliveredOrders = allOrders.map { it.filter { o -> /* logic for delivered */ } }



    fun loadProfile(userId: Int) {
        if (userId <= 0) return

        viewModelScope.launch {
            try {
                val profile = repository.getProfile(userId)
                if (profile != null) {
                    _userProfile.value = profile

                    Log.w("ProfileVM", "Profile returned {${_userProfile.value}")
                } else {
                    Log.w("ProfileVM", "Profile returned null")
                }
            } catch (e: Exception) {
                Log.e("ProfileVM", "Error: ${e.localizedMessage}")
            }
        }
    }

    fun updateProfile(
        userId: Int,
        name: String? = null,
        vType: String? = null,
        vNum: String? = null,
        uri: Uri? = null,
        context: Context? = null
    ) {
        viewModelScope.launch {
            var imagePart: MultipartBody.Part? = null
            if (uri != null && context != null) {
                val file = uriToFile(uri, context)
                imagePart = MultipartBody.Part.createFormData(
                    "profile_image", file.name, file.asRequestBody("image/*".toMediaTypeOrNull())
                )
            }

            // Pass nulls if not updating, repository handles the empty strings
            val success = repository.updateProfileData(userId, name, vType, vNum, imagePart)
            if (success) loadProfile(userId)
        }
    }

    fun loadVehicleTypes(userId: Int) {

        Log.d("ProfileDebug", "ViewModel: Attempting to fetch types for ID: $userId")

        viewModelScope.launch {

            val types = repository.getVehicleTypes(userId)

            Log.d("ProfileDebug", "ViewModel: Received ${types.size} types from repository")

            _vehicleTypes.value = types
        }
    }

//online,offline,busy
    fun updateStatus(userId: Int, newStatus: String) {
        Log.d("ProfileVM", "Requesting status change to $newStatus for user: $userId")
        viewModelScope.launch {
            isLoading = true
            val success = repository.toggleStatus(userId, newStatus)

            if (success) {
                Log.d("ProfileVM", "Status update successful. Updating UI state.")

                // 1. Update the local mutable state
                currentStatus = newStatus

                // 2. IMPORTANT: Update the Flow so UI observers (collectAsState) get the new value
                _userProfile.value = _userProfile.value?.copy(onlineStatus = newStatus)

                loadOrders(userId)
            } else {
                Log.e("ProfileVM", "Status update failed on server.")
            }
            isLoading = false
        }
    }


    // DeliveryProfileViewModel.kt
    fun loadOrders(userId: Int) {
        viewModelScope.launch {

            loadTabData(userId, 0)

        }
    }

    fun loadTabData(userId: Int, tabIndex: Int) {
        viewModelScope.launch {
            isLoading = true
            val action = when (tabIndex) {
                0 -> "get_orders"
                1 -> "get_active_orders"
                2 -> "get_delivered_orders"
                else -> "get_orders"
            }

            try {
                val response = repository.fetchOrders(action, userId)

                _orders.value = response
                // Assign the response directly to your state variables
                when (tabIndex) {
                    0 -> allOrders = response
                    1 -> activeOrders = response
                    2 -> deliveredOrders = response
                }
            } catch (e: Exception) {
                Log.e("ProfileVM", "Error: ${e.message}")
            } finally {
                isLoading = false
            }
        }
    }


    // Inside your ViewModel, update the function to handle messages:
    fun acceptOrder(userId: Int, orderId: Int, onResult: (Boolean, String) -> Unit) {
        viewModelScope.launch {
            isLoading = true

            val response = repository.acceptOrder(userId, orderId)

            if (response.status) {
                // If successful, refresh the data to update the UI
                loadTabData(userId, 0) // Refresh All
                loadTabData(userId, 1) // Refresh Active
                onResult(true, response.message ?: "Order accepted successfully")
            } else {
                // Pass the error message back to the UI (e.g., "Limit reached")
                onResult(false, response.message ?: "Failed to accept order")
            }

            isLoading = false
        }
    }

    fun updateOrderStatus(userId: Int, orderId: Int, newStatus: String) {
        viewModelScope.launch {
            isLoading = true
            try {
                val response = repository.updateOrderStatus(userId, orderId, newStatus)

                if (response.status) {
                    // 1. Refresh Active tab so the order state is updated or removed
                    loadTabData(userId, 1)

                    // 2. Refresh Delivered tab (if the status was DELIVERED)
                    if (newStatus == "DELIVERED") {
                        loadTabData(userId, 2)
                    }

                    Log.d("ProfileVM", "Status updated and lists refreshed.")
                } else {
                    Log.e("ProfileVM", "Update failed: ${response.message}")
                }
            } catch (e: Exception) {
                Log.e("ProfileVM", "Error during update: ${e.message}")
            } finally {
                isLoading = false
            }
        }
    }

    fun fetchStatusOptions(userId: Int) {
        viewModelScope.launch {
            try {

                val response = repository.getStatusOptions(userId)

                if (response.status) {
                    assignmentStatusOptions = response.options // No more 'Unresolved reference'
                }
            } catch (e: Exception) {
                // Log or handle error
            }
        }
    }
    fun fetchEarnings(partnerId: Int) {

        viewModelScope.launch {

            isLoading = true

            earnings = repository.fetchEarnings(partnerId)

            isLoading = false
        }
    }

    fun updateDriverLocation(lat: Double, lng: Double) {

        _driverLocation.value = LatLng(lat, lng)


    }

    private val TAG = "DeliveryViewModel"

    fun fetchDashboard(userId: Int) {
        Log.d(TAG, "Fetching dashboard for userId: $userId")

        viewModelScope.launch {
            try {
                val data = repository.getDashboardData(userId)
                if (data != null) {
                    Log.d(TAG, "Dashboard data fetched successfully: $data")
                    _dashboardState.value = data
                } else {
                    Log.e(TAG, "Failed to fetch dashboard data: Response was null")
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error fetching dashboard data", e)
            }
        }
    }
    private fun uriToFile(uri: Uri, context: Context): File {
        val inputStream = context.contentResolver.openInputStream(uri) ?: throw Exception("Invalid URI")
        val file = File(context.cacheDir, "upload_${System.currentTimeMillis()}.jpg")
        inputStream.use { input -> file.outputStream().use { output -> input.copyTo(output) } }
        return file
    }
}