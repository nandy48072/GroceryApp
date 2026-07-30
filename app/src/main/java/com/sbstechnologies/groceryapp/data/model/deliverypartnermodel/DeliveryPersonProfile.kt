package com.sbstechnologies.groceryapp.data.model.deliverypartnermodel

import com.google.gson.annotations.SerializedName

data class UpdateResponse(

    @SerializedName("status") val status: Boolean,
    @SerializedName("message") val message: String?,
    @SerializedName("image") val image: String? // Nullable as per your JSON
)

data class FetchResponse(

    @SerializedName("status") val status: Boolean,
    @SerializedName("data") val data: ProfileData?
)

data class ProfileData(

    @SerializedName("full_name") val fullName: String?,
    @SerializedName("email") val email: String?,
    @SerializedName("mobile") val mobile: String?,
    @SerializedName("profile_image") val profileImage: String?,
    @SerializedName("vehicle_type") val vehicleType: String?,
    @SerializedName("vehicle_number") val vehicleNumber: String?,
    @SerializedName("referral_code") val referralCode: String?,
    @SerializedName("online_status") val onlineStatus: String?,
)

data class VehicleTypeResponse(

    @SerializedName("status") val status: Boolean,
    @SerializedName("message") val message: String?,
    @SerializedName("data") val data: List<String>?
)