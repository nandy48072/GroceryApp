package com.sbstechnologies.groceryapp.data.model.usermodel

import com.google.gson.annotations.SerializedName


data class SearchRequest(
    @SerializedName("search_query")
    val query: String
)

data class SearchResponse(
    @SerializedName("status") val status: Boolean,
    // Change "data" to match the actual key from your JSON (e.g., "products")
    @SerializedName("data") val data: List<Product>? = emptyList()
)