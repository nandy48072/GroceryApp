package com.sbstechnologies.groceryapp.data.model.adminmodel

import com.google.gson.annotations.SerializedName


data class SearchRequest(
    @SerializedName("search_query") val query: String
)

data class SearchResponse(
    @SerializedName("status") val status: Boolean,
    @SerializedName("data") val data: List<SearchProduct>? = emptyList()
)

data class StoreRequest(
    @SerializedName("action") val action: String = "get_store_products",
    @SerializedName("store_id") val storeId: Int
)

data class StoreProductResponse(
    @SerializedName("status") val status: Boolean,
    @SerializedName("data") val productList: List<Product>
)

// --- Domain Models ---

data class Product(
    @SerializedName("product_id") val productId: Int?,
    @SerializedName("product_name") val productName: String,
    @SerializedName("image_url") val imageUrl: String,
    @SerializedName("variant_name") val variantName: String,
    @SerializedName("variant_id") val variantId: Int?,
    @SerializedName("selling_price") val sellingPrice: String,
    @SerializedName("stock_qty") val stockQty: Int,
    @SerializedName("sku") val sku: String,
    @SerializedName("status") val status: String
)

data class SearchProduct(
    @SerializedName("product_id") val productId: Int,
    @SerializedName("product_name") val productName: String,
    @SerializedName("product_image") val imageUrl: String, // Matches "product_image" from log
    @SerializedName("description") val description: String? = null,
    @SerializedName("status") val status: String? = "ACTIVE", // Handle nulls safely
    @SerializedName("variants") val variants: List<Variant>? = null
)

data class Variant(
    @SerializedName("variant_id") val variantId: Int,
    @SerializedName("variant_name") val variantName: String,
    @SerializedName("selling_price") val sellingPrice: Double,
    @SerializedName("mrp") val mrp: Double,
    @SerializedName("stock_qty") val stockQty: Int
)