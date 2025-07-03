package com.example.stepforward_snapshot_10.data.userProfile

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "health_details")
data class UserFitnessProfile(
    @PrimaryKey val id: Int = 1,
    val firstName: String,
    val lastName: String,
    val age: Int,
    val weight: Double,
    val height: Double,
    val bloodType: String
)
