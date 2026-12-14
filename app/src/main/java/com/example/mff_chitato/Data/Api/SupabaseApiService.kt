package com.example.mff_chitato.Data.Api

import com.example.mff_chitato.Data.Model.LocationEntity
import com.example.mff_chitato.Data.Model.OrderEntity
import com.example.mff_chitato.Data.Model.ProductEntity
import com.example.mff_chitato.Data.Model.UserModel
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Query

interface SupabaseApiService {

    // =========================================
    // 1. TABEL USERS (Register & Login)
    // =========================================
    @POST("rest/v1/users")
    suspend fun registerUser(@Body user: UserModel): List<UserModel>

    @GET("rest/v1/users")
    suspend fun getUserByUsername(
        @Query("username") usernameFilter: String
    ): List<UserModel>

    @PATCH("rest/v1/users")
    suspend fun updateUser(
        @Query("username") usernameFilter: String,
        @Body userData: Map<String, String>
    ): List<UserModel>


    // =========================================
    // 2. TABEL PRODUCTS (CRUD Katalog Produk)
    // =========================================
    @GET("rest/v1/products")
    suspend fun getProducts(
        @Query("select") select: String = "*"
    ): List<ProductEntity>

    @POST("rest/v1/products")
    suspend fun addProduct(
        @Body product: ProductEntity
    ): List<ProductEntity>

    @PATCH("rest/v1/products")
    suspend fun updateProduct(
        @Query("id") idFilter: String,
        @Body productData: Map<String, String>
    ): List<ProductEntity>

    @DELETE("rest/v1/products")
    suspend fun deleteProduct(
        @Query("id") idFilter: String
    )


    // =========================================
    // 3. TABEL ORDERS (CRUD Keranjang/Pesanan)
    // =========================================
    @GET("rest/v1/orders")
    suspend fun getOrders(
        @Query("select") select: String = "*"
    ): List<OrderEntity>

    @GET("rest/v1/orders")
    suspend fun getOrdersByUser(
        @Query("user_username") userFilter: String,
        @Query("select") select: String = "*"
    ): List<OrderEntity>

    @POST("rest/v1/orders")
    suspend fun addOrder(
        @Body order: OrderEntity
    ): List<OrderEntity>

    @PATCH("rest/v1/orders")
    suspend fun updateOrder(
        @Query("id") idFilter: String,
        @Body orderData: Map<String, String>
    ): List<OrderEntity>

    @DELETE("rest/v1/orders")
    suspend fun deleteOrder(
        @Query("id") idFilter: String
    )


    // =========================================
    // 4. TABEL LOCATIONS (CRUD Lokasi Outlet)
    // =========================================
    @GET("rest/v1/locations")
    suspend fun getLocations(
        @Query("select") select: String = "*"
    ): List<LocationEntity>

    @POST("rest/v1/locations")
    suspend fun addLocation(
        @Body location: LocationEntity
    ): List<LocationEntity>

    @PATCH("rest/v1/locations")
    suspend fun updateLocation(
        @Query("id") idFilter: String,
        @Body locationData: Map<String, String>
    ): List<LocationEntity>

    @DELETE("rest/v1/locations")
    suspend fun deleteLocation(
        @Query("id") idFilter: String
    )
}