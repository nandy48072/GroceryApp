package com.sbstechnologies.groceryapp.data.model.vendormodel

import com.google.gson.annotations.SerializedName

data class DashboardResponse(
    @SerializedName("status") val status: Boolean,
    @SerializedName("action") val action: String,
    @SerializedName("data") val data: DashboardData
)

data class DashboardData(
    @SerializedName("cards") val cards: DashboardCards,
    @SerializedName("chart_data") val chartData: List<ChartItem>
)

data class DashboardCards(
    @SerializedName("sales") val sales: StatItem,
    @SerializedName("orders") val orders: StatItem,
    @SerializedName("active_deliveries") val activeDeliveries: StatItem,
    @SerializedName("new_customers") val newCustomers: StatItem
)

data class StatItem(
    @SerializedName("value") val value: Double,
    @SerializedName("growth") val growth: Double
)

data class ChartItem(
    @SerializedName("date") val date: String,
    @SerializedName("total") val total: Double
)