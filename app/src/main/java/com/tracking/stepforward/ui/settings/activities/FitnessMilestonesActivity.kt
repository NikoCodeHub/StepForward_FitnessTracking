package com.tracking.stepforward.ui.settings.activities

import android.os.Bundle
import android.view.View
import android.widget.ImageButton
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Observer
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.tracking.stepforward.R
import com.tracking.stepforward.controller.FitnessMilestoneController
import com.tracking.stepforward.controller.IFitnessMilestoneController
import com.tracking.stepforward.data.fitnessMilestones.FitnessMilestone
import com.tracking.stepforward.data.fitnessMilestones.FitnessMilestoneDatabase
import com.tracking.stepforward.repository.FitnessMilestoneRepository
import com.tracking.stepforward.service.FitnessRewardManager
import com.tracking.stepforward.service.UserSettingsManager

/**
 * Activity zur Anzeige aller Fitness-Meilensteine und Achievement-Fortschritte.
 * Präsentiert Benutzerlevel, Streak-Statistiken und eine scrollbare Liste aller verfügbaren
 * Achievements mit visueller Unterscheidung zwischen freigeschalteten und gesperrten Meilensteinen.
 *
 * Features:
 * - Live-Update der Achievement-Liste über LiveData-Observer
 * - Visuelle Status-Unterscheidung (Alpha-Transparenz für gesperrte Achievements)
 * - Benutzer-Statistiken (Level, aktuelle und längste Streak)
 * - RecyclerView-basierte Performance-optimierte Darstellung
 * - Dependency-Injection für lose gekoppelte Architektur
 */
class FitnessMilestonesActivity : AppCompatActivity() {

    private lateinit var achievementController: IFitnessMilestoneController
    private lateinit var preferencesManager: UserSettingsManager

    private lateinit var levelText: TextView
    private lateinit var streakText: TextView
    private lateinit var achievementsRecyclerView: RecyclerView
    private lateinit var achievementAdapter: AchievementAdapter

    /**
     * Initialisiert Activity mit Dependency-Setup, UI-Konfiguration und Datenladung.
     * Konfiguriert RecyclerView und lädt Benutzerinformationen sowie Achievement-Liste.
     *
     * @param savedInstanceState Gespeicherter Activity-Zustand oder null
     */
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (supportActionBar != null) {
            supportActionBar?.hide()
        }

        setContentView(R.layout.activity_achievements)

        initializeDependencies()

        // UI-Komponenten initialisieren
        levelText = findViewById(R.id.tv_level)
        streakText = findViewById(R.id.tv_streak)
        achievementsRecyclerView = findViewById(R.id.recycler_achievements)

        // Back-Button konfigurieren
        findViewById<ImageButton>(R.id.back_button).setOnClickListener {
            finish()
        }

        // RecyclerView mit LinearLayoutManager konfigurieren
        achievementsRecyclerView.layoutManager = LinearLayoutManager(this)
        achievementAdapter = AchievementAdapter()
        achievementsRecyclerView.adapter = achievementAdapter

