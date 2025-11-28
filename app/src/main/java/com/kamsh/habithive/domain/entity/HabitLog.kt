package com.kamsh.habithive.domain.entity

data class HabitLog(
    val id: String,
    val habitId: String,
    val userId: String,
    val completedAt: Long,
    val note: String = ""
)