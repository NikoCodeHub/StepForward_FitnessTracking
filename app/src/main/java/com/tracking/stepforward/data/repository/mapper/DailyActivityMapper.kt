package com.tracking.stepforward.data.repository.mapper

import com.tracking.stepforward.data.local.entity.DailyActivityEntity
import com.tracking.stepforward.domain.model.DailyActivity

/**
 * Mapper für die Konvertierung zwischen DailyActivityEntity und DailyActivity.
 * Trennt die Datenbankschicht von der Domain-Schicht.
 */

/**
 * Konvertiert DailyActivityEntity zu DailyActivity (Domain-Modell).
 */
fun DailyActivityEntity.toDomainModel(): DailyActivity {
    return DailyActivity(
        id = id,
        timestamp = timestamp,
        steps = steps,
        calories = calories,
        distance = distance
    )
}

/**
 * Konvertiert DailyActivity zu DailyActivityEntity (Datenbank-Entity).
 */
fun DailyActivity.toEntity(): DailyActivityEntity {
    return DailyActivityEntity(
        id = id,
        timestamp = timestamp,
        steps = steps,
        calories = calories,
        distance = distance
    )
}

/**
 * Konvertiert eine Liste von DailyActivityEntity zu DailyActivity.
 */
fun List<DailyActivityEntity>.toDomainModelList(): List<DailyActivity> {
    return map { it.toDomainModel() }
}

/**
 * Konvertiert eine Liste von DailyActivity zu DailyActivityEntity.
 */
fun List<DailyActivity>.toEntityList(): List<DailyActivityEntity> {
    return map { it.toEntity() }
}
