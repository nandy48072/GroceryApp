package com.sbstechnologies.groceryapp.data.network


import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {

    private val BASE_URL = NetworkConstants.BASE_URL


    val logging = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY // This will print EVERYTHING to Logcat
    }
    private val client = OkHttpClient.Builder()
        .addInterceptor(logging)
        .build()


    private val retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(client)
        .addConverterFactory(GsonConverterFactory.create())
        .build()
    val localApi: LocalApi by lazy {
        retrofit.create(LocalApi::class.java)
    }


    val deliveryApi: DeliveryApiService by lazy {
        retrofit.create(DeliveryApiService::class.java)
    }

    val vendorApi: VendorApiService by lazy {
        retrofit.create(VendorApiService::class.java)
    }

    val adminApi: AdminApiService by lazy {
        retrofit.create(AdminApiService::class.java)
    }

}