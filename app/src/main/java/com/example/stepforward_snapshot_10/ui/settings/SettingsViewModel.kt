package com.example.stepforward_snapshot_10.ui.settings

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.stepforward_snapshot_10.controller.IUserPreferenceController
import com.example.stepforward_snapshot_10.controller.UserPreferenceController
import kotlinx.coroutines.launch

class SettingsViewModel(application: Application) : AndroidViewModel(application) {

    private val settingsController: IUserPreferenceController = UserPreferenceController(application.applicationContext)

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

    // Callback-Implementierung für Settings-Änderungen
    private val settingsChangeListener = object : IUserPreferenceController.OnSettingsChangeListener {
        override fun onBMICalculated(bmi: Double) {
            _bmi.value = bmi
        }

        override fun onGoalsUpdated(dailyGoal: Int, weeklyGoal: Int, monthlyGoal: Int) {
            _dailyGoal.value = dailyGoal
        }

        override fun onUserProfileUpdated(firstName: String, lastName: String) {
            // Optional: Weitere UI-Updates wenn Profil aktualisiert wird
        }

        override fun onHealthDetailsUpdated() {
            // BMI wird automatisch über onBMICalculated aktualisiert
        }

        override fun onWarningsSettingChanged(enabled: Boolean) {
            _warningsEnabled.value = enabled
        }
    }

    init {
        // Registriere den Listener
        settingsController.setOnSettingsChangeListener(settingsChangeListener)
    }

    /**
     * Loads all settings data from controller and updates LiveData values
     */
    fun loadSettingsData() {
        viewModelScope.launch {
            try {
                // Load BMI
                val calculatedBmi = settingsController.calculateBMI()
                _bmi.value = calculatedBmi

                // Load goals data
                _dailyGoal.value = settingsController.getDailyStepGoal()

                // Load achievements data
                _achievementsText.value = settingsController.getAchievementsText()

                // Load warnings setting
                _warningsEnabled.value = settingsController.getWarningsEnabled()

                // Alternativ: Alle Settings über den Controller laden
                // settingsController.loadAllSettings()

            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    /**
     * Updates warnings enabled setting via controller
     */
    fun setWarningsEnabled(enabled: Boolean) {
        settingsController.setWarningsEnabled(enabled)
        // Der Callback wird automatisch aufgerufen und die LiveData aktualisiert
    }

    /**
     * Gibt zusätzliche Informationen über den BMI zurück
     */
    fun getBMICategory(): String {
        val bmiValue = _bmi.value ?: 0.0
        return if (settingsController is UserPreferenceController) {
            settingsController.getBMICategory(bmiValue)
        } else {
            // Fallback für Interface-Implementierung
            when {
                bmiValue < 18.5 -> "Untergewicht"
                bmiValue < 25 -> "Normalgewicht"
                bmiValue < 30 -> "Übergewicht"
                else -> "Adipositas"
            }
        }
    }

    /**
     * Überprüft, ob ein vollständiges Gesundheitsprofil vorhanden ist
     */
    fun hasCompleteHealthProfile(): Boolean {
        return if (settingsController is UserPreferenceController) {
            settingsController.hasCompleteHealthProfile()
        } else {
            // Fallback für Interface-Implementierung
            settingsController.getFirstName().isNotBlank() &&
                    settingsController.getLastName().isNotBlank() &&
                    settingsController.getAge() > 0 &&
                    settingsController.getWeight() > 0 &&
                    settingsController.getHeight() > 0 &&
                    settingsController.getBloodType().isNotBlank()
        }
    }

    override fun onCleared() {
        super.onCleared()
        // Entferne den Listener beim Aufräumen
        settingsController.setOnSettingsChangeListener(null)
    }
}