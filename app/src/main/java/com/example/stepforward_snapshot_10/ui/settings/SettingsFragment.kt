package com.example.stepforward_snapshot_10.ui.settings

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
import com.example.stepforward_snapshot_10.R
import com.example.stepforward_snapshot_10.ui.settings.activities.FitnessMilestonesActivity
import com.example.stepforward_snapshot_10.ui.settings.activities.FitnessGoalsActivity
import com.example.stepforward_snapshot_10.ui.settings.activities.UserProfileActivity

class SettingsFragment : Fragment() {

    private lateinit var bmiTextView: TextView
    private lateinit var dailyGoalTextView: TextView
    private lateinit var achievementsTextView: TextView
    private lateinit var warningsSwitch: SwitchCompat

    private lateinit var editHealthButton: Button
    private lateinit var editGoalsButton: Button
    private lateinit var viewAchievementsButton: Button

    private lateinit var viewModel: SettingsViewModel

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val root = inflater.inflate(R.layout.fragment_settings, container, false)

        // Initialize UI elements
        bmiTextView = root.findViewById(R.id.bmi_value)
        dailyGoalTextView = root.findViewById(R.id.daily_goal_value)
        achievementsTextView = root.findViewById(R.id.achievements_value)
        warningsSwitch = root.findViewById(R.id.warnings_switch)

        editHealthButton = root.findViewById(R.id.btn_edit_health_details)
        editGoalsButton = root.findViewById(R.id.btn_edit_goals)
        viewAchievementsButton = root.findViewById(R.id.btn_view_achievements)

        return root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Initialize ViewModel
        viewModel = ViewModelProvider(this).get(SettingsViewModel::class.java)

        // Observe LiveData from ViewModel
        observeViewModel()

        // Setup click listeners
        setupClickListeners()
    }

    override fun onResume() {
        super.onResume()
        // Load data when fragment becomes visible
        viewModel.loadSettingsData()
    }

    private fun observeViewModel() {
        // Observe BMI changes
        viewModel.bmi.observe(viewLifecycleOwner) { bmi ->
            bmiTextView.text = String.format("BMI: %.1f", bmi)
        }

        // Observe daily goal changes
        viewModel.dailyGoal.observe(viewLifecycleOwner) { dailyGoal ->
            dailyGoalTextView.text = String.format("Daily: %,d steps", dailyGoal)
        }

        // Observe achievements data changes
        viewModel.achievementsText.observe(viewLifecycleOwner) { achievementsText ->
            achievementsTextView.text = achievementsText
        }

        // Observe warnings enabled setting
        viewModel.warningsEnabled.observe(viewLifecycleOwner) { enabled ->
            warningsSwitch.isChecked = enabled
        }
    }

    private fun setupClickListeners() {
        // Set click listeners for buttons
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

        // Set listener for the warnings switch
        warningsSwitch.setOnCheckedChangeListener { _, isChecked ->
            viewModel.setWarningsEnabled(isChecked)
        }
    }
}