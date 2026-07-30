package com.sbstechnologies.groceryapp.data.model.usermodel

import com.google.gson.annotations.SerializedName
data class Coupon(
    @SerializedName("coupon_id") val couponId: String,
    @SerializedName("coupon_code") val couponCode: String,
    @SerializedName("coupon_name") val couponName: String,
    @SerializedName("discount_type") val discountType: String,
    @SerializedName("discount_value") val discountValue: Double = 0.0,
    @SerializedName("min_order_amount") val minOrderAmount: Double = 0.0,
    @SerializedName("max_discount") val maxDiscount: Double,
    @SerializedName("valid_from") val validFrom: String,
    @SerializedName("valid_to") val validTo: String,
    @SerializedName("status") val status: String
)

data class CouponResponse(
    val status: Boolean,
    val data: List<Coupon>
)

data class CouponRequest(
    val action: String = "list"
)

data class CouponValidationRequest(
    @SerializedName("action") val action: String = "validate", // Added action
    @SerializedName("coupon_code") val code: String,
    @SerializedName("order_amount") val amount: Double
)
data class CouponValidationResponse(
    @SerializedName("status") val status: Boolean,
    @SerializedName("message") val message: String?,
    @SerializedName("discount_type") val discountType: String? = null,    // Added
    @SerializedName("discount_value") val discountValue: Double? = 0.0,   // Added
    @SerializedName("discount_amount") val discountAmount: String? = "0.0",
    @SerializedName("final_amount") val finalAmount: Double? = 0.0
)//dd this to your package com.sbstechnologies.groceryapp.data.model