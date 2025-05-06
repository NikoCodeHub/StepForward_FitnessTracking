package com.example.stepforward_snapshot_10.ui.history

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.stepforward_snapshot_10.R
import com.example.stepforward_snapshot_10.service.StepManager
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.Locale

class HistoryFragment : Fragment() {

    private lateinit var todayStepsTextView: TextView
    private lateinit var weekStepsTextView: TextView
    private lateinit var yearStepsTextView: TextView
    private lateinit var allTimeStepsTextView: TextView

    private lateinit var todayChartView: HistoryChartView
    private lateinit var weekChartView: HistoryChartView
    private lateinit var yearChartView: HistoryChartView
    private lateinit var allTimeChartView: HistoryChartView

    private lateinit var stepManager: StepManager

    private val TAG = "HistoryFragment"

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val root = inflater.inflate(R.layout.fragment_history, container, false)

        // UI-Elemente initialisieren
        todayStepsTextView = root.findViewById(R.id.today_steps_value)
        weekStepsTextView = root.findViewById(R.id.week_steps_value)
        yearStepsTextView = root.findViewById(R.id.year_steps_value)
        allTimeStepsTextView = root.findViewById(R.id.all_time_steps_value)

        todayChartView = root.findViewById(R.id.today_chart)
        weekChartView = root.findViewById(R.id.week_chart)
        yearChartView = root.findViewById(R.id.year_chart)
        allTimeChartView = root.findViewById(R.id.all_time_chart)

        // StepManager für Datenbankzugriff initialisieren
        stepManager = StepManager(requireContext())

        return root
    }

    override fun onResume() {
        super.onResume()
        Log.d(TAG, "onResume aufgerufen")

        // Daten laden
        loadHistoryData()
    }

    private fun loadHistoryData() {
        Log.d(TAG, "Lade Verlaufsdaten...")

        // Schrittdaten für heute aus der Datenbank laden
        stepManager.getTodayStepData().observe(viewLifecycleOwner) { stepDataList ->
            val todaySteps = stepDataList.sumOf { it.steps }
            todayStepsTextView.text = formatLargeNumber(todaySteps)
            Log.d(TAG, "Heute Schritte: $todaySteps")

            // Stundendaten für das Tagesdiagramm vorbereiten
            val hourlyData = getHourlyStepData(stepDataList)
            todayChartView.setChartData(hourlyData)
        }

        // Schrittdaten für die aktuelle Woche laden
        loadWeekData()

        // Schrittdaten für das aktuelle Jahr laden
        loadYearData()

        // Gesamtschritte (alle Zeit) laden
        loadAllTimeData()
    }

    private fun loadWeekData() {
        lifecycleScope.launch {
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
                val weekSteps = stepManager.getTotalStepsForPeriod(startOfWeek, endOfWeek)
                weekStepsTextView.text = formatLargeNumber(weekSteps)
                Log.d(TAG, "Woche Schritte: $weekSteps")

                // Tägliche Daten für das Wochendiagramm sammeln
                val dailyData = getDailyStepDataForWeek(startOfWeek)
                weekChartView.setChartData(dailyData)
            } catch (e: Exception) {
                Log.e(TAG, "Fehler beim Laden der Wochendaten", e)
            }
        }
    }

    private fun loadYearData() {
        lifecycleScope.launch {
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
                val yearSteps = stepManager.getTotalStepsForPeriod(startOfYear, endOfYear)
                yearStepsTextView.text = formatLargeNumber(yearSteps)
                Log.d(TAG, "Jahr Schritte: $yearSteps")

                // Monatliche Daten für das Jahresdiagramm sammeln
                val monthlyData = getMonthlyStepData(startOfYear)
                yearChartView.setChartData(monthlyData)
            } catch (e: Exception) {
                Log.e(TAG, "Fehler beim Laden der Jahresdaten", e)
            }
        }
    }

    private fun loadAllTimeData() {
        lifecycleScope.launch {
            try {
                // Für alle Zeit nehmen wir einen sehr alten Startzeitpunkt
                val startTime = 0L // 1970-01-01
                val endTime = System.currentTimeMillis()

                // Gesamtschritte abfragen
                val allTimeSteps = stepManager.getTotalStepsForPeriod(startTime, endTime)
                allTimeStepsTextView.text = formatLargeNumber(allTimeSteps)
                Log.d(TAG, "Gesamtschritte: $allTimeSteps")

                // Jahresbasierte Daten für die Gesamtzeitanzeige
                val yearlyData = getYearlyStepData()
                allTimeChartView.setChartData(yearlyData)
            } catch (e: Exception) {
                Log.e(TAG, "Fehler beim Laden der Gesamtdaten", e)
            }
        }
    }

    // Stundendaten für den aktuellen Tag sammeln
    private fun getHourlyStepData(stepDataList: List<com.example.stepforward_snapshot_10.data.StepData>): IntArray {
        val hourlySteps = IntArray(24) { 0 }

        for (stepData in stepDataList) {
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

            val steps = stepManager.getTotalStepsForPeriod(dayStart, dayEnd)
            dailySteps[i] = steps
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

            val steps = stepManager.getTotalStepsForPeriod(monthStart, monthEnd)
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

            val steps = stepManager.getTotalStepsForPeriod(yearStart, yearEnd)
            yearlySteps[i] = steps
        }

        return yearlySteps
    }

    // Große Zahlen formatieren (z.B. 1,234,567)
    private fun formatLargeNumber(number: Int): String {
        return String.format(Locale.getDefault(), "%,d", number)
    }
}