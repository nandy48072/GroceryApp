package com.sbstechnologies.groceryapp.data.model.usermodel

import com.google.gson.annotations.SerializedName

data class RatingRequest(
    @SerializedName("order_id") val orderId: Int,
    @SerializedName("user_id") val userId: Int,
    @SerializedName("product_ratings") val productRatings: List<ProductRating>
)

data class ProductRating(
    @SerializedName("product_id") val productId: Int,
    @SerializedName("rating") val rating: Int,
    @SerializedName("comment") val comment: String
)
data class OrderRating(
    @SerializedName("rating") val rating: Int,
    @SerializedName("comment") val comment: String
)