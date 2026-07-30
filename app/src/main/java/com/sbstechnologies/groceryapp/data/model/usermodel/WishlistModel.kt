package com.sbstechnologies.groceryapp.data.model.usermodel

import com.google.gson.annotations.SerializedName

// Response for getWishlist (Fetch)
data class WishlistListResponse(
    @SerializedName("status") val status: Boolean,
    @SerializedName("data") val data: List<WishlistItem>
)

data class WishlistItem(
    @SerializedName("wishlist_id") val wishlistId: Int,
    @SerializedName("product_id") val productId: Int,
    @SerializedName("variant_id") val variantId: Int,
    @SerializedName("store_id") val storeId: Int,
    @SerializedName("product_name") val productName: String,
    @SerializedName("image_url") val productImage: String,
    @SerializedName("variant_name") val variantName: String,
    @SerializedName("selling_price") val sellingPrice: Double,
    @SerializedName("avg_rating") val avgRating: Double = 0.0
)
// Response for toggleWishlist (Toggle)
data class ToggleWishlistResponse(
    @SerializedName("status") val status: Boolean,
    @SerializedName("action") val action: String
)

data class WishlistRequest(
    @SerializedName("user_id") val userId: Int,
    @SerializedName("product_id") val productId: Int,
    @SerializedName("variant_id") val variantId: Int,
    @SerializedName("store_id") val storeId: Int
)