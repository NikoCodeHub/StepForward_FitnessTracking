package com.tracking.stepforward.domain.usecase

import com.tracking.stepforward.domain.model.DailyActivity
import com.tracking.stepforward.domain.repository.ActivityRepository
import kotlinx.coroutines.flow.Flow
import java.util.Calendar
import javax.inject.Inject

/**
 * Use Case zum Abrufen von Aktivitäten für verschiedene Zeiträume.
 * Unterstützt Tag, Woche, Monat, Jahr und Gesamtzeitraum.
 */
class GetActivitiesForPeriodUseCase @Inject constructor(
    private val activityRepository: ActivityRepository
) {
    /**
     * Zeitraum-Typen für die Abfrage.
     */
    enum class Period {
        TODAY,
        WEEK,
        MONTH,
        YEAR,
        ALL_TIME
    }

    /**
     * Führt den Use Case aus und gibt Aktivitäten für den Zeitraum zurück.
     *
     * @param period Der gewünschte Zeitraum
     * @return Flow mit den Aktivitäten
     */
    operator fun invoke(period: Period): Flow<List<DailyActivity>> {
        val (startTime, endTime) = getTimeRangeForPeriod(period)
        return activityRepository.getActivitiesForPeriod(startTime, endTime)
    }

    /**
     * Berechnet den Zeitraum basierend auf dem Period-Typ.
     */
    private fun getTimeRangeForPeriod(period: Period): Pair<Long, Long> {
        val calendar = Calendar.getInstance()
        val endTime = calendar.timeInMillis

        val startTime = when (period) {
            Period.TODAY -> {
                calendar.set(Calendar.HOUR_OF_DAY, 0)
                calendar.set(Calendar.MINUTE, 0)
                calendar.set(Calendar.SECOND, 0)
                calendar.set(Calendar.MILLISECOND, 0)
                calendar.timeInMillis
            }
            Period.WEEK -> {
                calendar.add(Calendar.DAY_OF_YEAR, -7)
                calendar.timeInMillis
            }
            Period.MONTH -> {
                calendar.add(Calendar.MONTH, -1)
                calendar.timeInMillis
            }
            Period.YEAR -> {
                calendar.add(Calendar.YEAR, -1)
                calendar.timeInMillis
            }
            Period.ALL_TIME -> 0L
        }

        return Pair(startTime, endTime)
    }
}
