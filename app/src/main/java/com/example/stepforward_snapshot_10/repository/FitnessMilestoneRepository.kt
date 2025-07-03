package com.example.stepforward_snapshot_10.repository

import androidx.lifecycle.LiveData
import com.example.stepforward_snapshot_10.data.fitnessMilestones.FitnessMilestone
import com.example.stepforward_snapshot_10.data.fitnessMilestones.FitnessMilestoneDao
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class FitnessMilestoneRepository(private val fitnessMilestoneDao: FitnessMilestoneDao) : IFitnessMilestoneRepository {

    override fun getAllAchievements(): LiveData<List<FitnessMilestone>> {
        return fitnessMilestoneDao.getAllAchievements()
    }

    override fun getUnlockedAchievements(): LiveData<List<FitnessMilestone>> {
        return fitnessMilestoneDao.getUnlockedAchievements()
    }

    override fun getLockedAchievements(): LiveData<List<FitnessMilestone>> {
        return fitnessMilestoneDao.getLockedAchievements()
    }

    override fun getUnlockedAchievementCount(): LiveData<Int> {
        return fitnessMilestoneDao.getUnlockedAchievementCount()
    }

    override suspend fun getAllAchievementsSync(): List<FitnessMilestone> {
        return withContext(Dispatchers.IO) {
            fitnessMilestoneDao.getAllAchievementsSync()
        }
    }

    override suspend fun getUnlockedAchievementCountSync(): Int {
        return withContext(Dispatchers.IO) {
            fitnessMilestoneDao.getUnlockedAchievementCountSync()
        }
    }

    override suspend fun getAchievementByTitle(title: String): FitnessMilestone? {
        return withContext(Dispatchers.IO) {
            fitnessMilestoneDao.getAchievementByTitle(title)
        }
    }

    override suspend fun getNewlyUnlockedAchievements(steps: Int): List<FitnessMilestone> {
        return withContext(Dispatchers.IO) {
            fitnessMilestoneDao.getNewlyUnlockedAchievements(steps)
        }
    }

    override suspend fun unlockAchievement(achievementId: Int, timestamp: Long) {
        withContext(Dispatchers.IO) {
            fitnessMilestoneDao.unlockAchievement(achievementId, timestamp)
        }
    }

    override suspend fun unlockAchievementByTitle(title: String, timestamp: Long): Int {
        return withContext(Dispatchers.IO) {
            fitnessMilestoneDao.unlockAchievementByTitle(title, timestamp)
        }
    }

    override suspend fun insertAchievement(fitnessMilestone: FitnessMilestone) {
        withContext(Dispatchers.IO) {
            fitnessMilestoneDao.insert(fitnessMilestone)
        }
    }

    override suspend fun insertAllAchievements(fitnessMilestones: List<FitnessMilestone>) {
        withContext(Dispatchers.IO) {
            fitnessMilestoneDao.insertAll(fitnessMilestones)
        }
    }

    override suspend fun updateAchievement(fitnessMilestone: FitnessMilestone) {
        withContext(Dispatchers.IO) {
            fitnessMilestoneDao.update(fitnessMilestone)
        }
    }
}