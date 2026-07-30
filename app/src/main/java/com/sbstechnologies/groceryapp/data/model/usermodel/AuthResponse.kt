package com.sbstechnologies.groceryapp.data.model.usermodel

import com.google.gson.annotations.SerializedName


data class UserRoleResponse(
    @SerializedName("status")
    val status: Boolean,

    @SerializedName("user_id")
    val userId: Int?,

    @SerializedName("role_name")
    val roleName: String?
)

enum class DeviceType(val value: String) {
    MOBILE("MOBILE"),
    TABLET("TABLET"),
    WEB("WEB"),
    DESKTOP("DESKTOP")
}

data class SendOtpRequest(
    val action: String = "send",
    val mobile: String
)

// Request for OTP Verify
data class VerifyOtpRequest(

    val action: String = "verify",
    val mobile: String,
    val otp: Int,
    @SerializedName("device_name")
    val deviceName: String,
    @SerializedName("device_type") val deviceType: String = DeviceType.MOBILE.value

)

data class SendOtpResponse(
    val status: Boolean,
    val message: String,
    val otp: Int
)

// Response for Verification
data class VerifyOtpResponse(
    val status: Boolean,
    @SerializedName("is_new_user")
    val isNewUser: Boolean?, // Present if user is not registered
    @SerializedName("session_token")
    val sessionToken: String?, // Present if user is registered
    val user: AuthUserResponse?    // Present if user is registered
)

fun AuthUserResponse.toUserSession(): UserSessionDetails? {
    // 1. Validate status
    if (this.status != "ACTIVE") return null

    // 2. Map to your storage model
    return UserSessionDetails(
        userId = this.userId,
        fullName = this.fullName,
        mobile = this.mobile,
        image = this.imageUrl,
        token = this.sessionToken ?: "",
        roleId = this.roleId?:0,
        referralCode =this.referralCode ?: "",
        roleName = this.roleName ?:""
    )
}

data class LogoutRequest(
    @SerializedName("user_id") val userId: String,
    @SerializedName("access_token") val accessToken: String
)
data class LogoutResponse(
    val status: Boolean,
    val message: String
)

data class RegisterRequest(
    @SerializedName("full_name") val fullName: String,
    @SerializedName("mobile") val mobile: String,
    @SerializedName("email") val email: String,
    @SerializedName("device_name") val deviceName: String,
    @SerializedName("device_type") val deviceType: String
)


data class RegisterResponse(
    @SerializedName("status") val status: Boolean,
    @SerializedName("message") val message: String?,
    // Changed from Boolean to String
    @SerializedName("session_token") val token: String?,
    @SerializedName("user") val user: AuthUserResponse?
)