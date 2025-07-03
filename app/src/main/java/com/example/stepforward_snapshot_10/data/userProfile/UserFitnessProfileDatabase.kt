package com.example.stepforward_snapshot_10.data.userProfile

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [UserFitnessProfile::class], version = 1)
abstract class UserFitnessProfileDatabase : RoomDatabase() {
    abstract fun healthDetailsDao(): UserFitnessProfileDao

    companion object {
        @Volatile private var INSTANCE: UserFitnessProfileDatabase? = null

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
