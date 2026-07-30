package com.sbstechnologies.groceryapp.data.model.vendormodel

import com.google.gson.annotations.SerializedName

data class InventoryResponse(
    @SerializedName("status") val status: Boolean,
    @SerializedName("summary") val summary: InventorySummary,
    @SerializedName("all_products") val allProducts: List<ProductItem> // Maps JSON "all_products"
)

data class InventorySummary(
    @SerializedName("total_products") val totalProducts: Int,
    @SerializedName("in_stock") val inStock: Int,
    @SerializedName("low_stock") val lowStock: Int,
    @SerializedName("out_of_stock") val outOfStock: Int
)

data class ProductItem(
    @SerializedName("product_name") val productName: String,
    @SerializedName("stock_qty") val stockQty: Int,
    @SerializedName("image_url") val imageUrl: String,
    @SerializedName("reorder_level") val reorderLevel: Int
)