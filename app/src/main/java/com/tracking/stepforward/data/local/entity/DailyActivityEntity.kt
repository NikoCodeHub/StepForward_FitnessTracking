package com.tracking.stepforward.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Room Entity für die Speicherung von täglichen Aktivitätsdaten.
 * Repräsentiert einen einzelnen Datensatz mit Schritten und den daraus berechneten Werten
 * für Kalorien und Distanz zu einem bestimmten Zeitpunkt.
 *
 * @param id Eindeutige ID des Datensatzes (wird automatisch generiert)
 * @param timestamp Unix-Zeitstempel der Messung in Millisekunden
 * @param steps Anzahl der gemessenen Schritte
 * @param calories Verbrannte Kalorien (berechnet basierend auf Schritten)
 * @param distance Zurückgelegte Distanz in Kilometern (berechnet aus Schritten)
 */
@Entity(tableName = "daily_activities")
data class DailyActivityEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val timestamp: Long,
    val steps: Int,
    val calories: Float,
    val distance: Float
)
