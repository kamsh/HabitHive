package com.kamsh.habithive.data.local.dao

import androidx.room.*
import com.kamsh.habithive.data.local.entity.LeaderboardEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface LeaderboardDao {
    @Query("SELECT * FROM leaderboard ORDER BY totalCompletions DESC LIMIT 50")
    fun getTopUsers(): Flow<List<LeaderboardEntity>>
    
    @Query("SELECT * FROM leaderboard ORDER BY currentStreak DESC LIMIT 50")
    fun getTopStreaks(): Flow<List<LeaderboardEntity>>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateUser(user: LeaderboardEntity)
    
    @Query("SELECT * FROM leaderboard WHERE userId = :userId")
    suspend fun getUserStats(userId: String): LeaderboardEntity?
}