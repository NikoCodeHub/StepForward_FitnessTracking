package com.tracking.stepforward.service

import android.content.Context
import android.content.SharedPreferences
import androidx.room.Room
import com.tracking.stepforward.data.userProfile.UserFitnessProfile
import com.tracking.stepforward.data.userProfile.UserFitnessProfileDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * Implementierung des UserSettingsManager für persistente Benutzerdaten-Verwaltung.
 * Kombiniert SharedPreferences für schnelle Zugriffe mit Room-Datenbank für komplexe Datenstrukturen.
 * Verwaltet automatische Streak-Berechnung und Ziel-Validierung basierend auf täglichen Aktivitäten.
 *
 * @param context Android-Kontext für SharedPreferences und Datenbankzugriff
 */
class UserSettingsManager(context: Context) : IUserSettingsManager {

    private val KEY_TOTAL_STEPS = "total_steps"
    private val KEY_DAILY_STEPS = "daily_steps"
    private val KEY_LAST_STEP_DATE = "last_step_date"

    private val sharedPreferences: SharedPreferences = context.getSharedPreferences(
        PREFS_NAME, Context.MODE_PRIVATE
    )

    private val db: UserFitnessProfileDatabase = Room.databaseBuilder(
        context.applicationContext,
        UserFitnessProfileDatabase::class.java,
        "step_forward_database"
    ).build()

    private val ioScope = CoroutineScope(Dispatchers.IO)

    /**
     * Speichert Vor- und Nachname des Benutzers in SharedPreferences.
     *
     * @param firstName Vorname des Benutzers
     * @param lastName Nachname des Benutzers
     */
    override fun setUserName(firstName: String, lastName: String) {
        sharedPreferences.edit()
            .putString(KEY_FIRST_NAME, firstName)
            .putString(KEY_LAST_NAME, lastName)
            .apply()
    }

    /**
     * Lädt den Vornamen des Benutzers.
     *
     * @return Vorname oder Leerstring falls nicht gesetzt
     */
    override fun getFirstName(): String {
        return sharedPreferences.getString(KEY_FIRST_NAME, "") ?: ""
    }

    /**
     * Lädt den Nachnamen des Benutzers.
     *
     * @return Nachname oder Leerstring falls nicht gesetzt
     */
    override fun getLastName(): String {
        return sharedPreferences.getString(KEY_LAST_NAME, "") ?: ""
    }

    /**
     * Speichert Gesundheitsdaten sowohl in SharedPreferences als auch in der Room-Datenbank.
     * Erstellt automatisch ein UserFitnessProfile-Objekt für die Datenbank-Persistierung.
     *
     * @param height Körpergröße in Zentimetern
     * @param weight Gewicht in Kilogramm
     * @param age Alter in Jahren
     * @param gender Geschlecht als String
     * @param bloodType Blutgruppe (z.B. "A+", "O-")
     */
    override fun setHealthDetails(height: Int, weight: Float, age: Int, gender: String, bloodType: String) {
        sharedPreferences.edit()
            .putInt(KEY_HEIGHT, height)
            .putFloat(KEY_WEIGHT, weight)
            .putInt(KEY_AGE, age)
            .putString(KEY_GENDER, gender)
            .putString(KEY_BLOOD_TYPE, bloodType)
            .apply()

        // Parallele Speicherung in Room-Datenbank für komplexere Abfragen
        val healthData = UserFitnessProfile(
            firstName = getFirstName(),
            lastName = getLastName(),
            age = age,
            weight = weight.toDouble(),
            height = height.toDouble(),
            bloodType = bloodType
        )

        ioScope.launch {
            db.healthDetailsDao().insert(healthData)
        }
    }

    /**
     * Lädt die Körpergröße des Benutzers.
     *
     * @return Körpergröße in Zentimetern, 0 falls nicht gesetzt
     */
    override fun getHeight(): Int {
        return sharedPreferences.getInt(KEY_HEIGHT, 0)
    }

    /**
     * Lädt das Gewicht des Benutzers.
     *
     * @return Gewicht in Kilogramm, 0.0 falls nicht gesetzt
     */
    override fun getWeight(): Float {
        return sharedPreferences.getFloat(KEY_WEIGHT, 0f)
    }

