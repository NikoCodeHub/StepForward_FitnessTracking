package com.tracking.stepforward.data.dailyActivity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Entity-Klasse für die Speicherung von täglichen Aktivitätsdaten in der Room-Datenbank.
 * Repräsentiert einen einzelnen Datensatz mit Schritten und den daraus berechneten Werten
 * für Kalorien und Distanz zu einem bestimmten Zeitpunkt.
 *
 * @param id Eindeutige ID des Datensatzes (wird automatisch generiert)
 * @param timestamp Unix-Zeitstempel der Messung in Millisekunden
 * @param steps Anzahl der gemessenen Schritte
 * @param calories Verbrannte Kalorien (berechnet basierend auf Schritten und Benutzerdaten)
 * @param distance Zurückgelegte Distanz in Kilometern (berechnet aus Schritten und Schrittlänge)
 */
@Entity(tableName = "step_data")
data class DailyActivityRecord(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    val timestamp: Long,
    val steps: Int,
    val calories: Float,
    val distance: Float
)