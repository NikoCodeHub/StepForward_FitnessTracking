package com.tracking.stepforward.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.tracking.stepforward.data.local.entity.DailyActivityEntity
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object für die Verwaltung von täglichen Aktivitätsdaten.
 * Nutzt Kotlin Flow für reaktive Datenströme anstatt LiveData.
 * Bietet grundlegende CRUD-Operationen und Aggregationsfunktionen.
 */
@Dao
interface DailyActivityDao {

    /**
     * Fügt einen neuen Aktivitätsdatensatz ein.
     *
     * @param activity Der einzufügende Aktivitätsdatensatz
     * @return Die ID des eingefügten Datensatzes
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertActivity(activity: DailyActivityEntity): Long

    /**
     * Fügt mehrere Aktivitätsdatensätze ein.
     *
     * @param activities Liste der einzufügenden Datensätze
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertActivities(activities: List<DailyActivityEntity>)

    /**
     * Ruft alle Aktivitätsdaten sortiert nach Zeitstempel ab (neueste zuerst).
     *
     * @return Flow mit der Liste aller Aktivitätsdatensätze
     */
    @Query("SELECT * FROM daily_activities ORDER BY timestamp DESC")
    fun getAllActivities(): Flow<List<DailyActivityEntity>>

    /**
     * Ruft Aktivitätsdaten für einen bestimmten Zeitraum ab.
     *
     * @param startTime Unix-Timestamp für den Beginn
     * @param endTime Unix-Timestamp für das Ende
     * @return Flow mit den Aktivitätsdaten des Zeitraums
     */
    @Query("SELECT * FROM daily_activities WHERE timestamp >= :startTime AND timestamp <= :endTime ORDER BY timestamp ASC")
    fun getActivitiesForPeriod(startTime: Long, endTime: Long): Flow<List<DailyActivityEntity>>

    /**
     * Berechnet die Gesamtanzahl der Schritte für einen Zeitraum.
     *
     * @param startTime Unix-Timestamp für den Beginn
     * @param endTime Unix-Timestamp für das Ende
     * @return Die Summe aller Schritte (0 falls keine Daten)
     */
    @Query("SELECT COALESCE(SUM(steps), 0) FROM daily_activities WHERE timestamp >= :startTime AND timestamp <= :endTime")
    suspend fun getTotalStepsForPeriod(startTime: Long, endTime: Long): Int

    /**
     * Berechnet die Gesamtdistanz für einen Zeitraum.
     *
     * @param startTime Unix-Timestamp für den Beginn
     * @param endTime Unix-Timestamp für das Ende
     * @return Die Summe aller Distanzen (0.0 falls keine Daten)
     */
    @Query("SELECT COALESCE(SUM(distance), 0.0) FROM daily_activities WHERE timestamp >= :startTime AND timestamp <= :endTime")
    suspend fun getTotalDistanceForPeriod(startTime: Long, endTime: Long): Float

    /**
     * Berechnet die Gesamtkalorien für einen Zeitraum.
     *
     * @param startTime Unix-Timestamp für den Beginn
     * @param endTime Unix-Timestamp für das Ende
     * @return Die Summe aller Kalorien (0.0 falls keine Daten)
     */
    @Query("SELECT COALESCE(SUM(calories), 0.0) FROM daily_activities WHERE timestamp >= :startTime AND timestamp <= :endTime")
    suspend fun getTotalCaloriesForPeriod(startTime: Long, endTime: Long): Float

    /**
     * Löscht alle Aktivitätsdaten.
     * Vorsicht: Diese Operation ist nicht rückgängig zu machen!
     */
    @Query("DELETE FROM daily_activities")
    suspend fun deleteAllActivities()

    /**
     * Löscht Aktivitätsdaten älter als ein bestimmtes Datum.
     *
     * @param timestamp Unix-Timestamp - alle Daten davor werden gelöscht
     */
    @Query("DELETE FROM daily_activities WHERE timestamp < :timestamp")
    suspend fun deleteActivitiesOlderThan(timestamp: Long)
}
