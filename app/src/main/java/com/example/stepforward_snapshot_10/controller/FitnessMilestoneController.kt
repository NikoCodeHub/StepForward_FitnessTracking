package com.example.stepforward_snapshot_10.controller

import androidx.lifecycle.LiveData
import com.example.stepforward_snapshot_10.data.fitnessMilestones.FitnessMilestone
import com.example.stepforward_snapshot_10.repository.IFitnessMilestoneRepository
import com.example.stepforward_snapshot_10.service.IFitnessRewardManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class FitnessMilestoneController(
    private val achievementRepository: IFitnessMilestoneRepository,
    private val achievementManager: IFitnessRewardManager
) : IFitnessMilestoneController {

    private val controllerScope = CoroutineScope(Dispatchers.Main)

    /**
     * Ruft alle Achievements ab
     */
    override fun getAllAchievements(): LiveData<List<FitnessMilestone>> {
        return achievementRepository.getAllAchievements()
    }

    /**
     * Ruft nur freigeschaltete Achievements ab
     */
    override fun getUnlockedAchievements(): LiveData<List<FitnessMilestone>> {
        return achievementRepository.getUnlockedAchievements()
    }

    /**
     * Ruft nur gesperrte Achievements ab
     */
    override fun getLockedAchievements(): LiveData<List<FitnessMilestone>> {
        return achievementRepository.getLockedAchievements()
    }

    /**
     * Ruft die Anzahl der freigeschalteten Achievements ab
     */
    override fun getUnlockedAchievementCount(): LiveData<Int> {
        return achievementRepository.getUnlockedAchievementCount()
    }

    /**
     * Prüft und schaltet neue Achievements basierend auf Schrittzahl frei
     */
    override fun checkAndUnlockStepAchievements(totalSteps: Int) {
        achievementManager.checkForNewAchievements(totalSteps)
    }

    /**
     * Prüft und schaltet Streak-basierte Achievements frei
     */
    override fun checkAndUnlockStreakAchievements(currentStreak: Int) {
        achievementManager.checkStreakAchievements(currentStreak)
    }

    /**
     * ✨ NEUE METHODE: Prüft Goal-basierte Achievements mit aktuellen Schrittzahlen
     */
    fun checkAndUnlockGoalAchievements(dailySteps: Int, weeklySteps: Int, monthlySteps: Int) {
        if (achievementManager is com.example.stepforward_snapshot_10.service.FitnessRewardManager) {
            achievementManager.checkGoalBasedAchievements(dailySteps, weeklySteps, monthlySteps)
        }
    }

    /**
     * ✨ ERWEITERTE METHODE: Umfassende Achievement-Prüfung
     * Diese Methode sollte aufgerufen werden, wenn sich Schritte oder Streaks ändern
     */
    fun checkAllAchievements(
        totalSteps: Int,
        currentStreak: Int,
        dailySteps: Int,
        weeklySteps: Int,
        monthlySteps: Int
    ) {
        // Schritt-basierte Achievements prüfen
        checkAndUnlockStepAchievements(totalSteps)

        // Streak-basierte Achievements prüfen (jetzt mit dynamischen Zielen)
        checkAndUnlockStreakAchievements(currentStreak)

        // Goal-basierte Achievements prüfen
        checkAndUnlockGoalAchievements(dailySteps, weeklySteps, monthlySteps)
    }

    /**
     * Manuelles Freischalten eines Achievements (z.B. für spezielle Events)
     */
    override fun unlockAchievementManually(achievementId: Int) {
        controllerScope.launch {
            val currentTime = System.currentTimeMillis()
            achievementRepository.unlockAchievement(achievementId, currentTime)
        }
    }

    /**
     * Manuelles Freischalten eines Achievements nach Titel
     */
    override fun unlockAchievementByTitle(title: String) {
        controllerScope.launch {
            val currentTime = System.currentTimeMillis()
            achievementRepository.unlockAchievementByTitle(title, currentTime)
        }
    }

    /**
     * Hinzufügen eines neuen Achievements zur Datenbank
     */
    override fun addNewAchievement(fitnessMilestone: FitnessMilestone) {
        controllerScope.launch {
            achievementRepository.insertAchievement(fitnessMilestone)
        }
    }

    /**
     * Hinzufügen mehrerer Achievements zur Datenbank
     */
    override fun addMultipleAchievements(fitnessMilestones: List<FitnessMilestone>) {
        controllerScope.launch {
            achievementRepository.insertAllAchievements(fitnessMilestones)
        }
    }

    /**
     * Update eines bestehenden Achievements
     */
    override fun updateAchievement(fitnessMilestone: FitnessMilestone) {
        controllerScope.launch {
            achievementRepository.updateAchievement(fitnessMilestone)
        }
    }

    /**
     * Synchrone Abfrage eines Achievements nach Titel (für interne Verwendung)
     */
    override suspend fun getAchievementByTitle(title: String): FitnessMilestone? {
        return achievementRepository.getAchievementByTitle(title)
    }

    /**
     * Synchrone Abfrage aller Achievements (für interne Verwendung)
     */
    override suspend fun getAllAchievementsSync(): List<FitnessMilestone> {
        return achievementRepository.getAllAchievementsSync()
    }

    // ✅ NEUE SYNCHRONE METHODEN FÜR TESTS ✅

    /**
     * 🧪 TEST-METHODE: Synchrone Version für Step-Achievements
     * Wartet auf Completion der Operation
     */
    suspend fun checkAndUnlockStepAchievementsSync(totalSteps: Int) {
        // Direkt über Repository - synchron
        val allAchievements = achievementRepository.getAllAchievementsSync()
        val currentTime = System.currentTimeMillis()

        allAchievements.forEach { achievement ->
            if (!achievement.isUnlocked && totalSteps >= achievement.requiredSteps) {
                achievementRepository.unlockAchievement(achievement.id.toInt(), currentTime)
            }
        }
    }

    /**
     * 🧪 TEST-METHODE: Synchrone Version für Goal-Achievements
     * Wartet auf Completion der Operation
     */
    suspend fun checkAndUnlockGoalAchievementsSync(
        dailySteps: Int,
        weeklySteps: Int,
        monthlySteps: Int
    ) {
        val allAchievements = achievementRepository.getAllAchievementsSync()
        val currentTime = System.currentTimeMillis()

        // Hole die aktuellen Ziele (verwende echte SharedPreferences falls AchievementManager verfügbar)
        val dailyGoal = if (achievementManager is com.example.stepforward_snapshot_10.service.FitnessRewardManager) {
            achievementManager.getDailyStepGoal()
        } else {
            10000 // Fallback
        }

        val weeklyGoal = if (achievementManager is com.example.stepforward_snapshot_10.service.FitnessRewardManager) {
            achievementManager.getWeeklyStepGoal()
        } else {
            70000 // Fallback
        }

        val monthlyGoal = if (achievementManager is com.example.stepforward_snapshot_10.service.FitnessRewardManager) {
            achievementManager.getMonthlyStepGoal()
        } else {
            300000 // Fallback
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
     * 🧪 TEST-METHODE: Synchrone Version für Streak-Achievements
     * Wartet auf Completion der Operation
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
     * 🧪 TEST-METHODE: Synchrone Version für manuelles Freischalten
     * Wartet auf Completion der Operation
     */
    suspend fun unlockAchievementManuallySync(achievementId: Long) {
        val currentTime = System.currentTimeMillis()
        achievementRepository.unlockAchievement(achievementId.toInt(), currentTime)
    }

    /**
     * 🧪 TEST-METHODE: Synchrone Version für manuelles Freischalten nach Titel
     * Wartet auf Completion der Operation
     */
    suspend fun unlockAchievementByTitleSync(title: String) {
        val currentTime = System.currentTimeMillis()
        achievementRepository.unlockAchievementByTitle(title, currentTime)
    }

    /**
     * 🧪 TEST-METHODE: Synchrone Version für Achievement hinzufügen
     * Wartet auf Completion der Operation
     */
    suspend fun addNewAchievementSync(fitnessMilestone: FitnessMilestone) {
        achievementRepository.insertAchievement(fitnessMilestone)
    }

    /**
     * 🧪 TEST-METHODE: Synchrone Version für Achievement aktualisieren
     * Wartet auf Completion der Operation
     */
    suspend fun updateAchievementSync(fitnessMilestone: FitnessMilestone) {
        achievementRepository.updateAchievement(fitnessMilestone)
    }

    /**
     * 🧪 TEST-METHODE: Synchrone Version für mehrere Achievements hinzufügen
     * Wartet auf Completion der Operation
     */
    suspend fun addMultipleAchievementsSync(fitnessMilestones: List<FitnessMilestone>) {
        achievementRepository.insertAllAchievements(fitnessMilestones)
    }

    /**
     * 🧪 TEST-METHODE: Umfassende synchrone Achievement-Prüfung
     * Führt alle Prüfungen synchron aus
     */
    suspend fun checkAllAchievementsSync(
        totalSteps: Int,
        currentStreak: Int,
        dailySteps: Int,
        weeklySteps: Int,
        monthlySteps: Int
    ) {
        // Alle Prüfungen synchron ausführen
        checkAndUnlockStepAchievementsSync(totalSteps)
        checkAndUnlockStreakAchievementsSync(currentStreak)
        checkAndUnlockGoalAchievementsSync(dailySteps, weeklySteps, monthlySteps)
    }
}