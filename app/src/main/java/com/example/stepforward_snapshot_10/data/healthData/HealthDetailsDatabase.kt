package com.example.stepforward_snapshot_10.data.healthData

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [HealthDetails::class], version = 1)
abstract class HealthDetailsDatabase : RoomDatabase() {
    abstract fun healthDetailsDao(): HealthDetailsDao

    companion object {
        @Volatile private var INSTANCE: HealthDetailsDatabase? = null

        fun getDatabase(context: Context): HealthDetailsDatabase {
            return INSTANCE ?: synchronized(this) {
                Room.databaseBuilder(
                    context.applicationContext,
                    HealthDetailsDatabase::class.java,
                    "stepforward_db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
