package com.example.stepforward_snapshot_10.ui.settings.activities

import android.os.Bundle
import android.widget.Button
import android.widget.ImageButton
import android.widget.SeekBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.stepforward_snapshot_10.R
import com.example.stepforward_snapshot_10.controller.IUserPreferenceController
import com.example.stepforward_snapshot_10.controller.UserPreferenceController

class FitnessGoalsActivity : AppCompatActivity() {

    private lateinit var settingsController: IUserPreferenceController

    private lateinit var dailyGoalSeekBar: SeekBar
    private lateinit var weeklyGoalSeekBar: SeekBar
    private lateinit var monthlyGoalSeekBar: SeekBar

    private lateinit var dailyGoalValueText: TextView
    private lateinit var weeklyGoalValueText: TextView
    private lateinit var monthlyGoalValueText: TextView

    private lateinit var saveButton: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (supportActionBar != null) {
            supportActionBar?.hide()
        }

        setContentView(R.layout.activity_goals)

        // Verwende Interface für lose Kopplung
        settingsController = UserPreferenceController(this)

        // Initialize UI components
        dailyGoalSeekBar = findViewById(R.id.seekbar_daily_goal)
        weeklyGoalSeekBar = findViewById(R.id.seekbar_weekly_goal)
        monthlyGoalSeekBar = findViewById(R.id.seekbar_monthly_goal)

        dailyGoalValueText = findViewById(R.id.tv_daily_goal_value)
        weeklyGoalValueText = findViewById(R.id.tv_weekly_goal_value)
        monthlyGoalValueText = findViewById(R.id.tv_monthly_goal_value)

        saveButton = findViewById(R.id.btn_save_goals)

        setupSeekBars()
        loadSavedGoals()
        setupListeners()

        findViewById<ImageButton>(R.id.back_button).setOnClickListener {
            finish()
        }
    }

    private fun setupSeekBars() {
        // Configure daily goal seekbar (3,000 to 20,000 steps)
        dailyGoalSeekBar.max = 17000
        dailyGoalSeekBar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar, progress: Int, fromUser: Boolean) {
                val value = progress + 3000 // Minimum 3,000 steps
                dailyGoalValueText.text = String.format("%,d steps", value)

                // Auto-update weekly and monthly goals based on daily
                val weeklyValue = value * 7
                val monthlyValue = value * 30

                weeklyGoalSeekBar.progress = (weeklyValue - 21000).coerceAtLeast(0)
                monthlyGoalSeekBar.progress = (monthlyValue - 90000).coerceAtLeast(0)

                weeklyGoalValueText.text = String.format("%,d steps", weeklyValue)
                monthlyGoalValueText.text = String.format("%,d steps", monthlyValue)
            }
            override fun onStartTrackingTouch(seekBar: SeekBar) {}
            override fun onStopTrackingTouch(seekBar: SeekBar) {}
        })

        // Configure weekly goal seekbar (21,000 to 140,000 steps)
        weeklyGoalSeekBar.max = 119000
        weeklyGoalSeekBar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar, progress: Int, fromUser: Boolean) {
                val value = progress + 21000 // Minimum 21,000 steps
                weeklyGoalValueText.text = String.format("%,d steps", value)
            }
            override fun onStartTrackingTouch(seekBar: SeekBar) {}
            override fun onStopTrackingTouch(seekBar: SeekBar) {}
        })

        // Configure monthly goal seekbar (90,000 to 600,000 steps)
        monthlyGoalSeekBar.max = 510000
        monthlyGoalSeekBar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar, progress: Int, fromUser: Boolean) {
                val value = progress + 90000 // Minimum 90,000 steps
                monthlyGoalValueText.text = String.format("%,d steps", value)
            }
            override fun onStartTrackingTouch(seekBar: SeekBar) {}
            override fun onStopTrackingTouch(seekBar: SeekBar) {}
        })
    }

    private fun loadSavedGoals() {
        val dailyGoal = settingsController.getDailyStepGoal()
        val weeklyGoal = settingsController.getWeeklyStepGoal()
        val monthlyGoal = settingsController.getMonthlyStepGoal()

        // Set seekbar positions and text values
        dailyGoalSeekBar.progress = (dailyGoal - 3000).coerceAtLeast(0)
        weeklyGoalSeekBar.progress = (weeklyGoal - 21000).coerceAtLeast(0)
        monthlyGoalSeekBar.progress = (monthlyGoal - 90000).coerceAtLeast(0)

        dailyGoalValueText.text = String.format("%,d steps", dailyGoal)
        weeklyGoalValueText.text = String.format("%,d steps", weeklyGoal)
        monthlyGoalValueText.text = String.format("%,d steps", monthlyGoal)
    }

    private fun setupListeners() {
        saveButton.setOnClickListener {
            saveGoals()
        }
    }

    private fun saveGoals() {
        val dailyGoal = dailyGoalSeekBar.progress + 3000
        val weeklyGoal = weeklyGoalSeekBar.progress + 21000
        val monthlyGoal = monthlyGoalSeekBar.progress + 90000

        // Validierung über den Controller
        if (settingsController.validateStepGoals(dailyGoal, weeklyGoal, monthlyGoal)) {
            settingsController.setStepGoals(dailyGoal, weeklyGoal, monthlyGoal)
            Toast.makeText(this, "Goals saved successfully!", Toast.LENGTH_SHORT).show()
            finish()
        } else {
            Toast.makeText(this, "Invalid goal values. Please check your input.", Toast.LENGTH_SHORT).show()
        }
    }
}