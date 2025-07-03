package com.example.stepforward_snapshot_10.data.userProfile

import androidx.lifecycle.LiveData
import androidx.room.*

@Dao
interface UserFitnessProfileDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(details: UserFitnessProfile)

    @Query("SELECT * FROM health_details WHERE id = 1")
    fun getDetails(): LiveData<UserFitnessProfile?>

    @Query("DELETE FROM health_details")
    suspend fun deleteAll()
}
