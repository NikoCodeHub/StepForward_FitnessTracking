package com.tracking.stepforward.data.repository.mapper

import com.tracking.stepforward.data.local.entity.AchievementEntity
import com.tracking.stepforward.domain.model.Achievement

/**
 * Mapper für die Konvertierung zwischen AchievementEntity und Achievement.
 * Trennt die Datenbankschicht von der Domain-Schicht.
 */

/**
 * Konvertiert AchievementEntity zu Achievement (Domain-Modell).
 */
fun AchievementEntity.toDomainModel(): Achievement {
    return Achievement(
        id = id,
        title = title,
        description = description,
        requiredSteps = requiredSteps,
        iconResId = iconResId,
        level = level,
        isUnlocked = isUnlocked,
        unlockedDate = unlockedDate
    )
}

/**
 * Konvertiert Achievement zu AchievementEntity (Datenbank-Entity).
 */
fun Achievement.toEntity(): AchievementEntity {
    return AchievementEntity(
        id = id,
        title = title,
        description = description,
        requiredSteps = requiredSteps,
        iconResId = iconResId,
        level = level,
        isUnlocked = isUnlocked,
        unlockedDate = unlockedDate
    )
}

/**
 * Konvertiert eine Liste von AchievementEntity zu Achievement.
 */
fun List<AchievementEntity>.toDomainModelList(): List<Achievement> {
    return map { it.toDomainModel() }
}

/**
 * Konvertiert eine Liste von Achievement zu AchievementEntity.
 */
fun List<Achievement>.toEntityList(): List<AchievementEntity> {
    return map { it.toEntity() }
}
