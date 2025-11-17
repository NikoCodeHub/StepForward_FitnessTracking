package com.tracking.stepforward.domain.usecase

import com.tracking.stepforward.domain.model.Achievement
import com.tracking.stepforward.domain.repository.AchievementRepository
import kotlinx.coroutines.flow.first
import javax.inject.Inject

/**
 * Use Case zum Prüfen und Freischalten von Achievements.
 * Vergleicht aktuelle Schritte mit Achievement-Anforderungen.
 */
class CheckAndUnlockAchievementsUseCase @Inject constructor(
    private val achievementRepository: AchievementRepository
) {
    /**
     * Datenklasse für neu freigeschaltete Achievements.
     */
    data class UnlockResult(
        val newlyUnlocked: List<Achievement>,
        val totalUnlocked: Int
    )

    /**
     * Führt den Use Case aus und schaltet berechtigte Achievements frei.
     *
     * @param totalSteps Aktuelle Gesamtschritte des Benutzers
     * @return UnlockResult mit neu freigeschalteten Achievements
     */
    suspend operator fun invoke(totalSteps: Int): UnlockResult {
        val lockedAchievements = achievementRepository.getLockedAchievements().first()
        val newlyUnlocked = mutableListOf<Achievement>()
        val currentTime = System.currentTimeMillis()

        lockedAchievements.forEach { achievement ->
            if (totalSteps >= achievement.requiredSteps) {
                achievementRepository.unlockAchievement(
                    achievementId = achievement.id,
                    unlockedDate = currentTime
                )
                newlyUnlocked.add(achievement.copy(
                    isUnlocked = true,
                    unlockedDate = currentTime
                ))
            }
        }

        val totalUnlockedCount = achievementRepository.getUnlockedAchievementCount()

        return UnlockResult(
            newlyUnlocked = newlyUnlocked,
            totalUnlocked = totalUnlockedCount
        )
    }
}
