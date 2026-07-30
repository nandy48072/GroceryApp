package com.sbstechnologies.groceryapp.viewmodel

import android.content.Context
import android.location.Geocoder
import android.net.Uri
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.sbstechnologies.groceryapp.repository.VendorRepository
import androidx.lifecycle.viewModelScope
import com.sbstechnologies.groceryapp.data.model.adminmodel.Product
import com.sbstechnologies.groceryapp.data.model.vendormodel.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import java.io.File

class VendorViewModel(private val repository: VendorRepository) : ViewModel() {

    var isStoreOpen by mutableStateOf(false)

    var storeName by mutableStateOf("")

    private val _store = MutableStateFlow<Store?>(null)
    val store: StateFlow<Store?> = _store.asStateFlow()

    private val _uiState = MutableStateFlow<DashboardData?>(null)
    val uiState = _uiState.asStateFlow()
    var currentRange by mutableStateOf("today")
        private set

    //category
    private val _categories = MutableLiveData<List<SubCategory>>()
    val categories: LiveData<List<SubCategory>> = _categories

    private val _error = MutableLiveData<String>()
    val error: LiveData<String> = _error

    private val _orders = MutableStateFlow<List<OrderData>>(emptyList())
    val orders: StateFlow<List<OrderData>> = _orders.asStateFlow()

    // In your VendorViewModel
    private val _orderDetails = MutableStateFlow<OrderInfo?>(null)
    val orderDetails: StateFlow<OrderInfo?> = _orderDetails.asStateFlow()


    private val _availableStatuses = MutableStateFlow<List<String>>(emptyList())
    val availableStatuses = _availableStatuses.asStateFlow()

    private val _earnings = MutableStateFlow<EarningsData?>(null)
    val earnings = _earnings.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()
    private val _payouts = MutableStateFlow<List<Payout>>(emptyList())
    val payouts = _payouts.asStateFlow()

    private val _customers = MutableStateFlow<List<Customer>>(emptyList())
    val customers = _customers.asStateFlow()

     private val _deliveryData = MutableStateFlow<DeliveryPartnerResponse?>(null)
    val deliveryData: StateFlow<DeliveryPartnerResponse?> = _deliveryData

    private val _storeItems = MutableStateFlow<List<Product>>(emptyList())
    val storeItems: StateFlow<List<Product>> = _storeItems.asStateFlow()


    private val _categoryList = MutableStateFlow<List<CategoryList>>(emptyList())
    val categoriesList = _categoryList.asStateFlow()


    private val _vendorProfile = MutableStateFlow<VendorProfileData?>(null)
    val vendorProfile: StateFlow<VendorProfileData?> = _vendorProfile

    private val _uploadState = MutableStateFlow<String?>(null)
    val uploadState = _uploadState.asStateFlow()

    private val _inventoryState = MutableStateFlow<InventoryResponse?>(null)


    val inventoryState: StateFlow<InventoryResponse?> = _inventoryState.asStateFlow()


    private val _notificationState = MutableStateFlow<List<NotificationItem>?>(null)
    val notificationState: StateFlow<List<NotificationItem>?> = _notificationState
    // Inside your ViewModel
    // Inside your ViewModel

    fun onRangeSelected(newRange: String) {
        currentRange = newRange
        // Re-fetch using the storeId and the new range
        _store.value?.storeId?.let { id ->
            loadDashboard(id, newRange)
        }
    }

