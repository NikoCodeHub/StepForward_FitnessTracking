package com.example.stepforward_snapshot_10.controller

import androidx.lifecycle.LiveData
import com.example.stepforward_snapshot_10.data.achievement.Achievement
import com.example.stepforward_snapshot_10.repository.IAchievementRepository

import com.example.stepforward_snapshot_10.service.IAchievementManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class AchievementController(
    private val achievementRepository: IAchievementRepository,
    private val achievementManager: IAchievementManager
) : IAchievementController {

    private val controllerScope = CoroutineScope(Dispatchers.Main)

    /**
     * Ruft alle Achievements ab
     */
    override fun getAllAchievements(): LiveData<List<Achievement>> {
        return achievementRepository.getAllAchievements()
    }

    /**
     * Ruft nur freigeschaltete Achievements ab
     */
    override fun getUnlockedAchievements(): LiveData<List<Achievement>> {
        return achievementRepository.getUnlockedAchievements()
    }

    /**
     * Ruft nur gesperrte Achievements ab
     */
    override fun getLockedAchievements(): LiveData<List<Achievement>> {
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
    override fun addNewAchievement(achievement: Achievement) {
        controllerScope.launch {
            achievementRepository.insertAchievement(achievement)
        }
    }

    /**
     * Hinzufügen mehrerer Achievements zur Datenbank
     */
    override fun addMultipleAchievements(achievements: List<Achievement>) {
        controllerScope.launch {
            achievementRepository.insertAllAchievements(achievements)
        }
    }

    /**
     * Update eines bestehenden Achievements
     */
    override fun updateAchievement(achievement: Achievement) {
        controllerScope.launch {
            achievementRepository.updateAchievement(achievement)
        }
    }

    /**
     * Synchrone Abfrage eines Achievements nach Titel (für interne Verwendung)
     */
    override suspend fun getAchievementByTitle(title: String): Achievement? {
        return achievementRepository.getAchievementByTitle(title)
    }

    /**
     * Synchrone Abfrage aller Achievements (für interne Verwendung)
     */
    override suspend fun getAllAchievementsSync(): List<Achievement> {
        return achievementRepository.getAllAchievementsSync()
    }
}