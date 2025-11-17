package com.tracking.stepforward.data.repository

import com.tracking.stepforward.data.local.dao.UserProfileDao
import com.tracking.stepforward.data.repository.mapper.toDomainModel
import com.tracking.stepforward.data.repository.mapper.toEntity
import com.tracking.stepforward.domain.model.UserProfile
import com.tracking.stepforward.domain.repository.UserProfileRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Implementierung des UserProfileRepository.
 * Verwaltet das Benutzerprofil aus der lokalen Datenbank.
 *
 * @param userProfileDao DAO für Datenbankoperationen
 */
@Singleton
class UserProfileRepositoryImpl @Inject constructor(
    private val userProfileDao: UserProfileDao
) : UserProfileRepository {

    override suspend fun saveUserProfile(profile: UserProfile) {
        userProfileDao.insertOrUpdateProfile(profile.toEntity())
    }

    override fun getUserProfile(): Flow<UserProfile?> {
        return userProfileDao.getUserProfile()
            .map { entity -> entity?.toDomainModel() }
    }

    override suspend fun getUserProfileOnce(): UserProfile? {
        return userProfileDao.getUserProfileOnce()?.toDomainModel()
    }

    override suspend fun hasUserProfile(): Boolean {
        return userProfileDao.hasUserProfile()
    }

    override suspend fun deleteUserProfile() {
        userProfileDao.deleteUserProfile()
    }
}
