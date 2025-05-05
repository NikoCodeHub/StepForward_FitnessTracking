package com.example.stepforward_snapshot_10.service

import android.content.Context
import androidx.lifecycle.LiveData
import androidx.work.*
import androidx.work.WorkManager
import com.example.stepforward_snapshot_10.controller.StepController
import com.example.stepforward_snapshot_10.data.StepData
import com.example.stepforward_snapshot_10.data.StepDatabase
import kotlinx.coroutines.*
import java.util.*
import java.util.concurrent.TimeUnit

/**
 * Zentrale Manager-Klasse, die sowohl Schritte zählt als auch in die Datenbank speichert.
 * Vereint StepController-Nutzung und Datenbankzugriff in einer Klasse.
 */
class StepManager(private val context: Context) : StepController.OnStepCountListener {

    // Komponenten
    private val stepController = StepController(context)
    private val stepDao = StepDatabase.getDatabase(context).stepDao()

    // Coroutine-Scope für asynchrone Operationen
    private val managerScope = CoroutineScope(Dispatchers.IO)

    // Status-Variablen
    private var lastSavedSteps = 0
    private var lastSaveTime = 0L
    private var isTracking = false

    // Konstanten für Berechnungen
    companion object {
        const val AVERAGE_STEP_LENGTH_METERS = 0.76f  // Durchschnittliche Schrittlänge
        const val CALORIES_PER_STEP = 0.04f           // Kalorienverbrauch pro Schritt
        const val SAVE_INTERVAL_MINUTES = 15L         // Speicherintervall in Minuten
    }

    /**
     * Startet die Schrittzählung und das regelmäßige Speichern.
     * @return true wenn die Zählung erfolgreich gestartet wurde
     */
    fun startTracking(): Boolean {
        if (!stepController.hasStepSensor()) {
            return false
        }

        // Schrittcontroller starten
        val success = stepController.startCounting(this)
        if (success) {
            lastSaveTime = System.currentTimeMillis()
            setupPeriodicSaving()
            isTracking = true
        }

        return success
    }

    /**
     * Stoppt die Schrittzählung und das regelmäßige Speichern.
     */
    fun stopTracking() {
        if (isTracking) {
            // Letzte Schritte vor dem Stoppen speichern
            saveCurrentSteps()

            // Schrittzählung und WorkManager stoppen
            stepController.stopCounting()
            WorkManager.getInstance(context).cancelUniqueWork("step_save_work")

            isTracking = false
        }
    }

    /**
     * Speichert die aktuellen Schritte in der Datenbank.
     */
    fun saveCurrentSteps() {
        val currentSteps = stepController.getCurrentStepCount()
        val newSteps = currentSteps - lastSavedSteps

        if (newSteps > 0) {
            val currentTime = System.currentTimeMillis()

            // Distanz und Kalorien berechnen
            val distance = newSteps * AVERAGE_STEP_LENGTH_METERS
            val calories = newSteps * CALORIES_PER_STEP

            val stepData = StepData(
                steps = newSteps,
                timestamp = currentTime,
                distance = distance,
                calories = calories
            )

            // In die Datenbank speichern
            managerScope.launch {
                stepDao.insertStepData(stepData)
            }

            lastSavedSteps = currentSteps
            lastSaveTime = currentTime
        }
    }

    /**
     * Richtet periodisches Speichern der Schritte mit WorkManager ein.
     */
    private fun setupPeriodicSaving() {
        val constraints = Constraints.Builder()
            .setRequiresBatteryNotLow(true)
            .build()

        val saveRequest = PeriodicWorkRequestBuilder<StepSaveWorker>(
            SAVE_INTERVAL_MINUTES, TimeUnit.MINUTES)
            .setConstraints(constraints)
            .build()

        WorkManager.getInstance(context)
            .enqueueUniquePeriodicWork(
                "step_save_work",
                ExistingPeriodicWorkPolicy.REPLACE,
                saveRequest
            )
    }

    /**
     * Ruft Schrittdaten für heute ab.
     * @return LiveData mit der Liste der heutigen Schrittdaten
     */
    fun getTodayStepData() = getStepDataForDay(System.currentTimeMillis())

    /**
     * Ruft Schrittdaten für einen bestimmten Tag ab.
     * @param timestamp Ein Zeitstempel innerhalb des gewünschten Tages
     * @return LiveData mit der Liste der Schrittdaten für den Tag
     */
    fun getStepDataForDay(timestamp: Long): LiveData<List<StepData>> {
        val calendar = Calendar.getInstance().apply {
            timeInMillis = timestamp
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        val startOfDay = calendar.timeInMillis
        val endOfDay = startOfDay + 24 * 60 * 60 * 1000 // 24 Stunden später

        return stepDao.getStepDataForDay(startOfDay, endOfDay)
    }

    /**
     * Ruft die Gesamtschritte für einen Zeitraum ab.
     * @param startTime Startzeit in Millisekunden
     * @param endTime Endzeit in Millisekunden
     * @return Gesamtanzahl der Schritte im Zeitraum oder 0
     */
    suspend fun getTotalStepsForPeriod(startTime: Long, endTime: Long): Int {
        return stepDao.getTotalStepsForPeriod(startTime, endTime) ?: 0
    }

    /**
     * Ruft die Gesamtdistanz für einen Zeitraum ab.
     * @param startTime Startzeit in Millisekunden
     * @param endTime Endzeit in Millisekunden
     * @return Gesamtdistanz im Zeitraum oder 0f
     */
    suspend fun getTotalDistanceForPeriod(startTime: Long, endTime: Long): Float {
        return stepDao.getTotalDistanceForPeriod(startTime, endTime) ?: 0f
    }

    /**
     * Ruft die Gesamtkalorien für einen Zeitraum ab.
     * @param startTime Startzeit in Millisekunden
     * @param endTime Endzeit in Millisekunden
     * @return Gesamtkalorien im Zeitraum oder 0f
     */
    suspend fun getTotalCaloriesForPeriod(startTime: Long, endTime: Long): Float {
        return stepDao.getTotalCaloriesForPeriod(startTime, endTime) ?: 0f
    }

    /**
     * Wird aufgerufen, wenn sich die Schrittzahl ändert.
     * @param steps Aktuelle Schrittzahl
     */
    override fun onStepCountChanged(steps: Int) {
        // Optional: Hier könnten wir z.B. UI-Updates auslösen
        // oder bei bestimmten Schwellenwerten speichern
    }

    /**
     * Worker für das periodische Speichern der Schritte.
     */
    class StepSaveWorker(
        appContext: Context,
        workerParams: WorkerParameters
    ) : Worker(appContext, workerParams) {

        override fun doWork(): Result {
            val manager = StepManager(applicationContext)
            manager.saveCurrentSteps()
            return Result.success()
        }
    }
}