package com.example.stepforward_snapshot_10.service

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Handler
import android.os.Looper
import androidx.core.app.NotificationCompat
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.LiveData
import com.example.stepforward_snapshot_10.R
import com.example.stepforward_snapshot_10.data.achievement.Achievement
import com.example.stepforward_snapshot_10.repository.IAchievementRepository
import com.example.stepforward_snapshot_10.ui.popup.PebblesPopupManager
import com.example.stepforward_snapshot_10.ui.settings.activities.AchievementsActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class AchievementManager(
    private val context: Context,
    private val achievementRepository: IAchievementRepository
) : IAchievementManager {

    private val preferencesManager = PreferencesManager(context)
    private val ioScope = CoroutineScope(Dispatchers.IO)

    companion object {
        private const val NOTIFICATION_CHANNEL_ID = "achievement_channel"
        private const val NOTIFICATION_ID = 1001
    }

    override fun getAllAchievements(): LiveData<List<Achievement>> {
        return achievementRepository.getAllAchievements()
    }

    override fun getUnlockedAchievements(): LiveData<List<Achievement>> {
        return achievementRepository.getUnlockedAchievements()
    }

    override fun getLockedAchievements(): LiveData<List<Achievement>> {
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

                    // ✨ NEUE FUNKTIONALITÄT: Pebbles-Popup anzeigen
                    if (context is FragmentActivity) {
                        Handler(Looper.getMainLooper()).post {
                            PebblesPopupManager.showAchievementCongrats(context, achievement.title)
                        }
                    }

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
                val achievement = achievementRepository.getAchievementByTitle(title)

                achievement?.let {
                    if (!it.isUnlocked) {
                        val currentTime = System.currentTimeMillis()
                        val rowsUpdated = achievementRepository.unlockAchievementByTitle(title, currentTime)

                        if (rowsUpdated > 0) {
                            // ✨ NEUE FUNKTIONALITÄT: Pebbles-Popup anzeigen
                            if (context is FragmentActivity) {
                                Handler(Looper.getMainLooper()).post {
                                    PebblesPopupManager.showAchievementCongrats(context, it.title)
                                }
                            }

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
                val unlockedCount = achievementRepository.getUnlockedAchievementCountSync()

                // Simple level calculation: Level increases with every 2 achievements unlocked
                val newLevel = (unlockedCount / 2) + 1
                val currentLevel = preferencesManager.getUserLevel()

                if (newLevel > currentLevel) {
                    preferencesManager.updateUserLevel(newLevel)

                    // Pebbles Level-Up Popup anzeigen
                    if (context is FragmentActivity) {
                        Handler(Looper.getMainLooper()).post {
                            PebblesPopupManager.showLevelUp(context, newLevel)
                        }
                    }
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
