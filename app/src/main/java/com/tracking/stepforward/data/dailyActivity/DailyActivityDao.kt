package com.tracking.stepforward.data.dailyActivity

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

/**
 * Data Access Object für die Verwaltung von täglichen Aktivitätsdaten.
 * Bietet grundlegende CRUD-Operationen und Aggregationsfunktionen für Schritte,
 * Distanz und Kalorien über verschiedene Zeiträume.
 */
@Dao
interface DailyActivityDao {

    /**
     * Fügt einen neuen Aktivitätsdatensatz in die Datenbank ein.
     *
     * @param dailyActivityRecord Der einzufügende Aktivitätsdatensatz
     * @return Die ID des eingefügten Datensatzes
     */
    @Insert
    suspend fun insertStepData(dailyActivityRecord: DailyActivityRecord): Long

    /**
     * Ruft alle Schrittdaten sortiert nach Zeitstempel (neueste zuerst) ab.
     *
     * @return LiveData mit der Liste aller Aktivitätsdatensätze
     */
    @Query("SELECT * FROM step_data ORDER BY timestamp DESC")
    fun getAllStepData(): LiveData<List<DailyActivityRecord>>

    /**
     * Ruft alle Schrittdaten für einen bestimmten Tag ab.
     * Zeitraum wird durch Start- und End-Timestamp definiert.
     *
     * @param startOfDay Unix-Timestamp für den Tagesbeginn (00:00:00)
     * @param endOfDay Unix-Timestamp für das Tagesende (23:59:59)
     * @return LiveData mit den Aktivitätsdaten des angegebenen Tages
     */
    @Query("SELECT * FROM step_data WHERE timestamp >= :startOfDay AND timestamp < :endOfDay")
    fun getStepDataForDay(startOfDay: Long, endOfDay: Long): LiveData<List<DailyActivityRecord>>

    /**
     * Berechnet die Gesamtanzahl der Schritte für einen bestimmten Zeitraum.
     *
     * @param startTime Unix-Timestamp für den Beginn des Zeitraums
     * @param endTime Unix-Timestamp für das Ende des Zeitraums
     * @return Die Summe aller Schritte im angegebenen Zeitraum oder null falls keine Daten
     */
    @Query("SELECT SUM(steps) FROM step_data WHERE timestamp >= :startTime AND timestamp <= :endTime")
    suspend fun getTotalStepsForPeriod(startTime: Long, endTime: Long): Int?

    /**
     * Berechnet die Gesamtdistanz für einen bestimmten Zeitraum.
     *
     * @param startTime Unix-Timestamp für den Beginn des Zeitraums
     * @param endTime Unix-Timestamp für das Ende des Zeitraums
     * @return Die Summe aller Distanzen im angegebenen Zeitraum oder null falls keine Daten
     */
    @Query("SELECT SUM(distance) FROM step_data WHERE timestamp >= :startTime AND timestamp <= :endTime")
    suspend fun getTotalDistanceForPeriod(startTime: Long, endTime: Long): Float?

    /**
     * Berechnet die Gesamtkalorien für einen bestimmten Zeitraum.
     *
     * @param startTime Unix-Timestamp für den Beginn des Zeitraums
     * @param endTime Unix-Timestamp für das Ende des Zeitraums
     * @return Die Summe aller Kalorien im angegebenen Zeitraum oder null falls keine Daten
     */
    @Query("SELECT SUM(calories) FROM step_data WHERE timestamp >= :startTime AND timestamp <= :endTime")
    suspend fun getTotalCaloriesForPeriod(startTime: Long, endTime: Long): Float?
}