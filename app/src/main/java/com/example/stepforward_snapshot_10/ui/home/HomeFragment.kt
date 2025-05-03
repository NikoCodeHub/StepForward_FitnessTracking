package com.example.stepforward_snapshot_10.ui.home

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.stepforward_snapshot_10.R
import com.example.stepforward_snapshot_10.controller.StepController
import com.google.android.material.progressindicator.CircularProgressIndicator

class HomeFragment : Fragment(), StepController.OnStepCountListener {

    private lateinit var stepsCountTextView: TextView
    private lateinit var caloriesValueTextView: TextView
    private lateinit var distanceValueTextView: TextView
    private lateinit var stepsProgressIndicator: CircularProgressIndicator
    private lateinit var startButton: Button
    private lateinit var stopButton: Button

    private lateinit var stepController: StepController

    // Konfigurationswerte
    private val STEP_GOAL = 10000 // Tagesziel für Schritte
    private val CALORIES_PER_STEP = 0.04 // Durchschnittlicher Kalorienverbrauch pro Schritt
    private val METERS_PER_STEP = 0.75 // Durchschnittliche Schrittlänge in Metern

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val root = inflater.inflate(R.layout.fragment_home, container, false)

        // UI-Elemente initialisieren
        stepsCountTextView = root.findViewById(R.id.steps_count)
        caloriesValueTextView = root.findViewById(R.id.calories_value)
        distanceValueTextView = root.findViewById(R.id.distance_value)
        stepsProgressIndicator = root.findViewById(R.id.steps_progress)
        startButton = root.findViewById(R.id.start_button)
        stopButton = root.findViewById(R.id.stop_button)

        // Fortschrittsanzeige konfigurieren
        stepsProgressIndicator.max = STEP_GOAL

        // StepController initialisieren
        stepController = StepController(requireContext())

        // Buttons konfigurieren
        setupButtons()

        return root
    }

    private fun setupButtons() {
        startButton.setOnClickListener {
            if (stepController.hasStepSensor()) {
                stepController.startCounting(this)
                updateButtonState(true)
                Toast.makeText(context, "Schrittzählung gestartet", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(context, "Kein Schrittzähler-Sensor verfügbar", Toast.LENGTH_LONG).show()
            }
        }

        stopButton.setOnClickListener {
            stepController.stopCounting()
            updateButtonState(false)
            Toast.makeText(context, "Schrittzählung gestoppt", Toast.LENGTH_SHORT).show()
        }

        // Initial Buttons konfigurieren
        updateButtonState(false)
    }

    private fun updateButtonState(isRunning: Boolean) {
        startButton.isEnabled = !isRunning
        stopButton.isEnabled = isRunning
    }

    override fun onStepCountChanged(steps: Int) {
        // UI mit aktuellen Schrittdaten aktualisieren
        stepsCountTextView.text = steps.toString()

        // Fortschrittsanzeige aktualisieren (max. 100%)
        val progress = if (steps > STEP_GOAL) STEP_GOAL else steps
        stepsProgressIndicator.progress = progress

        // Kalorien berechnen und anzeigen
        val calories = (steps * CALORIES_PER_STEP).toInt()
        caloriesValueTextView.text = calories.toString()

        // Distanz berechnen und anzeigen (in km mit einer Dezimalstelle)
        val distanceKm = steps * METERS_PER_STEP / 1000
        val formattedDistance = String.format("%.1f", distanceKm)
        distanceValueTextView.text = formattedDistance
    }

    override fun onResume() {
        super.onResume()
        // Falls bereits Schritte gezählt wurden, aktualisiere die Anzeige
        val currentSteps = stepController.getCurrentStepCount()
        if (currentSteps > 0) {
            onStepCountChanged(currentSteps)
        }
    }

    override fun onPause() {
        super.onPause()
        // Optional: Schrittzählung beim Verlassen des Fragments stoppen
        // stepController.stopCounting()
    }

    override fun onDestroy() {
        super.onDestroy()
        // Schrittzählung stoppen, um Ressourcen freizugeben
        stepController.stopCounting()
    }
}