    /**
     * Lädt das Alter des Benutzers.
     *
     * @return Alter in Jahren, 0 falls nicht gesetzt
     */
    override fun getAge(): Int {
        return sharedPreferences.getInt(KEY_AGE, 0)
    }

    /**
     * Lädt das Geschlecht des Benutzers.
     *
     * @return Geschlecht als String oder Leerstring falls nicht gesetzt
     */
    override fun getGender(): String {
        return sharedPreferences.getString(KEY_GENDER, "") ?: ""
    }

    /**
     * Lädt die Blutgruppe des Benutzers.
     *
     * @return Blutgruppe oder Leerstring falls nicht gesetzt
     */
    override fun getBloodType(): String {
        return sharedPreferences.getString(KEY_BLOOD_TYPE, "") ?: ""
    }

    /**
     * Speichert benutzerdefinierte Schrittziele für verschiedene Zeiträume.
     *
     * @param dailyGoal Tägliches Schrittziel
     * @param weeklyGoal Wöchentliches Schrittziel
     * @param monthlyGoal Monatliches Schrittziel
     */
    override fun setStepGoals(dailyGoal: Int, weeklyGoal: Int, monthlyGoal: Int) {
        sharedPreferences.edit()
            .putInt(KEY_DAILY_GOAL, dailyGoal)
            .putInt(KEY_WEEKLY_GOAL, weeklyGoal)
            .putInt(KEY_MONTHLY_GOAL, monthlyGoal)
            .apply()
    }

    /**
     * Lädt das tägliche Schrittziel.
     *
     * @return Tägliches Schrittziel, Standard: 10.000 Schritte
     */
    override fun getDailyStepGoal(): Int {
        return sharedPreferences.getInt(KEY_DAILY_GOAL, DEFAULT_DAILY_GOAL)
    }

    /**
     * Lädt das wöchentliche Schrittziel.
     *
     * @return Wöchentliches Schrittziel, Standard: 70.000 Schritte
     */
    override fun getWeeklyStepGoal(): Int {
        return sharedPreferences.getInt(KEY_WEEKLY_GOAL, DEFAULT_WEEKLY_GOAL)
    }

    /**
     * Lädt das monatliche Schrittziel.
     *
     * @return Monatliches Schrittziel, Standard: 300.000 Schritte
     */
    override fun getMonthlyStepGoal(): Int {
        return sharedPreferences.getInt(KEY_MONTHLY_GOAL, DEFAULT_MONTHLY_GOAL)
    }

    /**
     * Aktualisiert das Benutzerlevel.
     *
     * @param level Neues Benutzerlevel
     */
    override fun updateUserLevel(level: Int) {
        sharedPreferences.edit()
            .putInt(KEY_USER_LEVEL, level)
            .apply()
    }

    /**
     * Lädt das aktuelle Benutzerlevel.
     *
     * @return Aktuelles Level, Standard: 1
     */
    override fun getUserLevel(): Int {
        return sharedPreferences.getInt(KEY_USER_LEVEL, 1)
    }

    /**
     * Aktualisiert die aktuelle Streak-Länge.
     *
     * @param streak Aktuelle Streak in Tagen
     */
    override fun updateStreak(streak: Int) {
        sharedPreferences.edit()
            .putInt(KEY_CURRENT_STREAK, streak)
            .apply()
    }

    /**
     * Lädt die aktuelle Streak-Länge.
     *
     * @return Aktuelle Streak in Tagen, 0 falls nicht gesetzt
     */
    override fun getCurrentStreak(): Int {
        return sharedPreferences.getInt(KEY_CURRENT_STREAK, 0)
    }

    /**
     * Speichert die längste erreichte Streak, aber nur wenn sie größer als die aktuelle ist.
     *
     * @param streak Neue Streak-Länge in Tagen
     */
    override fun setLongestStreak(streak: Int) {
        val currentLongest = getLongestStreak()
        if (streak > currentLongest) {
            sharedPreferences.edit()
                .putInt(KEY_LONGEST_STREAK, streak)
                .apply()
        }
    }

    /**
     * Lädt die längste erreichte Streak.
     *
     * @return Längste Streak in Tagen, 0 falls nicht gesetzt
     */
    override fun getLongestStreak(): Int {
        return sharedPreferences.getInt(KEY_LONGEST_STREAK, 0)
    }

