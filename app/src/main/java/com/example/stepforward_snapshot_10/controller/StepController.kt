package com.example.stepforward_snapshot_10.controller

import android.content.Context
import android.content.SharedPreferences
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.util.Log
import com.example.stepforward_snapshot_10.service.IStepManager
import com.example.stepforward_snapshot_10.service.StepManager
import java.util.Calendar

/**
 * Controller-Klasse zur Verwaltung der Schrittzählung.
 * Verwendet die Android-Sensor-API, um Schritte zu erfassen und zu zählen.
 * Zählt die Schritte des aktuellen Tages.
 */
class StepController(
private val context: Context,
private val stepManager: IStepManager
) : SensorEventListener, IStepController  {

    // SensorManager für den Zugriff auf die Hardware-Sensoren
    private val sensorManager: SensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager

    // Der Schrittzähler-Sensor
    private val stepSensor: Sensor? = sensorManager.getDefaultSensor(Sensor.TYPE_STEP_COUNTER)

    // Listener für Schrittzähler-Updates
    private var stepCountListener: OnStepCountListener? = null

    // SharedPreferences zum Speichern der Schrittwerte
    private val preferences: SharedPreferences = context.getSharedPreferences("step_prefs", Context.MODE_PRIVATE)

    // Speichert die aktuelle Anzahl der Schritte des Tages
    private var dailySteps = 0

    // Speichert den letzten gespeicherten Gesamtschrittwert
    private var lastTotalSteps = 0

    // Flag für aktiven Status
    private var isActive = false

    // Tag für Logging
    private val TAG = "StepController"

    // Schnittstelle für Callbacks bei Schrittzähler-Änderungen
    interface OnStepCountListener {
        fun onStepCountChanged(steps: Int)
    }

    init {
        // Lade den gespeicherten Schrittwert und das Datum
        loadSavedSteps()
        Log.d(TAG, "StepController initialisiert mit $dailySteps Tagesschritten")
    }

    /**
     * Lädt die gespeicherten Schrittdaten und überprüft, ob ein neuer Tag begonnen hat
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
            Log.d(TAG, "Neuer Tag erkannt: $today, Schritte zurückgesetzt")
        } else {
            // Lade die Schritte des aktuellen Tages
            dailySteps = preferences.getInt("daily_steps", 0)
        }

        // Lade den letzten gespeicherten Gesamtschrittwert
        lastTotalSteps = preferences.getInt("last_total_steps", 0)

        Log.d(TAG, "Geladene Tagesschritte: $dailySteps, Letzter Gesamtwert: $lastTotalSteps")
    }

    /**
     * Speichert die aktuellen Schrittwerte
     */
    private fun saveCurrentSteps(totalSteps: Int) {
        preferences.edit()
            .putInt("daily_steps", dailySteps)
            .putInt("last_total_steps", totalSteps)
            .apply()
        Log.d(TAG, "Schritte gespeichert: Tagesschritte=$dailySteps, Gesamtschritte=$totalSteps")
    }

    /**
     * Generiert einen String-Schlüssel für den aktuellen Tag im Format "YYYY-MM-DD"
     */
    private fun getCurrentDayKey(): String {
        val calendar = Calendar.getInstance()
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH) + 1 // Monate beginnen bei 0
        val day = calendar.get(Calendar.DAY_OF_MONTH)
        return "$year-$month-$day"
    }

    /**
     * Überprüft, ob das Gerät einen Schrittzähler-Sensor hat
     * @return true wenn der Sensor verfügbar ist, sonst false
     */
    override fun hasStepSensor(): Boolean {
        return stepSensor != null
    }

    /**
     * Startet die Überwachung der Schritte
     * @param listener Ein Callback, der bei Änderungen der Schrittanzahl aufgerufen wird
     * @return true wenn die Überwachung erfolgreich gestartet wurde, sonst false
     */
    override fun startCounting(listener: OnStepCountListener): Boolean {
        if (!hasStepSensor()) {
            Log.e(TAG, "Kein Schrittzähler-Sensor verfügbar")
            return false
        }

        this.stepCountListener = listener

        // Sensor registrieren mit normaler Verzögerung
        sensorManager.registerListener(
            this,
            stepSensor,
            SensorManager.SENSOR_DELAY_NORMAL
        )

        isActive = true

        // Sofort den aktuellen Wert senden
        stepCountListener?.onStepCountChanged(dailySteps)

        Log.d(TAG, "Schrittzählung gestartet, aktuelle Tagesschritte: $dailySteps")
        return true
    }

    /**
     * Stoppt die Überwachung der Schritte
     */
    override fun stopCounting() {
        if (isActive) {
            sensorManager.unregisterListener(this)
            isActive = false
            Log.d(TAG, "Schrittzählung gestoppt")
        }
    }

    /**
     * Gibt die aktuelle Anzahl der Schritte des Tages zurück
     * @return Die Anzahl der Schritte für den aktuellen Tag
     */
    override fun getCurrentStepCount(): Int {
        return dailySteps
    }

    /**
     * Setzt den Schrittzähler für den aktuellen Tag zurück
     */
    override fun resetSteps() {
        dailySteps = 0
        saveCurrentSteps(lastTotalSteps)
        Log.d(TAG, "Schrittzähler für den Tag zurückgesetzt")

        // Listener über Änderung informieren
        stepCountListener?.onStepCountChanged(dailySteps)
    }

    /**
     * Prüft, ob die Schrittzählung aktiv ist
     * @return true wenn die Schrittzählung läuft, sonst false
     */
    override fun isCountingActive(): Boolean {
        return isActive
    }

    // SensorEventListener-Implementierung
    override fun onSensorChanged(event: SensorEvent) {
        if (event.sensor.type == Sensor.TYPE_STEP_COUNTER) {
            val currentTotalSteps = event.values[0].toInt()
            Log.d(TAG, "Sensor-Event: Gesamtschritte=$currentTotalSteps, Letzter Wert=$lastTotalSteps")

            // Wenn dies das erste Mal ist oder das Gerät neu gestartet wurde
            if (lastTotalSteps == 0) {
                lastTotalSteps = currentTotalSteps
                Log.d(TAG, "Erster Sensorwert oder Reset erkannt: $currentTotalSteps")
                saveCurrentSteps(currentTotalSteps)
                // Aktuellen Tageswert beibehalten
                stepCountListener?.onStepCountChanged(dailySteps)
                return
            }

            // Berechne die neuen Schritte seit der letzten Messung
            if (currentTotalSteps >= lastTotalSteps) {
                val newSteps = currentTotalSteps - lastTotalSteps
                if (newSteps > 0) {
                    dailySteps += newSteps
                    lastTotalSteps = currentTotalSteps

                    // Speichere die aktuellen Werte
                    saveCurrentSteps(currentTotalSteps)

                    // NEU: Speichere die neuen Schritte auch in der Datenbank
                    // Nur die neu hinzugekommenen Schritte werden gespeichert
                    stepManager.saveSteps(newSteps)

                    // Listener benachrichtigen
                    stepCountListener?.onStepCountChanged(dailySteps)
                    Log.d(TAG, "Neue Schritte: +$newSteps, Tagesgesamtschritte: $dailySteps")
                }
            } else if (currentTotalSteps < lastTotalSteps) {
                // Der Sensor wurde zurückgesetzt (z.B. durch Neustart des Geräts)
                Log.d(TAG, "Sensor zurückgesetzt erkannt: $currentTotalSteps < $lastTotalSteps")
                lastTotalSteps = currentTotalSteps
                saveCurrentSteps(currentTotalSteps)
                // Aktuellen Tageswert beibehalten
                stepCountListener?.onStepCountChanged(dailySteps)
            }
        }
    }

    override fun onAccuracyChanged(sensor: Sensor, accuracy: Int) {
        // Hier könnten wir auf Genauigkeitsänderungen reagieren
        Log.d(TAG, "Sensorgenauigkeit geändert: $accuracy")
    }
}