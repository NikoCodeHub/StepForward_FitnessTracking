package com.tracking.stepforward.presentation.home

/**
 * UI-State für den Home-Screen.
 * Repräsentiert den gesamten Zustand des Home-Screens in einem immutablen Objekt.
 */
data class HomeUiState(
    val steps: Int = 0,
    val calories: Float = 0f,
    val distance: Float = 0f,
    val dailyGoal: Int = 10000,
    val progress: Float = 0f,
    val isLoading: Boolean = false,
    val uploadStatus: UploadStatus = UploadStatus.Idle,
    val newAchievements: List<String> = emptyList()
)

/**
 * Status des Server-Uploads.
 */
sealed class UploadStatus {
    data object Idle : UploadStatus()
    data object Uploading : UploadStatus()
    data class Success(val message: String) : UploadStatus()
    data class Error(val message: String) : UploadStatus()
}
