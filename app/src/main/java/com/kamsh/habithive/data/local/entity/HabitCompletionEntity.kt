package com.kamsh.habithive.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "habit_completions")
data class HabitCompletionEntity(
    @PrimaryKey val id: String,
    val habitId: String,
    val userId: String,
    val completedDate: String, // Format: YYYY-MM-DD
    val completedAt: Long
)