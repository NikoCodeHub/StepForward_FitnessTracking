package com.tracking.stepforward.ui.home

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.tracking.stepforward.controller.FitnessMilestoneController
import com.tracking.stepforward.controller.IFitnessMilestoneController
import com.tracking.stepforward.controller.IUserPreferenceController
import com.tracking.stepforward.controller.IDailyActivityController
import com.tracking.stepforward.controller.UserPreferenceController
import com.tracking.stepforward.controller.DailyActivityController
import com.tracking.stepforward.data.fitnessMilestones.FitnessMilestoneDatabase
import com.tracking.stepforward.repository.FitnessMilestoneRepository
import com.tracking.stepforward.repository.IFitnessMilestoneRepository
import com.tracking.stepforward.repository.IDailyActivityRepository
import com.tracking.stepforward.repository.DailyActivityRepository
import com.tracking.stepforward.service.FitnessRewardManager
import com.tracking.stepforward.service.IFitnessRewardManager
import com.tracking.stepforward.service.IUserSettingsManager
import com.tracking.stepforward.service.IActivityTrackingManager
import com.tracking.stepforward.service.UserSettingsManager
import com.tracking.stepforward.service.ActivityTrackingManager
import kotlinx.coroutines.launch

/**
 * ViewModel für das Home-Fragment mit integriertem Schritt-Tracking und Achievement-System.
 * Verwaltet Live-Schrittzählung, automatische Kalorien-/Distanzberechnung, Server-Uploads
 * und Achievement-Freischaltung basierend auf Aktivitätsdaten.
 *
 * Implementiert OnStepCountListener für Real-Time-Updates vom Schrittsensor und koordiniert
 * das Zusammenspiel zwischen UI-Layer, Business-Logic und Datenpersistierung.
 *
 * @param application Application-Kontext für Service-Initialisierung
 */
class HomeViewModel(application: Application) : AndroidViewModel(application), DailyActivityController.OnStepCountListener {

    // LiveData für UI-Bindung
    private val _steps = MutableLiveData<Int>()
    val steps: LiveData<Int> = _steps

    private val _calories = MutableLiveData<Int>()
    val calories: LiveData<Int> = _calories

    private val _distance = MutableLiveData<String>()
    val distance: LiveData<String> = _distance

    private val _dailyStepGoal = MutableLiveData<Int>()
    val dailyStepGoal: LiveData<Int> = _dailyStepGoal

    private val _uploadStatus = MutableLiveData<Pair<Boolean, String>>()
    val uploadStatus: LiveData<Pair<Boolean, String>> = _uploadStatus

    // Controller und Service-Abhängigkeiten
    private val settingsController: IUserPreferenceController = UserPreferenceController(application.applicationContext)
    private val activityTrackingManager: IActivityTrackingManager = ActivityTrackingManager(application.applicationContext)
    private val dailyActivityController: IDailyActivityController = DailyActivityController(application.applicationContext, activityTrackingManager)
    private val preferencesManager: IUserSettingsManager = UserSettingsManager(application.applicationContext)
    private val dailyActivityRepository: IDailyActivityRepository = DailyActivityRepository()

    // Achievement-System-Komponenten
    private val database = FitnessMilestoneDatabase.getDatabase(application.applicationContext)
    private val fitnessMilestoneRepository: IFitnessMilestoneRepository = FitnessMilestoneRepository(database.achievementDao())
    private val fitnessRewardManager: IFitnessRewardManager = FitnessRewardManager(application.applicationContext, fitnessMilestoneRepository)
    private val fitnessMilestoneController: IFitnessMilestoneController = FitnessMilestoneController(fitnessMilestoneRepository, fitnessRewardManager)

    // Berechnungskonstanten für metabolische Daten
    private val CALORIES_PER_STEP = 0.04 // Durchschnittlicher Kalorienverbrauch pro Schritt
    private val METERS_PER_STEP = 0.75 // Durchschnittliche Schrittlänge in Metern

    private val TAG = "HomeViewModel"

    /**
     * Initialisiert ViewModel mit Standard-Werten und startet Datenbank-Monitoring.
     * Lädt Tagesziel und konfiguriert LiveData-Observer für automatische UI-Updates.
     */
    init {
        updateStepData(0)
        loadDailyStepGoal()
        observeStepDatabase()
    }

    /**
     * Lädt das aktuelle Tagesziel aus den Benutzereinstellungen.
     * Aktualisiert LiveData für UI-Synchronisation.
     */
    private fun loadDailyStepGoal() {
        val goal = preferencesManager.getDailyStepGoal()
        _dailyStepGoal.postValue(goal)
        Log.d(TAG, "Tagesziel geladen: $goal Schritte")
    }

    /**
     * Aktualisiert das Tagesziel aus den Einstellungen.
     * Wird vom Fragment aufgerufen bei möglichen Goal-Änderungen.
     */
    fun refreshDailyStepGoal() {
        loadDailyStepGoal()
    }

