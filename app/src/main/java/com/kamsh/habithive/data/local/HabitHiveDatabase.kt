package com.kamsh.habithive.data.local

import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import android.content.Context
import com.kamsh.habithive.data.local.dao.HabitDao
import com.kamsh.habithive.data.local.dao.HabitCompletionDao
import com.kamsh.habithive.data.local.dao.LeaderboardDao
import com.kamsh.habithive.data.local.dao.UserBadgeDao
import com.kamsh.habithive.data.local.dao.UserHabitSettingsDao
import com.kamsh.habithive.data.local.dao.UserJoinedHabitDao
import com.kamsh.habithive.data.local.entity.HabitEntity
import com.kamsh.habithive.data.local.entity.HabitCompletionEntity
import com.kamsh.habithive.data.local.entity.LeaderboardEntity
import com.kamsh.habithive.data.local.entity.UserBadgeEntity
import com.kamsh.habithive.data.local.entity.UserHabitSettingsEntity
import com.kamsh.habithive.data.local.entity.UserJoinedHabitEntity

@Database(
    entities = [HabitEntity::class, UserJoinedHabitEntity::class, HabitCompletionEntity::class, UserBadgeEntity::class, LeaderboardEntity::class, UserHabitSettingsEntity::class],
    version = 5,
    exportSchema = false
)
abstract class HabitHiveDatabase : RoomDatabase() {
    abstract fun habitDao(): HabitDao
    abstract fun userJoinedHabitDao(): UserJoinedHabitDao
    abstract fun habitCompletionDao(): HabitCompletionDao
    abstract fun userBadgeDao(): UserBadgeDao
    abstract fun leaderboardDao(): LeaderboardDao
    abstract fun userHabitSettingsDao(): UserHabitSettingsDao
    
    companion object {
        @Volatile
        private var INSTANCE: HabitHiveDatabase? = null
        
        fun getDatabase(context: Context): HabitHiveDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    HabitHiveDatabase::class.java,
                    "habit_hive_database"
                ).fallbackToDestructiveMigration().build()
                INSTANCE = instance
                instance
            }
        }
    }
}