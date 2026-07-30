package com.sbstechnologies.groceryapp.data.model.adminmodel

import com.google.gson.annotations.SerializedName

data class UserDetails(
    @SerializedName("user_id") val userId: String,
    @SerializedName("full_name") val fullName: String,
    @SerializedName("mobile") val mobile: String,
    @SerializedName("email") val email: String,
    @SerializedName("profile_image") val profileImage: String?,
    @SerializedName("created_at") val createdAt: String,
    @SerializedName("role_name") val roleName: String
)
data class UserResponse(
    @SerializedName("status") val status: Boolean,
    @SerializedName("data") val data: List<UserDetails>
)