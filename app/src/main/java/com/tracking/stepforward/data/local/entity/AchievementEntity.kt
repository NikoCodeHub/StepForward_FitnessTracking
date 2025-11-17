package com.tracking.stepforward.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Room Entity für Fitness-Achievements und Meilensteine.
 * Repräsentiert einen Achievement mit allen notwendigen Informationen für
 * Freischaltbedingungen, Darstellung und Status-Tracking.
 *
 * @param id Eindeutige ID des Achievements
 * @param title Titel des Achievements (z.B. "First Steps", "Marathon Walker")
 * @param description Beschreibung des Achievements
 * @param requiredSteps Anzahl der Schritte für Freischaltung
 * @param iconResId Android Resource-ID für das Achievement-Icon
 * @param level Level-System des Achievements (höhere Zahlen = schwieriger)
 * @param isUnlocked Status ob das Achievement freigeschaltet wurde
 * @param unlockedDate Unix-Zeitstempel wann freigeschaltet (null wenn gesperrt)
 */
@Entity(tableName = "achievements")
data class AchievementEntity(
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
