package com.tracking.stepforward.ui.settings

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.widget.SwitchCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.tracking.stepforward.R
import com.tracking.stepforward.ui.settings.activities.FitnessGoalsActivity
import com.tracking.stepforward.ui.settings.activities.FitnessMilestonesActivity
import com.tracking.stepforward.ui.settings.activities.UserProfileActivity

/**
 * Fragment für die Anzeige und Bearbeitung der Benutzereinstellungen.
 *
 * Zeigt Gesundheitsinformationen (z. B. BMI), tägliche Ziele, Erfolge
 * und eine Schalteroption zur Warnungsanzeige. Ermöglicht die Navigation
 * zu Unterseiten zur Bearbeitung von Gesundheitsdetails, Zielen und Erfolgen.
 */
class SettingsFragment : Fragment() {

    private lateinit var bmiTextView: TextView
    private lateinit var dailyGoalTextView: TextView
    private lateinit var achievementsTextView: TextView
    private lateinit var warningsSwitch: SwitchCompat

    private lateinit var editHealthButton: Button
    private lateinit var editGoalsButton: Button
    private lateinit var viewAchievementsButton: Button

    private lateinit var viewModel: SettingsViewModel

    /**
     * Erstellt die UI-Struktur des Fragments.
     *
     * @param inflater LayoutInflater zum Erzeugen von View-Hierarchien
     * @param container Optionaler Eltern-Container für das Fragment
     * @param savedInstanceState Zustand des Fragments bei Wiederherstellung
     * @return Die Wurzel-View des Fragments
     */
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val root = inflater.inflate(R.layout.fragment_settings, container, false)

        // Initialisiert UI-Elemente
        bmiTextView = root.findViewById(R.id.bmi_value)
        dailyGoalTextView = root.findViewById(R.id.daily_goal_value)
        achievementsTextView = root.findViewById(R.id.achievements_value)
        warningsSwitch = root.findViewById(R.id.warnings_switch)

        editHealthButton = root.findViewById(R.id.btn_edit_health_details)
        editGoalsButton = root.findViewById(R.id.btn_edit_goals)
        viewAchievementsButton = root.findViewById(R.id.btn_view_achievements)

        return root
    }

    /**
     * Wird nach dem Erstellen der View aufgerufen.
     * Initialisiert ViewModel, Beobachtungen und Klick-Listener.
     */
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel = ViewModelProvider(this).get(SettingsViewModel::class.java)

        observeViewModel()
        setupClickListeners()
    }

    /**
     * Lädt die aktuellen Einstellungen bei Sichtbarkeit des Fragments.
     */
    override fun onResume() {
        super.onResume()
        viewModel.loadSettingsData()
    }

    /**
     * Beobachtet Änderungen in den ViewModel-Daten und aktualisiert die UI entsprechend.
     */
    private fun observeViewModel() {
        viewModel.bmi.observe(viewLifecycleOwner) { bmi ->
            bmiTextView.text = String.format("BMI: %.1f", bmi)
        }

        viewModel.dailyGoal.observe(viewLifecycleOwner) { dailyGoal ->
            dailyGoalTextView.text = String.format("Daily: %,d steps", dailyGoal)
        }

        viewModel.achievementsText.observe(viewLifecycleOwner) { achievementsText ->
            achievementsTextView.text = achievementsText
        }

        viewModel.warningsEnabled.observe(viewLifecycleOwner) { enabled ->
            warningsSwitch.isChecked = enabled
        }
    }

    /**
     * Setzt Klick-Listener für Buttons und den Warnungs-Schalter.
     */
    private fun setupClickListeners() {
        editHealthButton.setOnClickListener {
            val intent = Intent(requireContext(), UserProfileActivity::class.java)
            startActivity(intent)
        }

        editGoalsButton.setOnClickListener {
            val intent = Intent(requireContext(), FitnessGoalsActivity::class.java)
            startActivity(intent)
        }

        viewAchievementsButton.setOnClickListener {
            val intent = Intent(requireContext(), FitnessMilestonesActivity::class.java)
            startActivity(intent)
        }

        warningsSwitch.setOnCheckedChangeListener { _, isChecked ->
            viewModel.setWarningsEnabled(isChecked)
        }
    }
}
