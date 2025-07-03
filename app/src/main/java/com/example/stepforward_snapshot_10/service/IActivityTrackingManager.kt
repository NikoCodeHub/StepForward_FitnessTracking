package com.example.stepforward_snapshot_10.service

import androidx.lifecycle.LiveData
import com.example.stepforward_snapshot_10.data.dailyActivity.DailyActivityRecord

interface IActivityTrackingManager {
    /**
     * Speichert Schrittdaten in der Datenbank
     */
    fun saveSteps(steps: Int, timestamp: Long = System.currentTimeMillis())

    /**
     * Ruft die Schrittdaten für den aktuellen Tag ab
     */
    fun getTodayStepData(): LiveData<List<DailyActivityRecord>>

    /**
     * Ruft die Gesamtschrittzahl für einen Zeitraum ab
     */
    suspend fun getTotalStepsForPeriod(startTime: Long, endTime: Long): Int

    /**
     * Ruft die Gesamtdistanz für einen Zeitraum ab
     */
    suspend fun getTotalDistanceForPeriod(startTime: Long, endTime: Long): Float

    /**
     * Ruft den Gesamtkalorienverbrauch für einen Zeitraum ab
     */
    suspend fun getTotalCaloriesForPeriod(startTime: Long, endTime: Long): Float
}