    /**
     * Aktiviert oder deaktiviert Benachrichtigungen.
     *
     * @param enabled true für aktivierte Benachrichtigungen
     */
    override fun setWarningsEnabled(enabled: Boolean) {
        sharedPreferences.edit()
            .putBoolean(KEY_WARNINGS_ENABLED, enabled)
            .apply()
    }

    /**
     * Prüft ob Benachrichtigungen aktiviert sind.
     *
     * @return true falls Benachrichtigungen aktiviert sind, Standard: true
     */
    override fun getWarningsEnabled(): Boolean {
        return sharedPreferences.getBoolean(KEY_WARNINGS_ENABLED, true)
    }

    /**
     * Erfasst tägliche Schritte mit automatischer Streak-Berechnung und Tageswechsel-Erkennung.
     * Verwaltet Gesamtschritte, tägliche Schritte und aktualisiert Streaks basierend auf Zielerreichung.
     *
     * @param steps Anzahl der Schritte für den aktuellen Tag
     */
    override fun recordDailySteps(steps: Int) {
        val today = java.util.Calendar.getInstance().get(java.util.Calendar.DAY_OF_YEAR)
        val lastRecordedDay = sharedPreferences.getInt(KEY_LAST_STEP_DATE, -1)

        val totalSteps = sharedPreferences.getInt(KEY_TOTAL_STEPS, 0) + steps
        sharedPreferences.edit().putInt(KEY_TOTAL_STEPS, totalSteps).apply()

        // Tageswechsel-Logik mit automatischer Streak-Verwaltung
        if (today != lastRecordedDay) {
            sharedPreferences.edit()
                .putInt(KEY_DAILY_STEPS, steps)
                .putInt(KEY_LAST_STEP_DATE, today)
                .apply()

            // Streak-Aktualisierung basierend auf gestrigem Ziel
            val previousDaySteps = sharedPreferences.getInt(KEY_DAILY_STEPS, 0)
            val dailyGoal = getDailyStepGoal()

            if (previousDaySteps >= dailyGoal) {
                val currentStreak = getCurrentStreak()
                updateStreak(currentStreak + 1)

                if (currentStreak + 1 > getLongestStreak()) {
                    setLongestStreak(currentStreak + 1)
                }
            } else if (lastRecordedDay != -1 && today - lastRecordedDay > 1) {
                // Reset bei mehrtägiger Pause
                updateStreak(0)
            }
        } else {
            val currentDailySteps = sharedPreferences.getInt(KEY_DAILY_STEPS, 0) + steps
            sharedPreferences.edit().putInt(KEY_DAILY_STEPS, currentDailySteps).apply()
        }
    }

    /**
     * Lädt die Gesamtschrittzahl über alle Tage.
     *
     * @return Gesamtanzahl aller erfassten Schritte
     */
    override fun getTotalSteps(): Int {
        return sharedPreferences.getInt(KEY_TOTAL_STEPS, 0)
    }

    /**
     * Lädt die Schritte des aktuellen Tages mit automatischer Tagesvalidierung.
     *
     * @return Schritte des aktuellen Tages, 0 falls heute noch keine Schritte erfasst
     */
    override fun getDailySteps(): Int {
        val today = java.util.Calendar.getInstance().get(java.util.Calendar.DAY_OF_YEAR)
        val lastRecordedDay = sharedPreferences.getInt(KEY_LAST_STEP_DATE, -1)

        return if (today == lastRecordedDay) {
            sharedPreferences.getInt(KEY_DAILY_STEPS, 0)
        } else {
            0
        }
    }

    /**
     * Prüft ob das tägliche Schrittziel heute erreicht wurde.
     *
     * @return true falls tägliches Ziel erreicht
     */
    override fun isDailyGoalAchieved(): Boolean {
        return getDailySteps() >= getDailyStepGoal()
    }

    /**
     * Prüft ob das wöchentliche Schrittziel erreicht wurde.
     * Vereinfachte Implementierung basierend auf anteiligem Wochenziel.
     *
     * @return true falls wöchentliches Ziel erreicht
     */
    override fun isWeeklyGoalAchieved(): Boolean {
        val dayOfWeek = java.util.Calendar.getInstance().get(java.util.Calendar.DAY_OF_WEEK)
        val weeklyGoal = getWeeklyStepGoal()
        val totalStepsThisWeek = getTotalSteps() // Vereinfacht - in vollständiger Implementierung letzte 7 Tage

        return totalStepsThisWeek >= (weeklyGoal * dayOfWeek / 7)
    }

