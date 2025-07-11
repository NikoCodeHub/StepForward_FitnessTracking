package com.tracking.stepforward.ui.history

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.tracking.stepforward.data.dailyActivity.DailyActivityRecord
import com.tracking.stepforward.service.ActivityTrackingManager
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.Locale

/**
 * ViewModel für historische Schrittdaten-Verwaltung und Chart-Datenaufbereitung.
 * Lädt und aggregiert Schrittdaten für verschiedene Zeiträume (Tag, Woche, Monat, Jahr, Gesamt)
 * und bereitet diese für UI-Darstellung und Chart-Visualisierung auf.
 *
 * @param application Application-Kontext für ActivityTrackingManager-Initialisierung
 */
class HistoryViewModel(application: Application) : AndroidViewModel(application) {

    private val activityTrackingManager = ActivityTrackingManager(application.applicationContext)

    private val TAG = "HistoryViewModel"

    // LiveData für formatierte Schrittanzahl-Strings
    private val _todaySteps = MutableLiveData<String>()
    val todaySteps: LiveData<String> = _todaySteps

    private val _todayHourlyData = MutableLiveData<IntArray>()
    val todayHourlyData: LiveData<IntArray> = _todayHourlyData

    private val _weekSteps = MutableLiveData<String>()
    val weekSteps: LiveData<String> = _weekSteps

    private val _weekDailyData = MutableLiveData<IntArray>()
    val weekDailyData: LiveData<IntArray> = _weekDailyData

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
     * Lädt alle Verlaufsdaten für sämtliche Zeiträume.
     * Startet parallele Datenladung für Tag, Woche, Monat, Jahr und Gesamtzeit.
     */
    fun loadHistoryData() {
        Log.d(TAG, "Lade Verlaufsdaten...")

        loadTodayData()
        loadWeekData()
        loadMonthData()
        loadYearData()
        loadAllTimeData()
    }

    /**
     * Lädt heutige Schrittdaten und bereitet stündliche Chart-Daten auf.
     * Verwendet LiveData-Observer für automatische UI-Updates bei Datenänderungen.
     */
    private fun loadTodayData() {
        activityTrackingManager.getTodayStepData().observeForever { stepDataList ->
            val todaySteps = stepDataList.sumOf { it.steps }
            _todaySteps.value = formatLargeNumber(todaySteps)
            Log.d(TAG, "Heute Schritte: $todaySteps")

            _todayHourlyData.value = getHourlyStepData(stepDataList)
        }
    }

    /**
     * Lädt wöchentliche Schrittdaten basierend auf Kalenderwochen-Berechnung.
     * Berechnet Wochenstart (Montag) und Wochenende (Sonntag) für präzise Zeitraum-Abfragen.
     */
    private fun loadWeekData() {
        viewModelScope.launch {
            try {
                val calendar = Calendar.getInstance()

                // Wochenstart (Montag) berechnen
                calendar.set(Calendar.DAY_OF_WEEK, calendar.firstDayOfWeek)
                calendar.set(Calendar.HOUR_OF_DAY, 0)
                calendar.set(Calendar.MINUTE, 0)
                calendar.set(Calendar.SECOND, 0)
                calendar.set(Calendar.MILLISECOND, 0)
                val startOfWeek = calendar.timeInMillis

                // Wochenende (Sonntag) berechnen
                calendar.add(Calendar.DAY_OF_WEEK, 6)
                calendar.set(Calendar.HOUR_OF_DAY, 23)
                calendar.set(Calendar.MINUTE, 59)
                calendar.set(Calendar.SECOND, 59)
                val endOfWeek = calendar.timeInMillis

                val weekSteps = activityTrackingManager.getTotalStepsForPeriod(startOfWeek, endOfWeek)
                _weekSteps.postValue(formatLargeNumber(weekSteps))
                Log.d(TAG, "Woche Schritte: $weekSteps")

                val dailyData = getDailyStepDataForWeek(startOfWeek)
                _weekDailyData.postValue(dailyData)
            } catch (e: Exception) {
                Log.e(TAG, "Fehler beim Laden der Wochendaten", e)
                _errorMessage.postValue("Fehler beim Laden der Wochendaten")
            }
        }
    }

    /**
     * Lädt monatliche Schrittdaten für den aktuellen Kalendermonat.
     * Berücksichtigt variable Monatslängen durch dynamische Berechnung des letzten Tages.
     */
    private fun loadMonthData() {
        viewModelScope.launch {
            try {
                val calendar = Calendar.getInstance()

                // Monatsstart (1. Tag) berechnen
                calendar.set(Calendar.DAY_OF_MONTH, 1)
                calendar.set(Calendar.HOUR_OF_DAY, 0)
                calendar.set(Calendar.MINUTE, 0)
                calendar.set(Calendar.SECOND, 0)
                calendar.set(Calendar.MILLISECOND, 0)
                val startOfMonth = calendar.timeInMillis

                // Monatsende (letzter Tag) berechnen
                val lastDay = calendar.getActualMaximum(Calendar.DAY_OF_MONTH)
                calendar.set(Calendar.DAY_OF_MONTH, lastDay)
                calendar.set(Calendar.HOUR_OF_DAY, 23)
                calendar.set(Calendar.MINUTE, 59)
                calendar.set(Calendar.SECOND, 59)
                val endOfMonth = calendar.timeInMillis

                val monthSteps = activityTrackingManager.getTotalStepsForPeriod(startOfMonth, endOfMonth)
                _monthSteps.postValue(formatLargeNumber(monthSteps))
                Log.d(TAG, "Monat Schritte: $monthSteps")

                val dailyData = getDailyStepDataForMonth(startOfMonth, lastDay)
                _monthDailyData.postValue(dailyData)
            } catch (e: Exception) {
                Log.e(TAG, "Fehler beim Laden der Monatsdaten", e)
                _errorMessage.postValue("Fehler beim Laden der Monatsdaten")
            }
        }
    }

