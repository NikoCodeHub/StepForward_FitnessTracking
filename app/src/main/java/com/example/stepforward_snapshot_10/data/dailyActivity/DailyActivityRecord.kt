package com.example.stepforward_snapshot_10.data.dailyActivity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Entity-Klasse für die Schrittdaten in der Room-Datenbank.
 */
@Entity(tableName = "step_data")
data class DailyActivityRecord(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    // Zeitstempel der Messung (in Millisekunden)
    val timestamp: Long,

    // Anzahl der Schritte
    val steps: Int,

    // Verbrannte Kalorien (berechnet aus Schritten)
    val calories: Float,

    // Zurückgelegte Distanz in Kilometern (berechnet aus Schritten)
    val distance: Float
)