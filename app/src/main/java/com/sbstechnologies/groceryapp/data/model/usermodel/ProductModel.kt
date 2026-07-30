package com.sbstechnologies.groceryapp.data.model.usermodel

import com.google.gson.annotations.SerializedName



data class ProductResponse(
    @SerializedName("status") val status: Boolean,
    @SerializedName("data") val data: List<Product>
)
data class Product(
    @SerializedName("product_id") val productId: Int,
    @SerializedName("product_name") val productName: String,
    @SerializedName("product_image") val productImage: String? = "",
    @SerializedName("store_name") val storeName: String? = "",
    @SerializedName("store_id") val storeId: Int,       // Added this field
    @SerializedName("is_open") val isOpen: Boolean,     // Added this field
    @SerializedName("description") val description: String? = "",
    @SerializedName("variants") val variants: List<Variant> = emptyList(),
    val sellingPrice: Double? = 0.0,
    val stockQty: Int? = 0

    )


data class Variant(
    @SerializedName("variant_id") val variantId: Int,
    @SerializedName("variant_name") val variantName: String,
    @SerializedName("mrp") val mrp: Double?,
    @SerializedName("selling_price") val sellingPrice: Double,
    @SerializedName("stock_qty") val stockQty: Int?,
    @SerializedName("avg_rating") val avgRating: Double? = 0.0
)
