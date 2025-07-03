package com.example.stepforward_snapshot_10.ui.history

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.stepforward_snapshot_10.data.dailyActivity.DailyActivityRecord
import com.example.stepforward_snapshot_10.service.ActivityTrackingManager
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.Locale

class HistoryViewModel(application: Application) : AndroidViewModel(application) {

    private val activityTrackingManager = ActivityTrackingManager(application.applicationContext)

    private val TAG = "HistoryViewModel"

    // LiveData für UI-Updates
    private val _todaySteps = MutableLiveData<String>()
    val todaySteps: LiveData<String> = _todaySteps

    private val _todayHourlyData = MutableLiveData<IntArray>()
    val todayHourlyData: LiveData<IntArray> = _todayHourlyData

    private val _weekSteps = MutableLiveData<String>()
    val weekSteps: LiveData<String> = _weekSteps

    private val _weekDailyData = MutableLiveData<IntArray>()
    val weekDailyData: LiveData<IntArray> = _weekDailyData

    // Neue LiveData für Monat
    private val _monthSteps = MutableLiveData<String>()
    val monthSteps: LiveData<String> = _monthSteps

    private val _monthDailyData = MutableLiveData<IntArray>()
    val monthDailyData: LiveData<IntArray> = _monthDailyData

    private val _yearSteps = MutableLiveData<String>()
    val yearSteps: LiveData<String> = _yearSteps

    private val _yearMonthlyData = MutableLiveData<IntArray>()
    val yearMonthlyData: LiveData<IntArray> = _yearMonthlyData

    private val _allTimeSteps = MutableLiveData<String>()
    val allTimeSteps: LiveData<String> = _allTimeSteps

    private val _allTimeYearlyData = MutableLiveData<IntArray>()
    val allTimeYearlyData: LiveData<IntArray> = _allTimeYearlyData

    private val _errorMessage = MutableLiveData<String>()
    val errorMessage: LiveData<String> = _errorMessage

    /**
     * Lädt alle Verlaufsdaten
     */
    fun loadHistoryData() {
        Log.d(TAG, "Lade Verlaufsdaten...")

        // Schrittdaten für heute aus der Datenbank laden
        loadTodayData()

        // Schrittdaten für die aktuelle Woche laden
        loadWeekData()

        // Schrittdaten für den aktuellen Monat laden
        loadMonthData()

        // Schrittdaten für das aktuelle Jahr laden
        loadYearData()

        // Gesamtschritte (alle Zeit) laden
        loadAllTimeData()
    }

    /**
     * Lädt die Tagesdaten
     */
    private fun loadTodayData() {
        activityTrackingManager.getTodayStepData().observeForever { stepDataList ->
            val todaySteps = stepDataList.sumOf { it.steps }
            _todaySteps.value = formatLargeNumber(todaySteps)
            Log.d(TAG, "Heute Schritte: $todaySteps")

            // Stundendaten für das Tagesdiagramm vorbereiten
            _todayHourlyData.value = getHourlyStepData(stepDataList)
        }
    }

    /**
     * Lädt die Wochendaten
     */
    private fun loadWeekData() {
        viewModelScope.launch {
            try {
                val calendar = Calendar.getInstance()

                // Startzeit für Montag dieser Woche berechnen
                calendar.set(Calendar.DAY_OF_WEEK, calendar.firstDayOfWeek)
                calendar.set(Calendar.HOUR_OF_DAY, 0)
                calendar.set(Calendar.MINUTE, 0)
                calendar.set(Calendar.SECOND, 0)
                calendar.set(Calendar.MILLISECOND, 0)
                val startOfWeek = calendar.timeInMillis

                // Endzeit für Sonntag dieser Woche berechnen
                calendar.add(Calendar.DAY_OF_WEEK, 6)
                calendar.set(Calendar.HOUR_OF_DAY, 23)
                calendar.set(Calendar.MINUTE, 59)
                calendar.set(Calendar.SECOND, 59)
                val endOfWeek = calendar.timeInMillis

                // Schritte für diese Woche abfragen
                val weekSteps = activityTrackingManager.getTotalStepsForPeriod(startOfWeek, endOfWeek)
                _weekSteps.postValue(formatLargeNumber(weekSteps))
                Log.d(TAG, "Woche Schritte: $weekSteps")

                // Tägliche Daten für das Wochendiagramm sammeln
                val dailyData = getDailyStepDataForWeek(startOfWeek)
                _weekDailyData.postValue(dailyData)
            } catch (e: Exception) {
                Log.e(TAG, "Fehler beim Laden der Wochendaten", e)
                _errorMessage.postValue("Fehler beim Laden der Wochendaten")
            }
        }
    }

