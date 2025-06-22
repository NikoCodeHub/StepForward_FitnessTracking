package com.example.stepforward_snapshot_10.repository

import androidx.lifecycle.LiveData
import com.example.stepforward_snapshot_10.data.achievement.Achievement
import com.example.stepforward_snapshot_10.data.achievement.AchievementDao
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class AchievementRepository(private val achievementDao: AchievementDao) : IAchievementRepository {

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

    override suspend fun getAllAchievementsSync(): List<Achievement> {
        return withContext(Dispatchers.IO) {
            achievementDao.getAllAchievementsSync()
        }
    }

    override suspend fun getUnlockedAchievementCountSync(): Int {
        return withContext(Dispatchers.IO) {
            achievementDao.getUnlockedAchievementCountSync()
        }
    }

    override suspend fun getAchievementByTitle(title: String): Achievement? {
        return withContext(Dispatchers.IO) {
            achievementDao.getAchievementByTitle(title)
        }
    }

    override suspend fun getNewlyUnlockedAchievements(steps: Int): List<Achievement> {
        return withContext(Dispatchers.IO) {
            achievementDao.getNewlyUnlockedAchievements(steps)
        }
    }

    override suspend fun unlockAchievement(achievementId: Int, timestamp: Long) {
        withContext(Dispatchers.IO) {
            achievementDao.unlockAchievement(achievementId, timestamp)
        }
    }

    override suspend fun unlockAchievementByTitle(title: String, timestamp: Long): Int {
        return withContext(Dispatchers.IO) {
            achievementDao.unlockAchievementByTitle(title, timestamp)
        }
    }

    override suspend fun insertAchievement(achievement: Achievement) {
        withContext(Dispatchers.IO) {
            achievementDao.insert(achievement)
        }
    }

    override suspend fun insertAllAchievements(achievements: List<Achievement>) {
        withContext(Dispatchers.IO) {
            achievementDao.insertAll(achievements)
        }
    }

    override suspend fun updateAchievement(achievement: Achievement) {
        withContext(Dispatchers.IO) {
            achievementDao.update(achievement)
        }
    }
}