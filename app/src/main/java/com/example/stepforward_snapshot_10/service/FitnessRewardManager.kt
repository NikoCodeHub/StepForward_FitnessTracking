package com.example.stepforward_snapshot_10.service

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.LiveData
import com.example.stepforward_snapshot_10.R
import com.example.stepforward_snapshot_10.data.fitnessMilestones.FitnessMilestone
import com.example.stepforward_snapshot_10.repository.IFitnessMilestoneRepository
import com.example.stepforward_snapshot_10.ui.pebblesInteraction.PebblesInteractionManager
import com.example.stepforward_snapshot_10.ui.settings.activities.FitnessMilestonesActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class FitnessRewardManager(
    private val context: Context,
    private val achievementRepository: IFitnessMilestoneRepository
) : IFitnessRewardManager {

    private val preferencesManager = UserSettingsManager(context)
    private val ioScope = CoroutineScope(Dispatchers.IO)

    companion object {
        private const val NOTIFICATION_CHANNEL_ID = "achievement_channel"
        private const val NOTIFICATION_ID = 1001
    }

    override fun getAllAchievements(): LiveData<List<FitnessMilestone>> {
        return achievementRepository.getAllAchievements()
    }

    override fun getUnlockedAchievements(): LiveData<List<FitnessMilestone>> {
        return achievementRepository.getUnlockedAchievements()
    }

    override fun getLockedAchievements(): LiveData<List<FitnessMilestone>> {
        return achievementRepository.getLockedAchievements()
    }

    override fun getUnlockedAchievementCount(): LiveData<Int> {
        return achievementRepository.getUnlockedAchievementCount()
    }

    /**
     * Check if any new achievements should be unlocked based on the current step count
     */
    override fun checkForNewAchievements(totalSteps: Int) {
        ioScope.launch {
            val newlyUnlockedAchievements = achievementRepository.getNewlyUnlockedAchievements(totalSteps)

            if (newlyUnlockedAchievements.isNotEmpty()) {
                val currentTime = System.currentTimeMillis()

                // Unlock achievements in the database
                for (achievement in newlyUnlockedAchievements) {
                    achievementRepository.unlockAchievement(achievement.id, currentTime)

                    // Show popup and notification on Main thread
                    withContext(Dispatchers.Main) {
                        // ✨ Pebbles-Popup anzeigen (jetzt auf Main Thread)
                        if (context is FragmentActivity) {
                            PebblesInteractionManager.showAchievementCongrats(context, achievement.title)
                        }

                        // Show notification if enabled
                        if (preferencesManager.getWarningsEnabled()) {
                            showAchievementNotification(achievement)
                        }
                    }
                }

                // Calculate user level based on unlocked achievements
                updateUserLevel()
            }
        }
    }

    /**
     * Check if streak-based achievements should be unlocked with DYNAMIC goal consideration
     */
    override fun checkStreakAchievements(currentStreak: Int) {
        ioScope.launch {
            // ✨ NEUE LOGIK: Berücksichtigt dynamische Ziele für Streak-Achievements
            val dailyGoal = preferencesManager.getDailyStepGoal()
            val weeklyGoal = preferencesManager.getWeeklyStepGoal()
            val monthlyGoal = preferencesManager.getMonthlyStepGoal()

            when (currentStreak) {
                3 -> {
                    // Prüfe, ob das "Consistent Stepper" Achievement bereits entsprechend aktualisiert wurde
                    updateStreakAchievementForDynamicGoal("Consistent Stepper", dailyGoal * 3)
                }
                7 -> {
                    // Für 7-Tage Streak verwende das wöchentliche Ziel
                    updateStreakAchievementForDynamicGoal("Week-Long Warrior", weeklyGoal)
                }
                30 -> {
                    // Für 30-Tage Streak verwende das monatliche Ziel
                    updateStreakAchievementForDynamicGoal("Marathon Month", monthlyGoal)
                }
            }
        }
    }

    /**
     * ✨ NEUE METHODE: Aktualisiert Streak-Achievements basierend auf dynamischen Zielen
     */
    private suspend fun updateStreakAchievementForDynamicGoal(achievementTitle: String, requiredSteps: Int) {
        withContext(Dispatchers.IO) {
            try {
                val achievement = achievementRepository.getAchievementByTitle(achievementTitle)

                achievement?.let {
                    // Prüfe, ob das Achievement noch nicht freigeschaltet ist
                    if (!it.isUnlocked) {
                        // ✨ Dynamische Prüfung: Verwende aktuelle Ziele statt fest kodierte Werte
                        val currentTotalSteps = preferencesManager.getTotalSteps()

                        // Prüfe ob der Nutzer genug Schritte für dieses Achievement hat
                        if (currentTotalSteps >= requiredSteps) {
                            val currentTime = System.currentTimeMillis()
                            val rowsUpdated = achievementRepository.unlockAchievementByTitle(achievementTitle, currentTime)

                            if (rowsUpdated > 0) {
                                // ✨ Popup und Notification auf Main Thread anzeigen
                                withContext(Dispatchers.Main) {
                                    if (context is FragmentActivity) {
                                        PebblesInteractionManager.showAchievementCongrats(context, it.title)
                                    }

                                    // Show notification if enabled
                                    if (preferencesManager.getWarningsEnabled()) {
                                        showAchievementNotification(it)
                                    }
                                }

                                // Update user level
                                updateUserLevel()
                            }
                        }
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    /**
     * Spezielle Überprüfung für Goal-basierte Achievements
     */
    override fun checkGoalBasedAchievements(dailySteps: Int, weeklySteps: Int, monthlySteps: Int) {
        ioScope.launch {
            val dailyGoal = preferencesManager.getDailyStepGoal()
            val weeklyGoal = preferencesManager.getWeeklyStepGoal()
            val monthlyGoal = preferencesManager.getMonthlyStepGoal()

            // Prüfe Daily Goal Achievement
            if (dailySteps >= dailyGoal) {
                unlockSpecificAchievement("Daily Goal Achieved")
            }

            // Prüfe Weekly Goal Achievement
            if (weeklySteps >= weeklyGoal) {
                unlockSpecificAchievement("Weekly Warrior")
            }

            // Prüfe Monthly Goal Achievement
            if (monthlySteps >= monthlyGoal) {
                unlockSpecificAchievement("Monthly Milestone")
            }
        }
    }

    /**
     * Holt das tägliche Schrittziel aus SharedPreferences
     */
    override fun getDailyStepGoal(): Int {
        val sharedPrefs = androidx.preference.PreferenceManager.getDefaultSharedPreferences(context)
        return sharedPrefs.getInt("daily_goal", 10000) // Standard: 10.000 Schritte
    }

    /**
     * Holt das wöchentliche Schrittziel aus SharedPreferences
     */
    override fun getWeeklyStepGoal(): Int {
        val sharedPrefs = androidx.preference.PreferenceManager.getDefaultSharedPreferences(context)
        return sharedPrefs.getInt("weekly_goal", 70000) // Standard: 70.000 Schritte
    }

    /**
     * Holt das monatliche Schrittziel aus SharedPreferences
     */
    override fun getMonthlyStepGoal(): Int {
        val sharedPrefs = androidx.preference.PreferenceManager.getDefaultSharedPreferences(context)
        return sharedPrefs.getInt("monthly_goal", 300000) // Standard: 300.000 Schritte
    }

    private suspend fun unlockSpecificAchievement(title: String) {
        withContext(Dispatchers.IO) {
            try {
                val achievement = achievementRepository.getAchievementByTitle(title)

                achievement?.let {
                    if (!it.isUnlocked) {
                        val currentTime = System.currentTimeMillis()
                        val rowsUpdated = achievementRepository.unlockAchievementByTitle(title, currentTime)

                        if (rowsUpdated > 0) {
                            // ✨ Popup und Notification auf Main Thread anzeigen
                            withContext(Dispatchers.Main) {
                                if (context is FragmentActivity) {
                                    PebblesInteractionManager.showAchievementCongrats(context, it.title)
                                }

                                // Show notification if enabled
                                if (preferencesManager.getWarningsEnabled()) {
                                    showAchievementNotification(it)
                                }
                            }

                            // Update user level
                            updateUserLevel()
                        }
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private suspend fun updateUserLevel() {
        withContext(Dispatchers.IO) {
            try {
                val unlockedCount = achievementRepository.getUnlockedAchievementCountSync()

                // Simple level calculation: Level increases with every 2 achievements unlocked
                val newLevel = (unlockedCount / 2) + 1
                val currentLevel = preferencesManager.getUserLevel()

                if (newLevel > currentLevel) {
                    preferencesManager.updateUserLevel(newLevel)

                    // ✨ Pebbles Level-Up Popup auf Main Thread anzeigen
                    withContext(Dispatchers.Main) {
                        if (context is FragmentActivity) {
                            PebblesInteractionManager.showLevelUp(context, newLevel)
                        }
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private fun showAchievementNotification(fitnessMilestone: FitnessMilestone) {
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        // Create notification channel for Android O and above
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                NOTIFICATION_CHANNEL_ID,
                "Achievement Notifications",
                NotificationManager.IMPORTANCE_DEFAULT
            )
            channel.description = "Notifications for unlocked achievements"
            notificationManager.createNotificationChannel(channel)
        }

        // Create intent to launch AchievementsActivity when notification is tapped
        val intent = Intent(context, FitnessMilestonesActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Build notification
        val notification = NotificationCompat.Builder(context, NOTIFICATION_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_refresh) // Replace with appropriate icon
            .setContentTitle("New Achievement Unlocked!")
            .setContentText("${fitnessMilestone.title}: ${fitnessMilestone.description}")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        // Show notification
        notificationManager.notify(NOTIFICATION_ID, notification)
    }
}