    fun saveCategory(name: String, slug: String, desc: String, order: String, uri: Uri?, context: Context, userId: Int) {

        viewModelScope.launch {

            _isLoading.value = true

            _uploadState.value = null // Reset previous state

            try {
                // repository.uploadCategory should return a Boolean (success/fail)
                val isSuccess = repository.uploadCategory(context, name, slug, desc, order, uri)

                if (isSuccess) {

                    _uploadState.value = "Category added successfully!"

                    // Force a refresh of the category list
                    // We clear the list so loadCategories() fetches fresh data from the server

                    _categoryList.value = emptyList()

                    loadCategories(userId)
                } else {

                    _uploadState.value = "Failed to upload category."
                }
            } catch (e: Exception) {

                _uploadState.value = "Error: ${e.message}"

            } finally {

                _isLoading.value = false
            }
        }
    }
    fun fetchStoreDetails(mobile: String) {

        Log.d("VendorAPI", "fetchStoreDetails: Sending mobile -> $mobile")

        viewModelScope.launch {

            try {

                val response = repository.getStoreByMobile(mobile)

                Log.d("VendorAPI", "fetchStoreDetails: Received response status -> ${response.status}")

                if (response.status) {

                    _store.value = response.data

                    Log.d("VendorAPI", "fetchStoreDetails: Store updated: ${_store.value?.storeName}")

                } else {

                    Log.w("VendorAPI", "fetchStoreDetails: API returned failure for mobile: $mobile")
                }
            } catch (e: Exception) {

                Log.e("VendorAPI", "fetchStoreDetails: Error -> ${e.message}")


            }
        }
    }
    fun loadDashboard(storeId: Int, range: String = "today") {

        Log.d("VendorAPI", "loadDashboard: Sending storeId -> $storeId, range -> $range")

        viewModelScope.launch {

            try {

                val response = repository.fetchDashboard(storeId, range)

                Log.d("VendorAPI", "loadDashboard: Received response status -> ${response.status}")

                if (response.status) {

                    _uiState.value = response.data

                    Log.d("VendorAPI", "loadDashboard: Dashboard data updated successfully")

                } else {

                    Log.w("VendorAPI", "loadDashboard: API returned failure for storeId: $storeId")
                }
            } catch (e: Exception) {

                Log.e("VendorAPI", "loadDashboard: Error -> ${e.message}")

                e.printStackTrace()
            }
        }
    }

    fun loadTopCategories() {

        viewModelScope.launch {

            repository.getTopCategories()

                .onSuccess { _categories.value = it }

                .onFailure { _error.value = it.message }
        }
    }

    fun fetchOrders(storeId: Int) {

        viewModelScope.launch {

            try {

                val orders = repository.getOrders(storeId)

                _orders.value = orders

            } catch (e: Exception) {

                Log.e("OrderAPI", "Error: ${e.message}")
            }
        }
    }

    fun getOrderDetails(orderId: Int) {

        viewModelScope.launch {

            _orderDetails.value = repository.fetchOrderDetails(orderId)
        }
    }
    fun fetchStatusOptions(orderId: Int) {

        Log.d("STATUS_DEBUG", "Fetching options for orderId: $orderId")

        viewModelScope.launch {

            _isLoading.value = true

            try {

                val statuses = repository.getStatusOptions(orderId)


                Log.d("STATUS_DEBUG", "Received statuses: $statuses")

                _availableStatuses.value = statuses

            } catch (e: Exception) {

                _availableStatuses.value = emptyList()

                Log.e("STATUS_DEBUG", "Failed to fetch: ${e.message}")

            } finally {

                _isLoading.value = false
            }
        }
    }
    fun updateOrderStatus(orderId: Int, newStatus: String) {

        Log.d("UPDATE_DEBUG", "Attempting to update Order $orderId to $newStatus")

        viewModelScope.launch {

            try {

                val success = repository.updateOrderStatus(orderId, newStatus)

                if (success) {

                    getOrderDetails(orderId)

                    fetchStatusOptions(orderId)

                    _store.value?.storeId?.let { id ->

                        fetchOrders(id
                        )
                    }

                    Log.d("UPDATE_DEBUG", "Successfully refreshed UI data")

                } else {

                    Log.e("UPDATE_DEBUG", "Update failed: Repository returned false")
                }
            } catch (e: Exception) {

                Log.e("UPDATE_DEBUG", "Update error: ${e.message}")
            }
        }
    }

