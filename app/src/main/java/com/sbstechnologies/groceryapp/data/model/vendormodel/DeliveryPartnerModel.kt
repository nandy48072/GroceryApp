package com.sbstechnologies.groceryapp.data.model.vendormodel

import com.google.gson.annotations.SerializedName

// Request model
data class DeliveryPartnerRequest(
    val action: String = "get_delivery_partners",
    val store_id: Int
)

// Response models
data class DeliveryPartnerResponse(
    val status: Boolean,
    val summary: DeliverySummary,
    val riders: List<DeliveryPartner>
)

data class DeliverySummary(
    @SerializedName("total_riders") val totalRiders: String,
    val online: String,
    @SerializedName("on_delivery") val onDelivery: String
)

data class DeliveryPartner(
    @SerializedName("full_name") val fullName: String,
    @SerializedName("online_status") val onlineStatus: String,
    @SerializedName("vehicle_type") val vehicleType: String,
    @SerializedName("profile_image") val profileImage:String,
    @SerializedName("mobile") val mobile:String,
    @SerializedName("vehicle_number") val vehicleNumber: String
)

data class StoreSummaryResponse(
    val status: Boolean,
    @SerializedName("summary") val summary: StoreSummary
)

data class StoreSummary(
    @SerializedName("total_store_riders") val total: String,
    @SerializedName("online_store_riders") val online: String,
    @SerializedName("store_on_delivery") val onDelivery: String
)