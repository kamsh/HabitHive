package com.kamsh.habithive.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_badges")
data class UserBadgeEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val badgeType: String,
    val earnedAt: Long = System.currentTimeMillis()
)