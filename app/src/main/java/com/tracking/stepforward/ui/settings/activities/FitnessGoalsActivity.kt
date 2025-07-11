package com.tracking.stepforward.ui.settings.activities

import android.os.Bundle
import android.widget.Button
import android.widget.ImageButton
import android.widget.SeekBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.tracking.stepforward.R
import com.tracking.stepforward.controller.IUserPreferenceController
import com.tracking.stepforward.controller.UserPreferenceController

/**
 * Activity für die Konfiguration von Fitness-Zielen mit interaktiven SeekBar-Kontrollen.
 * Ermöglicht Benutzern die Anpassung ihrer täglichen, wöchentlichen und monatlichen Schrittziele
 * mit automatischer Validierung und intelligenter Auto-Update-Funktionalität.
 *
 * Features:
 * - Drei gekoppelte SeekBars für verschiedene Zeiträume
 * - Automatische Berechnung von Wochen-/Monatszielen basierend auf Tagesziel
 * - Bereichsvalidierung (3.000-20.000 täglich, 21.000-140.000 wöchentlich, 90.000-600.000 monatlich)
 * - Live-Update der angezeigten Werte mit Tausender-Formatierung
 * - Controller-basierte Validierung und Persistierung
 */
class FitnessGoalsActivity : AppCompatActivity() {

    private lateinit var settingsController: IUserPreferenceController

    private lateinit var dailyGoalSeekBar: SeekBar
    private lateinit var weeklyGoalSeekBar: SeekBar
    private lateinit var monthlyGoalSeekBar: SeekBar

    private lateinit var dailyGoalValueText: TextView
    private lateinit var weeklyGoalValueText: TextView
    private lateinit var monthlyGoalValueText: TextView

    private lateinit var saveButton: Button

    /**
     * Initialisiert Activity mit UI-Setup, Controller-Konfiguration und Event-Listenern.
     * Lädt gespeicherte Zielwerte und konfiguriert SeekBar-Bereiche und Listener.
     *
     * @param savedInstanceState Gespeicherter Activity-Zustand oder null
     */
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (supportActionBar != null) {
            supportActionBar?.hide()
        }

        setContentView(R.layout.activity_goals)

        // Interface-basierte Controller-Initialisierung für lose Kopplung
        settingsController = UserPreferenceController(this)

        // UI-Komponenten initialisieren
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

    /**
     * Konfiguriert SeekBar-Bereiche und Auto-Update-Listener für intelligente Ziel-Kopplung.
     * Implementiert automatische Berechnung von Wochen-/Monatszielen basierend auf Tagesziel-Änderungen.
     */
    private fun setupSeekBars() {
        // Tägliches Ziel: 3.000-20.000 Schritte mit Auto-Update-Funktionalität
        dailyGoalSeekBar.max = 17000
        dailyGoalSeekBar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar, progress: Int, fromUser: Boolean) {
                val value = progress + 3000 // Minimum-Offset für Bereichsanpassung
                dailyGoalValueText.text = String.format("%,d steps", value)

                // Intelligente Auto-Berechnung abhängiger Ziele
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

        // Wöchentliches Ziel: 21.000-140.000 Schritte
        weeklyGoalSeekBar.max = 119000
        weeklyGoalSeekBar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar, progress: Int, fromUser: Boolean) {
                val value = progress + 21000 // Minimum-Offset für Bereichsanpassung
                weeklyGoalValueText.text = String.format("%,d steps", value)
            }
            override fun onStartTrackingTouch(seekBar: SeekBar) {}
            override fun onStopTrackingTouch(seekBar: SeekBar) {}
        })

        // Monatliches Ziel: 90.000-600.000 Schritte
        monthlyGoalSeekBar.max = 510000
        monthlyGoalSeekBar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar, progress: Int, fromUser: Boolean) {
                val value = progress + 90000 // Minimum-Offset für Bereichsanpassung
                monthlyGoalValueText.text = String.format("%,d steps", value)
            }
            override fun onStartTrackingTouch(seekBar: SeekBar) {}
            override fun onStopTrackingTouch(seekBar: SeekBar) {}
        })
    }

    /**
     * Lädt gespeicherte Zielwerte aus Controller und initialisiert UI-Zustand.
     * Berechnet entsprechende SeekBar-Positionen unter Berücksichtigung der Minimum-Offsets.
     */
    private fun loadSavedGoals() {
        val dailyGoal = settingsController.getDailyStepGoal()
        val weeklyGoal = settingsController.getWeeklyStepGoal()
        val monthlyGoal = settingsController.getMonthlyStepGoal()

        // SeekBar-Positionen mit Offset-Korrektur setzen
        dailyGoalSeekBar.progress = (dailyGoal - 3000).coerceAtLeast(0)
        weeklyGoalSeekBar.progress = (weeklyGoal - 21000).coerceAtLeast(0)
        monthlyGoalSeekBar.progress = (monthlyGoal - 90000).coerceAtLeast(0)

        // UI-Texte mit formatierter Darstellung aktualisieren
        dailyGoalValueText.text = String.format("%,d steps", dailyGoal)
        weeklyGoalValueText.text = String.format("%,d steps", weeklyGoal)
        monthlyGoalValueText.text = String.format("%,d steps", monthlyGoal)
    }

    /**
     * Konfiguriert Event-Listener für Save-Button.
     */
    private fun setupListeners() {
        saveButton.setOnClickListener {
            saveGoals()
        }
    }

    /**
     * Speichert konfigurierte Ziele mit Controller-basierter Validierung.
     * Berechnet finale Werte aus SeekBar-Positionen und führt Plausibilitätsprüfung durch.
     * Zeigt entsprechende Success-/Error-Nachrichten und schließt Activity bei Erfolg.
     */
    private fun saveGoals() {
        val dailyGoal = dailyGoalSeekBar.progress + 3000
        val weeklyGoal = weeklyGoalSeekBar.progress + 21000
        val monthlyGoal = monthlyGoalSeekBar.progress + 90000

        // Controller-basierte Validierung mit Benutzer-Feedback
        if (settingsController.validateStepGoals(dailyGoal, weeklyGoal, monthlyGoal)) {
            settingsController.setStepGoals(dailyGoal, weeklyGoal, monthlyGoal)
            Toast.makeText(this, "Goals saved successfully!", Toast.LENGTH_SHORT).show()
            finish()
        } else {
            Toast.makeText(this, "Invalid goal values. Please check your input.", Toast.LENGTH_SHORT).show()
        }
    }
}