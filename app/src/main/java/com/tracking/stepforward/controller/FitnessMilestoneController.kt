package com.tracking.stepforward.controller

import androidx.lifecycle.LiveData
import com.tracking.stepforward.data.fitnessMilestones.FitnessMilestone
import com.tracking.stepforward.repository.IFitnessMilestoneRepository
import com.tracking.stepforward.service.IFitnessRewardManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * Controller zur Verwaltung von Fitness-Meilensteinen und Erfolgen.
 * Verwaltet das Freischalten, Abrufen und Aktualisieren von Achievements
 * basierend auf Schrittzahlen, Streaks und Zielerreichungen.
 *
 * @param achievementRepository Repository für den Datenzugriff auf Achievements
 * @param achievementManager Service für die Achievement-Logik und Belohnungen
 */
class FitnessMilestoneController(
    private val achievementRepository: IFitnessMilestoneRepository,
    private val achievementManager: IFitnessRewardManager
) : IFitnessMilestoneController {

    private val controllerScope = CoroutineScope(Dispatchers.Main)

    /**
     * Ruft alle Achievements ab.
     *
     * @return LiveData mit der Liste aller Achievements
     */
    override fun getAllAchievements(): LiveData<List<FitnessMilestone>> {
        return achievementRepository.getAllAchievements()
    }

    /**
     * Ruft nur freigeschaltete Achievements ab.
     *
     * @return LiveData mit der Liste der freigeschalteten Achievements
     */
    override fun getUnlockedAchievements(): LiveData<List<FitnessMilestone>> {
        return achievementRepository.getUnlockedAchievements()
    }

    /**
     * Ruft nur gesperrte Achievements ab.
     *
     * @return LiveData mit der Liste der noch nicht freigeschalteten Achievements
     */
    override fun getLockedAchievements(): LiveData<List<FitnessMilestone>> {
        return achievementRepository.getLockedAchievements()
    }

    /**
     * Ruft die Anzahl der freigeschalteten Achievements ab.
     *
     * @return LiveData mit der Anzahl der freigeschalteten Achievements
     */
    override fun getUnlockedAchievementCount(): LiveData<Int> {
        return achievementRepository.getUnlockedAchievementCount()
    }

    /**
     * Prüft und schaltet neue Achievements basierend auf der Gesamtschrittzahl frei.
     *
     * @param totalSteps Die Gesamtanzahl der Schritte
     */
    override fun checkAndUnlockStepAchievements(totalSteps: Int) {
        achievementManager.checkForNewAchievements(totalSteps)
    }

    /**
     * Prüft und schaltet Streak-basierte Achievements frei.
     *
     * @param currentStreak Die aktuelle Anzahl aufeinanderfolgender Tage mit erreichtem Ziel
     */
    override fun checkAndUnlockStreakAchievements(currentStreak: Int) {
        achievementManager.checkStreakAchievements(currentStreak)
    }

    /**
     * Prüft Goal-basierte Achievements mit aktuellen Schrittzahlen.
     *
     * @param dailySteps Die Schritte des aktuellen Tages
     * @param weeklySteps Die Schritte der aktuellen Woche
     * @param monthlySteps Die Schritte des aktuellen Monats
     */
    fun checkAndUnlockGoalAchievements(dailySteps: Int, weeklySteps: Int, monthlySteps: Int) {
        if (achievementManager is com.tracking.stepforward.service.FitnessRewardManager) {
            achievementManager.checkGoalBasedAchievements(dailySteps, weeklySteps, monthlySteps)
        }
    }

    /**
     * Umfassende Achievement-Prüfung für alle Kategorien.
     * Sollte aufgerufen werden, wenn sich Schritte oder Streaks ändern.
     *
     * @param totalSteps Die Gesamtanzahl der Schritte
     * @param currentStreak Die aktuelle Streak-Anzahl
     * @param dailySteps Die Schritte des aktuellen Tages
     * @param weeklySteps Die Schritte der aktuellen Woche
     * @param monthlySteps Die Schritte des aktuellen Monats
     */
    fun checkAllAchievements(
        totalSteps: Int,
        currentStreak: Int,
        dailySteps: Int,
        weeklySteps: Int,
        monthlySteps: Int
    ) {
        checkAndUnlockStepAchievements(totalSteps)
        checkAndUnlockStreakAchievements(currentStreak)
        checkAndUnlockGoalAchievements(dailySteps, weeklySteps, monthlySteps)
    }

    /**
     * Manuelles Freischalten eines Achievements anhand der ID.
     *
     * @param achievementId Die ID des freizuschaltenden Achievements
     */
    override fun unlockAchievementManually(achievementId: Int) {
        controllerScope.launch {
            val currentTime = System.currentTimeMillis()
            achievementRepository.unlockAchievement(achievementId, currentTime)
        }
    }

    /**
     * Manuelles Freischalten eines Achievements anhand des Titels.
     *
     * @param title Der Titel des freizuschaltenden Achievements
     */
    override fun unlockAchievementByTitle(title: String) {
        controllerScope.launch {
            val currentTime = System.currentTimeMillis()
            achievementRepository.unlockAchievementByTitle(title, currentTime)
        }
    }

    /**
     * Hinzufügen eines neuen Achievements zur Datenbank.
     *
     * @param fitnessMilestone Das hinzuzufügende Achievement
     */
    override fun addNewAchievement(fitnessMilestone: FitnessMilestone) {
        controllerScope.launch {
            achievementRepository.insertAchievement(fitnessMilestone)
        }
    }

    /**
     * Hinzufügen mehrerer Achievements zur Datenbank.
     *
     * @param fitnessMilestones Die Liste der hinzuzufügenden Achievements
     */
    override fun addMultipleAchievements(fitnessMilestones: List<FitnessMilestone>) {
        controllerScope.launch {
            achievementRepository.insertAllAchievements(fitnessMilestones)
        }
    }

    /**
     * Aktualisierung eines bestehenden Achievements.
     *
     * @param fitnessMilestone Das zu aktualisierende Achievement
     */
    override fun updateAchievement(fitnessMilestone: FitnessMilestone) {
        controllerScope.launch {
            achievementRepository.updateAchievement(fitnessMilestone)
        }
    }

    /**
     * Synchrone Abfrage eines Achievements anhand des Titels.
     *
     * @param title Der Titel des gesuchten Achievements
     * @return Das Achievement oder null falls nicht gefunden
     */
    override suspend fun getAchievementByTitle(title: String): FitnessMilestone? {
        return achievementRepository.getAchievementByTitle(title)
    }

    /**
     * Synchrone Abfrage aller Achievements.
     *
     * @return Liste aller Achievements
     */
    override suspend fun getAllAchievementsSync(): List<FitnessMilestone> {
        return achievementRepository.getAllAchievementsSync()
    }

    // Test-Methoden für synchrone Operationen

    /**
     * Synchrone Version für Step-Achievements.
     * Prüft direkt über das Repository ohne den Achievement-Manager.
     *
     * @param totalSteps Die Gesamtanzahl der Schritte
     */
    suspend fun checkAndUnlockStepAchievementsSync(totalSteps: Int) {
        val allAchievements = achievementRepository.getAllAchievementsSync()
        val currentTime = System.currentTimeMillis()

        allAchievements.forEach { achievement ->
            if (!achievement.isUnlocked && totalSteps >= achievement.requiredSteps) {
                achievementRepository.unlockAchievement(achievement.id.toInt(), currentTime)
            }
        }
    }

    /**
     * Synchrone Version für Goal-Achievements.
     * Verwendet Fallback-Werte falls der Achievement-Manager nicht verfügbar ist.
     *
     * @param dailySteps Die Schritte des aktuellen Tages
     * @param weeklySteps Die Schritte der aktuellen Woche
     * @param monthlySteps Die Schritte des aktuellen Monats
     */
    suspend fun checkAndUnlockGoalAchievementsSync(
        dailySteps: Int,
        weeklySteps: Int,
        monthlySteps: Int
    ) {
        val allAchievements = achievementRepository.getAllAchievementsSync()
        val currentTime = System.currentTimeMillis()

        // Hole die aktuellen Ziele mit Fallback-Werten
        val dailyGoal = if (achievementManager is com.tracking.stepforward.service.FitnessRewardManager) {
            achievementManager.getDailyStepGoal()
        } else {
            10000
        }

        val weeklyGoal = if (achievementManager is com.tracking.stepforward.service.FitnessRewardManager) {
            achievementManager.getWeeklyStepGoal()
        } else {
            70000
        }

        val monthlyGoal = if (achievementManager is com.tracking.stepforward.service.FitnessRewardManager) {
            achievementManager.getMonthlyStepGoal()
        } else {
            300000
        }

        allAchievements.forEach { achievement ->
            if (!achievement.isUnlocked) {
                val shouldUnlock = when (achievement.title) {
                    "Daily Goal Achieved" -> dailySteps >= dailyGoal
                    "Weekly Goal Achieved" -> weeklySteps >= weeklyGoal
                    "Monthly Goal Achieved" -> monthlySteps >= monthlyGoal
                    else -> false
                }

                if (shouldUnlock) {
                    achievementRepository.unlockAchievement(achievement.id.toInt(), currentTime)
                }
            }
        }
    }

    /**
     * Synchrone Version für Streak-Achievements.
     *
     * @param currentStreak Die aktuelle Streak-Anzahl
     */
    suspend fun checkAndUnlockStreakAchievementsSync(currentStreak: Int) {
        val allAchievements = achievementRepository.getAllAchievementsSync()
        val currentTime = System.currentTimeMillis()

        allAchievements.forEach { achievement ->
            if (!achievement.isUnlocked) {
                val shouldUnlock = when (achievement.title) {
                    "Consistent Stepper" -> currentStreak >= 3
                    "Week Warrior" -> currentStreak >= 7
                    "Monthly Master" -> currentStreak >= 30
                    else -> false
                }

                if (shouldUnlock) {
                    achievementRepository.unlockAchievement(achievement.id.toInt(), currentTime)
                }
            }
        }
    }

    /**
     * Synchrone Version für manuelles Freischalten anhand der ID.
     *
     * @param achievementId Die ID des freizuschaltenden Achievements
     */
    suspend fun unlockAchievementManuallySync(achievementId: Long) {
        val currentTime = System.currentTimeMillis()
        achievementRepository.unlockAchievement(achievementId.toInt(), currentTime)
    }

    /**
     * Synchrone Version für manuelles Freischalten anhand des Titels.
     *
     * @param title Der Titel des freizuschaltenden Achievements
     */
    suspend fun unlockAchievementByTitleSync(title: String) {
        val currentTime = System.currentTimeMillis()
        achievementRepository.unlockAchievementByTitle(title, currentTime)
    }

    /**
     * Synchrone Version für das Hinzufügen eines neuen Achievements.
     *
     * @param fitnessMilestone Das hinzuzufügende Achievement
     */
    suspend fun addNewAchievementSync(fitnessMilestone: FitnessMilestone) {
        achievementRepository.insertAchievement(fitnessMilestone)
    }

    /**
     * Synchrone Version für das Aktualisieren eines Achievements.
     *
     * @param fitnessMilestone Das zu aktualisierende Achievement
     */
    suspend fun updateAchievementSync(fitnessMilestone: FitnessMilestone) {
        achievementRepository.updateAchievement(fitnessMilestone)
    }

    /**
     * Synchrone Version für das Hinzufügen mehrerer Achievements.
     *
     * @param fitnessMilestones Die Liste der hinzuzufügenden Achievements
     */
    suspend fun addMultipleAchievementsSync(fitnessMilestones: List<FitnessMilestone>) {
        achievementRepository.insertAllAchievements(fitnessMilestones)
    }

    /**
     * Umfassende synchrone Achievement-Prüfung für alle Kategorien.
     *
     * @param totalSteps Die Gesamtanzahl der Schritte
     * @param currentStreak Die aktuelle Streak-Anzahl
     * @param dailySteps Die Schritte des aktuellen Tages
     * @param weeklySteps Die Schritte der aktuellen Woche
     * @param monthlySteps Die Schritte des aktuellen Monats
     */
    suspend fun checkAllAchievementsSync(
        totalSteps: Int,
        currentStreak: Int,
        dailySteps: Int,
        weeklySteps: Int,
        monthlySteps: Int
    ) {
        checkAndUnlockStepAchievementsSync(totalSteps)
        checkAndUnlockStreakAchievementsSync(currentStreak)
        checkAndUnlockGoalAchievementsSync(dailySteps, weeklySteps, monthlySteps)
    }
}