    /**
     * Lädt die Monatsdaten
     */
    private fun loadMonthData() {
        viewModelScope.launch {
            try {
                val calendar = Calendar.getInstance()

                // Startzeit für 1. Tag dieses Monats berechnen
                calendar.set(Calendar.DAY_OF_MONTH, 1)
                calendar.set(Calendar.HOUR_OF_DAY, 0)
                calendar.set(Calendar.MINUTE, 0)
                calendar.set(Calendar.SECOND, 0)
                calendar.set(Calendar.MILLISECOND, 0)
                val startOfMonth = calendar.timeInMillis

                // Endzeit für letzten Tag dieses Monats berechnen
                val lastDay = calendar.getActualMaximum(Calendar.DAY_OF_MONTH)
                calendar.set(Calendar.DAY_OF_MONTH, lastDay)
                calendar.set(Calendar.HOUR_OF_DAY, 23)
                calendar.set(Calendar.MINUTE, 59)
                calendar.set(Calendar.SECOND, 59)
                val endOfMonth = calendar.timeInMillis

                // Schritte für diesen Monat abfragen
                val monthSteps = activityTrackingManager.getTotalStepsForPeriod(startOfMonth, endOfMonth)
                _monthSteps.postValue(formatLargeNumber(monthSteps))
                Log.d(TAG, "Monat Schritte: $monthSteps")

                // Tägliche Daten für das Monatsdiagramm sammeln
                val dailyData = getDailyStepDataForMonth(startOfMonth, lastDay)
                _monthDailyData.postValue(dailyData)
            } catch (e: Exception) {
                Log.e(TAG, "Fehler beim Laden der Monatsdaten", e)
                _errorMessage.postValue("Fehler beim Laden der Monatsdaten")
            }
        }
    }

    /**
     * Lädt die Jahresdaten
     */
    private fun loadYearData() {
        viewModelScope.launch {
            try {
                val calendar = Calendar.getInstance()

                // Startzeit für 1. Januar dieses Jahres berechnen
                calendar.set(Calendar.DAY_OF_YEAR, 1)
                calendar.set(Calendar.HOUR_OF_DAY, 0)
                calendar.set(Calendar.MINUTE, 0)
                calendar.set(Calendar.SECOND, 0)
                calendar.set(Calendar.MILLISECOND, 0)
                val startOfYear = calendar.timeInMillis

                // Endzeit für 31. Dezember dieses Jahres berechnen
                calendar.set(Calendar.MONTH, Calendar.DECEMBER)
                calendar.set(Calendar.DAY_OF_MONTH, 31)
                calendar.set(Calendar.HOUR_OF_DAY, 23)
                calendar.set(Calendar.MINUTE, 59)
                calendar.set(Calendar.SECOND, 59)
                val endOfYear = calendar.timeInMillis

                // Schritte für dieses Jahr abfragen
                val yearSteps = activityTrackingManager.getTotalStepsForPeriod(startOfYear, endOfYear)
                _yearSteps.postValue(formatLargeNumber(yearSteps))
                Log.d(TAG, "Jahr Schritte: $yearSteps")

                // Monatliche Daten für das Jahresdiagramm sammeln
                val monthlyData = getMonthlyStepData(startOfYear)
                _yearMonthlyData.postValue(monthlyData)
            } catch (e: Exception) {
                Log.e(TAG, "Fehler beim Laden der Jahresdaten", e)
                _errorMessage.postValue("Fehler beim Laden der Jahresdaten")
            }
        }
    }

    /**
     * Lädt die Gesamtdaten
     */
    private fun loadAllTimeData() {
        viewModelScope.launch {
            try {
                // Für alle Zeit nehmen wir einen sehr alten Startzeitpunkt
                val startTime = 0L // 1970-01-01
                val endTime = System.currentTimeMillis()

                // Gesamtschritte abfragen
                val allTimeSteps = activityTrackingManager.getTotalStepsForPeriod(startTime, endTime)
                _allTimeSteps.postValue(formatLargeNumber(allTimeSteps))
                Log.d(TAG, "Gesamtschritte: $allTimeSteps")

                // Jahresbasierte Daten für die Gesamtzeitanzeige
                val yearlyData = getYearlyStepData()
                _allTimeYearlyData.postValue(yearlyData)
            } catch (e: Exception) {
                Log.e(TAG, "Fehler beim Laden der Gesamtdaten", e)
                _errorMessage.postValue("Fehler beim Laden der Gesamtdaten")
            }
        }
    }

