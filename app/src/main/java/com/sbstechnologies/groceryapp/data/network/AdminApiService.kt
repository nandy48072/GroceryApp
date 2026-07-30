package com.sbstechnologies.groceryapp.data.network

import com.sbstechnologies.groceryapp.data.model.adminmodel.*
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.POST

interface AdminApiService {
    @POST("api/admin.php")
    suspend fun getAllStores(@Body request: AdminRequest): StoreListResponse

    // Request for Dashboard
    @POST("api/admin.php")
    suspend fun getAdminDashboard(@Body request: AdminDashboardRequest): AdminDashboardResponse

    @FormUrlEncoded
    @POST("api/admin.php")
    suspend fun getAllUsers(
        @Field("action") action: String = "get_all_users"
    ): UserResponse

    @FormUrlEncoded
    @POST("api/admin.php") // Point to your dispatcher file
    suspend fun getRoles(
        @Field("action") action: String = "get_roles"
    ): Response<RoleResponse>


    // ApiService.kt
    @FormUrlEncoded
    @POST("api/admin.php")
    suspend fun updateUserRole(
        @Field("action") action: String = "update_user_role",
        @Field("user_id") userId: Long,
        @Field("role_id") roleId: String
    ): Response<GenericResponse>

    @POST("api/admin.php") // Replace with your actual relative URL
    suspend fun getStoreProducts(@Body request: StoreRequest): StoreProductResponse


    @POST("api/approval.php") // Update with your actual endpoint path
    suspend fun fetchUnauthorizedItems(@Body request: VendorApprovalRequest): UnauthorizedResponse

    @POST("api/approval.php")
    suspend fun approveItem(@Body request: VendorApprovalRequest): GenericResponse

    @POST("api/search.php") // Ensure this matches your file name
    suspend fun searchProducts(@Body request: SearchRequest): SearchResponse
}
