package com.kamsh.habithive.domain.entity

enum class BadgeType {
    STREAK_7,
    STREAK_30,
    STREAK_100,
    FIRST_HABIT,
    HABIT_MASTER,
    EARLY_BIRD,
    NIGHT_OWL
}

data class Badge(
    val id: String,
    val type: BadgeType,
    val title: String,
    val description: String,
    val icon: String,
    val earnedAt: Long = 0L,
    val isEarned: Boolean = false
)