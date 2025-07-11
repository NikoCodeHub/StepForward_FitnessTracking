package com.tracking.stepforward.service

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST
import java.util.concurrent.TimeUnit

/**
 * Request-Datenklasse für den Upload von Schritt-Daten zum Server.
 *
 * @param name Benutzername für die Zuordnung der Daten
 * @param steps Anzahl der Schritte
 */
data class StepUploadRequest(
    val name: String,
    val steps: Int
)

/**
 * Response-Datenklasse für Server-Antworten auf Schritt-Uploads.
 *
 * @param status Status der Server-Operation (z.B. "success", "error")
 * @param message Beschreibende Nachricht vom Server
 */
data class StepUploadResponse(
    val status: String,
    val message: String
)

/**
 * Retrofit-Interface für Step-Tracking API-Endpunkte.
 * Definiert HTTP-Operationen für die Kommunikation mit dem Step-Tracking Server.
 */
interface StepApiService {

    /**
     * Lädt Schritt-Daten zum Server hoch.
     *
     * @param stepData StepUploadRequest mit Benutzername und Schrittanzahl
     * @return Response mit StepUploadResponse oder Fehlerinformationen
     */
    @POST("/upload")
    suspend fun uploadSteps(@Body stepData: StepUploadRequest): Response<StepUploadResponse>

    companion object {

        private const val BASE_URL = "https://c1bd152ec22f.ngrok-free.app"

        /**
         * Erstellt eine konfigurierte StepApiService-Instanz.
         * Konfiguriert HTTP-Client mit Logging, Timeouts und JSON-Konvertierung.
         *
         * @return Vollständig konfigurierte StepApiService-Instanz
         */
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