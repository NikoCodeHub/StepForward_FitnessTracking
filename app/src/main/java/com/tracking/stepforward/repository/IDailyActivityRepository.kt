package com.tracking.stepforward.repository

/**
 * Interface für das Daily Activity Repository zur Verwaltung täglicher Aktivitätsdaten.
 * Ermöglicht lose Kopplung und Testbarkeit durch Abstraktion der Server-Kommunikation.
 */
interface IDailyActivityRepository {

    /**
     * Lädt Schritt-Daten zum Server hoch.
     *
     * @param name Benutzername für die Zuordnung der Daten
     * @param steps Aktuelle Schrittanzahl
     * @return Pair mit Erfolgsstatus (Boolean) und Statusnachricht (String)
     */
    suspend fun uploadSteps(name: String, steps: Int): Pair<Boolean, String>
}