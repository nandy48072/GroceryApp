package com.sbstechnologies.groceryapp.data.model.vendormodel

import com.google.gson.annotations.SerializedName

data class StockUpdateRequest(

    @SerializedName("new_total_quantity")
    val newTotalQuantity: Int,

    @SerializedName("variant_id")
    val variantId :Int,
    @SerializedName("store_id")
    val storeId :Int
)

data class StockUpdateResponse(
    val status: String,
    val message: String
)