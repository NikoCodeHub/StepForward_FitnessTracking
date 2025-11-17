package com.tracking.stepforward.data.repository.mapper

import com.tracking.stepforward.data.local.entity.UserProfileEntity
import com.tracking.stepforward.domain.model.UserProfile

/**
 * Mapper für die Konvertierung zwischen UserProfileEntity und UserProfile.
 * Trennt die Datenbankschicht von der Domain-Schicht.
 */

/**
 * Konvertiert UserProfileEntity zu UserProfile (Domain-Modell).
 */
fun UserProfileEntity.toDomainModel(): UserProfile {
    return UserProfile(
        id = id,
        firstName = firstName,
        lastName = lastName,
        age = age,
        weight = weight,
        height = height,
        bloodType = bloodType
    )
}

/**
 * Konvertiert UserProfile zu UserProfileEntity (Datenbank-Entity).
 */
fun UserProfile.toEntity(): UserProfileEntity {
    return UserProfileEntity(
        id = id,
        firstName = firstName,
        lastName = lastName,
        age = age,
        weight = weight,
        height = height,
        bloodType = bloodType
    )
}
