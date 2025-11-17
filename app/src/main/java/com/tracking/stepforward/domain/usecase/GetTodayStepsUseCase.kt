package com.tracking.stepforward.domain.usecase

import com.tracking.stepforward.domain.repository.ActivityRepository
import java.util.Calendar
import javax.inject.Inject

/**
 * Use Case zum Abrufen der heutigen Gesamtschritte.
 * Kapselt die Business-Logik für die Berechnung des heutigen Zeitraums.
 */
class GetTodayStepsUseCase @Inject constructor(
    private val activityRepository: ActivityRepository
) {
    /**
     * Führt den Use Case aus und gibt die heutigen Gesamtschritte zurück.
     *
     * @return Anzahl der heutigen Schritte
     */
    suspend operator fun invoke(): Int {
        val (startOfDay, endOfDay) = getTodayTimeRange()
        return activityRepository.getTotalStepsForPeriod(startOfDay, endOfDay)
    }

    private fun getTodayTimeRange(): Pair<Long, Long> {
        val calendar = Calendar.getInstance()

        // Start of day (00:00:00)
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        val startOfDay = calendar.timeInMillis

        // End of day (23:59:59.999)
        calendar.set(Calendar.HOUR_OF_DAY, 23)
        calendar.set(Calendar.MINUTE, 59)
        calendar.set(Calendar.SECOND, 59)
        calendar.set(Calendar.MILLISECOND, 999)
        val endOfDay = calendar.timeInMillis

        return Pair(startOfDay, endOfDay)
    }
}