    fun fetchAllVendorData(storeId: Int) {

        viewModelScope.launch {

            _isLoading.value = true

            try {

                val earnings = repository.getStoreEarnings(storeId)

                val payouts = repository.getPayoutHistory(storeId)

                _earnings.value = earnings

                _payouts.value = payouts

            } catch (e: Exception) {

                android.util.Log.e("API_ERROR", "Fetch failed: ${e.message}")

            } finally {

                _isLoading.value = false
            }
        }
    }

    fun fetchCustomers(storeId: Int) {

        viewModelScope.launch {

            _isLoading.value = true

            try {

                val data = repository.getCustomers(storeId)

                _customers.value = data

            } catch (e: Exception) {

                _customers.value = emptyList()

            } finally {

                _isLoading.value = false
            }
        }
    }

    fun fetchDeliveryPartners(storeId: Int) {

        viewModelScope.launch {

            try {

                val data = repository.getDeliveryPartners(storeId)

                _deliveryData.value = data

            } catch (e: Exception) {

                _deliveryData.value = null
            }
        }
    }

    fun loadStoreProducts(storeId: Int) {

        viewModelScope.launch {

            try {

                val items = repository.fetchProducts(storeId)

                _storeItems.value = items

            } catch (e: Exception) {
                // Handle potential network or parsing errors here
                _storeItems.value = emptyList()
            }
        }
    }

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


