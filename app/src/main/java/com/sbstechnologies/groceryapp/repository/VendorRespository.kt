package com.sbstechnologies.groceryapp.repository


import android.net.Uri
import android.util.Log
import com.sbstechnologies.groceryapp.data.model.adminmodel.Product
import com.sbstechnologies.groceryapp.data.model.adminmodel.StoreRequest
import com.sbstechnologies.groceryapp.data.model.usermodel.UserRequest
import com.sbstechnologies.groceryapp.data.model.vendormodel.*
import com.sbstechnologies.groceryapp.data.network.VendorApiService
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.File
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.MultipartBody
import android.content.Context
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody


class VendorRepository (private val apiService: VendorApiService){


    private fun prepareImagePart(context: Context, uri: Uri): MultipartBody.Part {
        val file = File(context.cacheDir, "temp_cat.png")
        context.contentResolver.openInputStream(uri)?.use { input ->
            file.outputStream().use { output -> input.copyTo(output) }
        }

        val requestFile = file.asRequestBody("image/png".toMediaTypeOrNull())

        // Ensure the name "image" is passed clearly
        return MultipartBody.Part.createFormData("image", file.name, requestFile)
    }

    suspend fun getStoreByMobile(mobile: String): StoreResponse {
        val request = mapOf("action" to "get_store", "mobile" to mobile)
        return apiService.getStoreDetails(request)
    }


    suspend fun fetchDashboard(storeId: Int, range: String): DashboardResponse {
        val requestMap = mapOf(
            "store_id" to storeId.toString(),
            "range" to range,
            "action" to "dashboard"
        )
        return apiService.getDashboardData(requestMap)
    }

