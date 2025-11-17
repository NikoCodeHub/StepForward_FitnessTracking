package com.tracking.stepforward.presentation.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tracking.stepforward.domain.usecase.GetActivitiesForPeriodUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel für den History-Screen.
 * Zeigt historische Aktivitätsdaten für verschiedene Zeiträume.
 */
@HiltViewModel
class HistoryViewModel @Inject constructor(
    private val getActivitiesForPeriodUseCase: GetActivitiesForPeriodUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(HistoryUiState())
    val uiState: StateFlow<HistoryUiState> = _uiState.asStateFlow()

    init {
        loadActivities(Period.WEEK)
    }

    /**
     * Lädt Aktivitäten für einen bestimmten Zeitraum.
     */
    fun loadActivities(period: Period) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, selectedPeriod = period) }

            val useCasePeriod = when (period) {
                Period.TODAY -> GetActivitiesForPeriodUseCase.Period.TODAY
                Period.WEEK -> GetActivitiesForPeriodUseCase.Period.WEEK
                Period.MONTH -> GetActivitiesForPeriodUseCase.Period.MONTH
                Period.YEAR -> GetActivitiesForPeriodUseCase.Period.YEAR
                Period.ALL_TIME -> GetActivitiesForPeriodUseCase.Period.ALL_TIME
            }

            getActivitiesForPeriodUseCase(useCasePeriod).collect { activities ->
                val totalSteps = activities.sumOf { it.steps }
                val totalDistance = activities.sumOf { it.distance.toDouble() }.toFloat()
                val totalCalories = activities.sumOf { it.calories.toDouble() }.toFloat()

                _uiState.update {
                    it.copy(
                        activities = activities,
                        totalSteps = totalSteps,
                        totalDistance = totalDistance,
                        totalCalories = totalCalories,
                        isLoading = false
                    )
                }
            }
        }
    }
}
