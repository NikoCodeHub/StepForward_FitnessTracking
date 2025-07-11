package com.tracking.stepforward.data.fitnessMilestones

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Entity-Klasse für Fitness-Meilensteine und Erfolge in der Room-Datenbank.
 * Repräsentiert einen Achievement mit allen notwendigen Informationen für
 * Freischaltbedingungen, Darstellung und Status-Tracking.
 *
 * @param id Eindeutige ID des Achievements (wird automatisch generiert)
 * @param title Der Titel des Achievements (z.B. "First Steps", "Marathon Walker")
 * @param description Beschreibung des Achievements für den Benutzer
 * @param requiredSteps Anzahl der Schritte, die für das Freischalten benötigt werden
 * @param iconResId Android Resource-ID für das Achievement-Icon
 * @param level Das Level-System des Achievements (1 = einfach, höhere Zahlen = schwieriger)
 * @param isUnlocked Status ob das Achievement bereits freigeschaltet wurde
 * @param unlockedDate Unix-Zeitstempel in Millisekunden wann das Achievement freigeschaltet wurde (null wenn noch gesperrt)
 */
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