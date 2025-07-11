package com.tracking.stepforward.data.userProfile

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

/**
 * Room-Datenbank für Benutzerfitness-Profildaten.
 * Implementiert das Singleton-Pattern für thread-sichere Datenbankzugriffe.
 */
@Database(entities = [UserFitnessProfile::class], version = 1)
abstract class UserFitnessProfileDatabase : RoomDatabase() {

    /**
     * Stellt den Data Access Object für UserFitnessProfile-Operationen bereit.
     *
     * @return UserFitnessProfileDao-Instanz für Datenbankoperationen
     */
    abstract fun healthDetailsDao(): UserFitnessProfileDao

    companion object {
        @Volatile private var INSTANCE: UserFitnessProfileDatabase? = null

        /**
         * Erstellt oder gibt die bestehende Datenbankinstanz zurück.
         * Verwendet double-checked locking für thread-sichere Singleton-Implementierung.
         *
         * @param context Anwendungskontext für die Datenbankerstellung
         * @return Singleton-Instanz der UserFitnessProfileDatabase
         */
        fun getDatabase(context: Context): UserFitnessProfileDatabase {
            return INSTANCE ?: synchronized(this) {
                Room.databaseBuilder(
                    context.applicationContext,
                    UserFitnessProfileDatabase::class.java,
                    "stepforward_db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}