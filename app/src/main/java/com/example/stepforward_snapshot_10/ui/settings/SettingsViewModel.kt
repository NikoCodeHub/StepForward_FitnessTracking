package com.example.stepforward_snapshot_10.ui.settings

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.stepforward_snapshot_10.service.PreferencesManager
import kotlinx.coroutines.launch

class SettingsViewModel(application: Application) : AndroidViewModel(application) {

    private val preferencesManager = PreferencesManager(application.applicationContext)

    // LiveData für die UI
    private val _bmi = MutableLiveData<Double>()
    val bmi: LiveData<Double> = _bmi

    private val _dailyGoal = MutableLiveData<Int>()
    val dailyGoal: LiveData<Int> = _dailyGoal

    private val _achievementsText = MutableLiveData<String>()
    val achievementsText: LiveData<String> = _achievementsText

    private val _warningsEnabled = MutableLiveData<Boolean>()
    val warningsEnabled: LiveData<Boolean> = _warningsEnabled

    private val TAG = "SettingsViewModel"

    /**
     * Loads all settings data from preferences and updates LiveData values
     */
    fun loadSettingsData() {
        viewModelScope.launch {
            try {
                // Load and calculate BMI
                loadBmiData()

                // Load goals data
                loadGoalsData()

                // Load achievements data
                loadAchievementsData()

                // Load warnings setting
                _warningsEnabled.value = preferencesManager.getWarningsEnabled()

            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    /**
     * Loads health data and calculates BMI
     */
    private fun loadBmiData() {
        val height = preferencesManager.getHeight() // in cm
        val weight = preferencesManager.getWeight() // in kg

        // Calculate BMI (weight in kg / (height in m)²)
        val calculatedBmi = if (height > 0) {
            val heightInMeters = height / 100.0
            weight / (heightInMeters * heightInMeters)
        } else {
            0.0
        }

        _bmi.value = calculatedBmi
    }

    /**
     * Loads goals data from preferences
     */
    private fun loadGoalsData() {
        _dailyGoal.value = preferencesManager.getDailyStepGoal()
    }

    /**
     * Loads achievements data from preferences
     */
    private fun loadAchievementsData() {
        val level = preferencesManager.getUserLevel()
        val streak = preferencesManager.getCurrentStreak()
        _achievementsText.value = String.format("Level: %d (Streak: %d days)", level, streak)
    }

    /**
     * Updates warnings enabled setting in preferences
     */
    fun setWarningsEnabled(enabled: Boolean) {
        preferencesManager.setWarningsEnabled(enabled)
        _warningsEnabled.value = enabled
    }
}