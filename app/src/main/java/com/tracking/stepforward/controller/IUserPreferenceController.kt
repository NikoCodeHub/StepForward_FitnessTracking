package com.tracking.stepforward.controller

/**
 * Interface für die Verwaltung von Benutzereinstellungen und -präferenzen.
 * Bietet eine umfassende API für die Verwaltung von Benutzerprofilen, Gesundheitsdaten,
 * Fitnesszielen und allgemeinen App-Einstellungen.
 */
interface IUserPreferenceController {

    /**
     * Callback-Interface für Benachrichtigungen bei Änderungen von Einstellungen.
     * Ermöglicht es der UI, auf verschiedene Arten von Einstellungsänderungen zu reagieren.
     */
    interface OnSettingsChangeListener {
        /**
         * Wird aufgerufen, wenn der BMI neu berechnet wurde.
         *
         * @param bmi Der neu berechnete Body-Mass-Index
         */
        fun onBMICalculated(bmi: Double)

        /**
         * Wird aufgerufen, wenn die Schrittziele aktualisiert wurden.
         *
         * @param dailyGoal Das neue tägliche Schrittziel
         * @param weeklyGoal Das neue wöchentliche Schrittziel
         * @param monthlyGoal Das neue monatliche Schrittziel
         */
        fun onGoalsUpdated(dailyGoal: Int, weeklyGoal: Int, monthlyGoal: Int)

        /**
         * Wird aufgerufen, wenn das Benutzerprofil aktualisiert wurde.
         *
         * @param firstName Der neue Vorname
         * @param lastName Der neue Nachname
         */
        fun onUserProfileUpdated(firstName: String, lastName: String)

        /**
         * Wird aufgerufen, wenn die Gesundheitsdaten aktualisiert wurden.
         */
        fun onHealthDetailsUpdated()

        /**
         * Wird aufgerufen, wenn die Warnungen-Einstellung geändert wurde.
         *
         * @param enabled true wenn Warnungen aktiviert sind, sonst false
         */
        fun onWarningsSettingChanged(enabled: Boolean)
    }

    // Benutzerprofil-Verwaltung

    /**
     * Setzt den Namen des Benutzers.
     *
     * @param firstName Der Vorname des Benutzers
     * @param lastName Der Nachname des Benutzers
     */
    fun setUserName(firstName: String, lastName: String)

    /**
     * Gibt den gespeicherten Vornamen des Benutzers zurück.
     *
     * @return Der Vorname oder ein Standardwert falls nicht gesetzt
     */
    fun getFirstName(): String

    /**
     * Gibt den gespeicherten Nachnamen des Benutzers zurück.
     *
     * @return Der Nachname oder ein Standardwert falls nicht gesetzt
     */
    fun getLastName(): String

    // Gesundheitsdaten-Verwaltung

    /**
     * Setzt die Gesundheitsdaten des Benutzers.
     * Alle Parameter werden validiert und gespeichert.
     *
     * @param height Die Körpergröße in Zentimetern
     * @param weight Das Körpergewicht in Kilogramm
     * @param age Das Alter in Jahren
     * @param gender Das Geschlecht des Benutzers
     * @param bloodType Die Blutgruppe des Benutzers
     */
    fun setHealthDetails(height: Int, weight: Float, age: Int, gender: String, bloodType: String)

    /**
     * Gibt die gespeicherte Körpergröße zurück.
     *
     * @return Die Körpergröße in Zentimetern
     */
    fun getHeight(): Int

    /**
     * Gibt das gespeicherte Körpergewicht zurück.
     *
     * @return Das Körpergewicht in Kilogramm
     */
    fun getWeight(): Float

    /**
     * Gibt das gespeicherte Alter zurück.
     *
     * @return Das Alter in Jahren
     */
    fun getAge(): Int

    /**
     * Gibt das gespeicherte Geschlecht zurück.
     *
     * @return Das Geschlecht als String
     */
    fun getGender(): String

    /**
     * Gibt die gespeicherte Blutgruppe zurück.
     *
     * @return Die Blutgruppe als String
     */
    fun getBloodType(): String

    /**
     * Berechnet den Body-Mass-Index basierend auf den gespeicherten Gesundheitsdaten.
     * Verwendet die Formel: BMI = Gewicht (kg) / (Größe (m))²
     *
     * @return Der berechnete BMI-Wert
     */
    fun calculateBMI(): Double

