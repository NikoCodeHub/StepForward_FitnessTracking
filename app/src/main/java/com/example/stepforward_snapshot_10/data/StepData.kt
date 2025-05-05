package com.example.stepforward_snapshot_10.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.ColumnInfo

/**
 * Entity-Klasse für die Schrittdaten in der Room-Datenbank.
 * Speichert Informationen zu Schritten, Zeitpunkt, Distanz und Kalorien.
 */
@Entity(tableName = "step_data")
data class StepData(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    @ColumnInfo(name = "steps")
    val steps: Int,

    @ColumnInfo(name = "timestamp")
    val timestamp: Long,

    @ColumnInfo(name = "distance")
    val distance: Float = 0f,

    @ColumnInfo(name = "calories")
    val calories: Float = 0f,

    @ColumnInfo(name = "duration")
    val duration: Long = 0
)