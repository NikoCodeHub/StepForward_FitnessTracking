package com.example.stepforward_snapshot_10.data.dailyActivity

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

/**
 * Room-Datenbankklasse für die Step-App.
 * Einfache Implementierung als Singleton.
 */
@Database(entities = [DailyActivityRecord::class], version = 2, exportSchema = false)
abstract class DailyActivityDatabase : RoomDatabase() {

    abstract fun stepDao(): DailyActivityDao

    companion object {
        @Volatile
        private var INSTANCE: DailyActivityDatabase? = null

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