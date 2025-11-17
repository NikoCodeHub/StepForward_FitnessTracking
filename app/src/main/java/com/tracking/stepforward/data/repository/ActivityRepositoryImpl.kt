package com.tracking.stepforward.data.repository

import com.tracking.stepforward.data.local.dao.DailyActivityDao
import com.tracking.stepforward.data.remote.api.StepApiService
import com.tracking.stepforward.data.remote.dto.StepUploadRequest
import com.tracking.stepforward.data.repository.mapper.toDomainModel
import com.tracking.stepforward.data.repository.mapper.toDomainModelList
import com.tracking.stepforward.data.repository.mapper.toEntity
import com.tracking.stepforward.domain.model.DailyActivity
import com.tracking.stepforward.domain.repository.ActivityRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Implementierung des ActivityRepository.
 * Verwaltet tägliche Aktivitätsdaten aus lokaler Datenbank und Remote-API.
 *
 * @param dailyActivityDao DAO für lokale Datenbankoperationen
 * @param apiService Service für Server-Kommunikation
 */
@Singleton
class ActivityRepositoryImpl @Inject constructor(
    private val dailyActivityDao: DailyActivityDao,
    private val apiService: StepApiService
) : ActivityRepository {

    override suspend fun saveActivity(activity: DailyActivity): Long {
        return dailyActivityDao.insertActivity(activity.toEntity())
    }

    override fun getAllActivities(): Flow<List<DailyActivity>> {
        return dailyActivityDao.getAllActivities()
            .map { entities -> entities.toDomainModelList() }
    }

    override fun getActivitiesForPeriod(
        startTime: Long,
        endTime: Long
    ): Flow<List<DailyActivity>> {
        return dailyActivityDao.getActivitiesForPeriod(startTime, endTime)
            .map { entities -> entities.toDomainModelList() }
    }

    override suspend fun getTotalStepsForPeriod(startTime: Long, endTime: Long): Int {
        return dailyActivityDao.getTotalStepsForPeriod(startTime, endTime)
    }

    override suspend fun getTotalDistanceForPeriod(startTime: Long, endTime: Long): Float {
        return dailyActivityDao.getTotalDistanceForPeriod(startTime, endTime)
    }

    override suspend fun getTotalCaloriesForPeriod(startTime: Long, endTime: Long): Float {
        return dailyActivityDao.getTotalCaloriesForPeriod(startTime, endTime)
    }

    override suspend fun uploadSteps(name: String, steps: Int): Result<String> {
        return try {
            val request = StepUploadRequest(name, steps)
            val response = apiService.uploadSteps(request)

            if (response.isSuccessful) {
                val body = response.body()
                if (body != null) {
                    Result.success(body.message)
                } else {
                    Result.failure(Exception("Leere Server-Antwort"))
                }
            } else {
                Result.failure(Exception("Upload fehlgeschlagen: ${response.message()}"))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Verbindungsfehler: ${e.message}"))
        }
    }
}
