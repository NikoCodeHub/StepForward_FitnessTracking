package com.example.stepforward_snapshot_10.ui.home

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.stepforward_snapshot_10.controller.FitnessMilestoneController
import com.example.stepforward_snapshot_10.controller.IFitnessMilestoneController
import com.example.stepforward_snapshot_10.controller.IUserPreferenceController
import com.example.stepforward_snapshot_10.controller.IDailyActivityController
import com.example.stepforward_snapshot_10.controller.UserPreferenceController
import com.example.stepforward_snapshot_10.controller.DailyActivityController
import com.example.stepforward_snapshot_10.data.fitnessMilestones.FitnessMilestoneDatabase
import com.example.stepforward_snapshot_10.repository.FitnessMilestoneRepository
import com.example.stepforward_snapshot_10.repository.IFitnessMilestoneRepository
import com.example.stepforward_snapshot_10.repository.IDailyActivityRepository
import com.example.stepforward_snapshot_10.repository.DailyActivityRepository
import com.example.stepforward_snapshot_10.service.FitnessRewardManager
import com.example.stepforward_snapshot_10.service.IFitnessRewardManager
import com.example.stepforward_snapshot_10.service.IUserSettingsManager
import com.example.stepforward_snapshot_10.service.IActivityTrackingManager
import com.example.stepforward_snapshot_10.service.UserSettingsManager
import com.example.stepforward_snapshot_10.service.ActivityTrackingManager
import kotlinx.coroutines.launch

class HomeViewModel(application: Application) : AndroidViewModel(application), DailyActivityController.OnStepCountListener {

    // LiveData für die UI
    private val _steps = MutableLiveData<Int>()
    val steps: LiveData<Int> = _steps

    private val _calories = MutableLiveData<Int>()
    val calories: LiveData<Int> = _calories

    private val _distance = MutableLiveData<String>()
    val distance: LiveData<String> = _distance

    // LiveData für das dynamische Tagesziel
    private val _dailyStepGoal = MutableLiveData<Int>()
    val dailyStepGoal: LiveData<Int> = _dailyStepGoal

    // Upload status LiveData
    private val _uploadStatus = MutableLiveData<Pair<Boolean, String>>()
    val uploadStatus: LiveData<Pair<Boolean, String>> = _uploadStatus

    private val settingsController: IUserPreferenceController = UserPreferenceController(application.applicationContext)

    // Services und Controller mit Interfaces
    private val activityTrackingManager: IActivityTrackingManager = ActivityTrackingManager(application.applicationContext)
    private val dailyActivityController: IDailyActivityController = DailyActivityController(application.applicationContext, activityTrackingManager)
    private val preferencesManager: IUserSettingsManager = UserSettingsManager(application.applicationContext)
    private val dailyActivityRepository: IDailyActivityRepository = DailyActivityRepository()

    // Achievement-Komponenten initialisieren*
    private val database = FitnessMilestoneDatabase.getDatabase(application.applicationContext)
    private val fitnessMilestoneRepository: IFitnessMilestoneRepository = FitnessMilestoneRepository(database.achievementDao())
    private val fitnessRewardManager: IFitnessRewardManager = FitnessRewardManager(application.applicationContext, fitnessMilestoneRepository)
    private val fitnessMilestoneController: IFitnessMilestoneController = FitnessMilestoneController(fitnessMilestoneRepository, fitnessRewardManager)

    // Konfigurationswerte
    private val CALORIES_PER_STEP = 0.04 // Durchschnittlicher Kalorienverbrauch pro Schritt
    private val METERS_PER_STEP = 0.75 // Durchschnittliche Schrittlänge in Metern

    private val TAG = "HomeViewModel"

    init {
        // Initial mit 0 Schritten starten
        updateStepData(0)

        // Tagesziel laden und setzen
        loadDailyStepGoal()

        // Datenbank direkt beobachten für Schrittaktualisierungen
        observeStepDatabase()
    }

    /**
     * Lädt das aktuelle Tagesziel aus den Preferences
     */
    private fun loadDailyStepGoal() {
        val goal = preferencesManager.getDailyStepGoal()
        _dailyStepGoal.postValue(goal)
        Log.d(TAG, "Tagesziel geladen: $goal Schritte")
    }

    /**
     * Aktualisiert das Tagesziel (wird vom Fragment aufgerufen wenn sich Goals ändern)
     */
    fun refreshDailyStepGoal() {
        loadDailyStepGoal()
    }

    /**
     * Beginnt mit der Schrittezählung und registriert den Listener
     */
    fun startStepCounting() {
        // Wenn ein Schrittsensor vorhanden ist, Zählung starten
        if (dailyActivityController.hasStepSensor()) {
            dailyActivityController.startCounting(this)
            Log.d(TAG, "ViewModel als StepController-Listener registriert")
        }
    }

