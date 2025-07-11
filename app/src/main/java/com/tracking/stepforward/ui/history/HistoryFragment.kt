package com.tracking.stepforward.ui.history

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.tracking.stepforward.R

/**
 * Fragment zur Anzeige historischer Schrittdaten und Aktivitätscharts.
 * Präsentiert Schrittstatistiken für verschiedene Zeiträume (Tag, Woche, Monat, Jahr, Gesamt)
 * mit entsprechenden ProgressChart-Visualisierungen für detaillierte Zeitraumanalysen.
 */
class HistoryFragment : Fragment() {

    private lateinit var todayStepsTextView: TextView
    private lateinit var weekStepsTextView: TextView
    private lateinit var monthStepsTextView: TextView
    private lateinit var yearStepsTextView: TextView
    private lateinit var allTimeStepsTextView: TextView

    private lateinit var todayChartView: ProgressChart
    private lateinit var weekChartView: ProgressChart
    private lateinit var monthChartView: ProgressChart
    private lateinit var yearChartView: ProgressChart

    private lateinit var viewModel: HistoryViewModel

    private val TAG = "HistoryFragment"

    /**
     * Erstellt und konfiguriert die Fragment-View mit allen UI-Elementen.
     * Initialisiert TextViews für Schrittanzeigen und ProgressCharts für Visualisierungen.
     *
     * @param inflater LayoutInflater für View-Erstellung
     * @param container Parent ViewGroup oder null
     * @param savedInstanceState Gespeicherter Zustand oder null
     * @return Inflated Fragment-View
     */
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val root = inflater.inflate(R.layout.fragment_history, container, false)

        // TextViews für Schrittanzeigen initialisieren
        todayStepsTextView = root.findViewById(R.id.today_steps_value)
        weekStepsTextView = root.findViewById(R.id.week_steps_value)
        monthStepsTextView = root.findViewById(R.id.month_steps_value)
        yearStepsTextView = root.findViewById(R.id.year_steps_value)
        allTimeStepsTextView = root.findViewById(R.id.all_time_steps_value)

        // ProgressCharts für verschiedene Zeiträume initialisieren
        todayChartView = root.findViewById(R.id.today_chart)
        weekChartView = root.findViewById(R.id.week_chart)
        monthChartView = root.findViewById(R.id.month_chart)
        yearChartView = root.findViewById(R.id.year_chart)

        // Chart-Typen für entsprechende Datenvisualisierung konfigurieren
        todayChartView.setChartType(ProgressChart.ChartType.DAY)
        weekChartView.setChartType(ProgressChart.ChartType.WEEK)
        monthChartView.setChartType(ProgressChart.ChartType.MONTH)
        yearChartView.setChartType(ProgressChart.ChartType.YEAR)

        return root
    }

    /**
     * Initialisiert ViewModel und startet LiveData-Beobachtung nach View-Erstellung.
     *
     * @param view Die erstellte Fragment-View
     * @param savedInstanceState Gespeicherter Zustand oder null
     */
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel = ViewModelProvider(this).get(HistoryViewModel::class.java)
        observeViewModel()
    }

    /**
     * Lädt aktuelle Verlaufsdaten beim Wiederaufnehmen des Fragments.
     * Stellt sicher, dass Daten nach Navigation oder App-Rückkehr aktuell sind.
     */
    override fun onResume() {
        super.onResume()
        Log.d(TAG, "onResume aufgerufen")

        viewModel.loadHistoryData()
    }

    /**
     * Konfiguriert LiveData-Observer für alle Schrittdaten und Chart-Daten.
     * Bindet ViewModel-Daten an entsprechende UI-Elemente und behandelt Fehlermeldungen.
     */
    private fun observeViewModel() {
        // Tägliche Schrittdaten und stündliche Chart-Daten
        viewModel.todaySteps.observe(viewLifecycleOwner) { steps ->
            todayStepsTextView.text = steps
        }

        viewModel.todayHourlyData.observe(viewLifecycleOwner) { hourlyData ->
            todayChartView.setChartData(hourlyData)
        }

        // Wöchentliche Schrittdaten und tägliche Chart-Daten für die Woche
        viewModel.weekSteps.observe(viewLifecycleOwner) { steps ->
            weekStepsTextView.text = steps
        }

        viewModel.weekDailyData.observe(viewLifecycleOwner) { dailyData ->
            weekChartView.setChartData(dailyData)
        }

        // Monatliche Schrittdaten und tägliche Chart-Daten für den Monat
        viewModel.monthSteps.observe(viewLifecycleOwner) { steps ->
            monthStepsTextView.text = steps
        }

        viewModel.monthDailyData.observe(viewLifecycleOwner) { dailyData ->
            monthChartView.setChartData(dailyData)
        }

        // Jährliche Schrittdaten und monatliche Chart-Daten für das Jahr
        viewModel.yearSteps.observe(viewLifecycleOwner) { steps ->
            yearStepsTextView.text = steps
        }

        viewModel.yearMonthlyData.observe(viewLifecycleOwner) { monthlyData ->
            yearChartView.setChartData(monthlyData)
        }

        // Gesamte Schrittdaten über alle Zeiträume
        viewModel.allTimeSteps.observe(viewLifecycleOwner) { steps ->
            allTimeStepsTextView.text = steps
        }

        // Fehlerbehandlung mit Toast-Anzeige
        viewModel.errorMessage.observe(viewLifecycleOwner) { errorMsg ->
            if (errorMsg.isNotEmpty()) {
                Toast.makeText(context, errorMsg, Toast.LENGTH_SHORT).show()
            }
        }
    }
}