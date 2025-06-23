package com.example.stepforward_snapshot_10.data.achievement

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.stepforward_snapshot_10.R
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(entities = [Achievement::class], version = 1, exportSchema = false)
abstract class AchievementDatabase : RoomDatabase() {

    abstract fun achievementDao(): AchievementDao

    companion object {
        @Volatile
        private var INSTANCE: AchievementDatabase? = null

        fun getDatabase(context: Context): AchievementDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AchievementDatabase::class.java,
                    "achievement_database"
                )
                    .addCallback(AchievementDatabaseCallback(context))
                    .build()
                INSTANCE = instance
                instance
            }
        }

        private class AchievementDatabaseCallback(private val context: Context) : RoomDatabase.Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                INSTANCE?.let { database ->
                    CoroutineScope(Dispatchers.IO).launch {
                        populateDatabase(database.achievementDao())
                    }
                }
            }

            // Pre-populate database with default achievements
            private suspend fun populateDatabase(achievementDao: AchievementDao) {
                val achievements = listOf(
                    // Level 1 Achievements
                    Achievement(
                        title = "First Steps",
                        description = "Take your first 100 steps",
                        requiredSteps = 100,
                        iconResId = R.drawable.ic_refresh, // Replace with appropriate icon
                        level = 1
                    ),
                    Achievement(
                        title = "Getting Started",
                        description = "Complete your first 1,000 steps",
                        requiredSteps = 1000,
                        iconResId = R.drawable.ic_refresh, // Replace with appropriate icon
                        level = 1
                    ),
                    Achievement(
                        title = "Daily Goal Achieved",
                        description = "Reach your daily step goal for the first time",
                        requiredSteps = 10000,
                        iconResId = R.drawable.ic_refresh, // Replace with appropriate icon
                        level = 1
                    ),

                    // Level 2 Achievements
                    Achievement(
                        title = "Step Enthusiast",
                        description = "Complete 25,000 total steps",
                        requiredSteps = 25000,
                        iconResId = R.drawable.ic_refresh, // Replace with appropriate icon
                        level = 2
                    ),
                    Achievement(
                        title = "Weekly Warrior",
                        description = "Reach your weekly step goal",
                        requiredSteps = 70000,
                        iconResId = R.drawable.ic_refresh, // Replace with appropriate icon
                        level = 2
                    ),

                    // Level 3 Achievements
                    Achievement(
                        title = "Consistent Stepper",
                        description = "Maintain a 3-day streak of reaching your daily goal",
                        requiredSteps = 30000,
                        iconResId = R.drawable.ic_refresh, // Replace with appropriate icon
                        level = 3
                    ),
                    Achievement(
                        title = "Step Master",
                        description = "Complete 100,000 total steps",
                        requiredSteps = 100000,
                        iconResId = R.drawable.ic_refresh, // Replace with appropriate icon
                        level = 3
                    ),

                    // Level 4 Achievements
                    Achievement(
                        title = "Monthly Milestone",
                        description = "Reach your monthly step goal",
                        requiredSteps = 300000,
                        iconResId = R.drawable.ic_refresh, // Replace with appropriate icon
                        level = 4
                    ),
                    Achievement(
                        title = "Week-Long Warrior",
                        description = "Maintain a 7-day streak of reaching your daily goal",
                        requiredSteps = 70000,
                        iconResId = R.drawable.ic_refresh, // Replace with appropriate icon
                        level = 4
                    ),

                    // Level 5 Achievements
                    Achievement(
                        title = "Step Champion",
                        description = "Complete 500,000 total steps",
                        requiredSteps = 500000,
                        iconResId = R.drawable.ic_refresh, // Replace with appropriate icon
                        level = 5
                    ),
                    Achievement(
                        title = "Marathon Month",
                        description = "Maintain a 30-day streak of reaching your daily goal",
                        requiredSteps = 300000,
                        iconResId = R.drawable.ic_refresh, // Replace with appropriate icon
                        level = 5
                    )
                )

                achievementDao.insertAll(achievements)
            }
        }
    }
}