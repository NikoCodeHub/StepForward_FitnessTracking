package com.example.stepforward_snapshot_10.ui.home

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.stepforward_snapshot_10.R
import com.example.stepforward_snapshot_10.controller.StepController
import com.example.stepforward_snapshot_10.service.StepManager
import com.google.android.material.progressindicator.CircularProgressIndicator

class HomeFragment : Fragment(), StepController.OnStepCountListener {

    private lateinit var stepsCountTextView: TextView
    private lateinit var caloriesValueTextView: TextView
    private lateinit var distanceValueTextView: TextView
    private lateinit var stepsProgressIndicator: CircularProgressIndicator
    private lateinit var startButton: Button
    private lateinit var stopButton: Button

    private lateinit var stepManager: StepManager

    // WICHTIG: Die direkte Referenz auf StepController
    private val stepController by lazy { StepController(requireContext()) }

    // Konfigurationswerte
    private val STEP_GOAL = 10000 // Tagesziel für Schritte
    private val CALORIES_PER_STEP = 0.04 // Durchschnittlicher Kalorienverbrauch pro Schritt
    private val METERS_PER_STEP = 0.75 // Durchschnittliche Schrittlänge in Metern

    private val TAG = "HomeFragment"

    // Status-Tracking
    private var isFirstLoad = true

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

        // StepManager für Datenbankzugriff initialisieren
        stepManager = StepManager(requireContext())

        // Buttons konfigurieren
        setupButtons()

        return root
    }

    private fun setupButtons() {
        startButton.setOnClickListener {
            Log.d(TAG, "Start-Button geklickt, versuche Tracking zu starten")

            // WICHTIG: Direkt den eigenen StepController starten
            // ACHTUNG: Hier wird der StepController gestartet, OHNE die Schritte zurückzusetzen
            val success = stepController.startCounting(this)

            if (success) {
                // Auch den StepManager starten für Datenbankaufzeichnung
                stepManager.startTracking()

                updateButtonState(true)
                Toast.makeText(context, "Schrittzählung gestartet", Toast.LENGTH_SHORT).show()
                Log.d(TAG, "Schrittzählung erfolgreich gestartet")
            } else {
                Toast.makeText(context, "Kein Schrittzähler-Sensor verfügbar", Toast.LENGTH_LONG).show()
                Log.e(TAG, "Fehler: Kein Schrittzähler-Sensor verfügbar")
            }
        }

        stopButton.setOnClickListener {
            Log.d(TAG, "Stop-Button geklickt")
            stepManager.stopTracking()
            stepController.stopCounting()
            updateButtonState(false)
            Toast.makeText(context, "Schrittzählung gestoppt", Toast.LENGTH_SHORT).show()
        }

        // Initial Buttons konfigurieren
        updateButtonState(stepController.isCountingActive())
    }

    private fun updateButtonState(isRunning: Boolean) {
        startButton.isEnabled = !isRunning
        stopButton.isEnabled = isRunning
        Log.d(TAG, "Button-Status aktualisiert: Tracking läuft = $isRunning")
    }

    override fun onStepCountChanged(steps: Int) {
        Log.d(TAG, "onStepCountChanged aufgerufen mit $steps Schritten")
        // UI mit aktuellen Schrittdaten aktualisieren
        updateStepDisplay(steps)
    }

    private fun updateStepDisplay(steps: Int) {
        // Auf dem UI-Thread ausführen
        activity?.runOnUiThread {
            Log.d(TAG, "UI wird aktualisiert mit $steps Schritten")
            stepsCountTextView.text = steps.toString()

            // Fortschrittsanzeige aktualisieren (max. 100%)
            val progress = if (steps > STEP_GOAL) STEP_GOAL else steps
            stepsProgressIndicator.progress = progress
            Log.d(TAG, "Progress aktualisiert: $progress / $STEP_GOAL")

            // Kalorien berechnen und anzeigen
            val calories = (steps * CALORIES_PER_STEP).toInt()
            caloriesValueTextView.text = calories.toString()

            // Distanz berechnen und anzeigen (in km mit einer Dezimalstelle)
            val distanceKm = steps * METERS_PER_STEP / 1000
            val formattedDistance = String.format("%.1f", distanceKm)
            distanceValueTextView.text = formattedDistance
        }
    }

    override fun onResume() {
        super.onResume()
        Log.d(TAG, "onResume aufgerufen")

        // Immer die aktuellen Schritte laden und anzeigen
        val currentSteps = stepController.getCurrentStepCount()
        updateStepDisplay(currentSteps)
        Log.d(TAG, "Aktuelle Tagesschritte geladen: $currentSteps")

        // Aktuellen Status überprüfen und Buttons entsprechend anpassen
        val isActive = stepController.isCountingActive()
        updateButtonState(isActive)

        // WICHTIG: Wenn bereits aktiv oder nicht, wir registrieren das Fragment als Listener
        // Dies stellt sicher, dass wir immer Updates bekommen
        if (stepController.hasStepSensor()) {
            stepController.startCounting(this)
            Log.d(TAG, "Fragment als StepController-Listener registriert")
        }

        // Beim ersten Laden auch die Datenbank beobachten
        if (isFirstLoad) {
            isFirstLoad = false
            // StepManager beobachten für Schrittaktualisierungen aus der Datenbank
            stepManager.getTodayStepData().observe(viewLifecycleOwner) { stepDataList ->
                if (stepDataList.isNotEmpty()) {
                    val totalSteps = stepDataList.sumOf { it.steps }
                    Log.d(TAG, "LiveData aus DB geladen: $totalSteps Schritte insgesamt")
                    // Nur aktualisieren, wenn wir nicht bereits aktiv sind (vermeidet Doppelzählung)
                    if (!stepController.isCountingActive()) {
                        updateStepDisplay(totalSteps)
                    }
                }
            }
        }
    }

    override fun onPause() {
        super.onPause()
        Log.d(TAG, "onPause aufgerufen")
        // Wir stoppen den Controller nicht, damit die Zählung weiterläuft,
        // aber wir entfernen den Listener, um Speicherlecks zu vermeiden
        stepController.stopCounting()
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.d(TAG, "onDestroy aufgerufen")
        // StepController stoppen, damit keine Events mehr empfangen werden
        stepController.stopCounting()
    }
}