package com.tracking.stepforward.presentation.history

import com.tracking.stepforward.domain.model.DailyActivity

/**
 * UI-State für den History-Screen.
 */
data class HistoryUiState(
    val activities: List<DailyActivity> = emptyList(),
    val selectedPeriod: Period = Period.WEEK,
    val totalSteps: Int = 0,
    val totalDistance: Float = 0f,
    val totalCalories: Float = 0f,
    val isLoading: Boolean = false
)

/**
 * Zeitraum-Optionen für die Ansicht.
 */
enum class Period(val displayName: String) {
    TODAY("Heute"),
    WEEK("Woche"),
    MONTH("Monat"),
    YEAR("Jahr"),
    ALL_TIME("Gesamt")
}
