package com.sbstechnologies.groceryapp.data.model.deliverypartnermodel

import com.google.gson.annotations.SerializedName

data class DashboardRequest(val action: String = "get_dashboard", val user_id: Int)

data class DashboardResponse(
    val status: Boolean,
    val data: DashboardData? // Make this nullable
)

data class DashboardData(
    @SerializedName("today_earnings")
    val todayEarnings: Double,
    @SerializedName("total_earnings")
    val totalEarnings: Double,
    @SerializedName("today_completed_orders")
    val todayCompletedOrders: Int,
    @SerializedName("total_completed_orders")
    val totalCompletedOrders: Int,
    @SerializedName("new_orders_count")
    val newOrdersCount: Int,
    @SerializedName("active_orders_count")
    val activeOrdersCount: Int
)