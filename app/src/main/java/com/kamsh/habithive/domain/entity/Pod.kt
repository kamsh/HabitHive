package com.kamsh.habithive.domain.entity

data class Pod(
    val id: String,
    val habitId: String,
    val name: String,
    val memberIds: List<String>,
    val memberNames: List<String>,
    val maxMembers: Int = 5,
    val penaltyEnabled: Boolean = false,
    val penaltyAmount: Double = 0.0,
    val createdAt: Long = System.currentTimeMillis(),
    val isActive: Boolean = true
)

data class PodMessage(
    val id: String,
    val podId: String,
    val userId: String,
    val userName: String,
    val message: String,
    val timestamp: Long = System.currentTimeMillis()
)