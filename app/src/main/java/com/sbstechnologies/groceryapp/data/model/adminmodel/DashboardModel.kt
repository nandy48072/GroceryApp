package com.sbstechnologies.groceryapp.data.model.adminmodel


import com.sbstechnologies.groceryapp.data.model.vendormodel.DashboardData


import com.google.gson.annotations.SerializedName

data class AdminRequest(val action: String = "get_all_stores")

data class AdminDashboardRequest(
    val action: String = "dashboard",
    @SerializedName("store_id")
    val storeId: Int,
    val range: String
)
data class AdminDashboardResponse(
    val status: Boolean,
    val message: String? = null,
    val data: DashboardData? = null
)


data class AdminStore(
    @SerializedName("store_id") val storeId: Int,
    @SerializedName("store_name") val storeName: String,
    @SerializedName("owner_name") val ownerName: String? = "",
    @SerializedName("mobile") val mobile: String? = "",
    @SerializedName("address") val address: String? = "",
    @SerializedName("latitude") val latitude: String? = "",
    @SerializedName("longitude") val longitude: String? = "",
    @SerializedName("delivery_radius_km") val deliveryRadius: String? = "",
    @SerializedName("status") val status: String? = "",
    @SerializedName("created_at") val createdAt: String? = ""
)
data class StoreListResponse(
    val status: Boolean,
    val data: List<AdminStore> // Use AdminStore, not Store
)
data class Store(
    val storeId: Int,
    val storeName: String,
    val ownerName: String,
    val mobile: String,
    val status: String? = null,      // Add ?
    val createdAt: String? = null,   // Add ?
    val deliveryRadius: Double? = 0.0, // Add ?
    val longitude: Double? = 0.0     // Add ?
)