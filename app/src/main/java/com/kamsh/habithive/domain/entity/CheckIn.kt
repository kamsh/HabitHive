package com.kamsh.habithive.domain.entity

data class CheckIn(
    val id: String,
    val pairId: String,
    val userId: String,
    val date: Long,
    val completed: Boolean,
    val note: String = "",
    val timestamp: Long = System.currentTimeMillis()
)