    /**
     * Lädt jährliche Schrittdaten für das aktuelle Kalenderjahr.
     * Berechnet Jahresstart (1. Januar) und Jahresende (31. Dezember) für Volljahresdaten.
     */
    private fun loadYearData() {
        viewModelScope.launch {
            try {
                val calendar = Calendar.getInstance()

                // Jahresstart (1. Januar) berechnen
                calendar.set(Calendar.DAY_OF_YEAR, 1)
                calendar.set(Calendar.HOUR_OF_DAY, 0)
                calendar.set(Calendar.MINUTE, 0)
                calendar.set(Calendar.SECOND, 0)
                calendar.set(Calendar.MILLISECOND, 0)
                val startOfYear = calendar.timeInMillis

                // Jahresende (31. Dezember) berechnen
                calendar.set(Calendar.MONTH, Calendar.DECEMBER)
                calendar.set(Calendar.DAY_OF_MONTH, 31)
                calendar.set(Calendar.HOUR_OF_DAY, 23)
                calendar.set(Calendar.MINUTE, 59)
                calendar.set(Calendar.SECOND, 59)
                val endOfYear = calendar.timeInMillis

                val yearSteps = activityTrackingManager.getTotalStepsForPeriod(startOfYear, endOfYear)
                _yearSteps.postValue(formatLargeNumber(yearSteps))
                Log.d(TAG, "Jahr Schritte: $yearSteps")

                val monthlyData = getMonthlyStepData(startOfYear)
                _yearMonthlyData.postValue(monthlyData)
            } catch (e: Exception) {
                Log.e(TAG, "Fehler beim Laden der Jahresdaten", e)
                _errorMessage.postValue("Fehler beim Laden der Jahresdaten")
            }
        }
    }

    /**
     * Lädt Gesamtschrittdaten über alle verfügbaren Zeiträume.
     * Verwendet Unix-Epoch (1970) als Startpunkt für vollständige Datenerfassung.
     */
    private fun loadAllTimeData() {
        viewModelScope.launch {
            try {
                val startTime = 0L // Unix-Epoch (1970-01-01)
                val endTime = System.currentTimeMillis()

                val allTimeSteps = activityTrackingManager.getTotalStepsForPeriod(startTime, endTime)
                _allTimeSteps.postValue(formatLargeNumber(allTimeSteps))
                Log.d(TAG, "Gesamtschritte: $allTimeSteps")

                val yearlyData = getYearlyStepData()
                _allTimeYearlyData.postValue(yearlyData)
            } catch (e: Exception) {
                Log.e(TAG, "Fehler beim Laden der Gesamtdaten", e)
                _errorMessage.postValue("Fehler beim Laden der Gesamtdaten")
            }
        }
    }

    /**
     * Aggregiert Schrittdaten zu stündlichen Werten für Tages-Charts.
     * Erstellt 24-Element-Array mit Schritten pro Stunde des aktuellen Tages.
     *
     * @param dailyActivityRecordList Liste der DailyActivityRecord-Objekte für heute
     * @return IntArray mit 24 Elementen (Schritte pro Stunde)
     */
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

    /**
     * Sammelt tägliche Schrittdaten für eine Woche (7 Tage).
     * Iteriert durch jeden Wochentag und aggregiert Schritte für Chart-Darstellung.
     *
     * @param startOfWeek Zeitstempel des Wochenbeginns (Montag)
     * @return IntArray mit 7 Elementen (Schritte pro Wochentag)
     */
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

    /**
     * Sammelt tägliche Schrittdaten für einen Monat (variable Anzahl Tage).
     * Berücksichtigt unterschiedliche Monatslängen (28-31 Tage).
     *
     * @param startOfMonth Zeitstempel des Monatsbeginns
     * @param daysInMonth Anzahl der Tage im aktuellen Monat
     * @return IntArray mit daysInMonth Elementen (Schritte pro Tag)
     */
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

    /**
     * Sammelt monatliche Schrittdaten für ein Jahr (12 Monate).
     * Berechnet Monatsanfang und -ende für jeden Monat des aktuellen Jahres.
     *
     * @param startOfYear Zeitstempel des Jahresbeginns
     * @return IntArray mit 12 Elementen (Schritte pro Monat)
     */
    private suspend fun getMonthlyStepData(startOfYear: Long): IntArray {
        val monthlySteps = IntArray(12) { 0 }
        val calendar = Calendar.getInstance()

        for (month in 0 until 12) {
            calendar.timeInMillis = startOfYear
            calendar.set(Calendar.MONTH, month)
            val monthStart = calendar.timeInMillis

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

    /**
     * Sammelt jährliche Schrittdaten für die letzten 5 Jahre.
     * Erstellt Langzeit-Trend-Daten für All-Time-Charts.
     *
     * @return IntArray mit 5 Elementen (Schritte pro Jahr der letzten 5 Jahre)
     */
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

    /**
     * Formatiert große Zahlen mit Tausender-Trennzeichen für bessere Lesbarkeit.
     *
     * @param number Die zu formatierende Zahl
     * @return Formatierte Zahl als String (z.B. "12,345")
     */
    private fun formatLargeNumber(number: Int): String {
        return String.format(Locale.getDefault(), "%,d", number)
    }
}