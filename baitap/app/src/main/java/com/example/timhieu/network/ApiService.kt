package com.example.timhieu.network

import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.DELETE
import retrofit2.http.PUT

interface ApiService {
    @POST("api/create-order")
    fun createOrder(
        @Body request: CreateOrderRequest
    ): Call<CreateOrderResponse>

    @POST("api/register")
    fun register(
        @Body request: RegisterRequest
    ): Call<RegisterResponse>

    @POST("api/login")
    fun login(
        @Body request: LoginRequest
    ): Call<LoginResponse>

    @GET("api/check-payment/{paymentCode}")
    fun checkPayment(
        @Path("paymentCode") paymentCode: String
    ): Call<PaymentStatusResponse>

    @POST("generate-lockers")
    fun generateLockers(
        @Body request: LocationRequest
    ): Call<List<Locker>>

    @GET("lockers")
    fun getLockers(): Call<List<Locker>>

    @GET("api/orders/{userId}")
    fun getUserOrders(
        @Path("userId") userId: String
    ): Call<List<Order>>

    @GET("api/rented-lockers/{userId}")
    fun getRentedLockers(
        @Path("userId") userId: String
    ): Call<List<Order>>

    @POST("api/create-extend/{id}")
    fun createExtendOrder(
        @Path("id") orderId: String,
        @Body request: ExtendOrderRequest
    ): Call<ExtendOrderResponse>

    @POST("api/finish-order/{orderId}")
    fun finishOrder(
        @Path("orderId") orderId: String
    ): Call<Order>

    @GET("api/order/{id}")
    fun getOrder(
        @Path("id") id: String
    ): Call<Order>

    @GET("api/available-slots-app/{lockerId}")
    fun getFreeSlots(
        @Path("lockerId") lockerId: String
    ): Call<List<String>>

    @GET("api/admin/dashboard")
    fun getAdminDashboard(): Call<AdminDashboardResponse>

    @GET("api/users")
    fun getAllUsers(): Call<List<UserInfo>>

    @POST("api/lockers")
    fun createLocker(@Body locker: Locker): Call<Locker>

    @PUT("api/lockers/{id}")
    fun updateLocker(@Path("id") id: String, @Body locker: Locker): Call<Locker>

    @PUT("api/lockers/{id}/status")
    fun updateLockerStatus(
        @Path("id") id: String,
        @Body body: Map<String, String>
    ): Call<Locker>

    @DELETE("api/lockers/{id}")
    fun deleteLocker(@Path("id") id: String): Call<Void>

    @GET("api/admin/slots/{lockerId}")
    fun getSlotsByLocker(@Path("lockerId") lockerId: String): Call<List<SlotInfo>>

    @POST("api/admin/slots/{lockerId}/{slotCode}/open")
    fun openSlot(
        @Path("lockerId") lockerId: String,
        @Path("slotCode") slotCode: String
    ): Call<Void>

    @POST("api/admin/slots/{lockerId}/{slotCode}/lock")
    fun lockSlot(
        @Path("lockerId") lockerId: String,
        @Path("slotCode") slotCode: String
    ): Call<Void>

    @POST("api/admin/slots/{lockerId}/{slotCode}/activate")
    fun activateSlot(
        @Path("lockerId") lockerId: String,
        @Path("slotCode") slotCode: String
    ): Call<Void>

    @GET("api/admin/orders")
    fun getAdminOrders(): Call<List<AdminOrder>>
}