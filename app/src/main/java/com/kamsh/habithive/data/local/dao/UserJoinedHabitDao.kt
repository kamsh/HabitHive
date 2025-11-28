package com.kamsh.habithive.data.local.dao

import androidx.room.*
import com.kamsh.habithive.data.local.entity.UserJoinedHabitEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface UserJoinedHabitDao {
    @Query("SELECT * FROM user_joined_habits WHERE userId = :userId")
    fun getUserJoinedHabits(userId: String): Flow<List<UserJoinedHabitEntity>>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertJoinedHabit(joinedHabit: UserJoinedHabitEntity)
    
    @Query("DELETE FROM user_joined_habits WHERE userId = :userId AND habitId = :habitId")
    suspend fun removeJoinedHabit(userId: String, habitId: String)
}