package com.tracking.stepforward.ui.home

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.tracking.stepforward.R
import com.google.android.material.progressindicator.CircularProgressIndicator
import com.google.android.material.snackbar.Snackbar

/**
 * Haupt-Fragment für die Schritt-Tracking-Anzeige und Server-Upload-Funktionalität.
 * Zeigt aktuelle Schrittdaten, Kalorien, Distanz und täglichen Fortschritt an.
 * Verwaltet Schrittzähler-Lifecycle und Server-Kommunikation für Daten-Uploads.
 */
class HomeFragment : Fragment() {

    private lateinit var stepsCountTextView: TextView
    private lateinit var caloriesValueTextView: TextView
    private lateinit var distanceValueTextView: TextView
    private lateinit var stepsProgressIndicator: CircularProgressIndicator
    private lateinit var uploadButton: Button

    private lateinit var viewModel: HomeViewModel

    private val TAG = "HomeFragment"

    /**
     * Erstellt und konfiguriert die Fragment-View mit allen UI-Elementen.
     * Initialisiert TextViews für Datenanzeige, Progress-Indicator und Upload-Button.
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
        val root = inflater.inflate(R.layout.fragment_home, container, false)

        // UI-Komponenten für Schritt-Tracking initialisieren
        stepsCountTextView = root.findViewById(R.id.steps_count)
        caloriesValueTextView = root.findViewById(R.id.calories_value)
        distanceValueTextView = root.findViewById(R.id.distance_value)
        stepsProgressIndicator = root.findViewById(R.id.steps_progress)
        uploadButton = root.findViewById(R.id.btn_upload_steps)

        return root
    }

    /**
     * Initialisiert ViewModel, Event-Listener und LiveData-Beobachtung.
     * Konfiguriert Upload-Button-Funktionalität und startet Daten-Monitoring.
     *
     * @param view Die erstellte Fragment-View
     * @param savedInstanceState Gespeicherter Zustand oder null
     */
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel = ViewModelProvider(this).get(HomeViewModel::class.java)

        uploadButton.setOnClickListener {
            uploadStepsToServer()
        }

        observeViewModel()
    }

    /**
     * Konfiguriert LiveData-Observer für alle Tracking-Daten und Upload-Status.
     * Bindet ViewModel-Daten an UI-Elemente und verwaltet Progress-Indicator-Updates.
     */
    private fun observeViewModel() {
        // Tagesziel-Observer mit Progress-Indicator-Konfiguration
        viewModel.dailyStepGoal.observe(viewLifecycleOwner) { goal ->
            stepsProgressIndicator.max = goal
            Log.d(TAG, "Progress Indicator Max $goal ")

            val currentSteps = viewModel.steps.value ?: 0
            updateProgressIndicator(currentSteps, goal)
        }

        // Schritte-Observer mit Progress-Berechnung
        viewModel.steps.observe(viewLifecycleOwner) { steps ->
            stepsCountTextView.text = steps.toString()

            val currentGoal = viewModel.dailyStepGoal.value ?: viewModel.getStepGoal()
            updateProgressIndicator(steps, currentGoal)
        }

        // Kalorien-Observer für metabolische Daten
        viewModel.calories.observe(viewLifecycleOwner) { calories ->
            caloriesValueTextView.text = calories.toString()
        }

        // Distanz-Observer mit Kilometer-Formatierung
        viewModel.distance.observe(viewLifecycleOwner) { distance ->
            distanceValueTextView.text = distance + " km"
        }

        // Upload-Status-Observer mit visueller Erfolgs-/Fehler-Anzeige
        viewModel.uploadStatus.observe(viewLifecycleOwner) { (success, message) ->
            if (success) {
                Snackbar.make(requireView(), "Upload successful: $message", Snackbar.LENGTH_LONG)
                    .setBackgroundTint(resources.getColor(android.R.color.holo_green_dark))
                    .show()
            } else {
                Snackbar.make(requireView(), "Upload failed: $message", Snackbar.LENGTH_LONG)
                    .setBackgroundTint(resources.getColor(android.R.color.holo_red_dark))
                    .show()
            }
        }
    }

    /**
     * Aktualisiert den CircularProgressIndicator basierend auf aktuellen Schritten und Tagesziel.
     * Begrenzt Progress auf maximal 100% um Überläufe zu vermeiden.
     *
     * @param steps Aktuelle Schrittanzahl
     * @param goal Tägliches Schrittziel
     */
    private fun updateProgressIndicator(steps: Int, goal: Int) {
        // Progress-Clipping zur Vermeidung von Überläufen
        val progress = if (steps > goal) goal else steps
        stepsProgressIndicator.progress = progress

        Log.d(TAG, "Progress updated: $progress / $goal (steps: $steps)")
    }

    /**
     * Startet Server-Upload mit visueller Button-Zustandsverwaltung.
     * Deaktiviert Button temporär und zeigt Loading-Status an.
     */
    private fun uploadStepsToServer() {
        // Upload-UI-Feedback mit temporärer Button-Deaktivierung
        uploadButton.isEnabled = false
        uploadButton.text = "upload..."

        viewModel.uploadStepsToServer()

        // Auto-Reaktivierung nach Upload-Timeout
        uploadButton.postDelayed({
            uploadButton.isEnabled = true
            uploadButton.text = "upload steps"
        }, 2000)
    }

    /**
     * Reaktiviert Schritt-Tracking beim Fragment-Resume.
     * Aktualisiert Tagesziel und startet Schrittzähler für Live-Updates.
     */
    override fun onResume() {
        super.onResume()
        Log.d(TAG, "onResume")

        // Settings-Aktualisierung bei möglichen Änderungen
        viewModel.refreshDailyStepGoal()

        // Schrittzähler-Aktivierung für Live-Tracking
        viewModel.startStepCounting()
    }

    /**
     * Pausiert Schritt-Listener beim Fragment-Pause.
     * Hält Hintergrund-Zählung aktiv aber stoppt UI-Updates.
     */
    override fun onPause() {
        super.onPause()
        Log.d(TAG, "onPause")

        // UI-Listener-Entfernung bei aktiver Hintergrund-Zählung
        viewModel.unregisterStepListener()
    }

    /**
     * Stoppt komplette Schrittzählung beim Fragment-Destroy.
     * Beendet alle Tracking-Services zur Ressourcen-Freigabe.
     */
    override fun onDestroy() {
        super.onDestroy()
        Log.d(TAG, "onDestroy")

        // Vollständige Schrittzähler-Deaktivierung
        viewModel.stopStepCounting()
    }
}