    /**
     * Startet Schrittzählung und registriert ViewModel als Step-Listener.
     * Prüft Schrittsensor-Verfügbarkeit vor Aktivierung.
     */
    fun startStepCounting() {
        if (dailyActivityController.hasStepSensor()) {
            dailyActivityController.startCounting(this)
            Log.d(TAG, "ViewModel als StepController-Listener registriert")
        }
    }

    /**
     * Beendet Schrittzählung vollständig und entfernt alle Listener.
     * Für komplettes Tracking-Shutdown bei ViewModel-Destroy.
     */
    fun stopStepCounting() {
        dailyActivityController.stopCounting()
        Log.d(TAG, "ViewModel als StepController-Listener entfernt und Zählung beendet")
    }

    /**
     * Entfernt Step-Listener bei aktiver Hintergrund-Zählung.
     * Für Fragment-Pause ohne Tracking-Unterbrechung.
     */
    fun unregisterStepListener() {
        dailyActivityController.stopCounting()
        Log.d(TAG, "ViewModel als StepController-Listener entfernt")
    }

    /**
     * Callback-Implementierung für Schrittsensor-Updates.
     * Wird bei Real-Time-Schrittzähler-Änderungen vom Controller aufgerufen.
     *
     * @param steps Neue Schrittanzahl vom Sensor
     */
    override fun onStepCountChanged(steps: Int) {
        Log.d(TAG, "onStepCountChanged aufgerufen mit $steps Schritten")
        // UI-Updates erfolgen über Datenbank-Observer für konsistente Datenhaltung
    }

    /**
     * Konfiguriert Datenbank-Observer für automatische UI-Updates bei Schritt-Änderungen.
     * Verwendet gleichen Ansatz wie HistoryViewModel für konsistente Datenquelle.
     */
    private fun observeStepDatabase() {
        activityTrackingManager.getTodayStepData().observeForever { stepDataList ->
            val totalSteps = stepDataList.sumOf { it.steps }
            Log.d(TAG, "LiveData aus DB geladen: $totalSteps Schritte insgesamt")
            updateStepData(totalSteps)

            // Achievement-Prüfung bei jeder Schritt-Aktualisierung
            checkAchievements(totalSteps)
        }
    }

    /**
     * Prüft und schaltet neue Achievements basierend auf aktueller Aktivität frei.
     * Berücksichtigt sowohl Schritt-basierte als auch Streak-basierte Achievements.
     *
     * @param totalSteps Aktuelle Gesamtschrittzahl für Achievement-Validierung
     */
    private fun checkAchievements(totalSteps: Int) {
        viewModelScope.launch {
            try {
                // Schritt-Meilensteine prüfen
                fitnessMilestoneController.checkAndUnlockStepAchievements(totalSteps)

                // Streak-basierte Achievements validieren
                val currentStreak = preferencesManager.getCurrentStreak()
                fitnessMilestoneController.checkAndUnlockStreakAchievements(currentStreak)

                Log.d(TAG, "Achievement-Prüfung durchgeführt für $totalSteps Schritte, Streak: $currentStreak")
            } catch (e: Exception) {
                Log.e(TAG, "Fehler beim Prüfen der Achievements", e)
            }
        }
    }

    /**
     * Berechnet und aktualisiert alle von Schritten abhängigen Metriken.
     * Umfasst Kalorien-Berechnung und Distanz-Formatierung für UI-Anzeige.
     *
     * @param steps Aktuelle Schrittanzahl für Berechnungen
     */
    private fun updateStepData(steps: Int) {
        _steps.postValue(steps)

        // Metabolische Berechnung: Kalorien
        val calories = (steps * CALORIES_PER_STEP).toInt()
        _calories.postValue(calories)

        // Distanz-Berechnung und Formatierung
        val distanceKm = steps * METERS_PER_STEP / 1000
        val formattedDistance = String.format("%.1f", distanceKm)
        _distance.postValue(formattedDistance)
    }

    /**
     * Startet Server-Upload der aktuellen Schrittdaten mit Validierung.
     * Prüft Benutzerdaten-Vollständigkeit vor Upload-Versuch.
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
     * Liefert aktuelles Schrittziel für Rückwärtskompatibilität.
     *
     * @return Aktuelles Tagesziel oder Fallback-Wert aus Preferences
     */
    fun getStepGoal(): Int {
        return _dailyStepGoal.value ?: preferencesManager.getDailyStepGoal()
    }

    /**
     * Stellt Achievement-Controller für externe Komponenten bereit.
     *
     * @return IFitnessMilestoneController für Achievement-Operationen
     */
    fun getAchievementController(): IFitnessMilestoneController {
        return fitnessMilestoneController
    }

    /**
     * ViewModel-Cleanup bei Destroy mit Ressourcen-Freigabe.
     * Stoppt Tracking-Services und entfernt Observer zur Memory-Leak-Vermeidung.
     */
    override fun onCleared() {
        super.onCleared()

        dailyActivityController.stopCounting()

        // LiveData-Observer-Cleanup zur Memory-Leak-Vermeidung
        activityTrackingManager.getTodayStepData().removeObserver { }
    }
}