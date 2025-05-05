package com.example.stepforward_snapshot_10.controller

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.util.Log

/**
 * Controller-Klasse zur Verwaltung der Schrittzählung.
 * Verwendet die Android-Sensor-API, um Schritte zu erfassen und zu zählen.
 */
class StepController(private val context: Context) : SensorEventListener {

    // SensorManager für den Zugriff auf die Hardware-Sensoren
    private val sensorManager: SensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager

    // Der Schrittzähler-Sensor
    private val stepSensor: Sensor? = sensorManager.getDefaultSensor(Sensor.TYPE_STEP_COUNTER)

    // Listener für Schrittzähler-Updates
    private var stepCountListener: OnStepCountListener? = null

    // Speichert die aktuelle Anzahl der Schritte
    private var totalSteps = 0

    // Speichert den Startwert des Sensors für die aktuelle Session
    private var initialSteps = -1

    // Flag für aktiven Status
    private var isActive = false

    // Schnittstelle für Callbacks bei Schrittzähler-Änderungen
    interface OnStepCountListener {
        fun onStepCountChanged(steps: Int)
    }

    /**
     * Überprüft, ob das Gerät einen Schrittzähler-Sensor hat
     * @return true wenn der Sensor verfügbar ist, sonst false
     */
    fun hasStepSensor(): Boolean {
        return stepSensor != null
    }

    /**
     * Startet die Überwachung der Schritte
     * @param listener Ein Callback, der bei Änderungen der Schrittanzahl aufgerufen wird
     * @return true wenn die Überwachung erfolgreich gestartet wurde, sonst false
     */
    fun startCounting(listener: OnStepCountListener): Boolean {
        if (!hasStepSensor()) {
            Log.e("StepController", "Kein Schrittzähler-Sensor verfügbar")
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
        Log.d("StepController", "Schrittzählung gestartet")
        return true
    }

    /**
     * Stoppt die Überwachung der Schritte
     */
    fun stopCounting() {
        if (isActive) {
            sensorManager.unregisterListener(this)
            isActive = false
            Log.d("StepController", "Schrittzählung gestoppt")
        }
    }

    /**
     * Gibt die aktuelle Anzahl der Schritte zurück
     * @return Die Anzahl der Schritte seit dem Start der Zählung
     */
    fun getCurrentStepCount(): Int {
        return totalSteps
    }

    /**
     * Setzt den Schrittzähler zurück
     */
    fun resetSteps() {
        totalSteps = 0
        initialSteps = -1
        Log.d("StepController", "Schrittzähler zurückgesetzt")
    }

    /**
     * Prüft, ob die Schrittzählung aktiv ist
     * @return true wenn die Schrittzählung läuft, sonst false
     */
    fun isCountingActive(): Boolean {
        return isActive
    }

    // SensorEventListener-Implementierung
    override fun onSensorChanged(event: SensorEvent) {
        if (event.sensor.type == Sensor.TYPE_STEP_COUNTER) {
            val steps = event.values[0].toInt()

            // Wenn wir den ersten Wert erhalten, speichern wir ihn als Initialwert
            if (initialSteps == -1) {
                initialSteps = steps
                totalSteps = 0
            } else {
                // Berechne die seit der Initialisierung gegangenen Schritte
                totalSteps = steps - initialSteps
            }

            // Listener benachrichtigen
            stepCountListener?.onStepCountChanged(totalSteps)
            Log.d("StepController", "Aktuelle Schritte: $totalSteps")
        }
    }

    override fun onAccuracyChanged(sensor: Sensor, accuracy: Int) {
        // Hier könnten wir auf Genauigkeitsänderungen reagieren
    }
}