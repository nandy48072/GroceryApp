package com.sbstechnologies.groceryapp.data.model.usermodel



import com.google.gson.annotations.SerializedName

data class UserRequest(

    @SerializedName("user_id")
    val userId: Int
)

// add
data class CartSimpleResponse(
    @SerializedName("status") val status: Boolean,
    @SerializedName("message") val message: String,
)

//fetch
data class CartResponse(

    @SerializedName("status") val status: Boolean,
    @SerializedName("total_cart_items") val globalTotalItems: Int,
    @SerializedName("item_total_without_discount") val itemTotalWithoutDiscount: Double,
    @SerializedName("total_discount") val totalDiscount: Double,
    @SerializedName("grand_total") val globalGrandTotal: Double,
    @SerializedName("data") val data: List<CartWrapper>
)

data class CartItemKey(
    val storeId: Int,
    val productId: Int,
    val variantId: Int
)

data class CartWrapper(
    @SerializedName("cart_data") val cartData: CartData,
    @SerializedName("items") val items: List<CartItem>
)

data class CartData(
    @SerializedName("cart_id") val cartId: Int,
    @SerializedName("store_id") val storeId: Int,
    @SerializedName("store_name")val storeName: String,
    @SerializedName("total_items") val totalItems: Int,
    @SerializedName("item_total_without_discount") val itemTotalWithoutDiscount: Double,
    @SerializedName("subtotal") val subtotal: Double,
    @SerializedName("discount_amount") val discountAmount: Double,
    @SerializedName("tax_amount") val taxAmount: Double?,          // Added
    @SerializedName("delivery_charge") val deliveryCharge: Double?,
    @SerializedName("grand_total") val grandTotal: Double
)

data class CartItem(
    @SerializedName("cart_item_id") val cartItemId: Int,
    @SerializedName("cart_id") val cartId: Int,
    @SerializedName("product_id") val productId: Int,
    @SerializedName("variant_id") val variantId: Int,
    @SerializedName("quantity") val quantity: Int,
    // Change these to String to match API, but we'll convert to Double for the order
    @SerializedName("unit_price") val unitPrice: String,
    @SerializedName("discount_price") val discountPrice: String,
    @SerializedName("final_price") val finalPrice: String,
    @SerializedName("total_price") val totalPrice: String,
    @SerializedName("product_name") val productName: String,
    @SerializedName("image_url") val imageUrl: String,
    @SerializedName("variant_name") val variantName: String
) {

        // Original Helpers (Kept exactly as you had them)
        val priceAsDouble: Double get() = unitPrice.toDoubleOrNull() ?: 0.0
        val totalAsDouble: Double get() = finalPrice.toDoubleOrNull() ?: 0.0

        // New Helpers to easily format your new discount/subtotal fields in Jetpack Compose
        val discountAsDouble: Double get() = discountPrice.toDoubleOrNull() ?: 0.0
        val subtotalAsDouble: Double get() = totalPrice.toDoubleOrNull() ?: 0.0
}


data class AddToCartRequest(
    @SerializedName("user_id") val userId: Int,
    @SerializedName("product_id") val productId: Int,
    @SerializedName("variant_id") val variantId: Int,
    @SerializedName("store_id") val storeId: Int,
    @SerializedName("quantity") val quantity: Int
)

//decrement
data class CartItemRequest(
    @SerializedName("cart_id") val cartId: Int,
    @SerializedName("cart_item_id") val cartItemId: Int
)

data class RemoveItemRequest(
    @SerializedName("cart_id") val cartId: Int,
    @SerializedName("cart_item_id") val cartItemId: Int,
    @SerializedName("variant_id") val variantId: Int
)