    suspend fun getTopCategories(): Result<List<SubCategory>> {
        return try {
            // Send the request body
            val request = CategoryRequest()
            val response = apiService.fetchTopCategories(request)

            if (response.status) {
                Result.success(response.data)
            } else {
                Result.failure(Exception("API returned false status"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getOrders(storeId: Int): List<OrderData> {
        // 1. Create the request object that matches your @Body parameter
        val request = OrderRequest(action = "get_orders", storeId = storeId)

        // 2. Pass the request object to the service
        val response = apiService.getOrders(request)

        // 3. Return the data if the status is true
        return if (response.status) response.data else emptyList()
    }

    suspend fun fetchOrderDetails(orderId: Int): OrderInfo? {
        return try {
            val request = OrderDetailsRequest(orderId = orderId)
            val response = apiService.getOrderDetails(request)
            if (response.isSuccessful) {
                response.body()?.orderInfo
            } else {
                null
            }
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    // Inside your VendorRepository class
    suspend fun getStatusOptions(orderId: Int): List<String> {
        val request = StatusRequest(orderId = orderId)
        val response = apiService.getStatusOptions(request)
        // Return just the list directly
        return if (response.status) response.data else emptyList()
    }

    suspend fun updateOrderStatus(orderId: Int, newStatus: String): Boolean {
        return try {
            val response = apiService.updateOrderStatus(StatusUpdateRequest(orderId = orderId, status = newStatus))
            response.isSuccessful && (response.body()?.status == true)
        } catch (e: Exception) {
            false
        }
    }

    // In your Repository
    suspend fun getStoreEarnings(storeId: Int): EarningsData? {
        return try {
            // Create the Request Object instead of a Map
            val request = VendorRequest(action = "get_earnings", storeId = storeId)

            val response = apiService.getEarnings(request)

            if (response.status) response.data else null
        } catch (e: Exception) {
            Log.e("API_CHECK", "Earnings Error: ${e.message}")
            null
        }
    }

    suspend fun getPayoutHistory(storeId: Int): List<Payout> {
        return try {
            // Create the Request Object instead of a Map
            val request = PayoutHistoryRequest(storeId = storeId)

            val response = apiService.getPayoutHistory(request)

            if (response.status) response.data else emptyList()
        } catch (e: Exception) {
            Log.e("API_CHECK", "Payouts Error: ${e.message}")
            emptyList()
        }
    }
    suspend fun getCustomers(storeId: Int): List<Customer> {
        return try {
            val request = CustomerRequest(storeId = storeId) // Use the Data Class
            val response = apiService.getCustomers(request)
            if (response.status) response.data else emptyList()
        } catch (e: Exception) {
            Log.e("API_CHECK", "Customer Error: ${e.message}")
            emptyList()
        }
    }

    suspend fun getDeliveryPartners(storeId: Int): DeliveryPartnerResponse? {
        return try {
            val request = DeliveryPartnerRequest(store_id = storeId)
            val response = apiService.getDeliveryPartners(request)
            if (response.status) response else null
        } catch (e: Exception) {
            null
        }
    }

    suspend fun fetchProducts(storeId: Int): List<Product> {
        val request = StoreRequest(storeId = storeId)
        val response = apiService.getStoreProducts(request)

        return if (response.status) {
            response.productList
        } else {
            emptyList()
        }
    }


    suspend fun fetchCategories(userId: Int): List<CategoryList> {
        return try {
            val request = UserRequest(userId) // The ID goes here
            val response = apiService.getCategories(request)
            Log.d("CategoryRepo", "Response received, isSuccessful: ${response.isSuccessful}") // ADD THIS

            if (response.isSuccessful) {
                val list = response.body()?.data ?: emptyList()
                Log.d("CategoryRepo", "Data size: ${list.size}")
                list
            } else {
                Log.e("CategoryRepo", "API call failed: ${response.code()}")
                emptyList()
            }
        } catch (e: Exception) {
            Log.e("CategoryRepo", "Error fetching categories: ${e.message}")
            e.printStackTrace() // ADD THIS to see the full crash/error stack
            emptyList()
        }
    }


    // UPDATE THIS METHOD TO ACCEPT CONTEXT
    // In VendorRepository.kt
    suspend fun uploadCategory(context: Context, name: String, slug: String, desc: String, order: String, uri: Uri?): Boolean {
        val namePart = name.toRequestBody("text/plain".toMediaType())
        val slugPart = slug.toRequestBody("text/plain".toMediaType())
        val descPart = desc.toRequestBody("text/plain".toMediaType())
        val orderPart = order.toRequestBody("text/plain".toMediaType())

        var imagePart: MultipartBody.Part? = null
        if (uri != null) {
            val file = uriToFile(uri, context)
            imagePart = MultipartBody.Part.createFormData("image", file.name, file.asRequestBody("image/*".toMediaType()))
        }

        return try {
            val response = apiService.addCategory(namePart, slugPart, descPart, orderPart, imagePart)
            response.isSuccessful // Return true if server responded with 200-299
        } catch (e: Exception) {
            Log.e("Upload", "Error: ${e.message}")
            false // Return false on error
        }
    }


    suspend fun uploadSubCategory(context: Context, parentId: Int, name: String, slug: String, uri: Uri?): Boolean {
        // Prepare the parts
        val pIdPart = parentId.toString().toRequestBody("text/plain".toMediaType())
        val namePart = name.toRequestBody("text/plain".toMediaType())
        val slugPart = slug.toRequestBody("text/plain".toMediaType())

        var imagePart: MultipartBody.Part? = null
        if (uri != null) {
            val file = uriToFile(uri, context)
            imagePart = MultipartBody.Part.createFormData("image", file.name, file.asRequestBody("image/*".toMediaType()))
        }

        return try {
            // CALL THE API
            val response = apiService.addSubCategory(pIdPart, namePart, slugPart, imagePart)

            if (response.isSuccessful) {
                Log.d("UploadDebug", "Server Success: ${response.body()?.string()}")
                true
            } else {
                // THIS LOG WILL SHOW YOU THE REAL ERROR
                val errorBody = response.errorBody()?.string()
                Log.e("UploadDebug", "Server Error: ${response.code()} - $errorBody")
                false
            }
        } catch (e: Exception) {
            Log.e("UploadDebug", "Network/Exception Error: ${e.message}")
            false
        }
    }
    // Inside VendorRepository.kt
    suspend fun uploadProduct(
        context: Context, catId: Int, subCatId: Int, brand: String, name: String,
        desc: String, storeId: Int, varName: String,sku:String, weight: String, unit: String,
        price: Double, mrp: Double, tax: Double, stock: Int, uri: Uri?
    ): Boolean {

        // Helper to create RequestBody
        fun String.toTextPart() = this.toRequestBody("text/plain".toMediaType())

        val catIdPart = catId.toString().toTextPart()
        val subCatIdPart = subCatId.toString().toTextPart()
        val brandPart = brand.toTextPart()
        val namePart = name.toTextPart()
        val descPart = desc.toTextPart()
        val storeIdPart = storeId.toString().toTextPart()
        val varNamePart = varName.toTextPart()
        val skuPart = sku.toTextPart()
        val weightPart = weight.toTextPart()
        val unitPart = unit.toTextPart()
        val pricePart = price.toString().toTextPart()
        val mrpPart = mrp.toString().toTextPart()
        val taxPart = tax.toString().toTextPart()
        val stockPart = stock.toString().toTextPart()

        var imagePart: MultipartBody.Part? = null
        if (uri != null) {
            val file = uriToFile(uri, context)
            imagePart = MultipartBody.Part.createFormData("image", file.name, file.asRequestBody("image/*".toMediaType()))
        }

        return try {
            val response = apiService.addProduct(
                catIdPart, subCatIdPart, brandPart, namePart, descPart,
                storeIdPart, varNamePart,skuPart, weightPart, unitPart,
                pricePart, mrpPart, taxPart, stockPart, imagePart
            )
            response.isSuccessful
        } catch (e: Exception) {
            Log.e("UploadProduct", "Error: ${e.message}")
            false
        }
    }

    private fun createPartFromString(value: String): RequestBody {
        return value.toRequestBody("text/plain".toMediaTypeOrNull())
    }

//    suspend fun uploadProduct(
//        context: Context, catId: Int, subCatId: Int, brand: String, name: String,
//        desc: String,storeId: Int,varName: String, weight: String, unit: String,
//        price: Double, mrp: Double, tax: Double, stock: Int, uri: Uri?
//    ): Boolean {
//        val builder = MultipartBody.Builder().setType(MultipartBody.FORM)
//            .addFormDataPart("category_id", catId.toString())
//            .addFormDataPart("sub_category_id", subCatId.toString())
//            .addFormDataPart("brand", brand)
//            .addFormDataPart("name", name)
//            .addFormDataPart("description", desc)
//            .addFormDataPart("store_id", storeId.toString())
//            .addFormDataPart("variant_name", varName)
//            .addFormDataPart("weight", weight)
//            .addFormDataPart("unit", unit)
//            .addFormDataPart("selling_price", price.toString())
//            .addFormDataPart("mrp", mrp.toString())
//            .addFormDataPart("tax", tax.toString())
//            .addFormDataPart("stock", stock.toString())
//
//        uri?.let {
//            val file = uriToFile(it, context)
//            // Ensure you have: import okhttp3.MediaType.Companion.toMediaType
//            // and import okhttp3.RequestBody.Companion.asRequestBody
//            builder.addFormDataPart("image", file.name, file.asRequestBody("image/*".toMediaType()))
//        }
//
//        val requestBody = builder.build()
//
//        return try {
//            val response = apiService.addProduct(requestBody)
//            if (response.isSuccessful) {
//                val body = response.body()
//                if (body?.status == true) {
//                    Log.d("UploadDebug", "Success: ${body.message}")
//                    true
//                } else {
//                    Log.e("UploadDebug", "Server rejected: ${body?.message}")
//                    false
//                }
//            } else {
//                Log.e("UploadDebug", "HTTP Error: ${response.code()}")
//                false
//            }
//        } catch (e: Exception) {
//            Log.e("UploadDebug", "Exception: ${e.message}")
//            false
//        }
//        // REMOVED the redundant return statement here
//    }


    suspend fun updateStock(variantId: Int, storeId:Int,newTotal: Int): Result<String> {
        return try {
            val response = apiService.updateStock(StockUpdateRequest(newTotal,variantId,storeId))
            if (response.isSuccessful) Result.success(response.body()?.message ?: "Updated")
            else Result.failure(Exception("Server error"))
        } catch (e: Exception) { Result.failure(e) }
    }



    suspend fun fetchVendorProfile(userId: Int): VendorProfileResponse? {

        val requestBody = ProfileRequest(
            action = "fetch_profile",
            userId = userId
        )

        Log.d("ProfileDebug", "Attempting to fetch vendor profile for userId: $userId")

        return try {


            val response = apiService.getVendorProfile(requestBody)

            if (response.isSuccessful) {
                val body = response.body()
                Log.d("ProfileDebug", "Successfully fetched profile. Response body: $body")
                body
            } else {
                Log.e("ProfileDebug", "API call failed. Code: ${response.code()}, Message: ${response.message()}")
                null
            }
        } catch (e: Exception) {
            Log.e("ProfileDebug", "Exception occurred while fetching vendor profile", e)
            null
        }
    }

    suspend fun updateVendorProfileData(
        userId: Int,
        name: String?,
        storeName: String?,
        address: String?,
        lat: Double?,
        lon: Double?,
        imagePart: MultipartBody.Part?,
        deliveryRadius: Double?
    ): Boolean {

        Log.d("UpdateDebug", "Repository: Preparing API call for userId: $userId")
        return try {
            val latPart = lat?.toString()?.toRequestBody("text/plain".toMediaTypeOrNull())
            val lonPart = lon?.toString()?.toRequestBody("text/plain".toMediaTypeOrNull())
            val idPart = userId.toString().toRequestBody("text/plain".toMediaTypeOrNull())
            val namePart = name?.toRequestBody("text/plain".toMediaTypeOrNull())
            val storePart = storeName?.toRequestBody("text/plain".toMediaTypeOrNull())
            val addrPart = address?.toRequestBody("text/plain".toMediaTypeOrNull())
            val actionPart = "update_profile".toRequestBody("text/plain".toMediaTypeOrNull())

            val radiusPart = deliveryRadius?.toString()?.toRequestBody("text/plain".toMediaTypeOrNull())
            // ADD radiusPart TO THE API CALL
            val response = apiService.updateVendorProfile(
                action = actionPart,
                userId = idPart,
                name = namePart,
                storeName = storePart,
                address = addrPart,
                lat = latPart,
                lon = lonPart,
                deliveryRadius = radiusPart, // Included here
                image = imagePart
            )

            if (response.isSuccessful) {
                Log.d("UpdateDebug", "Repository: SUCCESS - Server response: ${response.body()}")
            } else {
                Log.e("UpdateDebug", "Repository: FAILED - Code: ${response.code()}")
            }

            response.isSuccessful

        } catch (e: Exception) {
            Log.e("UpdateDebug", "Repository: API Exception: ${e.localizedMessage}", e)
            false
        }
    }
    suspend fun fetchInventory(storeId: Int): InventoryResponse {
        val requestBody = mapOf("store_id" to storeId)
        return apiService.getInventory(requestBody)
    }

    suspend fun getNotifications(storeId: Int): NotificationResponse? {
        return try {
            val requestBody = mapOf("store_id" to storeId)
            val response = apiService.getNotifications(requestBody)
            if (response.isSuccessful) {
                response.body()
            } else {
                null
            }
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }


    suspend fun updateStoreStatus(mobile: String, status: String): ApiResponse {
        return try {
            val response = apiService.updateStoreStatus(mobile = mobile, status = status)
            if (response.isSuccessful) {
                response.body() ?: ApiResponse(status = false, message = "Empty response")
            } else {
                ApiResponse(status = false, message = "Server error: ${response.code()}")
            }
        } catch (e: Exception) {
            ApiResponse(status = false, message = "Network error: ${e.message}")
        }
    }


//    suspend fun approveItem(type: String, id: Int): Result<Boolean> {
//        return try {
//            val request = VendorRequest(
//                action = "approve_item",
//                item_type = type,
//                item_id = id
//            )
//            apiService.approveItem(request)
//            Result.success(true)
//        } catch (e: Exception) {
//            Result.failure(e)
//        }
//    }
   private fun uriToFile(uri: Uri, context: Context): File {
        val inputStream = context.contentResolver.openInputStream(uri) ?: throw Exception("Invalid URI")
        val file = File(context.cacheDir, "upload_${System.currentTimeMillis()}.jpg")
        inputStream.use { input -> file.outputStream().use { output -> input.copyTo(output) } }
        return file
    }

}

