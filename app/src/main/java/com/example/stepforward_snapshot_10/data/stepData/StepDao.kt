package com.example.stepforward_snapshot_10.data.stepData

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

/**
 * Data Access Object für die Step-Datenbank.
 * Enthält nur die grundlegenden Anfragen, die wirklich benötigt werden.
 */
@Dao
interface StepDao {
    @Insert
    suspend fun insertStepData(stepData: StepData): Long

    @Query("SELECT * FROM step_data ORDER BY timestamp DESC")
    fun getAllStepData(): LiveData<List<StepData>>

    @Query("SELECT * FROM step_data WHERE timestamp >= :startOfDay AND timestamp < :endOfDay")
    fun getStepDataForDay(startOfDay: Long, endOfDay: Long): LiveData<List<StepData>>

    @Query("SELECT SUM(steps) FROM step_data WHERE timestamp >= :startTime AND timestamp <= :endTime")
    suspend fun getTotalStepsForPeriod(startTime: Long, endTime: Long): Int?

    @Query("SELECT SUM(distance) FROM step_data WHERE timestamp >= :startTime AND timestamp <= :endTime")
    suspend fun getTotalDistanceForPeriod(startTime: Long, endTime: Long): Float?

    @Query("SELECT SUM(calories) FROM step_data WHERE timestamp >= :startTime AND timestamp <= :endTime")
    suspend fun getTotalCaloriesForPeriod(startTime: Long, endTime: Long): Float?
}