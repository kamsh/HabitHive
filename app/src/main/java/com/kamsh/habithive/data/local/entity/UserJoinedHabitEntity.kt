package com.kamsh.habithive.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_joined_habits")
data class UserJoinedHabitEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val habitId: String,
    val joinedAt: Long = System.currentTimeMillis()
)