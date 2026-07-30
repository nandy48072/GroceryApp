package com.sbstechnologies.groceryapp.data.model.deliverypartnermodel

import com.google.gson.annotations.SerializedName

data class EarningsData(
    @SerializedName("today_earnings")
    val todayEarnings: Double,
    @SerializedName("week_earnings")
    val weekEarnings: Double,
    @SerializedName("month_earnings")
    val monthEarnings: Double,
    @SerializedName("completed_orders")
    val completedOrders: Int
)

data class EarningResponse(
    val status :Boolean,
    val data : EarningsData

)