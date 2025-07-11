package com.tracking.stepforward.repository

import android.util.Log
import com.tracking.stepforward.service.StepApiService
import com.tracking.stepforward.service.StepUploadRequest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Repository für die Kommunikation mit dem Server bezüglich täglicher Aktivitätsdaten.
 * Kapselt API-Aufrufe und Fehlerbehandlung für Step-Upload-Operationen.
 */
class DailyActivityRepository : IDailyActivityRepository {
    private val api = StepApiService.create()
    private val TAG = "StepRepository"

    /**
     * Lädt Schritt-Daten zum Server hoch.
     *
     * @param name Benutzername für die Zuordnung der Daten
     * @param steps Aktuelle Schrittanzahl
     * @return Pair mit Erfolgsstatus (Boolean) und Statusnachricht (String)
     */
    override suspend fun uploadSteps(name: String, steps: Int): Pair<Boolean, String> {
        return withContext(Dispatchers.IO) {
            try {
                val request = StepUploadRequest(name, steps)
                val response = api.uploadSteps(request)

                if (response.isSuccessful) {
                    val body = response.body()
                    if (body != null) {
                        Log.d(TAG, "Upload successful: ${body.message}")
                        Pair(true, body.message)
                    } else {
                        Log.e(TAG, "Upload response body was null")
                        Pair(false, "Server error: Empty response")
                    }
                } else {
                    Log.e(TAG, "Upload failed: ${response.code()} - ${response.message()}")
                    Pair(false, "Upload failed: ${response.message()}")
                }
            } catch (e: Exception) {
                Log.e(TAG, "Exception during upload: ${e.message}", e)
                Pair(false, "Connection error: ${e.message}")
            }
        }
    }
}