    // Ziel-Verwaltung

    /**
     * Setzt die Schrittziele für verschiedene Zeiträume.
     *
     * @param dailyGoal Das tägliche Schrittziel
     * @param weeklyGoal Das wöchentliche Schrittziel
     * @param monthlyGoal Das monatliche Schrittziel
     */
    fun setStepGoals(dailyGoal: Int, weeklyGoal: Int, monthlyGoal: Int)

    /**
     * Gibt das aktuelle tägliche Schrittziel zurück.
     *
     * @return Das tägliche Schrittziel
     */
    fun getDailyStepGoal(): Int

    /**
     * Gibt das aktuelle wöchentliche Schrittziel zurück.
     *
     * @return Das wöchentliche Schrittziel
     */
    fun getWeeklyStepGoal(): Int

    /**
     * Gibt das aktuelle monatliche Schrittziel zurück.
     *
     * @return Das monatliche Schrittziel
     */
    fun getMonthlyStepGoal(): Int

    // Achievement-Verwaltung

    /**
     * Gibt das aktuelle Level des Benutzers basierend auf Aktivitäten zurück.
     *
     * @return Das aktuelle Benutzerlevel
     */
    fun getUserLevel(): Int

    /**
     * Gibt die aktuelle Streak (aufeinanderfolgende erfolgreiche Tage) zurück.
     *
     * @return Die Anzahl der aktuellen aufeinanderfolgenden erfolgreichen Tage
     */
    fun getCurrentStreak(): Int

    /**
     * Gibt die längste jemals erreichte Streak zurück.
     *
     * @return Die Anzahl der längsten aufeinanderfolgenden erfolgreichen Tage
     */
    fun getLongestStreak(): Int

    /**
     * Gibt einen formatierten String mit Achievement-Informationen zurück.
     *
     * @return Formatierter Text mit Achievement-Zusammenfassung
     */
    fun getAchievementsText(): String

    // Einstellungs-Verwaltung

    /**
     * Aktiviert oder deaktiviert Warnmeldungen in der App.
     *
     * @param enabled true um Warnungen zu aktivieren, false um sie zu deaktivieren
     */
    fun setWarningsEnabled(enabled: Boolean)

    /**
     * Gibt zurück, ob Warnmeldungen aktuell aktiviert sind.
     *
     * @return true wenn Warnungen aktiviert sind, sonst false
     */
    fun getWarningsEnabled(): Boolean

    // Validierung

    /**
     * Validiert die Gesundheitsdaten auf Vollständigkeit und Korrektheit.
     * Überprüft alle Parameter auf gültige Wertebereiche und Formate.
     *
     * @param firstName Der zu validierende Vorname
     * @param lastName Der zu validierende Nachname
     * @param age Das zu validierende Alter
     * @param weight Das zu validierende Gewicht
     * @param height Die zu validierende Größe
     * @param bloodType Die zu validierende Blutgruppe
     * @return true wenn alle Daten gültig sind, sonst false
     */
    fun validateHealthDetails(
        firstName: String,
        lastName: String,
        age: Int,
        weight: Float,
        height: Int,
        bloodType: String
    ): Boolean

    /**
     * Validiert die Schrittziele auf Korrektheit und sinnvolle Werte.
     * Überprüft die logische Konsistenz zwischen den verschiedenen Zeiträumen.
     *
     * @param dailyGoal Das zu validierende tägliche Ziel
     * @param weeklyGoal Das zu validierende wöchentliche Ziel
     * @param monthlyGoal Das zu validierende monatliche Ziel
     * @return true wenn alle Ziele gültig und konsistent sind, sonst false
     */
    fun validateStepGoals(dailyGoal: Int, weeklyGoal: Int, monthlyGoal: Int): Boolean

    // Listener-Verwaltung

    /**
     * Registriert einen Listener für Benachrichtigungen bei Einstellungsänderungen.
     *
     * @param listener Der zu registrierende Listener oder null zum Entfernen
     */
    fun setOnSettingsChangeListener(listener: OnSettingsChangeListener?)

    /**
     * Lädt alle gespeicherten Einstellungen und benachrichtigt den registrierten Listener.
     * Nützlich für die Initialisierung der UI mit aktuellen Werten.
     */
    fun loadAllSettings()
}