package com.example.stepforward_snapshot_10.controller

/**
 * Interface für die Schrittzähler-Controller-Funktionalität.
 * Definiert die Methoden zur Verwaltung der Schrittzählung.
 */
interface IDailyActivityController {

    /**
     * Schnittstelle für Callbacks bei Schrittzähler-Änderungen
     */
    interface OnStepCountListener {
        fun onStepCountChanged(steps: Int)
    }

    /**
     * Überprüft, ob das Gerät einen Schrittzähler-Sensor hat
     * @return true wenn der Sensor verfügbar ist, sonst false
     */
    fun hasStepSensor(): Boolean

    /**
     * Startet die Überwachung der Schritte
     * @param listener Ein Callback, der bei Änderungen der Schrittanzahl aufgerufen wird
     * @return true wenn die Überwachung erfolgreich gestartet wurde, sonst false
     */
    fun startCounting(listener: DailyActivityController.OnStepCountListener): Boolean

    /**
     * Stoppt die Überwachung der Schritte
     */
    fun stopCounting()

    /**
     * Gibt die aktuelle Anzahl der Schritte des Tages zurück
     * @return Die Anzahl der Schritte für den aktuellen Tag
     */
    fun getCurrentStepCount(): Int

    /**
     * Setzt den Schrittzähler für den aktuellen Tag zurück
     */
    fun resetSteps()

    /**
     * Prüft, ob die Schrittzählung aktiv ist
     * @return true wenn die Schrittzählung läuft, sonst false
     */
    fun isCountingActive(): Boolean
}