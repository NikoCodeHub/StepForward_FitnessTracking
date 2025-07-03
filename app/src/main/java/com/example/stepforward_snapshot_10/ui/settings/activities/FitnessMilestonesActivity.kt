package com.example.stepforward_snapshot_10.ui.settings.activities

import android.os.Bundle
import android.view.View
import android.widget.ImageButton
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Observer
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.stepforward_snapshot_10.R
import com.example.stepforward_snapshot_10.controller.FitnessMilestoneController
import com.example.stepforward_snapshot_10.controller.IFitnessMilestoneController
import com.example.stepforward_snapshot_10.data.fitnessMilestones.FitnessMilestone
import com.example.stepforward_snapshot_10.data.fitnessMilestones.FitnessMilestoneDatabase
import com.example.stepforward_snapshot_10.repository.FitnessMilestoneRepository
import com.example.stepforward_snapshot_10.service.FitnessRewardManager
import com.example.stepforward_snapshot_10.service.UserSettingsManager

class FitnessMilestonesActivity : AppCompatActivity() {

    private lateinit var achievementController: IFitnessMilestoneController
    private lateinit var preferencesManager: UserSettingsManager

    private lateinit var levelText: TextView
    private lateinit var streakText: TextView
    private lateinit var achievementsRecyclerView: RecyclerView
    private lateinit var achievementAdapter: AchievementAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (supportActionBar != null) {
            supportActionBar?.hide()
        }

        setContentView(R.layout.activity_achievements)

        // Initialize components with dependency injection
        initializeDependencies()

        // Initialize UI components
        levelText = findViewById(R.id.tv_level)
        streakText = findViewById(R.id.tv_streak)
        achievementsRecyclerView = findViewById(R.id.recycler_achievements)

        // Setup back button
        findViewById<ImageButton>(R.id.back_button).setOnClickListener {
            finish()
        }

        // Setup recycler view
        achievementsRecyclerView.layoutManager = LinearLayoutManager(this)
        achievementAdapter = AchievementAdapter()
        achievementsRecyclerView.adapter = achievementAdapter

        loadUserInfo()
        loadAchievements()
    }

    private fun initializeDependencies() {
        // Create repository
        val database = FitnessMilestoneDatabase.getDatabase(this)
        val fitnessMilestoneRepository = FitnessMilestoneRepository(database.achievementDao())

        // Create manager
        val fitnessRewardManager = FitnessRewardManager(this, fitnessMilestoneRepository)

        // Create controller
        achievementController = FitnessMilestoneController(fitnessMilestoneRepository, fitnessRewardManager)

        // Create preferences manager
        preferencesManager = UserSettingsManager(this)
    }

    private fun loadUserInfo() {
        val level = preferencesManager.getUserLevel()
        val streak = preferencesManager.getCurrentStreak()
        val longestStreak = preferencesManager.getLongestStreak()

        levelText.text = String.format("Level %d", level)
        streakText.text = String.format("Current Streak: %d days (Longest: %d days)", streak, longestStreak)
    }

    private fun loadAchievements() {
        achievementController.getAllAchievements().observe(this, Observer { achievements ->
            achievementAdapter.setAchievements(achievements)
        })
    }

    /**
     * Adapter for the achievements RecyclerView
     */
    inner class AchievementAdapter : RecyclerView.Adapter<AchievementAdapter.AchievementViewHolder>() {

        private var fitnessMilestones: List<FitnessMilestone> = emptyList()

        fun setAchievements(newFitnessMilestones: List<FitnessMilestone>) {
            this.fitnessMilestones = newFitnessMilestones
            notifyDataSetChanged()
        }

        override fun onCreateViewHolder(parent: android.view.ViewGroup, viewType: Int): AchievementViewHolder {
            val view = layoutInflater.inflate(R.layout.item_achievement, parent, false)
            return AchievementViewHolder(view)
        }

        override fun onBindViewHolder(holder: AchievementViewHolder, position: Int) {
            val achievement = fitnessMilestones[position]
            holder.bind(achievement)
        }

        override fun getItemCount(): Int = fitnessMilestones.size

        inner class AchievementViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
            private val titleText: TextView = itemView.findViewById(R.id.tv_achievement_title)
            private val descriptionText: TextView = itemView.findViewById(R.id.tv_achievement_description)
            private val levelText: TextView = itemView.findViewById(R.id.tv_achievement_level)
            private val statusIcon: ImageButton = itemView.findViewById(R.id.img_achievement_status)

            fun bind(fitnessMilestone: FitnessMilestone) {
                titleText.text = fitnessMilestone.title
                descriptionText.text = fitnessMilestone.description
                levelText.text = String.format("Level %d", fitnessMilestone.level)

                if (fitnessMilestone.isUnlocked) {
                    // Achievement is unlocked - show as active
                    titleText.alpha = 1.0f
                    descriptionText.alpha = 1.0f
                    statusIcon.setImageResource(R.drawable.ic_unlocked)
                    statusIcon.setColorFilter(resources.getColor(R.color.chart_bar_color, null))
                } else {
                    // Achievement is locked - show as grayed out
                    titleText.alpha = 0.5f
                    descriptionText.alpha = 0.5f
                    statusIcon.setImageResource(R.drawable.ic_locked)
                    statusIcon.setColorFilter(resources.getColor(R.color.chart_bar_color, null))
                }
            }
        }
    }
}