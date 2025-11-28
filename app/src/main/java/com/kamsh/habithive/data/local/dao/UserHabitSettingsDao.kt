package com.kamsh.habithive.data.local.dao

import androidx.room.*
import com.kamsh.habithive.data.local.entity.UserHabitSettingsEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface UserHabitSettingsDao {
    @Query("SELECT * FROM user_habit_settings WHERE userId = :userId AND habitId = :habitId")
    suspend fun getUserHabitSettings(userId: String, habitId: String): UserHabitSettingsEntity?
    
    @Query("SELECT * FROM user_habit_settings WHERE userId = :userId")
    fun getAllUserHabitSettings(userId: String): Flow<List<UserHabitSettingsEntity>>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateSettings(settings: UserHabitSettingsEntity)
    
    @Query("DELETE FROM user_habit_settings WHERE userId = :userId AND habitId = :habitId")
    suspend fun deleteSettings(userId: String, habitId: String)
}