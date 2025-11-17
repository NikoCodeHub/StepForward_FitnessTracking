package com.tracking.stepforward.domain.repository

import com.tracking.stepforward.domain.model.DailyActivity
import kotlinx.coroutines.flow.Flow

/**
 * Repository-Interface für tägliche Aktivitätsdaten.
 * Definiert den Vertrag für Datenzugriff unabhängig von der Implementierung.
 */
interface ActivityRepository {

    /**
     * Speichert eine neue Aktivität.
     *
     * @param activity Die zu speichernde Aktivität
     * @return Die ID der gespeicherten Aktivität
     */
    suspend fun saveActivity(activity: DailyActivity): Long

    /**
     * Ruft alle Aktivitäten ab.
     *
     * @return Flow mit allen Aktivitäten
     */
    fun getAllActivities(): Flow<List<DailyActivity>>

    /**
     * Ruft Aktivitäten für einen Zeitraum ab.
     *
     * @param startTime Unix-Timestamp Beginn
     * @param endTime Unix-Timestamp Ende
     * @return Flow mit Aktivitäten im Zeitraum
     */
    fun getActivitiesForPeriod(startTime: Long, endTime: Long): Flow<List<DailyActivity>>

    /**
     * Berechnet Gesamtschritte für einen Zeitraum.
     *
     * @param startTime Unix-Timestamp Beginn
     * @param endTime Unix-Timestamp Ende
     * @return Anzahl der Schritte
     */
    suspend fun getTotalStepsForPeriod(startTime: Long, endTime: Long): Int

    /**
     * Berechnet Gesamtdistanz für einen Zeitraum.
     *
     * @param startTime Unix-Timestamp Beginn
     * @param endTime Unix-Timestamp Ende
     * @return Distanz in Kilometern
     */
    suspend fun getTotalDistanceForPeriod(startTime: Long, endTime: Long): Float

    /**
     * Berechnet Gesamtkalorien für einen Zeitraum.
     *
     * @param startTime Unix-Timestamp Beginn
     * @param endTime Unix-Timestamp Ende
     * @return Verbrannte Kalorien
     */
    suspend fun getTotalCaloriesForPeriod(startTime: Long, endTime: Long): Float

    /**
     * Lädt Schritt-Daten zum Server hoch.
     *
     * @param name Benutzername
     * @param steps Schrittanzahl
     * @return Pair mit Erfolgsstatus und Nachricht
     */
    suspend fun uploadSteps(name: String, steps: Int): Result<String>
}
