package com.tracking.stepforward.ui.settings

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.tracking.stepforward.controller.IUserPreferenceController
import com.tracking.stepforward.controller.UserPreferenceController
import kotlinx.coroutines.launch

/**
 * ViewModel für die Einstellungen des Nutzers.
 *
 * Verwendet einen IUserPreferenceController, um Persistenz- und Berechnungslogik
 * auszulagern. Stellt LiveData für BMI, Schrittziel, Erfolge und Warnungsstatus
 * bereit und reagiert auf Änderungen im Controller.
 *
 * @param application Android Application Context für den Controller
 */
class SettingsViewModel(application: Application) : AndroidViewModel(application) {

    private val settingsController: IUserPreferenceController =
        UserPreferenceController(application.applicationContext)

    // LiveData für BMI-Wert
    private val _bmi = MutableLiveData<Double>()
    val bmi: LiveData<Double> = _bmi

    // LiveData für das tägliche Schrittziel
    private val _dailyGoal = MutableLiveData<Int>()
    val dailyGoal: LiveData<Int> = _dailyGoal

    // LiveData für angezeigten Erfolge-Text
    private val _achievementsText = MutableLiveData<String>()
    val achievementsText: LiveData<String> = _achievementsText

    // LiveData für den Warnungs-Schalterstatus
    private val _warningsEnabled = MutableLiveData<Boolean>()
    val warningsEnabled: LiveData<Boolean> = _warningsEnabled

    private val TAG = "SettingsViewModel"

    /**
     * Listener-Callback für Änderungen im UserPreferenceController.
     * Aktualisiert relevante LiveData-Werte bei Controller-Ereignissen.
     */
    private val settingsChangeListener = object : IUserPreferenceController.OnSettingsChangeListener {
        override fun onBMICalculated(bmi: Double) {
            _bmi.value = bmi
        }

        override fun onGoalsUpdated(dailyGoal: Int, weeklyGoal: Int, monthlyGoal: Int) {
            _dailyGoal.value = dailyGoal
        }

        override fun onUserProfileUpdated(firstName: String, lastName: String) {
            // Profiländerungen greifen hier nicht direkt auf sichtbare Daten zu
        }

        override fun onHealthDetailsUpdated() {
            // BMI wird im onBMICalculated-Callback aktualisiert
        }

        override fun onWarningsSettingChanged(enabled: Boolean) {
            _warningsEnabled.value = enabled
        }
    }

    init {
        // Registriert den Listener für asynchrone Updates
        settingsController.setOnSettingsChangeListener(settingsChangeListener)
    }

    /**
     * Lädt alle Einstellungsdaten aus dem Controller und setzt
     * die entsprechenden LiveData-Werte. Wird üblicherweise in onResume aufgerufen.
     */
    fun loadSettingsData() {
        viewModelScope.launch {
            try {
                _bmi.value = settingsController.calculateBMI()
                _dailyGoal.value = settingsController.getDailyStepGoal()
                _achievementsText.value = settingsController.getAchievementsText()
                _warningsEnabled.value = settingsController.getWarningsEnabled()
                // Alternative: settingsController.loadAllSettings()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    /**
     * Schaltet die Warnungsfunktion um und lässt den Controller
     * die Änderung persistieren. LiveData wird per Callback aktualisiert.
     *
     * @param enabled true, um Warnungen zu aktivieren, sonst false
     */
    fun setWarningsEnabled(enabled: Boolean) {
        settingsController.setWarningsEnabled(enabled)
    }

    /**
     * Ermittelt die BMI-Kategorie anhand des aktuellen BMI-Wertes.
     * Greift, falls möglich, auf die Controller-Implementierung zurück,
     * sonst auf interne Standardgrenzen.
     *
     * @return Beschreibung der BMI-Kategorie (z. B. "Normalgewicht")
     */
    fun getBMICategory(): String {
        val bmiValue = _bmi.value ?: 0.0
        return if (settingsController is UserPreferenceController) {
            settingsController.getBMICategory(bmiValue)
        } else {
            when {
                bmiValue < 18.5 -> "Untergewicht"
                bmiValue < 25   -> "Normalgewicht"
                bmiValue < 30   -> "Übergewicht"
                else            -> "Adipositas"
            }
        }
    }

    /**
     * Prüft, ob alle für die Gesundheitsakte relevanten Felder
     * (Name, Alter, Gewicht, Größe, Blutgruppe) gesetzt sind.
     *
     * @return true, wenn Profil vollständig, sonst false
     */
    fun hasCompleteHealthProfile(): Boolean {
        return if (settingsController is UserPreferenceController) {
            settingsController.hasCompleteHealthProfile()
        } else {
            // Fallback für generische Controller-Implementierung
            settingsController.getFirstName().isNotBlank() &&
                    settingsController.getLastName().isNotBlank() &&
                    settingsController.getAge() > 0 &&
                    settingsController.getWeight() > 0 &&
                    settingsController.getHeight() > 0 &&
                    settingsController.getBloodType().isNotBlank()
        }
    }

    /**
     * Bereinigt Ressourcen beim Zerstören des ViewModels.
     * Entfernt den Listener, um Speicherlecks zu vermeiden.
     */
    public override fun onCleared() {
        super.onCleared()
        settingsController.setOnSettingsChangeListener(null)
    }
}
