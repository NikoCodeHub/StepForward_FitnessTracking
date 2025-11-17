package com.tracking.stepforward.domain.usecase

import com.tracking.stepforward.domain.model.UserProfile
import com.tracking.stepforward.domain.repository.UserProfileRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/**
 * Use Case zum Abrufen des Benutzerprofils.
 */
class GetUserProfileUseCase @Inject constructor(
    private val userProfileRepository: UserProfileRepository
) {
    /**
     * Gibt das Benutzerprofil als Flow zurück.
     *
     * @return Flow mit dem Benutzerprofil oder null
     */
    operator fun invoke(): Flow<UserProfile?> {
        return userProfileRepository.getUserProfile()
    }

    /**
     * Gibt das Benutzerprofil einmalig zurück (nicht-reaktiv).
     *
     * @return Das Benutzerprofil oder null
     */
    suspend fun getOnce(): UserProfile? {
        return userProfileRepository.getUserProfileOnce()
    }
}
