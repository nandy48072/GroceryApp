package com.sbstechnologies.groceryapp.data.model.usermodel

import com.google.gson.annotations.SerializedName

data class PaymentGateway(
    @SerializedName("id") val id: Int,
    @SerializedName("s_no") val sNo: String,
    @SerializedName("name") val name: String,
    @SerializedName("short_name") val shortName: String,
    @SerializedName("icon_url") val iconUrl: String,
    @SerializedName("description") val description: String
)

data class PaymentResponse(
    val status: Boolean,
    val data: List<PaymentGateway>
)