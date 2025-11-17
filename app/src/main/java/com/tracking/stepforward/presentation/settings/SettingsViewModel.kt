package com.tracking.stepforward.presentation.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tracking.stepforward.domain.repository.AchievementRepository
import com.tracking.stepforward.domain.usecase.GetUserProfileUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel für den Settings-Screen.
 * Zeigt Benutzerprofil, Ziele und Achievements.
 */
@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val getUserProfileUseCase: GetUserProfileUseCase,
    private val achievementRepository: AchievementRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    init {
        loadUserProfile()
        loadAchievements()
    }

    /**
     * Lädt das Benutzerprofil.
     */
    private fun loadUserProfile() {
        viewModelScope.launch {
            getUserProfileUseCase().collect { profile ->
                _uiState.update { it.copy(userProfile = profile) }
            }
        }
    }

    /**
     * Lädt die Achievements.
     */
    private fun loadAchievements() {
        viewModelScope.launch {
            achievementRepository.getAllAchievements().collect { achievements ->
                val unlockedCount = achievements.count { it.isUnlocked }
                _uiState.update {
                    it.copy(
                        achievements = achievements,
                        unlockedAchievementCount = unlockedCount
                    )
                }
            }
        }
    }
}
