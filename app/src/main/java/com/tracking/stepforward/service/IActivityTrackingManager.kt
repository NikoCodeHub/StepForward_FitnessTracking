package com.tracking.stepforward.service

import androidx.lifecycle.LiveData
import com.tracking.stepforward.data.dailyActivity.DailyActivityRecord

/**
 * Interface für Activity-Tracking Manager zur Verwaltung täglicher Aktivitätsdaten.
 * Definiert Operationen für Schritt-Tracking, Zeitraumabfragen und berechnete Metriken.
 * Ermöglicht lose Kopplung und Testbarkeit durch Abstraktion der Service-Schicht.
 */
interface IActivityTrackingManager {

    /**
     * Speichert Schrittdaten mit automatisch berechneten Kalorien und Distanzwerten.
     *
     * @param steps Anzahl der Schritte (muss > 0 sein)
     * @param timestamp Zeitstempel in Millisekunden, Standard: aktuelle Zeit
     */
    fun saveSteps(steps: Int, timestamp: Long = System.currentTimeMillis())

    /**
     * Lädt alle Aktivitätsdaten für den aktuellen Tag als LiveData.
     *
     * @return LiveData mit Liste der DailyActivityRecord-Objekte für heute
     */
    fun getTodayStepData(): LiveData<List<DailyActivityRecord>>

    /**
     * Berechnet die Gesamtschrittzahl für einen bestimmten Zeitraum.
     *
     * @param startTime Beginn des Zeitraums in Millisekunden
     * @param endTime Ende des Zeitraums in Millisekunden
     * @return Gesamtanzahl der Schritte, 0 falls keine Daten vorhanden
     */
    suspend fun getTotalStepsForPeriod(startTime: Long, endTime: Long): Int

    /**
     * Berechnet die Gesamtdistanz für einen bestimmten Zeitraum.
     *
     * @param startTime Beginn des Zeitraums in Millisekunden
     * @param endTime Ende des Zeitraums in Millisekunden
     * @return Gesamtdistanz in Kilometern, 0.0 falls keine Daten vorhanden
     */
    suspend fun getTotalDistanceForPeriod(startTime: Long, endTime: Long): Float

    /**
     * Berechnet den Gesamtkalorienverbrauch für einen bestimmten Zeitraum.
     *
     * @param startTime Beginn des Zeitraums in Millisekunden
     * @param endTime Ende des Zeitraums in Millisekunden
     * @return Gesamtkalorienverbrauch, 0.0 falls keine Daten vorhanden
     */
    suspend fun getTotalCaloriesForPeriod(startTime: Long, endTime: Long): Float
}