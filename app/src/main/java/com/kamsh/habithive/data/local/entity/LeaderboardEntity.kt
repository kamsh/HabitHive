package com.kamsh.habithive.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "leaderboard")
data class LeaderboardEntity(
    @PrimaryKey val userId: String,
    val displayName: String,
    val totalCompletions: Int = 0,
    val currentStreak: Int = 0,
    val totalBadges: Int = 0,
    val lastUpdated: Long = System.currentTimeMillis()
)