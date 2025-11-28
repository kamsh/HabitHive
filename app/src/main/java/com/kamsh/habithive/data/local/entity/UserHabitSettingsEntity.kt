package com.kamsh.habithive.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_habit_settings")
data class UserHabitSettingsEntity(
    @PrimaryKey val id: String, // userId_habitId
    val userId: String,
    val habitId: String,
    val customReminderTime: String, // User's custom reminder time
    val isNotificationEnabled: Boolean = true,
    val updatedAt: Long = System.currentTimeMillis()
)