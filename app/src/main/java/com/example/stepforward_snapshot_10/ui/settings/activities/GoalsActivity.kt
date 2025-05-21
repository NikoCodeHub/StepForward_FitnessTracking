package com.example.stepforward_snapshot_10.ui.settings.activities

import android.os.Bundle
import android.widget.Button
import android.widget.ImageButton
import android.widget.SeekBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.stepforward_snapshot_10.R
import com.example.stepforward_snapshot_10.service.PreferencesManager

class GoalsActivity : AppCompatActivity() {

    private lateinit var preferencesManager: PreferencesManager

    private lateinit var dailyGoalSeekBar: SeekBar
    private lateinit var weeklyGoalSeekBar: SeekBar
    private lateinit var monthlyGoalSeekBar: SeekBar

    private lateinit var dailyGoalValueText: TextView
    private lateinit var weeklyGoalValueText: TextView
    private lateinit var monthlyGoalValueText: TextView

    private lateinit var saveButton: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_goals)

        preferencesManager = PreferencesManager(this)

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
                val value = progress + 100 // Minimum 3,000 steps
                dailyGoalValueText.text = String.format("%,d steps", value)

                // Auto-update weekly and monthly goals based on daily
                weeklyGoalSeekBar.progress = (progress * 7) - 21000
                monthlyGoalSeekBar.progress = (progress * 30) - 90000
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
        val dailyGoal = preferencesManager.getDailyStepGoal()
        val weeklyGoal = preferencesManager.getWeeklyStepGoal()
        val monthlyGoal = preferencesManager.getMonthlyStepGoal()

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

        preferencesManager.setStepGoals(dailyGoal, weeklyGoal, monthlyGoal)

        Toast.makeText(this, "Goals saved successfully!", Toast.LENGTH_SHORT).show()
        finish()
    }
}