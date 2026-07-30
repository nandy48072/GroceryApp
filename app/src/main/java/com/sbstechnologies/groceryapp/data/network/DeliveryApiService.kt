package com.sbstechnologies.groceryapp.data.network

import com.sbstechnologies.groceryapp.data.model.deliverypartnermodel.AcceptOrderRequest
import com.sbstechnologies.groceryapp.data.model.deliverypartnermodel.DashboardRequest
import com.sbstechnologies.groceryapp.data.model.deliverypartnermodel.DashboardResponse
import com.sbstechnologies.groceryapp.data.model.deliverypartnermodel.EarningResponse
import com.sbstechnologies.groceryapp.data.model.deliverypartnermodel.FetchResponse
import com.sbstechnologies.groceryapp.data.model.deliverypartnermodel.OrderResponse
import com.sbstechnologies.groceryapp.data.model.deliverypartnermodel.OrderStatusUpdateRequest
import com.sbstechnologies.groceryapp.data.model.deliverypartnermodel.OrdersRequest
import com.sbstechnologies.groceryapp.data.model.deliverypartnermodel.StatusOptionsResponse
import com.sbstechnologies.groceryapp.data.model.deliverypartnermodel.StatusRequest
import com.sbstechnologies.groceryapp.data.model.deliverypartnermodel.StatusResponse
import com.sbstechnologies.groceryapp.data.model.deliverypartnermodel.ToggleOptionsRequest
import com.sbstechnologies.groceryapp.data.model.deliverypartnermodel.ToggleUpdateRequest
import com.sbstechnologies.groceryapp.data.model.deliverypartnermodel.UpdateResponse
import com.sbstechnologies.groceryapp.data.model.deliverypartnermodel.VehicleTypeResponse
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.Headers
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part

interface DeliveryApiService {
    @FormUrlEncoded
    @POST("api/delivery_profile.php")
    suspend fun fetchProfile(@Field("user_id") userId: Int): Response<FetchResponse>

    @Multipart
    @POST("api/delivery_profile_update.php")
    suspend fun updateProfile(
        @Part("user_id") userId: RequestBody,
        @Part("name") name: RequestBody?,
        @Part("vehicle_type") vehicleType: RequestBody?,
        @Part("vehicle_number") vehicleNumber: RequestBody?,
        @Part profileImage: MultipartBody.Part?
    ): Response<UpdateResponse>

    //fetch vehicle type
    @FormUrlEncoded
    @POST("api/vehicle_type.php")
    suspend fun fetchVehicleTypes(
        @Field("user_id") userId: Int
    ): Response<VehicleTypeResponse>


    @POST("api/delivery_orders.php")
    suspend fun getToggleOptions(
        @Body request: ToggleOptionsRequest // Send a JSON body instead of @Field
    ): StatusOptionsResponse


    //online, offline,busy
    @POST("api/delivery_orders.php")
    suspend fun toggleStatus(@Body request: ToggleUpdateRequest): StatusResponse




    @POST("api/delivery_orders.php")
    suspend fun getOrders(@Body request: OrdersRequest): OrderResponse

    @Headers("Content-Type: application/json") // Add this
    @POST("api/delivery_orders.php")
    suspend fun acceptOrder(@Body request: AcceptOrderRequest): StatusResponse

    @POST("api/delivery_orders.php")
    suspend fun getStatusOptions(@Body request: StatusRequest): StatusOptionsResponse
    //picked,delivered,..
    @POST("api/delivery_orders.php")
    suspend fun updateOrderStatus(
        @Body request: OrderStatusUpdateRequest
    ): StatusResponse

    @POST("api/delivery_orders.php")
    suspend fun getEarnings(
        @Body request: StatusRequest
    ): EarningResponse

    @POST("api/delivery_orders.php")
    suspend fun getDashboard(@Body request: DashboardRequest): Response<DashboardResponse>


}