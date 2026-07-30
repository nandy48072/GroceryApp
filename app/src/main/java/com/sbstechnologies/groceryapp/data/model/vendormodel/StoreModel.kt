package com.sbstechnologies.groceryapp.data.model.vendormodel

import com.google.gson.annotations.SerializedName

data class Store(
    @SerializedName("store_id") val storeId: Int,
    @SerializedName("store_name") val storeName: String,
    @SerializedName("owner_name") val ownerName: String,
    @SerializedName("mobile") val mobile: String,
    @SerializedName("address") val address: String,
    @SerializedName("latitude") val latitude: String,
    @SerializedName("longitude") val longitude: String,
    @SerializedName("delivery_radius_km") val deliveryRadius: String,
    @SerializedName("status") val status: String,
    @SerializedName("created_at") val createdAt: String
)

data class StoreResponse(
    @SerializedName("status") val status: Boolean,
    @SerializedName("action") val action: String,
    @SerializedName("data") val data: Store?
)