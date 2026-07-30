package com.sbstechnologies.groceryapp.data.model.usermodel

import com.google.gson.annotations.SerializedName


data class AuthUserResponse(
    @SerializedName("user_id")val userId: Int,
    @SerializedName("full_name") val fullName: String,
    val mobile: String,
    val email: String?,
    @SerializedName("profile_image")val imageUrl:String?,
    val status: String,
    @SerializedName("session_token") val sessionToken: String?,
    @SerializedName("role_id") val roleId: Int, // Added annotation
    @SerializedName("referral_code") val referralCode: String?, // Added annotation
    @SerializedName("role_name") val roleName: String?
)

    data class UserSessionDetails(

        val userId: Int,
        val fullName: String,
        val mobile: String,
        val image:String?,
        val token: String?,
        val roleId:Int?,
        val referralCode:String?,
        val roleName: String?

    )