    // Ensure this matches exactly
    fun saveSubCategory(context: Context, parentId: Int, name: String, slug: String, uri: Uri?) {
        viewModelScope.launch {
            _isLoading.value = true

            // Add log to check inputs
            Log.d("VendorViewModel", "saveSubCategory: parentId=$parentId, name=$name, slug=$slug, uri=$uri")

            try {
                val isSuccess = repository.uploadSubCategory(context, parentId, name, slug, uri)
                Log.d("VendorViewModel", "saveSubCategory success status: $isSuccess")

                _uploadState.value = if (isSuccess) "Sub-Category added successfully!" else "Failed!"
            } catch (e: Exception) {
                Log.e("VendorViewModel", "Error in saveSubCategory", e)
                _uploadState.value = "Error: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    // Inside VendorViewModel.kt
    fun clearUploadState() {

        _uploadState.value = null
    }


    fun saveProduct(
        context: Context, catId: Int, subCatId: Int, brand: String, name: String,
        desc: String,storeId:Int, varName: String,sku: String, weight: String, unit: String,
        price: Double, mrp: Double, tax: Double, stock: Int, uri: Uri?
    ) {

        viewModelScope.launch {
            _isLoading.value = true

            // Add log to check all product fields
            Log.d("VendorViewModel", "saveProduct: name=$name, brand=$brand, price=$price, stock=$stock, storeId=$storeId")

            try {
                val success = repository.uploadProduct(
                    context, catId, subCatId, brand, name, desc, storeId,
                    varName,sku, weight, unit, price, mrp, tax, stock, uri
                )

                Log.d("VendorViewModel", "saveProduct success status: $success")
                _uploadState.value = if (success) "Product added successfully!" else "Failed to add product"
            } catch (e: Exception) {
                Log.e("VendorViewModel", "Exception in saveProduct", e)
                _uploadState.value = "Error: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }


    fun updateStock(variantId: Int, currentQty: Int, amountToAddOrRemove: Int,storeId:Int, onResult: (String) -> Unit) {

        val newTotal = currentQty + amountToAddOrRemove

        if (newTotal < 0) {

            onResult("Error: Cannot have negative stock")

            return
        }

        Log.d("API_DEBUG", "Sending Request: VariantId=$variantId, StoreId=$storeId, NewTotal=$newTotal")

        viewModelScope.launch {

            try {
                Log.d(
                    "API_DEBUG",
                    "Sending Request: VariantId=$variantId, StoreId=$storeId, NewTotal=$newTotal"
                )

                val result = repository.updateStock(variantId, storeId, newTotal)

                result.onSuccess {

                    Log.d("API_DEBUG", "Success Response: $it")

                    onResult("Success: $it")

                    loadCategories(userId = 1)

                    loadStoreProducts(storeId)
                }

                    .onFailure {
                        Log.e("API_DEBUG", "Server Error Body: ${it.message}")

                        onResult("Failed: ${it.message}")
                    }
            }
            catch (e: Exception) {

                Log.e("API_DEBUG", "Exception: ${e.message}")

                onResult("Failed: ${e.message}")
            }
        }
    }

    fun loadProfile(userId: Int) {

        Log.d("ProfileDebug", "ViewModel: Attempting to fetch profile for userId: $userId")

        viewModelScope.launch {

            try {
                val response = repository.fetchVendorProfile(userId)

                if (response?.status == true) {

                    Log.d("ProfileDebug", "ViewModel: API Call Successful. Data: ${response.data}")

                    _vendorProfile.value = response.data


                } else {
                    Log.e("ProfileDebug", "ViewModel: API Error: ${response?.data} ")
                }
            }
            catch (e: Exception) {
                Log.e("ProfileDebug", "ViewModel: Network Exception: ${e.localizedMessage}")
            }
        }
    }


    fun updateVendorProfile(
        userId: Int,
        name: String? = null,
        storeName: String? = null,
        address: String? = null,
        lat: Double? = null, // Added
        lon: Double? = null, // Added
        uri: Uri? = null,
        context: Context? = null,
        deliveryRadius: Double? = 0.0
    ) {
        viewModelScope.launch {
            // 1. Prepare Image Part (Only if URI is provided)
            var imagePart: MultipartBody.Part? = null
            if (uri != null && context != null) {
                val file = uriToFile(uri, context)
                imagePart = MultipartBody.Part.createFormData(
                    "profile_image", file.name, file.asRequestBody("image/*".toMediaTypeOrNull())
                )
            }

            // 2. Call repository
            val success = repository.updateVendorProfileData(
                userId, name, storeName, address, lat, lon, imagePart,deliveryRadius
            )

            if (success) {
                loadProfile(userId)
            }
        }
    }

    fun getLatLngFromAddress(context: Context, addressString: String): Pair<Double, Double>? {

        return try {
            val geocoder = Geocoder(context)
            val addresses = geocoder.getFromLocationName(addressString, 1)
            if (!addresses.isNullOrEmpty()) {
                Pair(addresses[0].latitude, addresses[0].longitude)
            } else null
        } catch (e: Exception) {
            null
        }
    }


    fun loadInventory(storeId: Int) {
        viewModelScope.launch {
            try {
                // Call repository to get data
                val response = repository.fetchInventory(storeId)
                if (response.status) {
                    _inventoryState.value = response
                }
            } catch (e: Exception) {
                // Handle potential network or parsing exceptions
                Log.e("InventoryViewModel", "Error loading inventory: ${e.message}")
            }
        }
    }

    fun loadNotifications(storeId: Int) {
        viewModelScope.launch {
            val response = repository.getNotifications(storeId)
            _notificationState.value = response?.data // Make sure this list is passed to your UI
        }
    }

    // In VendorViewModel.kt
    fun updateStoreStatus(status: String, mobile: String, userId: Int) {
        Log.d("StatusDebug", "ViewModel: Calling updateStoreStatus for mobile $mobile with status $status")

        viewModelScope.launch {
            try {
                val response = repository.updateStoreStatus(mobile = mobile, status = status)

                Log.d("StatusDebug", "ViewModel: Repository returned status: ${response.status}, message: ${response.message}")

                if (response.status) {
                    loadProfile(userId)
                    fetchStoreDetails(mobile)
                } else {
                    Log.e("StatusDebug", "ViewModel: Status update API returned failure: ${response.message}")
                }
            } catch (e: Exception) {
                Log.e("StatusDebug", "ViewModel: Exception during API call: ${e.message}")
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
class VendorViewModelFactory(private val repository: VendorRepository) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {

        if (modelClass.isAssignableFrom(VendorViewModel::class.java)) {

            @Suppress("UNCHECKED_CAST")

            return VendorViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}