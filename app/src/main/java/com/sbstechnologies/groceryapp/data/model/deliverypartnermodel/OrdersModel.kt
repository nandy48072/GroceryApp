package com.sbstechnologies.groceryapp.data.model.deliverypartnermodel

import com.google.gson.annotations.SerializedName



data class OrderResponse(
    @SerializedName("mode") val mode: String,
    @SerializedName("orders") val orders: List<Order>
)

data class Order(

    @SerializedName("order_id") val orderId: Int,
    @SerializedName("order_number") val orderNumber: String,
    @SerializedName("user_id") val customerId: Int,
    @SerializedName("store_id") val storeId: Int,
    @SerializedName("address_id") val customerAddressId: Int,
    @SerializedName("grand_total") val grandTotal: String,
    @SerializedName("subtotal") val subTotal: String,
    @SerializedName("delivery_charge") val deliveryCharge: String,
    @SerializedName("store_name") val storeName: String? = "Unknown",
    @SerializedName("store_address") val storeAddress : String?= "Unknown",
    @SerializedName("assignment_status") val assignmentStatus:String?,
    @SerializedName("payment_method") val paymentMethod: String? = "N/A",
    @SerializedName("payment_status") val paymentStatus: String? = "N/A",
    @SerializedName("order_status") val orderStatus: String? = "ASSIGNED",
    @SerializedName("house_no") val houseNo: String,

    @SerializedName("street") val street: String,
    @SerializedName("landmark") val landmark :String?,
    @SerializedName("city") val city: String,
    @SerializedName("pincode") val pincode: String,
    @SerializedName("distance") val distance: Double,
    @SerializedName("user_lat") val userLat: Double,
    @SerializedName("user_long") val userLongitude: Double,
    @SerializedName("customer_name") val customerName :String

) {
    val fullAddress: String get() = "$houseNo, $street, $city - $pincode"
}

data class StatusOptionsResponse(val status: Boolean, val options: List<String>)

data class StatusResponse(
    val status: Boolean,
    val message: String? = null // Optional: to capture any error messages from PHP
)

data class ToggleOptionsRequest(

    val action: String = "get_toggle_options",
    @SerializedName("user_id") val userId: Int
)

//offline,online,busy
data class ToggleUpdateRequest(

    val action: String = "toggle_status",
    @SerializedName("user_id") val userId: Int,
    @SerializedName("new_status") val newStatus: String
)

data class OrdersRequest(
    val action: String = "get_orders",
    @SerializedName("user_id") val userId: Int
)


data class AcceptOrderRequest(

    val action: String = "accept_order",
    @SerializedName("order_id") val orderId: Int,
    @SerializedName("user_id") val userId: Int
)

data class StatusRequest(
    @SerializedName("action") val action: String,
    @SerializedName("user_id") val userId: Int
)

data class OrderStatusUpdateRequest(
    @SerializedName("action") val action: String = "update_order_status",
    @SerializedName("user_id") val userId: Int,
    @SerializedName("order_id") val orderId: Int,
    @SerializedName("new_status") val newStatus: String
)