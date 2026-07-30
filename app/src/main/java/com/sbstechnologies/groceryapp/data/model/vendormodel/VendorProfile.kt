package com.sbstechnologies.groceryapp.data.model.vendormodel

import com.google.gson.annotations.SerializedName

data class VendorProfileResponse(
    val status: Boolean,
    val data: VendorProfileData
)

data class VendorProfileData(
    @SerializedName("full_name") val fullName: String?,
    val mobile: String?,
    val email: String?,
    @SerializedName("profile_image") val profileImage: String?,
    @SerializedName("referral_code") val referralCode: String?,
    @SerializedName("store_name") val storeName: String?,
    @SerializedName("owner_name") val ownerName: String?,
    @SerializedName("delivery_radius") val radius:Double?,
    val address: String?
)

data class ApiResponse(
    @SerializedName("status")
    val status: Boolean = false,

    @SerializedName("message")
    val message: String? = null,

    // Captured when the profile update returns the new image name
    @SerializedName("image")
    val image: String? = null,

    // Captured when fetch_profile is successful
    @SerializedName("data")
    val data: VendorProfileData? = null
)

data class ProfileRequest(
    val action: String,
    @SerializedName("user_id")
    val userId: Int
)