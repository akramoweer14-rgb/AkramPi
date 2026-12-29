package com.example.data.network

import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import okhttp3.RequestBody
import okhttp3.ResponseBody
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Url
import java.util.concurrent.TimeUnit

interface PiPlatformApi {

    @GET("v2/me")
    suspend fun getMe(
        @Header("Authorization") bearerAuth: String
    ): Response<ResponseBody>

    @GET("v2/payments/{paymentId}")
    suspend fun getPayment(
        @Header("Authorization") keyAuth: String,
        @Path("paymentId") paymentId: String
    ): Response<ResponseBody>

    @POST("v2/payments/{paymentId}/approve")
    suspend fun approvePayment(
        @Header("Authorization") keyAuth: String,
        @Path("paymentId") paymentId: String
    ): Response<ResponseBody>

    @POST("v2/payments/{paymentId}/complete")
    suspend fun completePayment(
        @Header("Authorization") keyAuth: String,
        @Path("paymentId") paymentId: String,
        @Body body: RequestBody
    ): Response<ResponseBody>

    @GET("v2/ads_network/status/{adId}")
    suspend fun getAdStatus(
        @Header("Authorization") keyAuth: String,
        @Path("adId") adId: String
    ): Response<ResponseBody>

    @GET
    suspend fun fetchRawUrl(
        @Url fullUrl: String
    ): Response<ResponseBody>

    companion object {
        private const val BASE_URL = "https://api.minepi.com/"

        fun create(): PiPlatformApi {
            val logging = HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BASIC
            }

            val client = OkHttpClient.Builder()
                .connectTimeout(15, TimeUnit.SECONDS)
                .readTimeout(20, TimeUnit.SECONDS)
                .writeTimeout(20, TimeUnit.SECONDS)
                .addInterceptor(logging)
                .build()

            val moshi = Moshi.Builder()
                .addLast(KotlinJsonAdapterFactory())
                .build()

            return Retrofit.Builder()
                .baseUrl(BASE_URL)
                .client(client)
                .addConverterFactory(MoshiConverterFactory.create(moshi))
                .build()
                .create(PiPlatformApi::class.java)
        }
    }
}
