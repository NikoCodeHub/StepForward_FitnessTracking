package com.example.stepforward_snapshot_10.service

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST
import java.util.concurrent.TimeUnit

/**
 * Data class representing the step data to be sent to the server
 */
data class StepUploadRequest(
    val name: String,
    val steps: Int
)

/**
 * Data class representing the server's response
 */
data class StepUploadResponse(
    val status: String,
    val message: String
)

/**
 * Retrofit interface for API endpoints
 */
interface StepApiService {
    @POST("/upload")
    suspend fun uploadSteps(@Body stepData: StepUploadRequest): Response<StepUploadResponse>

    companion object {

        private const val BASE_URL = "https://bb86-2003-ea-c719-1b00-c41a-4e57-36d9-979.ngrok-free.app/#"

        fun create(): StepApiService {
            val logger = HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BODY
            }

            val client = OkHttpClient.Builder()
                .addInterceptor(logger)
                .connectTimeout(15, TimeUnit.SECONDS)
                .readTimeout(15, TimeUnit.SECONDS)
                .build()

            return Retrofit.Builder()
                .baseUrl(BASE_URL)
                .client(client)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(StepApiService::class.java)
        }
    }
}