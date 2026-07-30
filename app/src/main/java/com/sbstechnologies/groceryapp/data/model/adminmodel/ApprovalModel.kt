package com.sbstechnologies.groceryapp.data.model.adminmodel

import com.google.gson.annotations.SerializedName

// VendorRequest.kt
data class VendorApprovalRequest(
    val action: String,
    @SerializedName("item_type")
    val itemType: String? = null,
    @SerializedName("item_id")
    val itemId: Int? = null
)

data class UnauthorizedResponse(
    @SerializedName("status") val status: Boolean,
    @SerializedName("data") val data: InactiveData
)

data class InactiveData(
    @SerializedName("categories") val categories: List<InactiveCategory>,
    @SerializedName("sub_categories") val subCategories: List<InactiveSubCategory>,
    @SerializedName("products") val products: List<InactiveProduct>
)

data class InactiveCategory(
    @SerializedName("category_id") val id: Int,
    @SerializedName("category_name") val name: String,
    @SerializedName("image_url") val imageUrl: String
)

data class InactiveSubCategory(
    @SerializedName("sub_category_id") val id: Int,
    @SerializedName("sub_category_name") val name: String,
    @SerializedName("image_url") val imageUrl: String
)

data class InactiveProduct(
    @SerializedName("product_id") val id: Int,
    @SerializedName("product_name") val name: String,
    @SerializedName("image_url") val imageUrl: String
)