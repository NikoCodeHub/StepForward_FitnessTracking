package com.tracking.stepforward.service

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.LiveData
import com.tracking.stepforward.data.fitnessMilestones.FitnessMilestone
import com.tracking.stepforward.repository.IFitnessMilestoneRepository
import com.tracking.stepforward.ui.pebblesInteraction.PebblesInteractionManager
import com.tracking.stepforward.ui.settings.activities.FitnessMilestonesActivity
import com.tracking.stepforward.R
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Service-Klasse für die Verwaltung von Fitness-Belohnungen und Achievement-System.
 * Verwaltet automatische Achievement-Freischaltung, Benachrichtigungen und Level-System
 * basierend auf Schrittzahlen und benutzerdefinierten Zielen.
 *
 * @param context Android-Kontext für System-Services und UI-Interaktionen
 * @param achievementRepository Repository für Achievement-Datenbankoperationen
 */
open class FitnessRewardManager(
    private val context: Context,
    private val achievementRepository: IFitnessMilestoneRepository
) : IFitnessRewardManager {

    private val preferencesManager = UserSettingsManager(context)
    private val ioScope = CoroutineScope(Dispatchers.IO)

    companion object {
        private const val NOTIFICATION_CHANNEL_ID = "achievement_channel"
        private const val NOTIFICATION_ID = 1001
    }

    /**
     * Lädt alle Achievements als LiveData.
     *
     * @return LiveData mit Liste aller FitnessMilestone-Objekte
     */
    override fun getAllAchievements(): LiveData<List<FitnessMilestone>> {
        return achievementRepository.getAllAchievements()
    }

    /**
     * Lädt alle freigeschalteten Achievements als LiveData.
     *
     * @return LiveData mit Liste der freigeschalteten FitnessMilestone-Objekte
     */
    override fun getUnlockedAchievements(): LiveData<List<FitnessMilestone>> {
        return achievementRepository.getUnlockedAchievements()
    }

    /**
     * Lädt alle gesperrten Achievements als LiveData.
     *
     * @return LiveData mit Liste der gesperrten FitnessMilestone-Objekte
     */
    override fun getLockedAchievements(): LiveData<List<FitnessMilestone>> {
        return achievementRepository.getLockedAchievements()
    }

    /**
     * Lädt die Anzahl freigeschalteter Achievements als LiveData.
     *
     * @return LiveData mit Anzahl der freigeschalteten Achievements
     */
    override fun getUnlockedAchievementCount(): LiveData<Int> {
        return achievementRepository.getUnlockedAchievementCount()
    }

    /**
     * Prüft automatisch neue Achievements basierend auf aktueller Gesamtschrittzahl.
     * Schaltet gefundene Achievements frei und zeigt Popup-Benachrichtigungen an.
     *
     * @param totalSteps Aktuelle Gesamtschrittzahl für Achievement-Prüfung
     */
    override fun checkForNewAchievements(totalSteps: Int) {
        ioScope.launch {
            val newlyUnlockedAchievements = achievementRepository.getNewlyUnlockedAchievements(totalSteps)

            if (newlyUnlockedAchievements.isNotEmpty()) {
                val currentTime = System.currentTimeMillis()

                for (achievement in newlyUnlockedAchievements) {
                    achievementRepository.unlockAchievement(achievement.id, currentTime)

                    // UI-Updates auf Main Thread ausführen
                    withContext(Dispatchers.Main) {
                        if (context is FragmentActivity) {
                            PebblesInteractionManager.showAchievementCongrats(context, achievement.title)
                        }

                        if (preferencesManager.getWarningsEnabled()) {
                            showAchievementNotification(achievement)
                        }
                    }
                }

                updateUserLevel()
            }
        }
    }

    /**
     * Prüft Streak-basierte Achievements mit dynamischen Zielen.
     * Berücksichtigt benutzerdefinierte Tages-, Wochen- und Monatsziele.
     *
     * @param currentStreak Aktuelle Streak-Länge in Tagen
     */
    override fun checkStreakAchievements(currentStreak: Int) {
        ioScope.launch {
            val dailyGoal = preferencesManager.getDailyStepGoal()
            val weeklyGoal = preferencesManager.getWeeklyStepGoal()
            val monthlyGoal = preferencesManager.getMonthlyStepGoal()

            when (currentStreak) {
                3 -> updateStreakAchievementForDynamicGoal("Consistent Stepper", dailyGoal * 3)
                7 -> updateStreakAchievementForDynamicGoal("Week-Long Warrior", weeklyGoal)
                30 -> updateStreakAchievementForDynamicGoal("Marathon Month", monthlyGoal)
            }
        }
    }

    /**
     * Aktualisiert Streak-Achievements basierend auf dynamischen Benutzerzielen.
     * Prüft ob Benutzer genügend Schritte für Achievement-Freischaltung erreicht hat.
     *
     * @param achievementTitle Titel des zu prüfenden Achievements
     * @param requiredSteps Erforderliche Schrittanzahl basierend auf Benutzerzielen
     */
    private suspend fun updateStreakAchievementForDynamicGoal(achievementTitle: String, requiredSteps: Int) {
        withContext(Dispatchers.IO) {
            try {
                val achievement = achievementRepository.getAchievementByTitle(achievementTitle)

                achievement?.let {
                    if (!it.isUnlocked) {
                        val currentTotalSteps = preferencesManager.getTotalSteps()

                        if (currentTotalSteps >= requiredSteps) {
                            val currentTime = System.currentTimeMillis()
                            val rowsUpdated = achievementRepository.unlockAchievementByTitle(achievementTitle, currentTime)

                            if (rowsUpdated > 0) {
                                withContext(Dispatchers.Main) {
                                    if (context is FragmentActivity) {
                                        PebblesInteractionManager.showAchievementCongrats(context, it.title)
                                    }

                                    if (preferencesManager.getWarningsEnabled()) {
                                        showAchievementNotification(it)
                                    }
                                }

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
     * Prüft zielbasierte Achievements gegen benutzerdefinierte Tages-, Wochen- und Monatsziele.
     *
     * @param dailySteps Schritte des aktuellen Tages
     * @param weeklySteps Schritte der aktuellen Woche
     * @param monthlySteps Schritte des aktuellen Monats
     */
    override fun checkGoalBasedAchievements(dailySteps: Int, weeklySteps: Int, monthlySteps: Int) {
        ioScope.launch {
            val dailyGoal = preferencesManager.getDailyStepGoal()
            val weeklyGoal = preferencesManager.getWeeklyStepGoal()
            val monthlyGoal = preferencesManager.getMonthlyStepGoal()

            if (dailySteps >= dailyGoal) {
                unlockSpecificAchievement("Daily Goal Achieved")
            }

            if (weeklySteps >= weeklyGoal) {
                unlockSpecificAchievement("Weekly Warrior")
            }

            if (monthlySteps >= monthlyGoal) {
                unlockSpecificAchievement("Monthly Milestone")
            }
        }
    }

    /**
     * Lädt das benutzerdefinierte tägliche Schrittziel.
     *
     * @return Tägliches Schrittziel, Standard: 10.000 Schritte
     */
    override fun getDailyStepGoal(): Int {
        val sharedPrefs = androidx.preference.PreferenceManager.getDefaultSharedPreferences(context)
        return sharedPrefs.getInt("daily_goal", 10000)
    }

    /**
     * Lädt das benutzerdefinierte wöchentliche Schrittziel.
     *
     * @return Wöchentliches Schrittziel, Standard: 70.000 Schritte
     */
    override fun getWeeklyStepGoal(): Int {
        val sharedPrefs = androidx.preference.PreferenceManager.getDefaultSharedPreferences(context)
        return sharedPrefs.getInt("weekly_goal", 70000)
    }

    /**
     * Lädt das benutzerdefinierte monatliche Schrittziel.
     *
     * @return Monatliches Schrittziel, Standard: 300.000 Schritte
     */
    override fun getMonthlyStepGoal(): Int {
        val sharedPrefs = androidx.preference.PreferenceManager.getDefaultSharedPreferences(context)
        return sharedPrefs.getInt("monthly_goal", 300000)
    }

    /**
     * Schaltet ein spezifisches Achievement anhand des Titels frei.
     * Zeigt bei Erfolg Popup und Benachrichtigung an.
     *
     * @param title Titel des freizuschaltenden Achievements
     */
    private suspend fun unlockSpecificAchievement(title: String) {
        withContext(Dispatchers.IO) {
            try {
                val achievement = achievementRepository.getAchievementByTitle(title)

                achievement?.let {
                    if (!it.isUnlocked) {
                        val currentTime = System.currentTimeMillis()
                        val rowsUpdated = achievementRepository.unlockAchievementByTitle(title, currentTime)

                        if (rowsUpdated > 0) {
                            withContext(Dispatchers.Main) {
                                if (context is FragmentActivity) {
                                    PebblesInteractionManager.showAchievementCongrats(context, it.title)
                                }

                                if (preferencesManager.getWarningsEnabled()) {
                                    showAchievementNotification(it)
                                }
                            }

                            updateUserLevel()
                        }
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    /**
     * Aktualisiert das Benutzerlevel basierend auf freigeschalteten Achievements.
     * Berechnet neues Level (alle 2 Achievements = +1 Level) und zeigt Level-Up-Popup an.
     */
    private suspend fun updateUserLevel() {
        withContext(Dispatchers.IO) {
            try {
                val unlockedCount = achievementRepository.getUnlockedAchievementCountSync()

                // Level-Berechnung: Alle 2 Achievements erhöhen das Level um 1
                val newLevel = (unlockedCount / 2) + 1
                val currentLevel = preferencesManager.getUserLevel()

                if (newLevel > currentLevel) {
                    preferencesManager.updateUserLevel(newLevel)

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

    /**
     * Zeigt eine System-Benachrichtigung für freigeschaltete Achievements an.
     * Erstellt Notification Channel für Android O+ und PendingIntent für Activity-Start.
     *
     * @param fitnessMilestone Das freigeschaltete Achievement für die Benachrichtigung
     */
    private fun showAchievementNotification(fitnessMilestone: FitnessMilestone) {
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        // Notification Channel für Android O+ erstellen
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                NOTIFICATION_CHANNEL_ID,
                "Achievement Notifications",
                NotificationManager.IMPORTANCE_DEFAULT
            )
            channel.description = "Notifications for unlocked achievements"
            notificationManager.createNotificationChannel(channel)
        }

        val intent = Intent(context, FitnessMilestonesActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, NOTIFICATION_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_refresh)
            .setContentTitle("New Achievement Unlocked!")
            .setContentText("${fitnessMilestone.title}: ${fitnessMilestone.description}")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        notificationManager.notify(NOTIFICATION_ID, notification)
    }
}