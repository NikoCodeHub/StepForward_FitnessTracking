package com.tracking.stepforward.presentation.settings

import com.tracking.stepforward.domain.model.Achievement
import com.tracking.stepforward.domain.model.UserProfile

/**
 * UI-State für den Settings-Screen.
 */
data class SettingsUiState(
    val userProfile: UserProfile? = null,
    val achievements: List<Achievement> = emptyList(),
    val unlockedAchievementCount: Int = 0,
    val dailyGoal: Int = 10000,
    val weeklyGoal: Int = 70000,
    val monthlyGoal: Int = 300000,
    val isLoading: Boolean = false
)
