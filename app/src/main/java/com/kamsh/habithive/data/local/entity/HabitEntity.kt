package com.kamsh.habithive.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "habits")
data class HabitEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val title: String,
    val description: String = "",
    val category: String = "OTHER",
    val frequency: String = "DAILY",
    val reminderTime: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val isActive: Boolean = true,
    val isPublic: Boolean = false,
    val participantCount: Int = 0,
    val todayCompletions: Int = 0
)