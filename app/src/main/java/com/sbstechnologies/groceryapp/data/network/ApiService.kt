package com.sbstechnologies.groceryapp.data.network


import com.sbstechnologies.groceryapp.data.model.usermodel.AddToCartRequest
import com.sbstechnologies.groceryapp.data.model.usermodel.Address
import com.sbstechnologies.groceryapp.data.model.usermodel.AddressActionRequest
import com.sbstechnologies.groceryapp.data.model.usermodel.BaseResponse
import com.sbstechnologies.groceryapp.data.model.usermodel.CartItemRequest
import com.sbstechnologies.groceryapp.data.model.usermodel.CartResponse
import com.sbstechnologies.groceryapp.data.model.usermodel.CartSimpleResponse
import com.sbstechnologies.groceryapp.data.model.usermodel.CategoryResponse
import com.sbstechnologies.groceryapp.data.model.usermodel.CouponRequest
import com.sbstechnologies.groceryapp.data.model.usermodel.CouponResponse
import com.sbstechnologies.groceryapp.data.model.usermodel.CouponValidationRequest
import com.sbstechnologies.groceryapp.data.model.usermodel.CouponValidationResponse
import com.sbstechnologies.groceryapp.data.model.usermodel.DeleteAddressRequest
import com.sbstechnologies.groceryapp.data.model.usermodel.LocationRequest
import com.sbstechnologies.groceryapp.data.model.usermodel.LogoutRequest
import com.sbstechnologies.groceryapp.data.model.usermodel.LogoutResponse
import com.sbstechnologies.groceryapp.data.model.usermodel.OrderActionRequest
import com.sbstechnologies.groceryapp.data.model.usermodel.OrderActionResponse
import com.sbstechnologies.groceryapp.data.model.usermodel.OrderRequest
import com.sbstechnologies.groceryapp.data.model.usermodel.OrderResponse
import com.sbstechnologies.groceryapp.data.model.usermodel.OrderTrackingResponse
import com.sbstechnologies.groceryapp.data.model.usermodel.PaymentResponse
import com.sbstechnologies.groceryapp.data.model.usermodel.ProductResponse
import com.sbstechnologies.groceryapp.data.model.usermodel.ProfileRequest
import com.sbstechnologies.groceryapp.data.model.usermodel.ProfileResponse
import com.sbstechnologies.groceryapp.data.model.usermodel.RatingRequest
import com.sbstechnologies.groceryapp.data.model.usermodel.RegisterRequest
import com.sbstechnologies.groceryapp.data.model.usermodel.RegisterResponse
import com.sbstechnologies.groceryapp.data.model.usermodel.RemoveItemRequest
import com.sbstechnologies.groceryapp.data.model.usermodel.SearchRequest
import com.sbstechnologies.groceryapp.data.model.usermodel.SearchResponse
import com.sbstechnologies.groceryapp.data.model.usermodel.SendOtpRequest
import com.sbstechnologies.groceryapp.data.model.usermodel.SendOtpResponse
import com.sbstechnologies.groceryapp.data.model.usermodel.ServiceResponse
import com.sbstechnologies.groceryapp.data.model.usermodel.ToggleWishlistResponse
import com.sbstechnologies.groceryapp.data.model.usermodel.UserRequest
import com.sbstechnologies.groceryapp.data.model.usermodel.UserRoleResponse
import com.sbstechnologies.groceryapp.data.model.usermodel.VerifyOtpRequest
import com.sbstechnologies.groceryapp.data.model.usermodel.VerifyOtpResponse
import com.sbstechnologies.groceryapp.data.model.usermodel.WishlistListResponse
import com.sbstechnologies.groceryapp.data.model.usermodel.WishlistRequest
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.Headers
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part

interface LocalApi {
    @Headers("Content-Type: application/json")

    @POST("api/otp_auth.php")
    suspend fun sendOtp(@Body request: SendOtpRequest): Response<SendOtpResponse>

    @POST("api/otp_auth.php")
    suspend fun verifyOtp(@Body request: VerifyOtpRequest): Response<VerifyOtpResponse>


