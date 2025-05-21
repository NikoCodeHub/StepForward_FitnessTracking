package com.example.stepforward_snapshot_10.ui.home

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.stepforward_snapshot_10.controller.StepController
import com.example.stepforward_snapshot_10.data.stepData.repository.StepRepository
import com.example.stepforward_snapshot_10.service.PreferencesManager
import com.example.stepforward_snapshot_10.service.StepManager
import kotlinx.coroutines.launch

class HomeViewModel(application: Application) : AndroidViewModel(application), StepController.OnStepCountListener {

    // LiveData für die UI
    private val _steps = MutableLiveData<Int>()
    val steps: LiveData<Int> = _steps

    private val _calories = MutableLiveData<Int>()
    val calories: LiveData<Int> = _calories

    private val _distance = MutableLiveData<String>()
    val distance: LiveData<String> = _distance

    // Upload status LiveData
    private val _uploadStatus = MutableLiveData<Pair<Boolean, String>>()
    val uploadStatus: LiveData<Pair<Boolean, String>> = _uploadStatus

    // Services und Controller
    private val stepManager = StepManager(application.applicationContext)
    private val stepController = StepController(application.applicationContext)
    private val preferencesManager = PreferencesManager(application.applicationContext)
    private val stepRepository = StepRepository()

    // Konfigurationswerte
    private val STEP_GOAL = 10000 // Tagesziel für Schritte
    private val CALORIES_PER_STEP = 0.04 // Durchschnittlicher Kalorienverbrauch pro Schritt
    private val METERS_PER_STEP = 0.75 // Durchschnittliche Schrittlänge in Metern

    private val TAG = "HomeViewModel"

    init {
        // Initial mit 0 Schritten starten
        updateStepData(0)

        // Datenbank direkt beobachten für Schrittaktualisierungen
        observeStepDatabase()
    }

    /**
     * Beginnt mit der Schrittezählung und registriert den Listener
     */
    fun startStepCounting() {
        // Wenn ein Schrittsensor vorhanden ist, Zählung starten
        if (stepController.hasStepSensor()) {
            stepController.startCounting(this)
            Log.d(TAG, "ViewModel als StepController-Listener registriert")
        }
    }

    /**
     * Beendet die Schrittezählung und entfernt den Listener
     */
    fun stopStepCounting() {
        stepController.stopCounting()
        Log.d(TAG, "ViewModel als StepController-Listener entfernt und Zählung beendet")
    }

    /**
     * Entfernt den Listener, lässt aber die Zählung weiterlaufen
     */
    fun unregisterStepListener() {
        stepController.stopCounting()
        Log.d(TAG, "ViewModel als StepController-Listener entfernt")
    }

    /**
     * StepController.OnStepCountListener Implementierung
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
        stepManager.getTodayStepData().observeForever { stepDataList ->
            val totalSteps = stepDataList.sumOf { it.steps }
            Log.d(TAG, "LiveData aus DB geladen: $totalSteps Schritte insgesamt")
            updateStepData(totalSteps)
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
            val result = stepRepository.uploadSteps(name, steps)
            _uploadStatus.postValue(result)
        }
    }

    /**
     * Gibt das Schrittziel zurück
     */
    fun getStepGoal(): Int {
        return STEP_GOAL
    }

    /**
     * Clean-up beim Löschen des ViewModels
     */
    override fun onCleared() {
        super.onCleared()

        // StepController stopppen
        stepController.stopCounting()

        // LiveData Observer entfernen - wichtig um Memory Leaks zu vermeiden!
        stepManager.getTodayStepData().removeObserver { }
    }
}