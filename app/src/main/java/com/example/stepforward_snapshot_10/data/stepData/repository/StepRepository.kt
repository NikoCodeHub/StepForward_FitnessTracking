package com.example.stepforward_snapshot_10.data.stepData.repository

import android.util.Log
import com.example.stepforward_snapshot_10.service.StepApiService
import com.example.stepforward_snapshot_10.service.StepUploadRequest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Repository class to handle server communication
 */
class StepRepository {
    private val api = StepApiService.create()
    private val TAG = "com.example.stepforward_snapshot_10.data.stepData.repository.StepRepository"

    /**
     * Uploads step data to the server
     * @param name User's name
     * @param steps Current step count
     * @return Pair of success status and message
     */
    suspend fun uploadSteps(name: String, steps: Int): Pair<Boolean, String> {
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