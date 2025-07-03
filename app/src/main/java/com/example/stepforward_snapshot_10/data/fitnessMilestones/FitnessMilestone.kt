package com.example.stepforward_snapshot_10.data.fitnessMilestones

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "achievements")
data class FitnessMilestone(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val title: String,
    val description: String,
    val requiredSteps: Int,
    val iconResId: Int,
    val level: Int,
    val isUnlocked: Boolean = false,
    val unlockedDate: Long? = null
)