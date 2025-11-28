package com.kamsh.habithive.data.local.dao

import androidx.room.*
import com.kamsh.habithive.data.local.entity.UserBadgeEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface UserBadgeDao {
    @Query("SELECT * FROM user_badges WHERE userId = :userId")
    fun getUserBadges(userId: String): Flow<List<UserBadgeEntity>>
    
    @Query("SELECT COUNT(*) FROM user_badges WHERE userId = :userId")
    suspend fun getUserBadgeCount(userId: String): Int
    
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertBadge(badge: UserBadgeEntity)
    
    @Query("SELECT * FROM user_badges WHERE userId = :userId AND badgeType = :badgeType")
    suspend fun getBadge(userId: String, badgeType: String): UserBadgeEntity?
}