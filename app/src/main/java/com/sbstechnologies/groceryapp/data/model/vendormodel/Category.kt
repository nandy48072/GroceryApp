package com.sbstechnologies.groceryapp.data.model.vendormodel

import com.google.gson.annotations.SerializedName

data class CategoryListResponse(
    @SerializedName("status") val status: Boolean,
    @SerializedName("data") val data: List<CategoryList> // This matches your JSON "data" key
)

data class CategoryList(
    @SerializedName("category_id") val categoryId: String,
    @SerializedName("category_name") val categoryName: String,
    @SerializedName("image_url") val imageUrl: String,
    @SerializedName("sub_categories") val subCategories: List<SubCategoryList>
)

data class SubCategoryList(
    @SerializedName("sub_category_id") val subCategoryId: String,
    @SerializedName("sub_category_name") val subCategoryName: String,
    @SerializedName("image_url") val imageUrl: String
)

data class UploadResponse(
    @SerializedName("status") val status: Boolean,
    @SerializedName("message") val message: String
)