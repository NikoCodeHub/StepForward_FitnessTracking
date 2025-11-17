package com.tracking.stepforward.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tracking.stepforward.domain.usecase.CheckAndUnlockAchievementsUseCase
import com.tracking.stepforward.domain.usecase.GetTodayStepsUseCase
import com.tracking.stepforward.domain.usecase.SaveActivityUseCase
import com.tracking.stepforward.domain.usecase.UploadStepsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel für den Home-Screen.
 * Nutzt StateFlow für reaktive UI-Updates und Use Cases für Business Logic.
 * Mit Hilt injiziert für Dependency Injection.
 *
 * @param getTodayStepsUseCase Use Case zum Abrufen der heutigen Schritte
 * @param saveActivityUseCase Use Case zum Speichern von Aktivitäten
 * @param uploadStepsUseCase Use Case für Server-Upload
 * @param checkAndUnlockAchievementsUseCase Use Case für Achievement-System
 */
@HiltViewModel
class HomeViewModel @Inject constructor(
    private val getTodayStepsUseCase: GetTodayStepsUseCase,
    private val saveActivityUseCase: SaveActivityUseCase,
    private val uploadStepsUseCase: UploadStepsUseCase,
    private val checkAndUnlockAchievementsUseCase: CheckAndUnlockAchievementsUseCase
) : ViewModel() {

    // Private mutable state
    private val _uiState = MutableStateFlow(HomeUiState())
    // Public immutable state
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    // Berechnungskonstanten
    private companion object {
        const val CALORIES_PER_STEP = 0.04f
        const val METERS_PER_STEP = 0.75f
    }

    init {
        loadTodaySteps()
    }

    /**
     * Lädt die heutigen Schritte und aktualisiert den UI-State.
     */
    private fun loadTodaySteps() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            try {
                val steps = getTodayStepsUseCase()
                updateStepData(steps)
            } catch (e: Exception) {
                // Error handling
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }

    /**
     * Aktualisiert die Schrittdaten und berechnet abgeleitete Werte.
     *
     * @param steps Neue Schrittanzahl
     */
    fun updateSteps(steps: Int) {
        updateStepData(steps)
        // Speichere Aktivität
        viewModelScope.launch {
            saveActivityUseCase(steps)
            // Prüfe Achievements
            checkAchievements(steps)
        }
    }

    /**
     * Aktualisiert die UI mit neuen Schrittdaten.
     */
    private fun updateStepData(steps: Int) {
        val calories = steps * CALORIES_PER_STEP
        val distance = (steps * METERS_PER_STEP) / 1000f
        val progress = (steps.toFloat() / _uiState.value.dailyGoal).coerceIn(0f, 1f)

        _uiState.update {
            it.copy(
                steps = steps,
                calories = calories,
                distance = distance,
                progress = progress,
                isLoading = false
            )
        }
    }

    /**
     * Prüft und schaltet Achievements frei.
     */
    private suspend fun checkAchievements(totalSteps: Int) {
        try {
            val result = checkAndUnlockAchievementsUseCase(totalSteps)
            if (result.newlyUnlocked.isNotEmpty()) {
                val achievementTitles = result.newlyUnlocked.map { it.title }
                _uiState.update {
                    it.copy(newAchievements = achievementTitles)
                }
            }
        } catch (e: Exception) {
            // Log error
        }
    }

    /**
     * Lädt Schrittdaten zum Server hoch.
     *
     * @param userName Benutzername für den Upload
     */
    fun uploadSteps(userName: String) {
        val currentSteps = _uiState.value.steps

        viewModelScope.launch {
            _uiState.update { it.copy(uploadStatus = UploadStatus.Uploading) }

            val result = uploadStepsUseCase(userName, currentSteps)

            _uiState.update {
                it.copy(
                    uploadStatus = if (result.isSuccess) {
                        UploadStatus.Success(result.getOrNull() ?: "Upload erfolgreich")
                    } else {
                        UploadStatus.Error(
                            result.exceptionOrNull()?.message ?: "Upload fehlgeschlagen"
                        )
                    }
                )
            }
        }
    }

    /**
     * Setzt den Upload-Status zurück.
     */
    fun resetUploadStatus() {
        _uiState.update { it.copy(uploadStatus = UploadStatus.Idle) }
    }

    /**
     * Löscht Achievement-Benachrichtigungen.
     */
    fun clearAchievementNotifications() {
        _uiState.update { it.copy(newAchievements = emptyList()) }
    }

    /**
     * Aktualisiert das Tagesziel.
     *
     * @param newGoal Neues Tagesziel
     */
    fun updateDailyGoal(newGoal: Int) {
        _uiState.update {
            val progress = (it.steps.toFloat() / newGoal).coerceIn(0f, 1f)
            it.copy(
                dailyGoal = newGoal,
                progress = progress
            )
        }
    }
}
