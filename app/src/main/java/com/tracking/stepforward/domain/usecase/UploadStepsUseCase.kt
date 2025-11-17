package com.tracking.stepforward.domain.usecase

import com.tracking.stepforward.domain.repository.ActivityRepository
import javax.inject.Inject

/**
 * Use Case zum Hochladen von Schritten zum Server.
 * Abstrahiert die Server-Kommunikation von der Presentation-Schicht.
 */
class UploadStepsUseCase @Inject constructor(
    private val activityRepository: ActivityRepository
) {
    /**
     * Führt den Use Case aus und lädt Schritte zum Server hoch.
     *
     * @param userName Benutzername für die Zuordnung
     * @param steps Anzahl der Schritte
     * @return Result mit Erfolgsmeldung oder Fehler
     */
    suspend operator fun invoke(userName: String, steps: Int): Result<String> {
        return activityRepository.uploadSteps(userName, steps)
    }
}
