package com.tracking.stepforward.data.remote.dto

/**
 * Data Transfer Object für Step-Upload-Requests.
 *
 * @param name Benutzername
 * @param steps Schrittanzahl
 */
data class StepUploadRequest(
    val name: String,
    val steps: Int
)

/**
 * Data Transfer Object für Step-Upload-Responses.
 *
 * @param status Status der Operation
 * @param message Server-Nachricht
 */
data class StepUploadResponse(
    val status: String,
    val message: String
)
