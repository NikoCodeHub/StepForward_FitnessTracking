package com.tracking.stepforward.service

import android.content.Context
import android.util.Log
import androidx.lifecycle.LiveData
import com.tracking.stepforward.data.dailyActivity.DailyActivityRecord
import com.tracking.stepforward.data.dailyActivity.DailyActivityDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.Calendar

/**
 * Manager-Klasse für die Verwaltung täglicher Aktivitätsdaten.
 * Fungiert als Service-Schicht zwischen UI und Datenschicht mit automatischen Berechnungen
 * für Kalorien und Distanz basierend auf Schrittzahlen.
 *
 * @param context Android-Kontext für Datenbankinitialisierung
 */
open class ActivityTrackingManager(private val context: Context) : IActivityTrackingManager {

    private val database = DailyActivityDatabase.getDatabase(context)
    private val stepDao = database.stepDao()
    private val coroutineScope = CoroutineScope(Dispatchers.IO)

    private val TAG = "StepManager"

    /**
     * Speichert Schrittdaten mit automatisch berechneten Kalorien und Distanzwerten.
     * Berechnet Kalorien mit Faktor 0.04 pro Schritt und Distanz mit 0.75m pro Schritt.
     *
     * @param steps Anzahl der Schritte (muss > 0 sein)
     * @param timestamp Zeitstempel in Millisekunden (wird derzeit nicht verwendet)
     */
    override fun saveSteps(steps: Int, timestamp: Long) {
        if (steps <= 0) return

        // Standardformeln für Kalorien- und Distanzberechnung
        val calories = steps * 0.04f
        val distance = steps * 0.75f / 1000f  // Umrechnung in Kilometer

        val dailyActivityRecord = DailyActivityRecord(
            timestamp = System.currentTimeMillis(),
            steps = steps,
            calories = calories,
            distance = distance
        )

        coroutineScope.launch {
            try {
                val id = stepDao.insertStepData(dailyActivityRecord)
                Log.d(TAG, "Schritte in DB gespeichert: $steps, ID: $id")
            } catch (e: Exception) {
                Log.e(TAG, "Fehler beim Speichern der Schritte", e)
            }
        }
    }

    /**
     * Lädt alle Aktivitätsdaten für den aktuellen Tag als LiveData.
     * Zeitraum umfasst 00:00:00 bis 23:59:59 des aktuellen Tages.
     *
     * @return LiveData mit Liste der DailyActivityRecord-Objekte für heute
     */
    override fun getTodayStepData(): LiveData<List<DailyActivityRecord>> {
        val calendar = Calendar.getInstance()

        // Berechnung der Tagesgrenzen für präzise Zeitraumabfrage
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        val startOfDay = calendar.timeInMillis

        calendar.set(Calendar.HOUR_OF_DAY, 23)
        calendar.set(Calendar.MINUTE, 59)
        calendar.set(Calendar.SECOND, 59)
        val endOfDay = calendar.timeInMillis

        return stepDao.getStepDataForDay(startOfDay, endOfDay)
    }

    /**
     * Berechnet die Gesamtschrittzahl für einen bestimmten Zeitraum.
     *
     * @param startTime Beginn des Zeitraums in Millisekunden
     * @param endTime Ende des Zeitraums in Millisekunden
     * @return Gesamtanzahl der Schritte, 0 falls keine Daten vorhanden
     */
    override suspend fun getTotalStepsForPeriod(startTime: Long, endTime: Long): Int {
        return stepDao.getTotalStepsForPeriod(startTime, endTime) ?: 0
    }

    /**
     * Berechnet die Gesamtdistanz für einen bestimmten Zeitraum.
     *
     * @param startTime Beginn des Zeitraums in Millisekunden
     * @param endTime Ende des Zeitraums in Millisekunden
     * @return Gesamtdistanz in Kilometern, 0.0 falls keine Daten vorhanden
     */
    override suspend fun getTotalDistanceForPeriod(startTime: Long, endTime: Long): Float {
        return stepDao.getTotalDistanceForPeriod(startTime, endTime) ?: 0f
    }

    /**
     * Berechnet den Gesamtkalorienverbrauch für einen bestimmten Zeitraum.
     *
     * @param startTime Beginn des Zeitraums in Millisekunden
     * @param endTime Ende des Zeitraums in Millisekunden
     * @return Gesamtkalorienverbrauch, 0.0 falls keine Daten vorhanden
     */
    override suspend fun getTotalCaloriesForPeriod(startTime: Long, endTime: Long): Float {
        return stepDao.getTotalCaloriesForPeriod(startTime, endTime) ?: 0f
    }
}