        loadUserInfo()
        loadAchievements()
    }

    /**
     * Initialisiert alle Dependencies mit manueller Dependency-Injection.
     * Erstellt Repository-, Manager- und Controller-Instanzen für Achievement-Verwaltung.
     */
    private fun initializeDependencies() {
        // Repository mit Datenbank-Zugriff erstellen
        val database = FitnessMilestoneDatabase.getDatabase(this)
        val fitnessMilestoneRepository = FitnessMilestoneRepository(database.achievementDao())

        // Service-Manager für Reward-Logik erstellen
        val fitnessRewardManager = FitnessRewardManager(this, fitnessMilestoneRepository)

        // Controller für Achievement-Operationen erstellen
        achievementController = FitnessMilestoneController(fitnessMilestoneRepository, fitnessRewardManager)

        // Preferences-Manager für Benutzerstatistiken
        preferencesManager = UserSettingsManager(this)
    }

    /**
     * Lädt und zeigt Benutzer-Statistiken an.
     * Formatiert Level und Streak-Informationen für UI-Darstellung.
     */
    private fun loadUserInfo() {
        val level = preferencesManager.getUserLevel()
        val streak = preferencesManager.getCurrentStreak()
        val longestStreak = preferencesManager.getLongestStreak()

        levelText.text = String.format("Level %d", level)
        streakText.text = String.format("Current Streak: %d days (Longest: %d days)", streak, longestStreak)
    }

    /**
     * Konfiguriert LiveData-Observer für Achievement-Liste.
     * Automatische UI-Updates bei Achievement-Änderungen.
     */
    private fun loadAchievements() {
        achievementController.getAllAchievements().observe(this, Observer { achievements ->
            achievementAdapter.setAchievements(achievements)
        })
    }

    /**
     * RecyclerView-Adapter für Achievement-Liste mit visueller Status-Darstellung.
     * Implementiert ViewHolder-Pattern für Performance-optimierte Anzeige und
     * unterschiedliche Darstellung für freigeschaltete vs. gesperrte Achievements.
     */
    inner class AchievementAdapter : RecyclerView.Adapter<AchievementAdapter.AchievementViewHolder>() {

        private var fitnessMilestones: List<FitnessMilestone> = emptyList()

        /**
         * Aktualisiert Achievement-Liste und benachrichtigt RecyclerView über Änderungen.
         *
         * @param newFitnessMilestones Neue Liste der FitnessMilestone-Objekte
         */
        fun setAchievements(newFitnessMilestones: List<FitnessMilestone>) {
            this.fitnessMilestones = newFitnessMilestones
            notifyDataSetChanged()
        }

        /**
         * Erstellt neue ViewHolder-Instanz mit inflated Item-Layout.
         *
         * @param parent Parent ViewGroup
         * @param viewType View-Typ (nicht verwendet)
         * @return Neue AchievementViewHolder-Instanz
         */
        override fun onCreateViewHolder(parent: android.view.ViewGroup, viewType: Int): AchievementViewHolder {
            val view = layoutInflater.inflate(R.layout.item_achievement, parent, false)
            return AchievementViewHolder(view)
        }

        /**
         * Bindet Achievement-Daten an ViewHolder für spezifische Position.
         *
         * @param holder ViewHolder-Instanz für Datenbindung
         * @param position Position in der Achievement-Liste
         */
        override fun onBindViewHolder(holder: AchievementViewHolder, position: Int) {
            val achievement = fitnessMilestones[position]
            holder.bind(achievement)
        }

        /**
         * Liefert Anzahl der Achievement-Items.
         *
         * @return Größe der Achievement-Liste
         */
        override fun getItemCount(): Int = fitnessMilestones.size

        /**
         * ViewHolder für einzelne Achievement-Items mit visueller Status-Darstellung.
         * Implementiert unterschiedliche Transparenz und Icons für Unlock-Status.
         */
        inner class AchievementViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
            private val titleText: TextView = itemView.findViewById(R.id.tv_achievement_title)
            private val descriptionText: TextView = itemView.findViewById(R.id.tv_achievement_description)
            private val levelText: TextView = itemView.findViewById(R.id.tv_achievement_level)
            private val statusIcon: ImageButton = itemView.findViewById(R.id.img_achievement_status)

            /**
             * Bindet FitnessMilestone-Daten an UI-Elemente mit status-abhängiger Darstellung.
             * Implementiert visuelle Unterscheidung zwischen freigeschalteten und gesperrten Achievements
             * durch Alpha-Transparenz und entsprechende Icons.
             *
             * @param fitnessMilestone Achievement-Daten für ViewHolder-Bindung
             */
            fun bind(fitnessMilestone: FitnessMilestone) {
                titleText.text = fitnessMilestone.title
                descriptionText.text = fitnessMilestone.description
                levelText.text = String.format("Level %d", fitnessMilestone.level)

                if (fitnessMilestone.isUnlocked) {
                    // Freigeschaltetes Achievement: vollständige Sichtbarkeit
                    titleText.alpha = 1.0f
                    descriptionText.alpha = 1.0f
                    statusIcon.setImageResource(R.drawable.ic_unlocked)
                    statusIcon.setColorFilter(resources.getColor(R.color.chart_bar_color, null))
                } else {
                    // Gesperrtes Achievement: reduzierte Sichtbarkeit
                    titleText.alpha = 0.5f
                    descriptionText.alpha = 0.5f
                    statusIcon.setImageResource(R.drawable.ic_locked)
                    statusIcon.setColorFilter(resources.getColor(R.color.chart_bar_color, null))
                }
            }
        }
    }
}