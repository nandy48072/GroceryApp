package com.sbstechnologies.groceryapp.data.model.vendormodel

data class NotificationResponse(
    val status: Boolean,
    val data: List<NotificationItem>
)

data class NotificationItem(
    val type: String, // "ORDER" or "STOCK"
    val title: String,
    val message: String,
    val created_at: String
)