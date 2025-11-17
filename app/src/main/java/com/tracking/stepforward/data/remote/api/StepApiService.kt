package com.tracking.stepforward.data.remote.api

import com.tracking.stepforward.data.remote.dto.StepUploadRequest
import com.tracking.stepforward.data.remote.dto.StepUploadResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

/**
 * Retrofit-Interface für Step-Tracking API-Endpunkte.
 * Definiert HTTP-Operationen für die Kommunikation mit dem Server.
 */
interface StepApiService {

    /**
     * Lädt Schritt-Daten zum Server hoch.
     *
     * @param stepData StepUploadRequest mit Benutzername und Schrittanzahl
     * @return Response mit StepUploadResponse
     */
    @POST("/upload")
    suspend fun uploadSteps(@Body stepData: StepUploadRequest): Response<StepUploadResponse>

    companion object {
        const val BASE_URL = "https://c1bd152ec22f.ngrok-free.app"
    }
}
