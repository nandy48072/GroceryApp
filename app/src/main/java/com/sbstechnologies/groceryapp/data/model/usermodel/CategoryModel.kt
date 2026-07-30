package com.sbstechnologies.groceryapp.data.model.usermodel

import com.google.gson.annotations.SerializedName

//data class CategoryResponse(
//    @SerializedName("status") val status: Boolean,
//    @SerializedName("message") val message: String,
//    @SerializedName("data") val categories: List<Category>
//)
//
//data class Category(
//    @SerializedName("category_id") val categoryId: Int,
//    @SerializedName("name") val name: String,
//    @SerializedName("icon_url") val iconUrl: String
//)

data class CategoryResponse(
    @SerializedName("status") val status: Boolean,
    @SerializedName("data") val data: List<Category> // This matches your JSON "data" key
)

data class Category(
    @SerializedName("category_id") val categoryId: String,
    @SerializedName("category_name") val categoryName: String,
    @SerializedName("image_url") val imageUrl: String,
    @SerializedName("sub_categories") val subCategories: List<SubCategory>
)

data class SubCategory(
    @SerializedName("sub_category_id") val subCategoryId: String,
    @SerializedName("sub_category_name") val subCategoryName: String,
    @SerializedName("image_url") val imageUrl: String
)