    /**
     * Prüft ob das monatliche Schrittziel erreicht wurde.
     * Vereinfachte Implementierung basierend auf anteiligem Monatsziel.
     *
     * @return true falls monatliches Ziel erreicht
     */
    override fun isMonthlyGoalAchieved(): Boolean {
        val dayOfMonth = java.util.Calendar.getInstance().get(java.util.Calendar.DAY_OF_MONTH)
        val totalDaysInMonth = java.util.Calendar.getInstance().getActualMaximum(java.util.Calendar.DAY_OF_MONTH)
        val monthlyGoal = getMonthlyStepGoal()
        val totalStepsThisMonth = getTotalSteps() // Vereinfacht - in vollständiger Implementierung nur dieser Monat

        return totalStepsThisMonth >= (monthlyGoal * dayOfMonth / totalDaysInMonth)
    }

    /**
     * Setzt die Gesamtschrittzahl direkt.
     *
     * @param steps Neue Gesamtschrittzahl
     */
    override fun setTotalSteps(steps: Int) {
        sharedPreferences.edit().putInt(KEY_TOTAL_STEPS, steps).apply()
    }

    /**
     * Setzt die Schritte des aktuellen Tages direkt mit Datums-Update.
     *
     * @param steps Schritte für den aktuellen Tag
     */
    override fun setDailySteps(steps: Int) {
        val today = java.util.Calendar.getInstance().get(java.util.Calendar.DAY_OF_YEAR)
        sharedPreferences.edit()
            .putInt(KEY_DAILY_STEPS, steps)
            .putInt(KEY_LAST_STEP_DATE, today)
            .apply()
    }

    /**
     * Lädt die Schritte der aktuellen Woche.
     *
     * @return Schritte der aktuellen Woche
     */
    override fun getWeeklySteps(): Int {
        return sharedPreferences.getInt(KEY_WEEKLY_STEPS, 0)
    }

    /**
     * Setzt die Schritte der aktuellen Woche direkt.
     *
     * @param steps Schritte für die aktuelle Woche
     */
    override fun setWeeklySteps(steps: Int) {
        sharedPreferences.edit().putInt(KEY_WEEKLY_STEPS, steps).apply()
    }

    /**
     * Lädt die Schritte des aktuellen Monats.
     *
     * @return Schritte des aktuellen Monats
     */
    override fun getMonthlySteps(): Int {
        return sharedPreferences.getInt(KEY_MONTHLY_STEPS, 0)
    }

    /**
     * Setzt die Schritte des aktuellen Monats direkt.
     *
     * @param steps Schritte für den aktuellen Monat
     */
    override fun setMonthlySteps(steps: Int) {
        sharedPreferences.edit().putInt(KEY_MONTHLY_STEPS, steps).apply()
    }

    companion object {
        private const val PREFS_NAME = "step_forward_preferences"

        // User profile keys
        private const val KEY_FIRST_NAME = "first_name"
        private const val KEY_LAST_NAME = "last_name"

        // Health details keys
        private const val KEY_HEIGHT = "height"
        private const val KEY_WEIGHT = "weight"
        private const val KEY_AGE = "age"
        private const val KEY_GENDER = "gender"
        private const val KEY_BLOOD_TYPE = "blood_type"

        // Goals keys
        private const val KEY_DAILY_GOAL = "daily_goal"
        private const val KEY_WEEKLY_GOAL = "weekly_goal"
        private const val KEY_MONTHLY_GOAL = "monthly_goal"

        // Default goals
        private const val DEFAULT_DAILY_GOAL = 10000
        private const val DEFAULT_WEEKLY_GOAL = 70000
        private const val DEFAULT_MONTHLY_GOAL = 300000

        // Achievements keys
        private const val KEY_USER_LEVEL = "user_level"
        private const val KEY_CURRENT_STREAK = "current_streak"
        private const val KEY_LONGEST_STREAK = "longest_streak"

        // Warnings keys
        private const val KEY_WARNINGS_ENABLED = "warnings_enabled"

        private const val KEY_WEEKLY_STEPS = "weekly_steps"
        private const val KEY_MONTHLY_STEPS = "monthly_steps"
    }
}