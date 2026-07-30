package com.sbstechnologies.groceryapp.data.model.vendormodel

import com.google.gson.annotations.SerializedName

// SubCategory.kt
data class SubCategory(
    @SerializedName("sub_category_id")
    val subCategoryId: String,
    @SerializedName("sub_category_name")
    val subCategoryName: String,
    @SerializedName("image_url")
    val imageUrl: String
)

// CategoryResponse.kt
data class CategoryResponse(
    val status: Boolean,
    val action: String,
    val data: List<SubCategory>
)

data class CategoryRequest(
    val action: String = "get_top_categories"
)