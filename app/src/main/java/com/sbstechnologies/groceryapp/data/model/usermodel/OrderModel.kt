package com.sbstechnologies.groceryapp.data.model.usermodel

import com.google.gson.annotations.SerializedName

//data class OrderRequest(
//    @SerializedName("user_id") val userId: Int,
//    @SerializedName("cart_id") val cartId: Int,
//    @SerializedName("address_id") val addressId: Int,
//    @SerializedName("subtotal") val subtotal: Double,
//    @SerializedName("discount_amount") val discountAmount: Double,
//    @SerializedName("tax_amount") val taxAmount: Double,
//    @SerializedName("delivery_charge") val deliveryCharge: Double,
//    @SerializedName("grand_total") val grandTotal: Double,
//    @SerializedName("cart_items") val cartItems: List<OrderItemRequest>,
//    @SerializedName("couponDetails") val couponDetails: CouponInfo?
//)


data class OrderRequest(
    @SerializedName("user_id") val userId: Int,
    @SerializedName("cart_id") val cartId: Int,
    @SerializedName("address_id") val addressId: Int,
    @SerializedName("payment_method") val paymentMethod: String,
    @SerializedName("payment_status") val paymentStatus: String,
    @SerializedName("transaction_id") val transactionId: String?, // Nullable
    @SerializedName("coupon_details") val couponDetails: CouponInfo?
)

data class OrderItemRequest(
    @SerializedName("product_id") val productId: Int,
    @SerializedName("variant_id") val variantId: Int,
    @SerializedName("qty") val qty: Int,
    @SerializedName("unit_price") val price: Double,
    @SerializedName("discount_amount") val discount: Double, // This targets PHP's discount_amount
    @SerializedName("total_price") val total: Double
)

// FIX: Added @SerializedName to force Android to send the exact database keys
data class CouponInfo(
    @SerializedName("offer_name") val name: String,
    @SerializedName("discount_type") val type: String,
    @SerializedName("discount_value") val value: Double,
    @SerializedName("discount_amount") val discountAmount: Double
)

data class OrderResponse(
    @SerializedName("status") val status: Boolean,
    @SerializedName("data") val data: OrderData
)

data class OrderData(
    @SerializedName("order_id") val orderId: Int,
    @SerializedName("order_number") val orderNumber: String,
    @SerializedName("grand_total") val grandTotal: String,
    @SerializedName("payment_method") val paymentMethod: String,
    @SerializedName("cart_items") val cartItems: List<OrderCartItem>
)

    data class OrderCartItem(
        @SerializedName("product_name") val productName: String,
        @SerializedName("quantity") val qty: Int,
        @SerializedName("total_price") val totalPrice: String,
        @SerializedName("image_url") val imageUrl: String?,

        // Default values = 0 prevent crashes if the API response is missing these
        @SerializedName("product_id") val productId: Int = 0,
        @SerializedName("variant_id") val variantId: Int = 0,
        @SerializedName("store_id") val storeId: Int = 0
    )
data class OrderHistoryResponse(
    @SerializedName("order_id") val orderId: Int,
    @SerializedName("order_number") val orderNumber: String,
    @SerializedName("order_status") val orderStatus: String,
    @SerializedName("grand_total") val grandTotal: Double,
    @SerializedName("payment_method") val paymentMethod: String,
    @SerializedName("payment_status") val paymentStatus: String, // Add this
    @SerializedName("created_at") val createdAt: String,
    @SerializedName("rating") val rating: Int? = null,
    @SerializedName("rating_comment") val ratingComment: String? = null,
    @SerializedName("items") val items: List<OrderCartItem>? = null
)

data class OrderActionRequest(
    @SerializedName("action") val action: String = "fetch",
    @SerializedName("user_id") val userId: Int,
    @SerializedName("order_id") val orderId: Int? = null,
    @SerializedName("status") val status: String? = null
)

data class OrderActionResponse(
    @SerializedName("status") val status: Boolean,
    @SerializedName("message") val message: String? = null,
    @SerializedName("data") val data: List<OrderHistoryResponse>? = null
)

data class DeliveryPartner(
    @SerializedName("full_name") val fullName: String,
    @SerializedName("mobile") val mobile: String
)

data class OrderTrackingResponse(
    @SerializedName("status") val status: Boolean,
    @SerializedName("grand_total") val grandTotal: Double, // Matches new PHP key
    @SerializedName("current_status") val orderStatus: String,
    @SerializedName("partner") val partner: DeliveryPartner?
)