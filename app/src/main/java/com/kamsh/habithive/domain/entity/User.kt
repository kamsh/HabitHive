package com.kamsh.habithive.domain.entity

data class User(
    val id: String,
    val email: String,
    val displayName: String,
    val nickname: String = "",
    val photoUrl: String = "",
    val timeZone: String = "",
    val pushNotifications: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)