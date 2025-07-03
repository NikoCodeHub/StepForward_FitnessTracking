package com.example.stepforward_snapshot_10.service

import android.content.Context
import android.util.Log
import androidx.lifecycle.LiveData
import com.example.stepforward_snapshot_10.data.dailyActivity.DailyActivityRecord
import com.example.stepforward_snapshot_10.data.dailyActivity.DailyActivityDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.Calendar

/**
 * Manager-Klasse, die als Schnittstelle zwischen Controller und Datenbank fungiert.
 * Verantwortlich für die Speicherung und Abfrage der Schrittdaten.
 */
class ActivityTrackingManager(private val context: Context) : IActivityTrackingManager {

    private val database = DailyActivityDatabase.getDatabase(context)
    private val stepDao = database.stepDao()
    private val coroutineScope = CoroutineScope(Dispatchers.IO)

    private val TAG = "StepManager"

    /**
     * Speichert die Schrittdaten in der Datenbank
     * @param steps Die Anzahl der Schritte
     * @param timestamp Der Zeitstempel (in Millisekunden), standardmäßig die aktuelle Zeit
     */
    override fun saveSteps(steps: Int, timestamp: Long) {
        if (steps <= 0) return

        // Kalorien- und Distanzberechnungen (können je nach App-Anforderungen angepasst werden)
        val calories = steps * 0.04f
        val distance = steps * 0.75f / 1000f  // km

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
     * Ruft die Schrittdaten für den aktuellen Tag ab
     * @return LiveData mit Liste der StepData für heute
     */
    override fun getTodayStepData(): LiveData<List<DailyActivityRecord>> {
        val calendar = Calendar.getInstance()

        // Beginn des Tages (00:00:00)
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        val startOfDay = calendar.timeInMillis

        // Ende des Tages (23:59:59)
        calendar.set(Calendar.HOUR_OF_DAY, 23)
        calendar.set(Calendar.MINUTE, 59)
        calendar.set(Calendar.SECOND, 59)
        val endOfDay = calendar.timeInMillis

        return stepDao.getStepDataForDay(startOfDay, endOfDay)
    }

    /**
     * Ruft die Gesamtschrittzahl für einen Zeitraum ab
     * @param startTime Beginn des Zeitraums in Millisekunden
     * @param endTime Ende des Zeitraums in Millisekunden
     * @return Gesamtanzahl der Schritte oder 0
     */
    override suspend fun getTotalStepsForPeriod(startTime: Long, endTime: Long): Int {
        return stepDao.getTotalStepsForPeriod(startTime, endTime) ?: 0
    }

    /**
     * Ruft die Gesamtdistanz für einen Zeitraum ab
     * @param startTime Beginn des Zeitraums in Millisekunden
     * @param endTime Ende des Zeitraums in Millisekunden
     * @return Gesamtdistanz in km oder 0
     */
    override suspend fun getTotalDistanceForPeriod(startTime: Long, endTime: Long): Float {
        return stepDao.getTotalDistanceForPeriod(startTime, endTime) ?: 0f
    }

    /**
     * Ruft den Gesamtkalorienverbrauch für einen Zeitraum ab
     * @param startTime Beginn des Zeitraums in Millisekunden
     * @param endTime Ende des Zeitraums in Millisekunden
     * @return Gesamtkalorienverbrauch oder 0
     */
    override suspend fun getTotalCaloriesForPeriod(startTime: Long, endTime: Long): Float {
        return stepDao.getTotalCaloriesForPeriod(startTime, endTime) ?: 0f
    }
}