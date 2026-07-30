package com.sbstechnologies.groceryapp.data.network


import com.sbstechnologies.groceryapp.data.model.adminmodel.StoreProductResponse
import com.sbstechnologies.groceryapp.data.model.adminmodel.StoreRequest
import com.sbstechnologies.groceryapp.data.model.usermodel.UserRequest
import com.sbstechnologies.groceryapp.data.model.vendormodel.*
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part

interface VendorApiService {

    @POST("api/vendor.php")
    suspend fun getDashboardData(
        @Body request: Map<String, String> // Matches the Map you are trying to send
    ): DashboardResponse

    @POST("api/vendor.php")
    suspend fun getStoreDetails(
        @Body request: Map<String, String>
    ): StoreResponse

    @POST("api/vendor.php")
    suspend fun fetchTopCategories(
        @Body request: CategoryRequest
    ): CategoryResponse

    @POST("api/vendor.php")
    suspend fun getOrders(
        @Body request: OrderRequest
    ): OrderResponse


    @POST("api/vendor.php")
    suspend fun getOrderDetails(@Body request: OrderDetailsRequest): Response<OrderDetailsResponse>


    @POST("api/vendor.php")
    suspend fun getStatusOptions(@Body request: StatusRequest): StatusResponse

    @POST("api/vendor.php")
    suspend fun updateOrderStatus(
        @Body request: StatusUpdateRequest
    ): Response<UpdateStatusResponse>

    @POST("api/vendor.php")
    suspend fun getEarnings(@Body request: VendorRequest): EarningsResponse

    @POST("api/vendor.php")
    suspend fun getPayoutHistory(@Body request: PayoutHistoryRequest): PayoutResponse

    @POST("api/vendor.php")
    suspend fun getCustomers(@Body request: CustomerRequest): CustomerResponse

    @POST("api/vendor.php")
    suspend fun getDeliveryPartners(@Body request: DeliveryPartnerRequest): DeliveryPartnerResponse

    @POST("api/vendor.php") // Replace with your actual relative URL
    suspend fun getStoreProducts(@Body request: StoreRequest): StoreProductResponse


    @POST("api/fetch_categories.php")
    suspend fun getCategories(@Body request: UserRequest): Response<CategoryListResponse>

    @Multipart
    @POST("api/add_category.php")
    suspend fun addCategory(
        @Part("category_name") name: RequestBody,
        @Part("slug") slug: RequestBody,
        @Part("description") description: RequestBody,
        @Part("display_order") displayOrder: RequestBody,
        @Part image: MultipartBody.Part?
    ): Response<ResponseBody>

    @Multipart
    @POST("api/add_sub_category.php")
    suspend fun addSubCategory(
        @Part("parent_id") parentId: RequestBody,
        @Part("name") name: RequestBody,
        @Part("slug") slug: RequestBody,
        @Part image: MultipartBody.Part?
    ): Response<ResponseBody>

    @Multipart
    @POST("api/add_product.php")
    suspend fun addProduct(
        @Part("category_id") categoryId: RequestBody,
        @Part("sub_category_id") subCategoryId: RequestBody,
        @Part("brand") brand: RequestBody,
        @Part("name") name: RequestBody,
        @Part("description") description: RequestBody,
        @Part("store_id") storeId: RequestBody,
        @Part("variant_name") variantName: RequestBody,
        @Part("sku") sku: RequestBody,
        @Part("weight") weight: RequestBody,
        @Part("unit") unit: RequestBody,
        @Part("selling_price") sellingPrice: RequestBody,
        @Part("mrp") mrp: RequestBody,
        @Part("tax") tax: RequestBody,
        @Part("stock") stock: RequestBody,
        @Part image: MultipartBody.Part?
    ): Response<UploadResponse>

    @POST("api/update_stock.php")
    suspend fun updateStock(@Body request: StockUpdateRequest): Response<StockUpdateResponse>

    @POST("api/vendor_profile.php")
    suspend fun getVendorProfile(@Body request: ProfileRequest): Response<VendorProfileResponse>

    @FormUrlEncoded
    @POST("api/vendor.php") // Ensure this matches your API file path
    suspend fun updateStoreStatus(
        @Field("action") action: String = "update_store_status",
        @Field("mobile") mobile: String,
        @Field("status") status: String
    ): Response<ApiResponse>

    @Multipart
    @POST("api/vendor_profile.php")
    suspend fun updateVendorProfile(
        @Part("action") action: RequestBody,
        @Part("user_id") userId: RequestBody,
        @Part("full_name") name: RequestBody?,
        @Part("store_name") storeName: RequestBody?,
        @Part("address") address: RequestBody?,
        @Part("latitude") lat: RequestBody?,
        @Part("longitude") lon: RequestBody?,
        @Part("delivery_radius_km") deliveryRadius: RequestBody?, // Keep as RequestBody
        @Part image: MultipartBody.Part?
    ): Response<ApiResponse>

    @POST("api/inventory.php")
    suspend fun getInventory(@Body request: Map<String, Int>): InventoryResponse

    @POST("api/notifications.php") // Ensure this points to the new PHP script created
    suspend fun getNotifications(@Body request: Map<String, Int>): Response<NotificationResponse>
}