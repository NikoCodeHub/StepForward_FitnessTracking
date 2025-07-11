package com.tracking.stepforward.controller

import android.content.Context
import android.content.SharedPreferences
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.util.Log
import com.tracking.stepforward.service.IActivityTrackingManager
import java.util.Calendar

/**
 * Controller-Klasse zur Verwaltung der Schrittzählung.
 * Verwendet die Android-Sensor-API, um Schritte zu erfassen und zu zählen.
 * Zählt die Schritte des aktuellen Tages und speichert diese persistent.
 *
 * @param context Der Android-Kontext für Zugriff auf Systemdienste
 * @param stepManager Manager für die Persistierung der Schrittdaten
 */
class DailyActivityController(
    private val context: Context,
    private val stepManager: IActivityTrackingManager
) : SensorEventListener, IDailyActivityController  {

    private val sensorManager: SensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    private val stepSensor: Sensor? = sensorManager.getDefaultSensor(Sensor.TYPE_STEP_COUNTER)
    private var stepCountListener: OnStepCountListener? = null
    private val preferences: SharedPreferences = context.getSharedPreferences("step_prefs", Context.MODE_PRIVATE)
    private var dailySteps = 0
    private var lastTotalSteps = 0
    private var isActive = false
    private val TAG = "StepController"

    /**
     * Callback-Interface für Benachrichtigungen bei Änderungen der Schrittanzahl.
     */
    interface OnStepCountListener {
        /**
         * Wird aufgerufen, wenn sich die Anzahl der Schritte geändert hat.
         *
         * @param steps Die aktuelle Anzahl der Schritte des Tages
         */
        fun onStepCountChanged(steps: Int)
    }

    init {
        loadSavedSteps()
        Log.d(TAG, "StepController initialized with $dailySteps daily steps")
    }

    /**
     * Lädt die gespeicherten Schrittdaten und überprüft, ob ein neuer Tag begonnen hat.
     * Bei einem neuen Tag wird der Tageszähler zurückgesetzt.
     */
    private fun loadSavedSteps() {
        val today = getCurrentDayKey()
        val savedDate = preferences.getString("last_date", "")

        if (savedDate != today) {
            // Ein neuer Tag hat begonnen, setze den Tageszähler zurück
            preferences.edit()
                .putString("last_date", today)
                .putInt("daily_steps", 0)
                .apply()
            dailySteps = 0
            Log.d(TAG, "New day detected: $today, steps reset")
        } else {
            dailySteps = preferences.getInt("daily_steps", 0)
        }

        lastTotalSteps = preferences.getInt("last_total_steps", 0)
        Log.d(TAG, "Loaded daily steps: $dailySteps, Last total value: $lastTotalSteps")
    }

    /**
     * Speichert die aktuellen Schrittwerte persistent.
     *
     * @param totalSteps Die Gesamtanzahl der Schritte seit dem letzten Sensor-Reset
     */
    private fun saveCurrentSteps(totalSteps: Int) {
        preferences.edit()
            .putInt("daily_steps", dailySteps)
            .putInt("last_total_steps", totalSteps)
            .apply()
        Log.d(TAG, "Steps saved: dailySteps=$dailySteps, totalSteps=$totalSteps")
    }

    /**
     * Generiert einen String-Schlüssel für den aktuellen Tag im Format "YYYY-MM-DD".
     *
     * @return Der Tagesschlüssel als String
     */
    private fun getCurrentDayKey(): String {
        val calendar = Calendar.getInstance()
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH) + 1 // Monate beginnen bei 0
        val day = calendar.get(Calendar.DAY_OF_MONTH)
        return "$year-$month-$day"
    }

    /**
     * Überprüft, ob das Gerät einen Schrittzähler-Sensor hat.
     *
     * @return true wenn der Sensor verfügbar ist, sonst false
     */
    override fun hasStepSensor(): Boolean {
        return stepSensor != null
    }

    /**
     * Startet die Überwachung der Schritte.
     *
     * @param listener Ein Callback, der bei Änderungen der Schrittanzahl aufgerufen wird
     * @return true wenn die Überwachung erfolgreich gestartet wurde, sonst false
     */
    override fun startCounting(listener: OnStepCountListener): Boolean {
        if (!hasStepSensor()) {
            Log.e(TAG, "No step counter sensor available")
            return false
        }

        this.stepCountListener = listener

        sensorManager.registerListener(
            this,
            stepSensor,
            SensorManager.SENSOR_DELAY_NORMAL
        )

        isActive = true
        stepCountListener?.onStepCountChanged(dailySteps)

        Log.d(TAG, "Step counting started, current daily steps: $dailySteps")
        return true
    }

    /**
     * Stoppt die Überwachung der Schritte.
     */
    override fun stopCounting() {
        if (isActive) {
            sensorManager.unregisterListener(this)
            isActive = false
            Log.d(TAG, "Step counting stopped")
        }
    }

    /**
     * Gibt die aktuelle Anzahl der Schritte des Tages zurück.
     *
     * @return Die Anzahl der Schritte für den aktuellen Tag
     */
    override fun getCurrentStepCount(): Int {
        return dailySteps
    }

    /**
     * Setzt den Schrittzähler für den aktuellen Tag zurück.
     */
    override fun resetSteps() {
        dailySteps = 0
        saveCurrentSteps(lastTotalSteps)
        Log.d(TAG, "Daily step counter reset")

        stepCountListener?.onStepCountChanged(dailySteps)
    }

    /**
     * Prüft, ob die Schrittzählung aktiv ist.
     *
     * @return true wenn die Schrittzählung läuft, sonst false
     */
    override fun isCountingActive(): Boolean {
        return isActive
    }

    /**
     * Wird aufgerufen, wenn sich Sensorwerte ändern.
     * Verarbeitet neue Schrittdaten und aktualisiert die Tageszählung.
     *
     * @param event Das SensorEvent mit den neuen Werten
     */
    override fun onSensorChanged(event: SensorEvent) {
        if (event.sensor.type == Sensor.TYPE_STEP_COUNTER) {
            val currentTotalSteps = event.values[0].toInt()
            Log.d(TAG, "Sensor event: totalSteps=$currentTotalSteps, lastValue=$lastTotalSteps")

            // Initialisierung bei erstem Aufruf oder nach Sensor-Reset
            if (lastTotalSteps == 0) {
                lastTotalSteps = currentTotalSteps
                Log.d(TAG, "First sensor value or reset detected: $currentTotalSteps")
                saveCurrentSteps(currentTotalSteps)
                stepCountListener?.onStepCountChanged(dailySteps)
                return
            }

            // Berechne die neuen Schritte seit der letzten Messung
            if (currentTotalSteps >= lastTotalSteps) {
                val newSteps = currentTotalSteps - lastTotalSteps
                if (newSteps > 0) {
                    dailySteps += newSteps
                    lastTotalSteps = currentTotalSteps

                    saveCurrentSteps(currentTotalSteps)

                    // Speichere nur die neu hinzugekommenen Schritte in der Datenbank
                    stepManager.saveSteps(newSteps)

                    stepCountListener?.onStepCountChanged(dailySteps)
                    Log.d(TAG, "New steps: +$newSteps, daily total: $dailySteps")
                }
            } else if (currentTotalSteps < lastTotalSteps) {
                // Der Sensor wurde zurückgesetzt (z.B. durch Neustart des Geräts)
                Log.d(TAG, "Sensor reset detected: $currentTotalSteps < $lastTotalSteps")
                lastTotalSteps = currentTotalSteps
                saveCurrentSteps(currentTotalSteps)
                stepCountListener?.onStepCountChanged(dailySteps)
            }
        }
    }

    /**
     * Wird aufgerufen, wenn sich die Genauigkeit des Sensors ändert.
     *
     * @param sensor Der Sensor, dessen Genauigkeit sich geändert hat
     * @param accuracy Die neue Genauigkeit des Sensors
     */
    override fun onAccuracyChanged(sensor: Sensor, accuracy: Int) {
        Log.d(TAG, "Sensor accuracy changed: $accuracy")
    }
}