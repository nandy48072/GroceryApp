package com.sbstechnologies.groceryapp.data.model.vendormodel

import com.google.gson.annotations.SerializedName


data class CustomerResponse(
    @SerializedName("status")
    val status: Boolean,

    @SerializedName("data")
    val data: List<Customer>
)

data class Customer(
    @SerializedName("user_id")
    val userId: Int,

    @SerializedName("full_name")
    val fullName: String,

    @SerializedName("mobile")
    val mobile: String,

    @SerializedName("profile_image")
    val profileImage: String?,

    @SerializedName("total_orders")
    val totalOrders: Int
)
data class CustomerRequest(
    val action: String = "get_customers",
    @SerializedName("store_id")
    val storeId: Int
)