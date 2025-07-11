package com.tracking.stepforward.data.dailyActivity

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

/**
 * Room-Datenbankklasse für die Verwaltung von täglichen Aktivitätsdaten.
 * Implementiert das Singleton-Pattern für thread-sichere Datenbankzugriffe.
 * Verwendet destructive Migration für Schemaänderungen.
 */
@Database(entities = [DailyActivityRecord::class], version = 2, exportSchema = false)
abstract class DailyActivityDatabase : RoomDatabase() {

    /**
     * Gibt das DAO für Aktivitätsdaten-Operationen zurück.
     *
     * @return Das DailyActivityDao für Datenbankzugriffe
     */
    abstract fun stepDao(): DailyActivityDao

    companion object {
        @Volatile
        private var INSTANCE: DailyActivityDatabase? = null

        /**
         * Gibt die Singleton-Instanz der Datenbank zurück.
         * Erstellt die Datenbank thread-sicher, falls sie noch nicht existiert.
         * Verwendet fallbackToDestructiveMigration() um bei Schemaänderungen
         * die Datenbank neu zu erstellen statt zu migrieren.
         *
         * @param context Der Android-Kontext (wird als ApplicationContext verwendet)
         * @return Die Singleton-Instanz der DailyActivityDatabase
         */
        fun getDatabase(context: Context): DailyActivityDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    DailyActivityDatabase::class.java,
                    "step_database"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}