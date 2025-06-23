package com.example.stepforward_snapshot_10.data.healthData

import androidx.lifecycle.LiveData
import androidx.room.*

@Dao
interface HealthDetailsDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(details: HealthDetails)

    @Query("SELECT * FROM health_details WHERE id = 1")
    fun getDetails(): LiveData<HealthDetails?>

    @Query("DELETE FROM health_details")
    suspend fun deleteAll()
}
