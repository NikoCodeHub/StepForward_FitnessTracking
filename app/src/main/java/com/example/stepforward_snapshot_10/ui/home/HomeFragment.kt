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

        // Fortschrittsanzeige konfigurieren mit dem Zielwert aus dem ViewModel
        stepsProgressIndicator.max = viewModel.getStepGoal()

        // Upload Button Klick-Listener
        uploadButton.setOnClickListener {
            uploadStepsToServer()
        }

        // LiveData beobachten
        observeViewModel()
    }

    private fun observeViewModel() {
        // Schritte beobachten
        viewModel.steps.observe(viewLifecycleOwner) { steps ->
            stepsCountTextView.text = steps.toString()

            // Fortschrittsanzeige aktualisieren (max. 100%)
            val progress = if (steps > viewModel.getStepGoal()) viewModel.getStepGoal() else steps
            stepsProgressIndicator.progress = progress
            Log.d(TAG, "Progress aktualisiert: $progress / ${viewModel.getStepGoal()}")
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