package com.tracking.stepforward.domain.usecase

import com.tracking.stepforward.domain.model.DailyActivity
import com.tracking.stepforward.domain.repository.ActivityRepository
import javax.inject.Inject

/**
 * Use Case zum Speichern einer neuen Aktivität.
 * Berechnet Kalorien und Distanz basierend auf Schritten.
 */
class SaveActivityUseCase @Inject constructor(
    private val activityRepository: ActivityRepository
) {
    /**
     * Führt den Use Case aus und speichert die Aktivität.
     *
     * @param steps Anzahl der Schritte
     * @param timestamp Unix-Zeitstempel der Aktivität
     * @return Die ID der gespeicherten Aktivität
     */
    suspend operator fun invoke(steps: Int, timestamp: Long = System.currentTimeMillis()): Long {
        val calories = calculateCalories(steps)
        val distance = calculateDistance(steps)

        val activity = DailyActivity(
            timestamp = timestamp,
            steps = steps,
            calories = calories,
            distance = distance
        )

        return activityRepository.saveActivity(activity)
    }

    /**
     * Berechnet Kalorien basierend auf Schritten.
     * Formel: 0.04 Kalorien pro Schritt (Durchschnittswert)
     */
    private fun calculateCalories(steps: Int): Float {
        return steps * 0.04f
    }

    /**
     * Berechnet Distanz basierend auf Schritten.
     * Formel: 0.75 Meter pro Schritt (Durchschnittliche Schrittlänge)
     * Ergebnis in Kilometern
     */
    private fun calculateDistance(steps: Int): Float {
        return (steps * 0.75f) / 1000f
    }
}