    // Stundendaten für den aktuellen Tag sammeln
    private fun getHourlyStepData(dailyActivityRecordList: List<DailyActivityRecord>): IntArray {
        val hourlySteps = IntArray(24) { 0 }

        for (stepData in dailyActivityRecordList) {
            val calendar = Calendar.getInstance().apply {
                timeInMillis = stepData.timestamp
            }
            val hour = calendar.get(Calendar.HOUR_OF_DAY)
            hourlySteps[hour] += stepData.steps
        }

        return hourlySteps
    }

    // Tägliche Daten für die aktuelle Woche sammeln
    private suspend fun getDailyStepDataForWeek(startOfWeek: Long): IntArray {
        val dailySteps = IntArray(7) { 0 }
        val calendar = Calendar.getInstance()

        for (i in 0 until 7) {
            calendar.timeInMillis = startOfWeek
            calendar.add(Calendar.DAY_OF_WEEK, i)

            val dayStart = calendar.timeInMillis
            calendar.set(Calendar.HOUR_OF_DAY, 23)
            calendar.set(Calendar.MINUTE, 59)
            calendar.set(Calendar.SECOND, 59)
            val dayEnd = calendar.timeInMillis

            val steps = activityTrackingManager.getTotalStepsForPeriod(dayStart, dayEnd)
            dailySteps[i] = steps
        }

        return dailySteps
    }

    // Tägliche Daten für den aktuellen Monat sammeln
    private suspend fun getDailyStepDataForMonth(startOfMonth: Long, daysInMonth: Int): IntArray {
        val dailySteps = IntArray(daysInMonth) { 0 }
        val calendar = Calendar.getInstance()

        for (day in 0 until daysInMonth) {
            calendar.timeInMillis = startOfMonth
            calendar.add(Calendar.DAY_OF_MONTH, day)

            val dayStart = calendar.timeInMillis
            calendar.set(Calendar.HOUR_OF_DAY, 23)
            calendar.set(Calendar.MINUTE, 59)
            calendar.set(Calendar.SECOND, 59)
            val dayEnd = calendar.timeInMillis

            val steps = activityTrackingManager.getTotalStepsForPeriod(dayStart, dayEnd)
            dailySteps[day] = steps
        }

        return dailySteps
    }

    // Monatliche Daten für das aktuelle Jahr sammeln
    private suspend fun getMonthlyStepData(startOfYear: Long): IntArray {
        val monthlySteps = IntArray(12) { 0 }
        val calendar = Calendar.getInstance()

        for (month in 0 until 12) {
            calendar.timeInMillis = startOfYear
            calendar.set(Calendar.MONTH, month)
            val monthStart = calendar.timeInMillis

            // Letzter Tag des Monats
            val lastDay = calendar.getActualMaximum(Calendar.DAY_OF_MONTH)
            calendar.set(Calendar.DAY_OF_MONTH, lastDay)
            calendar.set(Calendar.HOUR_OF_DAY, 23)
            calendar.set(Calendar.MINUTE, 59)
            calendar.set(Calendar.SECOND, 59)
            val monthEnd = calendar.timeInMillis

            val steps = activityTrackingManager.getTotalStepsForPeriod(monthStart, monthEnd)
            monthlySteps[month] = steps
        }

        return monthlySteps
    }

    // Jährliche Daten für die Gesamtanzeige sammeln (letzte 5 Jahre)
    private suspend fun getYearlyStepData(): IntArray {
        val yearlySteps = IntArray(5) { 0 }
        val calendar = Calendar.getInstance()
        val currentYear = calendar.get(Calendar.YEAR)

        for (i in 0 until 5) {
            val year = currentYear - 4 + i

            calendar.set(Calendar.YEAR, year)
            calendar.set(Calendar.MONTH, Calendar.JANUARY)
            calendar.set(Calendar.DAY_OF_MONTH, 1)
            calendar.set(Calendar.HOUR_OF_DAY, 0)
            calendar.set(Calendar.MINUTE, 0)
            calendar.set(Calendar.SECOND, 0)
            val yearStart = calendar.timeInMillis

            calendar.set(Calendar.MONTH, Calendar.DECEMBER)
            calendar.set(Calendar.DAY_OF_MONTH, 31)
            calendar.set(Calendar.HOUR_OF_DAY, 23)
            calendar.set(Calendar.MINUTE, 59)
            calendar.set(Calendar.SECOND, 59)
            val yearEnd = calendar.timeInMillis

            val steps = activityTrackingManager.getTotalStepsForPeriod(yearStart, yearEnd)
            yearlySteps[i] = steps
        }

        return yearlySteps
    }


    private fun formatLargeNumber(number: Int): String {
        return String.format(Locale.getDefault(), "%,d", number)
    }
}