    @POST("api/register.php")
    suspend fun registerUser(@Body request: RegisterRequest): Response<RegisterResponse>
    //fetch
    @POST("api/address_action.php")
    suspend fun performAddressAction(@Body request: AddressActionRequest): Response<BaseResponse<List<Address>>>

    // For INSERT, UPDATE
    @POST("api/address_action.php")
    suspend fun performSimpleAction(@Body request: AddressActionRequest): Response<BaseResponse<Any>>

    // In ApiService.kt
    @POST("api/address_action.php")
    suspend fun deleteAddress(@Body request: DeleteAddressRequest): Response<BaseResponse<Any>>

    @POST("api/service_check.php")
    suspend fun checkServiceAvailability(@Body location: LocationRequest): Response<ServiceResponse>

    @POST("api/logout.php")
    suspend fun logout(@Body request: LogoutRequest): Response<LogoutResponse>

    @POST("api/search.php") // Your search endpoint
    suspend fun searchProducts(@Body request: SearchRequest): SearchResponse

    // Change your interface to accept an empty object or a dummy request
    @POST("api/fetch_categories.php")
    suspend fun getCategories(@Body request: UserRequest): Response<CategoryResponse>

    @POST("api/fetch_products_by_category.php")
    suspend fun getProductsByCategory(
        @Body request: Map<String, Int>
    ): ProductResponse

    @POST("api/fetch_wishlist.php")
    suspend fun getWishlist(@Body request: Map<String, Int>): Response<WishlistListResponse>

    @POST("api/toggle_wishlist.php")
    suspend fun toggleWishlist(
        @Body request: WishlistRequest // Much cleaner than a Map
    ): Response<ToggleWishlistResponse>

    @POST("api/fetch_cart.php")
    suspend fun fetchAllActiveCarts(
        @Body request: UserRequest
    ): Response<CartResponse>

    @POST("api/add_to_cart.php")
    suspend fun addToCart(
        @Body request: AddToCartRequest // Send the whole object
    ): CartSimpleResponse

    @POST("api/remove_cart_item.php")
    suspend fun decrementCartItem(@Body request: CartItemRequest): CartResponse

    // Remove item/basket
    @POST("api/remove_cart.php")
    suspend fun removeCartItem(@Body request: RemoveItemRequest): CartResponse

    @POST("api/coupon.php")
    suspend fun getCoupons(@Body request: CouponRequest): CouponResponse

    // Action: "validate"
    @POST("api/coupon.php")
    suspend fun validateCoupon(
        @Body request: CouponValidationRequest // Use your typed data class here
    ): Response<CouponValidationResponse>

    @POST("api/check_permission.php") // Replace with your actual script path
    suspend fun checkUserRole(@Body request: UserRequest): Response<UserRoleResponse>
    @POST("api/fetch_payment_options.php")
    suspend fun fetchPaymentOptions(
        @Body request: UserRequest // Use your existing UserRequest class
    ): Response<PaymentResponse>

    //place order
    @POST("api/place_order.php")
    suspend fun placeOrder(@Body request: OrderRequest): Response<OrderResponse>

    // get latest order display in success screen
    @POST("api/get_latest_order.php")
    suspend fun getLastOrder(@Body request: Map<String, String>): Response<OrderResponse>

    //order action cancel
    @POST("api/order_actions.php")
    suspend fun orderAction(@Body request: OrderActionRequest): Response<OrderActionResponse>

    @POST("api/order_actions.php")
    suspend fun trackOrder(@Body request: OrderActionRequest): Response<OrderTrackingResponse>

    @POST("api/ratings.php")
    suspend fun submitRating(@Body request: RatingRequest): Response<OrderActionResponse>

    @POST("api/profile.php")
    suspend fun fetchProfile(@Body request: ProfileRequest): ProfileResponse


    @Multipart
    @POST("api/profile_update.php") // Now targeting the dedicated file
    suspend fun updateProfile(
        @Part("user_id") userId: RequestBody,
        @Part("name") name: RequestBody,
        @Part profileImage: MultipartBody.Part?
    ): Response<ResponseBody>

}
