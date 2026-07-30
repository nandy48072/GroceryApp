package com.sbstechnologies.groceryapp.data.model.vendormodel

import com.google.gson.annotations.SerializedName

data class OrderData(

    @SerializedName("order_id") val orderId: Int,
    @SerializedName("order_number") val orderNumber: String,
    @SerializedName("grand_total") val grandTotal: String,
    @SerializedName("order_status") val orderStatus: String,
    @SerializedName("created_at") val createdAt: String,
    @SerializedName("customer_name") val customerName: String,
    @SerializedName("partner_image") val partnerImage: String?,
    @SerializedName("street") val street: String?,

    @SerializedName("city") val city: String?,
    @SerializedName("partner_name") val partnerName: String?,
    @SerializedName("partner_mobile") val partnerMobile: String?,
    @SerializedName("total_items")val totalItems:Int
)

data class OrderResponse(
    @SerializedName("status") val status: Boolean,
    @SerializedName("action") val action: String,
    @SerializedName("data") val data: List<OrderData>
)

data class OrderRequest(
    val action: String = "get_orders",
    @SerializedName("store_id")
    val storeId: Int
)

data class OrderDetailsResponse(
    @SerializedName("status") val status: Boolean,
    @SerializedName("action") val action: String,
    @SerializedName("data") val orderInfo: OrderInfo
)

data class OrderInfo(
    @SerializedName("order_id") val orderId: Int,
    @SerializedName("order_number") val orderNumber: String,
    @SerializedName("user_id") val userId: Int,
    @SerializedName("store_id") val storeId: Int,
    @SerializedName("address_id") val addressId: Int,
    @SerializedName("subtotal") val subtotal: String,
    @SerializedName("discount_amount") val discountAmount: String,
    @SerializedName("tax_amount") val taxAmount: String,
    @SerializedName("delivery_charge") val deliveryCharge: String,
    @SerializedName("grand_total") val grandTotal: String,
    @SerializedName("payment_status") val paymentStatus: String,
    @SerializedName("order_status") val orderStatus: String,
    @SerializedName("created_at") val createdAt: String,
    @SerializedName("rating") val rating: String?,
    @SerializedName("rating_comment") val ratingComment: String?,
    @SerializedName("customer_name") val customerName: String,
    @SerializedName("customer_mobile") val customerMobile: String,
    @SerializedName("street") val street: String,
    @SerializedName("city") val city: String,
    @SerializedName("state") val state: String,
    @SerializedName("pincode") val pincode: String,
    @SerializedName("full_address") val fullAddress: String,
    @SerializedName("items") val items: List<OrderItemDetails>
)

data class OrderItemDetails(
    @SerializedName("order_item_id") val orderItemId: Int,
    @SerializedName("order_id") val orderId: Int,
    @SerializedName("product_id") val productId: Int,
    @SerializedName("variant_id") val variantId: Int,
    @SerializedName("quantity") val quantity: Int,
    @SerializedName("unit_price") val unitPrice: String,
    @SerializedName("discount_amount") val itemDiscount: String,
    @SerializedName("total_price") val totalPrice: String,
    @SerializedName("image_url") val imageUrl: String,
    @SerializedName("product_name") val productName: String
)

    data class OrderDetailsRequest(
        val action: String = "get_order_details",
        @SerializedName("order_id")
        val orderId: Int
    )

data class StatusRequest(
    val action: String = "get_status_options",
    @SerializedName("order_id")val orderId: Int
)

// Response
data class StatusResponse(
    val status: Boolean,
    val data: List<String> // Matches ["PACKING"]
)

data class StatusUpdateRequest(
    val action: String = "update_status",
    @SerializedName("order_id")
    val orderId: Int,
    val status: String
)

data class UpdateStatusResponse(
    val status: Boolean,
    val data: Boolean
)