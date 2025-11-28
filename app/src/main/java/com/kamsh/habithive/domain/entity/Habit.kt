package com.kamsh.habithive.domain.entity

data class Habit(
    val id: String,
    val userId: String,
    val title: String,
    val description: String = "",
    val category: HabitCategory = HabitCategory.OTHER,
    val checkInType: CheckInType = CheckInType.CHECKBOX,
    val frequency: HabitFrequency,
    val reminderTime: String,
    val createdAt: Long = System.currentTimeMillis(),
    val isActive: Boolean = true,
    val isPublic: Boolean = false,
    val participantCount: Int = 0,
    val todayCompletions: Int = 0,
    val seekingPartner: Boolean = false,
    val penaltyAmount: Double = 0.0
)

enum class HabitFrequency {
    DAILY, WEEKLY
}

enum class HabitCategory {
    HEALTH, LEARNING, PRODUCTIVITY, FITNESS, MINDFULNESS, OTHER
}

enum class CheckInType {
    CHECKBOX, TEXT_PROOF, PHOTO_PROOF
}