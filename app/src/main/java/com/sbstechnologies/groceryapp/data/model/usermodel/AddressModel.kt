package com.sbstechnologies.groceryapp.data.model.usermodel

import com.google.gson.annotations.SerializedName

data class Address(
    @SerializedName("address_id") val addressId: Int,
    @SerializedName("user_id") val userId: Int,
    @SerializedName("address_type") val addressType: String,
    @SerializedName("contact_name") val contactName: String,
    @SerializedName("mobile") val mobile: String,
    @SerializedName("house_no") val houseNo: String,
    @SerializedName("street") val street: String,
    @SerializedName("landmark") val landmark: String,
    @SerializedName("city") val city: String,
    @SerializedName("state") val state: String,
    val country:String,
    @SerializedName("pincode") val pinCode: String,
    @SerializedName("latitude") val latitude: Double,
    @SerializedName("longitude") val longitude: Double
){
    // This helper property turns your object into a human-readable string
    val formattedAddress: String
        get() = "$contactName, $houseNo, $street, $city, $state - $pinCode"
}
data class BaseResponse<T>(
    val status: Boolean,
    val message: String? = null,
    val data: T? = null
)

// Model for Sending Actions
data class AddressActionRequest(
    @SerializedName("action") val action: String,
    @SerializedName("user_id") val userId: Int,
    // Make these optional (nullable) so they don't break simple actions
    @SerializedName("address_id") val addressId: Int? = null,
    @SerializedName("address_type") val addressType: String? = null,
    @SerializedName("contact_name") val contactName: String? = null,
    @SerializedName("mobile") val mobile: String? = null,
    @SerializedName("house_no") val houseNo: String? = null,
    @SerializedName("street") val street: String? = null,
    @SerializedName("landmark") val landmark: String? = null,
    @SerializedName("city") val city: String? = null,
    @SerializedName("state") val state: String? = null,
    @SerializedName("country") val country: String? = null,
    @SerializedName("pincode") val pincode: String? = null,
    @SerializedName("latitude") val latitude: Double? = null,
    @SerializedName("longitude") val longitude: Double? = null
)
//for map picker
data class StructuredAddress(
    val addressLine: String,
    val city: String,
    val pinCode: String,
    val state: String,
    val country:String,
    val isAvailable: Boolean
)

data class LocationRequest(
    @SerializedName("lat") val lat: Double,
    @SerializedName("lng") val lng: Double
)

data class ServiceResponse(
    @SerializedName("status") val status: Boolean,
    @SerializedName("message") val message: String,
    // These fields are only present if status is true
    @SerializedName("store_name") val storeName: String? = null,
    @SerializedName("distance") val distance: Double? = null
)

data class DeleteAddressRequest(
    @SerializedName("action") val action: String = "delete",
    @SerializedName("user_id") val userId: Int,
    @SerializedName("distance") val distance: Double? = null,
    @SerializedName("address_id") val addressId: Int
)