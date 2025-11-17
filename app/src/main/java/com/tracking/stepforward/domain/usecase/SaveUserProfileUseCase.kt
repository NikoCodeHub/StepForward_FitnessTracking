package com.tracking.stepforward.domain.usecase

import com.tracking.stepforward.domain.model.UserProfile
import com.tracking.stepforward.domain.repository.UserProfileRepository
import javax.inject.Inject

/**
 * Use Case zum Speichern des Benutzerprofils.
 * Validiert die Eingabedaten vor dem Speichern.
 */
class SaveUserProfileUseCase @Inject constructor(
    private val userProfileRepository: UserProfileRepository
) {
    /**
     * Führt den Use Case aus und speichert das Profil.
     *
     * @param profile Das zu speichernde Profil
     * @return Result mit Erfolgsmeldung oder Validierungsfehler
     */
    suspend operator fun invoke(profile: UserProfile): Result<Unit> {
        // Validierung
        val validationError = validateProfile(profile)
        if (validationError != null) {
            return Result.failure(IllegalArgumentException(validationError))
        }

        return try {
            userProfileRepository.saveUserProfile(profile)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Validiert das Benutzerprofil.
     *
     * @return Fehlermeldung oder null wenn valide
     */
    private fun validateProfile(profile: UserProfile): String? {
        return when {
            profile.firstName.isBlank() -> "Vorname darf nicht leer sein"
            profile.lastName.isBlank() -> "Nachname darf nicht leer sein"
            profile.age < 10 || profile.age > 120 -> "Alter muss zwischen 10 und 120 liegen"
            profile.weight <= 0 || profile.weight > 500 -> "Gewicht muss zwischen 0 und 500 kg liegen"
            profile.height <= 0 || profile.height > 300 -> "Größe muss zwischen 0 und 300 cm liegen"
            profile.bloodType.isBlank() -> "Blutgruppe darf nicht leer sein"
            else -> null
        }
    }
}
