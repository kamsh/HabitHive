package com.kamsh.habithive.data.local.dao

import androidx.room.*
import com.kamsh.habithive.data.local.entity.HabitEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface HabitDao {
    @Query("SELECT * FROM habits WHERE userId = :userId AND isActive = 1")
    fun getUserHabits(userId: String): Flow<List<HabitEntity>>
    
    @Query("SELECT * FROM habits WHERE isPublic = 1 AND isActive = 1 ORDER BY participantCount DESC")
    fun getPopularHabits(): Flow<List<HabitEntity>>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHabit(habit: HabitEntity)
    
    @Update
    suspend fun updateHabit(habit: HabitEntity)
    
    @Query("UPDATE habits SET participantCount = participantCount + 1 WHERE id = :habitId")
    suspend fun incrementParticipantCount(habitId: String)
    
    @Query("UPDATE habits SET isActive = 0 WHERE id = :habitId")
    suspend fun deleteHabit(habitId: String)
    
    @Query("SELECT * FROM habits WHERE id = :habitId")
    suspend fun getHabitById(habitId: String): HabitEntity?
}