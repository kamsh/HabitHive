package com.kamsh.habithive.data.local.dao

import androidx.room.*
import com.kamsh.habithive.data.local.entity.HabitCompletionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface HabitCompletionDao {
    @Query("SELECT * FROM habit_completions WHERE habitId = :habitId AND userId = :userId AND completedDate = :date")
    suspend fun getCompletion(habitId: String, userId: String, date: String): HabitCompletionEntity?
    
    @Query("SELECT habitId FROM habit_completions WHERE userId = :userId AND completedDate = :date")
    fun getTodayCompletedHabits(userId: String, date: String): Flow<List<String>>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCompletion(completion: HabitCompletionEntity)
    
    @Query("DELETE FROM habit_completions WHERE habitId = :habitId AND userId = :userId AND completedDate = :date")
    suspend fun deleteCompletion(habitId: String, userId: String, date: String)
}