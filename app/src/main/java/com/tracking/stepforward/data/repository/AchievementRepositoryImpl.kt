package com.tracking.stepforward.data.repository

import com.tracking.stepforward.data.local.dao.AchievementDao
import com.tracking.stepforward.data.repository.mapper.toDomainModel
import com.tracking.stepforward.data.repository.mapper.toDomainModelList
import com.tracking.stepforward.data.repository.mapper.toEntity
import com.tracking.stepforward.data.repository.mapper.toEntityList
import com.tracking.stepforward.domain.model.Achievement
import com.tracking.stepforward.domain.repository.AchievementRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Implementierung des AchievementRepository.
 * Verwaltet Achievements aus der lokalen Datenbank.
 *
 * @param achievementDao DAO für Datenbankoperationen
 */
@Singleton
class AchievementRepositoryImpl @Inject constructor(
    private val achievementDao: AchievementDao
) : AchievementRepository {

    override suspend fun saveAchievement(achievement: Achievement): Long {
        return achievementDao.insertAchievement(achievement.toEntity())
    }

    override suspend fun saveAchievements(achievements: List<Achievement>) {
        achievementDao.insertAchievements(achievements.toEntityList())
    }

    override suspend fun updateAchievement(achievement: Achievement) {
        achievementDao.updateAchievement(achievement.toEntity())
    }

    override fun getAllAchievements(): Flow<List<Achievement>> {
        return achievementDao.getAllAchievements()
            .map { entities -> entities.toDomainModelList() }
    }

    override fun getUnlockedAchievements(): Flow<List<Achievement>> {
        return achievementDao.getUnlockedAchievements()
            .map { entities -> entities.toDomainModelList() }
    }

    override fun getLockedAchievements(): Flow<List<Achievement>> {
        return achievementDao.getLockedAchievements()
            .map { entities -> entities.toDomainModelList() }
    }

    override suspend fun unlockAchievement(achievementId: Int, unlockedDate: Long) {
        achievementDao.unlockAchievement(achievementId, unlockedDate)
    }

    override suspend fun getUnlockedAchievementCount(): Int {
        return achievementDao.getUnlockedAchievementCount()
    }
}
