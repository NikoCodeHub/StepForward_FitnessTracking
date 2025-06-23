package com.example.stepforward_snapshot_10.ui.history

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.example.stepforward_snapshot_10.R

class HistoryFragment : Fragment() {

    private lateinit var todayStepsTextView: TextView
    private lateinit var weekStepsTextView: TextView
    private lateinit var monthStepsTextView: TextView
    private lateinit var yearStepsTextView: TextView
    private lateinit var allTimeStepsTextView: TextView

    private lateinit var todayChartView: HistoryChartView
    private lateinit var weekChartView: HistoryChartView
    private lateinit var monthChartView: HistoryChartView  // FIXED: Hinzugefügt
    private lateinit var yearChartView: HistoryChartView

    private lateinit var viewModel: HistoryViewModel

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
        monthStepsTextView = root.findViewById(R.id.month_steps_value)
        yearStepsTextView = root.findViewById(R.id.year_steps_value)
        allTimeStepsTextView = root.findViewById(R.id.all_time_steps_value)

        todayChartView = root.findViewById(R.id.today_chart)
        weekChartView = root.findViewById(R.id.week_chart)
        monthChartView = root.findViewById(R.id.month_chart)  // FIXED: Korrigiert
        yearChartView = root.findViewById(R.id.year_chart)

        // FIXED: Chart-Typen setzen
        todayChartView.setChartType(HistoryChartView.ChartType.DAY)
        weekChartView.setChartType(HistoryChartView.ChartType.WEEK)
        monthChartView.setChartType(HistoryChartView.ChartType.MONTH)
        yearChartView.setChartType(HistoryChartView.ChartType.YEAR)

        return root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // ViewModel initialisieren
        viewModel = ViewModelProvider(this).get(HistoryViewModel::class.java)

        // LiveData beobachten
        observeViewModel()
    }

    override fun onResume() {
        super.onResume()
        Log.d(TAG, "onResume aufgerufen")

        // Daten laden
        viewModel.loadHistoryData()
    }

    private fun observeViewModel() {
        // Beobachte Tages-Schrittdaten
        viewModel.todaySteps.observe(viewLifecycleOwner) { steps ->
            todayStepsTextView.text = steps
        }

        viewModel.todayHourlyData.observe(viewLifecycleOwner) { hourlyData ->
            todayChartView.setChartData(hourlyData)
        }

        // Beobachte Wochen-Schrittdaten
        viewModel.weekSteps.observe(viewLifecycleOwner) { steps ->
            weekStepsTextView.text = steps
        }

        viewModel.weekDailyData.observe(viewLifecycleOwner) { dailyData ->
            weekChartView.setChartData(dailyData)
        }

        // FIXED: Beobachte Monat-Schrittdaten korrekt
        viewModel.monthSteps.observe(viewLifecycleOwner) { steps ->
            monthStepsTextView.text = steps  // FIXED: Korrigiert von weekStepsTextView
        }

        viewModel.monthDailyData.observe(viewLifecycleOwner) { dailyData ->
            monthChartView.setChartData(dailyData)  // FIXED: Korrigiert von weekChartView
        }

        // Beobachte Jahres-Schrittdaten
        viewModel.yearSteps.observe(viewLifecycleOwner) { steps ->
            yearStepsTextView.text = steps
        }

        viewModel.yearMonthlyData.observe(viewLifecycleOwner) { monthlyData ->
            yearChartView.setChartData(monthlyData)
        }

        // Beobachte Gesamtzeitdaten
        viewModel.allTimeSteps.observe(viewLifecycleOwner) { steps ->
            allTimeStepsTextView.text = steps
        }

        // REMOVED: All-Time Chart entfernt, da es im Layout nicht mehr existiert

        // Fehler beobachten
        viewModel.errorMessage.observe(viewLifecycleOwner) { errorMsg ->
            if (errorMsg.isNotEmpty()) {
                Toast.makeText(context, errorMsg, Toast.LENGTH_SHORT).show()
            }
        }
    }
}