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
import androidx.lifecycle.ViewModelProvider
import com.example.stepforward_snapshot_10.R
import com.example.stepforward_snapshot_10.service.PreferencesManager
import com.google.android.material.progressindicator.CircularProgressIndicator
import com.google.android.material.snackbar.Snackbar

class HomeFragment : Fragment() {

    private lateinit var stepsCountTextView: TextView
    private lateinit var caloriesValueTextView: TextView
    private lateinit var distanceValueTextView: TextView
    private lateinit var stepsProgressIndicator: CircularProgressIndicator
    private lateinit var uploadButton: Button

    private lateinit var viewModel: HomeViewModel

    private val TAG = "HomeFragment"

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
        uploadButton = root.findViewById(R.id.btn_upload_steps)

        return root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // ViewModel initialisieren
        viewModel = ViewModelProvider(this).get(HomeViewModel::class.java)

        // Upload Button Klick-Listener
        uploadButton.setOnClickListener {
            uploadStepsToServer()
        }

        // LiveData beobachten
        observeViewModel()
    }

    private fun observeViewModel() {
        // Tagesziel beobachten und Progress-Indicator entsprechend konfigurieren
        viewModel.dailyStepGoal.observe(viewLifecycleOwner) { goal ->
            stepsProgressIndicator.max = goal
            Log.d(TAG, "Progress Indicator Maximum auf $goal gesetzt")

            // Progress mit aktuellen Schritten neu berechnen
            val currentSteps = viewModel.steps.value ?: 0
            updateProgressIndicator(currentSteps, goal)
        }

        // Schritte beobachten
        viewModel.steps.observe(viewLifecycleOwner) { steps ->
            stepsCountTextView.text = steps.toString()

            // Progress-Indicator mit dem aktuellen Tagesziel aktualisieren
            val currentGoal = viewModel.dailyStepGoal.value ?: viewModel.getStepGoal()
            updateProgressIndicator(steps, currentGoal)
        }

        // Kalorien beobachten
        viewModel.calories.observe(viewLifecycleOwner) { calories ->
            caloriesValueTextView.text = calories.toString()
        }

        // Distanz beobachten
        viewModel.distance.observe(viewLifecycleOwner) { distance ->
            distanceValueTextView.text = distance
        }

        // Upload Status beobachten
        viewModel.uploadStatus.observe(viewLifecycleOwner) { (success, message) ->
            if (success) {
                Snackbar.make(requireView(), "Upload erfolgreich: $message", Snackbar.LENGTH_LONG)
                    .setBackgroundTint(resources.getColor(android.R.color.holo_green_dark))
                    .show()
            } else {
                Snackbar.make(requireView(), "Upload fehlgeschlagen: $message", Snackbar.LENGTH_LONG)
                    .setBackgroundTint(resources.getColor(android.R.color.holo_red_dark))
                    .show()
            }
        }
    }

    /**
     * Aktualisiert den Progress-Indicator basierend auf Schritten und Ziel
     */
    private fun updateProgressIndicator(steps: Int, goal: Int) {
        // Progress begrenzen auf maximal 100% (nicht über das Ziel hinaus)
        val progress = if (steps > goal) goal else steps
        stepsProgressIndicator.progress = progress

        Log.d(TAG, "Progress aktualisiert: $progress / $goal (Schritte: $steps)")
    }

    private fun uploadStepsToServer() {
        // Lade-Animation oder Status anzeigen
        uploadButton.isEnabled = false
        uploadButton.text = "Wird hochgeladen..."

        // Upload im ViewModel starten
        viewModel.uploadStepsToServer()

        // Nach kurzer Zeit Button wieder aktivieren
        uploadButton.postDelayed({
            uploadButton.isEnabled = true
            uploadButton.text = "Schritte hochladen"
        }, 2000)
    }

    override fun onResume() {
        super.onResume()
        Log.d(TAG, "onResume aufgerufen")

        // Tagesziel aktualisieren für den Fall, dass es in den Einstellungen geändert wurde
        viewModel.refreshDailyStepGoal()

        // Schrittzählung starten
        viewModel.startStepCounting()
    }

    override fun onPause() {
        super.onPause()
        Log.d(TAG, "onPause aufgerufen")

        // Listener entfernen, aber Zählung weiterlaufen lassen
        viewModel.unregisterStepListener()
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.d(TAG, "onDestroy aufgerufen")

        // Schrittzählung stoppen
        viewModel.stopStepCounting()
    }
}