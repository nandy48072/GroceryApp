package com.sbstechnologies.groceryapp.data.model.vendormodel

import com.google.gson.annotations.SerializedName
import java.io.Serial

// Response from the API
data class EarningsResponse(
    val status: Boolean,
    val data: EarningsData
)

data class EarningsData(
    val today: EarningsValue,
    val week: EarningsValue,
    val month: EarningsValue
)

data class EarningsValue(
    val value: Double,
    val growth: Double
)

data class Payout(
    val date: String,
    val amount: String,
    val status: String
) {
    val amountDouble: Double get() = amount.toDoubleOrNull() ?: 0.0
}

data class PayoutResponse(
    val status: Boolean,
    val data: List<Payout>
)
// Define these to replace your Maps
data class VendorRequest(
    val action: String,
    @SerializedName("store_id")
    val storeId: Int
)

data class PayoutHistoryRequest(
    val action: String = "get_payout_history",
    @SerializedName("store_id")
    val storeId: Int
)