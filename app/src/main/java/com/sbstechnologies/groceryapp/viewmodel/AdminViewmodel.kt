package com.sbstechnologies.groceryapp.viewmodel

import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.sbstechnologies.groceryapp.data.model.vendormodel.DashboardData
import com.sbstechnologies.groceryapp.data.model.adminmodel.*
import com.sbstechnologies.groceryapp.repository.AdminRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch


// AdminUiState.kt
sealed class AdminUiState {
    object Loading : AdminUiState()

    data class Success(
        val dashboardData: DashboardData // Replace with your actual data model
    ) : AdminUiState()

    data class Error(val message: String) : AdminUiState()
}
// com.sbstechnologies.groceryapp.viewmodel.AdminViewModel
class AdminViewModel(private val repository: AdminRepository) : ViewModel() {
    private val _uiState = MutableStateFlow<DashboardData?>(null)
    val uiState = _uiState.asStateFlow()

    private val _allStores = MutableStateFlow<List<AdminStore>>(emptyList())
    val allStores = _allStores.asStateFlow()

    private val _selectedStore = MutableStateFlow<AdminStore?>(null)
    val selectedStore = _selectedStore.asStateFlow()

    private val TAG = "AdminViewModel_Debug"
    var currentRange by mutableStateOf("today")

    private val _users = MutableStateFlow<List<UserDetails>>(emptyList())
    val users: StateFlow<List<UserDetails>> = _users.asStateFlow()



    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _roles = MutableStateFlow<List<Role>>(emptyList())
    val roles: StateFlow<List<Role>> = _roles

    private val _storeItems = MutableStateFlow<List<Product>>(emptyList())
    val storeItems: StateFlow<List<Product>> = _storeItems.asStateFlow()

    private val _inactiveItems = MutableStateFlow<UnauthorizedResponse?>(null)
    val inactiveItems = _inactiveItems.asStateFlow()

    private val _searchResults = MutableStateFlow<List<Product>>(emptyList())
    val searchResults = _searchResults.asStateFlow()


    fun loadAllStores() {
        viewModelScope.launch {
            val stores = repository.getAllStores()
            Log.d(TAG, "Fetched ${stores.size} stores")
            _allStores.value = stores

            // ADD THIS: Trigger initial load for "All Stores" (ID 0)
            // This ensures the screen isn't empty on arrival
            loadDashboard(0, currentRange)
        }
    }
    fun onStoreSelected(store: AdminStore) {
        Log.d(TAG, "Store selected: ${store.storeName} (ID: ${store.storeId})")
        _selectedStore.value = store
        loadDashboard(store.storeId, currentRange)
    }
    fun loadDashboard(storeId: Int, range: String) {
        Log.d(TAG, "Loading dashboard for StoreID: $storeId, Range: $range")
        viewModelScope.launch {
            val data = repository.getAdminDashboard(storeId, range)
            if (data != null) {
                Log.d(TAG, "Dashboard data received successfully")
                _uiState.value = data
            } else {
                Log.e(TAG, "Dashboard data is NULL for StoreID: $storeId")
                _uiState.value = null
            }
        }
    }

    fun loadAllUsers() {
        viewModelScope.launch {
            _isLoading.value = true
            repository.fetchAllUsers()
                .onSuccess { _users.value = it }
                .onFailure { /* Handle error */ }
            _isLoading.value = false
        }
    }

    fun loadRoles() {
        viewModelScope.launch {
            try {
                val response = repository.fetchRoles()
                if (response.isSuccessful && response.body()?.status == true) {
                    _roles.value = response.body()?.data ?: emptyList()
                }
            } catch (e: Exception) {
                // Log error
            }
        }
    }


    // AdminViewModel.kt
    fun updateUserRole(userId: Long, roleId: String) {
        Log.d("UpdateDebug", "inside viewmodel")
        viewModelScope.launch {
            try {
                val response = repository.updateUserRole(userId, roleId)

                // LOG THE RAW RESPONSE
                Log.d("UpdateDebug", "Is Success: ${response.isSuccessful}")
                Log.d("UpdateDebug", "Raw Body: ${response.body()}")
                Log.d("UpdateDebug", "Error Body: ${response.errorBody()?.string()}")

                if (response.isSuccessful && response.body()?.status == true) {
                    loadAllUsers()
                }
            } catch (e: Exception) {
                android.util.Log.e("UpdateDebug", "Exception: ${e.message}")
            }
        }
    }
    fun loadStoreProducts(storeId: Int) {
        // 1. Optional: Set to empty or loading state to give user feedback
        _storeItems.value = emptyList()

        Log.d("DEBUG_LOG", "Fetching products for Store ID: $storeId")

        viewModelScope.launch {
            try {
                val items = repository.fetchProducts(storeId)

                // 2. Verify we actually got data
                Log.d("DEBUG_LOG", "Received ${items.size} items from API")

                // 3. Update the state
                // StateFlow only updates if the new value is different from the old one
                _storeItems.value = items

            } catch (e: Exception) {
                Log.e("DEBUG_LOG", "Error fetching products: ${e.message}")
                _storeItems.value = emptyList()
            }
        }
    }

    fun loadUnauthorizedItems() {
        viewModelScope.launch {

            Log.d("ApprovalDebug", "Fetching items from repository...")
            _isLoading.value = true
            repository.fetchUnauthorizedItems() // Ensure this calls the Repo method
                .onSuccess { response ->
                    if (response.status) {
                        _inactiveItems.value = response
                    }
                }
                .onFailure { error ->
                    Log.e("AdminViewModel", "Error fetching inactive items: ${error.message}")
                }
            _isLoading.value = false
        }
    }

    // 3. Approval function
    fun approveItem(type: String, id: Int) {
        viewModelScope.launch {
            repository.approveItem(type, id)
                .onSuccess {
                    // Refresh the list after successful approval
                    loadUnauthorizedItems()
                }
                .onFailure { error ->
                    Log.e("AdminViewModel", "Approval failed: ${error.message}")
                }
        }
    }

    fun searchProducts(query: String) {
        if (query.isBlank()) {
            _searchResults.value = emptyList()
            return
        }
        viewModelScope.launch {
            val results = repository.searchProducts(query)
            // Flatten SearchProduct to Product for the UI
            _searchResults.value = results.map { it.toProduct() }
        }
    }

    private fun SearchProduct.toProduct(): Product {
        val firstVariant = this.variants?.firstOrNull()
        return Product(
            productId = this.productId,
            productName = this.productName,
            imageUrl = this.imageUrl, // This will now correctly receive "apple.png"
            variantName = firstVariant?.variantName ?: "",
            variantId = firstVariant?.variantId,
            sellingPrice = firstVariant?.sellingPrice?.toString() ?: "0.0",
            stockQty = firstVariant?.stockQty ?: 0,
            sku = "",
            status = this.status ?: "ACTIVE"
        )
    }

//    fun updateProductStatus(productId: Int, newStatus: String) {
//        viewModelScope.launch {
//            val success = repository.updateProductStatus(productId, newStatus)
//            if (success) {
//                // Refresh list after successful update
//                // You may need to track the current store ID
//                // loadStoreProducts(currentStoreId)
//            }
//        }
//    }
}

// com.sbstechnologies.groceryapp.viewmodel.AdminViewModelFactory
class AdminViewModelFactory(private val repository: AdminRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(AdminViewModel::class.java)) {
            return AdminViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}