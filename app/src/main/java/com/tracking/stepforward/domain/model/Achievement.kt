package com.tracking.stepforward.domain.model

/**
 * Domain-Modell für Achievements/Meilensteine.
 * Wird in der Presentation-Schicht verwendet.
 *
 * @param id Eindeutige ID
 * @param title Titel des Achievements
 * @param description Beschreibung
 * @param requiredSteps Erforderliche Schritte für Freischaltung
 * @param iconResId Android Resource-ID für das Icon
 * @param level Level/Schwierigkeit des Achievements
 * @param isUnlocked Status der Freischaltung
 * @param unlockedDate Zeitstempel der Freischaltung (null wenn gesperrt)
 */
data class Achievement(
    val id: Int = 0,
    val title: String,
    val description: String,
    val requiredSteps: Int,
    val iconResId: Int,
    val level: Int,
    val isUnlocked: Boolean = false,
    val unlockedDate: Long? = null
)