    /**
     * Beendet die Schrittezählung und entfernt den Listener
     */
    fun stopStepCounting() {
        dailyActivityController.stopCounting()
        Log.d(TAG, "ViewModel als StepController-Listener entfernt und Zählung beendet")
    }

    /**
     * Entfernt den Listener, lässt aber die Zählung weiterlaufen
     */
    fun unregisterStepListener() {
        dailyActivityController.stopCounting()
        Log.d(TAG, "ViewModel als StepController-Listener entfernt")
    }

    /**
     * IStepController.OnStepCountListener Implementierung
     * Wird nur aufgerufen, wenn der Schrittsensor aktiv neue Schritte registriert
     */
    override fun onStepCountChanged(steps: Int) {
        Log.d(TAG, "onStepCountChanged aufgerufen mit $steps Schritten")
        // Keine direkte UI-Aktualisierung mehr - wir verlassen uns auf die Datenbank
        // Die Schritte werden vom StepController in der Datenbank gespeichert
        // und dann über den Observer aktualisiert
    }

    /**
     * Beobachtet die Schrittdatenbank für Änderungen
     * Dieser Ansatz ist identisch mit dem im HistoryViewModel
     */
    private fun observeStepDatabase() {
        // StepManager beobachten für Schrittaktualisierungen aus der Datenbank
        activityTrackingManager.getTodayStepData().observeForever { stepDataList ->
            val totalSteps = stepDataList.sumOf { it.steps }
            Log.d(TAG, "LiveData aus DB geladen: $totalSteps Schritte insgesamt")
            updateStepData(totalSteps)

            // WICHTIG: Hier Achievements prüfen bei jeder Schrittaktualisierung
            checkAchievements(totalSteps)
        }
    }

    /**
     * Prüft und entsperrt neue Achievements basierend auf Schritten
     */
    private fun checkAchievements(totalSteps: Int) {
        viewModelScope.launch {
            try {
                // Schritt-basierte Achievements über Controller prüfen
                fitnessMilestoneController.checkAndUnlockStepAchievements(totalSteps)

                // Streak-basierte Achievements prüfen
                val currentStreak = preferencesManager.getCurrentStreak()
                fitnessMilestoneController.checkAndUnlockStreakAchievements(currentStreak)

                Log.d(TAG, "Achievement-Prüfung durchgeführt für $totalSteps Schritte, Streak: $currentStreak")
            } catch (e: Exception) {
                Log.e(TAG, "Fehler beim Prüfen der Achievements", e)
            }
        }
    }

    /**
     * Aktualisiert alle von den Schritten abhängigen Daten
     */
    private fun updateStepData(steps: Int) {
        // Schritte aktualisieren
        _steps.postValue(steps)

        // Kalorien berechnen und aktualisieren
        val calories = (steps * CALORIES_PER_STEP).toInt()
        _calories.postValue(calories)

        // Distanz berechnen und aktualisieren (in km mit einer Dezimalstelle)
        val distanceKm = steps * METERS_PER_STEP / 1000
        val formattedDistance = String.format("%.1f", distanceKm)
        _distance.postValue(formattedDistance)
    }

    /**
     * Lädt die aktuellen Schritte auf den Server hoch
     */
    fun uploadStepsToServer() {
        val firstName = preferencesManager.getFirstName()
        val lastName = preferencesManager.getLastName()
        val steps = _steps.value ?: 0

        if (firstName.isBlank() || lastName.isBlank()) {
            _uploadStatus.postValue(Pair(false, "Bitte zuerst Gesundheitsdaten mit Name eingeben"))
            return
        }

        viewModelScope.launch {
            val name = "$firstName $lastName"
            Log.d(TAG, "Versuche Schritte hochzuladen: Name=$name, Schritte=$steps")
            val result = dailyActivityRepository.uploadSteps(name, steps)
            _uploadStatus.postValue(result)
        }
    }

    /**
     * Gibt das aktuelle Schrittziel zurück (für Abwärtskompatibilität)
     */
    fun getStepGoal(): Int {
        return _dailyStepGoal.value ?: preferencesManager.getDailyStepGoal()
    }

    /**
     * Gibt Zugriff auf den AchievementController für andere Komponenten
     */
    fun getAchievementController(): IFitnessMilestoneController {
        return fitnessMilestoneController
    }

    /**
     * Clean-up beim Löschen des ViewModels
     */
    override fun onCleared() {
        super.onCleared()

        // StepController stopppen
        dailyActivityController.stopCounting()

        // LiveData Observer entfernen - wichtig um Memory Leaks zu vermeiden!
        activityTrackingManager.getTodayStepData().removeObserver { }
    }
}