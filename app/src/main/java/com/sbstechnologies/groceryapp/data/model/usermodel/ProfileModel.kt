package com.sbstechnologies.groceryapp.data.model.usermodel

import com.google.gson.annotations.SerializedName

data class ProfileRequest(
    val action: String, // "fetch"
    @SerializedName("user_id") val userId: Int
)

// The overall response from your PHP profile.php
data class ProfileResponse(
    @SerializedName("status") val status: Boolean,
    @SerializedName("user_data") val user: UserProfile?,
    @SerializedName("message") val message: String?
)

// The base response for update actions
data class ProfileBaseResponse(
    @SerializedName("status") val status: Boolean,
    @SerializedName("message") val message: String?
)

// The core User Profile entity
data class UserProfile(
    @SerializedName("user_id") val userId: Int?,
    @SerializedName("full_name") val name: String?,
    @SerializedName("email") val email: String?,
    @SerializedName("mobile") val mobile: String?,
    @SerializedName("profile_image") val profileImage: String?,
    @SerializedName("role_name") val roleName: String?,
    @SerializedName("referral_code") val referralCode: String?,
    @SerializedName("status") val userStatus: String?,
    @SerializedName("date_created") val dateCreated: String?,
    @SerializedName("vehicle_type") val vehicleType: String?,
    @SerializedName("vehicle_number") val vehicleNumber: String?,

)