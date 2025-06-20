package com.example.stepforward_snapshot_10.data.stepData.repository

/**
 * Interface für das Step-Repository, um lose Kopplung und Testbarkeit zu ermöglichen.
 */
interface IStepRepository {
    /**
     * Uploads step data to the server
     * @param name User's name
     * @param steps Current step count
     * @return Pair of success status and message
     */
    suspend fun uploadSteps(name: String, steps: Int): Pair<Boolean, String>
}
