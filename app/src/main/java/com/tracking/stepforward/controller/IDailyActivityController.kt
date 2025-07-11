package com.tracking.stepforward.controller

/**
 * Interface für die Schrittzähler-Controller-Funktionalität.
 * Definiert die Methoden zur Verwaltung der täglichen Schrittzählung
 * und stellt eine einheitliche API für verschiedene Implementierungen bereit.
 */
interface IDailyActivityController {

    /**
     * Callback-Interface für Benachrichtigungen bei Änderungen der Schrittanzahl.
     * Implementierende Klassen erhalten Updates über neue Schrittzählerwerte.
     */
    interface OnStepCountListener {
        /**
         * Wird aufgerufen, wenn sich die Anzahl der Schritte geändert hat.
         *
         * @param steps Die aktuelle Anzahl der Schritte des Tages
         */
        fun onStepCountChanged(steps: Int)
    }

    /**
     * Überprüft, ob das Gerät einen Schrittzähler-Sensor hat.
     *
     * @return true wenn der Sensor verfügbar ist, sonst false
     */
    fun hasStepSensor(): Boolean

    /**
     * Startet die Überwachung der Schritte.
     * Registriert einen Listener für Hardware-Sensor-Events und beginnt
     * mit der automatischen Zählung der Schritte.
     *
     * @param listener Ein Callback, der bei Änderungen der Schrittanzahl aufgerufen wird
     * @return true wenn die Überwachung erfolgreich gestartet wurde, sonst false
     */
    fun startCounting(listener: DailyActivityController.OnStepCountListener): Boolean

    /**
     * Stoppt die Überwachung der Schritte.
     * Deregistriert alle Sensor-Listener und beendet die automatische Zählung.
     */
    fun stopCounting()

    /**
     * Gibt die aktuelle Anzahl der Schritte des Tages zurück.
     *
     * @return Die Anzahl der Schritte für den aktuellen Tag
     */
    fun getCurrentStepCount(): Int

    /**
     * Setzt den Schrittzähler für den aktuellen Tag zurück.
     * Die Zählung beginnt wieder bei null, ohne die Hardware-Sensordaten zu beeinflussen.
     */
    fun resetSteps()

    /**
     * Prüft, ob die Schrittzählung aktiv ist.
     *
     * @return true wenn die Schrittzählung läuft, sonst false
     */
    fun isCountingActive(): Boolean
}