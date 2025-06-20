package com.example.stepforward_snapshot_10.service

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.lifecycle.LiveData
import com.example.stepforward_snapshot_10.R
import com.example.stepforward_snapshot_10.data.achievement.Achievement
import com.example.stepforward_snapshot_10.data.achievement.AchievementDatabase
import com.example.stepforward_snapshot_10.ui.settings.activities.AchievementsActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class AchievementManager(private val context: Context) : IAchievementManager {

    private val achievementDao = AchievementDatabase.getDatabase(context).achievementDao()
    private val preferencesManager = PreferencesManager(context)
    private val ioScope = CoroutineScope(Dispatchers.IO)

    companion object {
        private const val NOTIFICATION_CHANNEL_ID = "achievement_channel"
        private const val NOTIFICATION_ID = 1001
    }

    override fun getAllAchievements(): LiveData<List<Achievement>> {
        return achievementDao.getAllAchievements()
    }

    override fun getUnlockedAchievements(): LiveData<List<Achievement>> {
        return achievementDao.getUnlockedAchievements()
    }

    override fun getLockedAchievements(): LiveData<List<Achievement>> {
        return achievementDao.getLockedAchievements()
    }

    override fun getUnlockedAchievementCount(): LiveData<Int> {
        return achievementDao.getUnlockedAchievementCount()
    }

    /**
     * Check if any new achievements should be unlocked based on the current step count
     */
    override fun checkForNewAchievements(totalSteps: Int) {
        ioScope.launch {
            val newlyUnlockedAchievements = achievementDao.getNewlyUnlockedAchievements(totalSteps)

            if (newlyUnlockedAchievements.isNotEmpty()) {
                val currentTime = System.currentTimeMillis()

                // Unlock achievements in the database
                for (achievement in newlyUnlockedAchievements) {
                    achievementDao.unlockAchievement(achievement.id, currentTime)

                    // Show notification if enabled
                    if (preferencesManager.getWarningsEnabled()) {
                        showAchievementNotification(achievement)
                    }
                }

                // Calculate user level based on unlocked achievements
                updateUserLevel()
            }
        }
    }

    /**
     * Check if streak-based achievements should be unlocked
     */
    override fun checkStreakAchievements(currentStreak: Int) {
        ioScope.launch {
            when (currentStreak) {
                3 -> unlockSpecificAchievement("Consistent Stepper")
                7 -> unlockSpecificAchievement("Week-Long Warrior")
                30 -> unlockSpecificAchievement("Marathon Month")
            }
        }
    }

    private suspend fun unlockSpecificAchievement(title: String) {
        withContext(Dispatchers.IO) {
            try {
                // Finde das Achievement mit dem entsprechenden Titel
                val achievement = achievementDao.getAchievementByTitle(title)

                achievement?.let {
                    if (!it.isUnlocked) {
                        val currentTime = System.currentTimeMillis()
                        val rowsUpdated = achievementDao.unlockAchievementByTitle(title, currentTime)

                        if (rowsUpdated > 0) {
                            // Show notification if enabled
                            if (preferencesManager.getWarningsEnabled()) {
                                showAchievementNotification(it)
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
                // Get current unlocked count synchron
                val unlockedCount = achievementDao.getUnlockedAchievementCountSync()

                // Simple level calculation: Level increases with every 2 achievements unlocked
                val newLevel = (unlockedCount / 2) + 1

                if (newLevel > preferencesManager.getUserLevel()) {
                    preferencesManager.updateUserLevel(newLevel)
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private fun showAchievementNotification(achievement: Achievement) {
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
        val intent = Intent(context, AchievementsActivity::class.java)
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
            .setContentText("${achievement.title}: ${achievement.description}")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        // Show notification
        notificationManager.notify(NOTIFICATION_ID, notification)
    }
}