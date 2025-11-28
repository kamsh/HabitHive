package com.kamsh.habithive.data.datasource

import com.kamsh.habithive.data.local.dao.HabitCompletionDao
import com.kamsh.habithive.data.local.dao.HabitDao
import com.kamsh.habithive.data.local.dao.UserHabitSettingsDao
import com.kamsh.habithive.data.local.dao.UserJoinedHabitDao
import com.kamsh.habithive.data.local.entity.HabitEntity
import com.kamsh.habithive.data.local.entity.UserJoinedHabitEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import java.util.UUID

class LocalHabitDataSource(
    private val habitDao: HabitDao,
    private val userJoinedHabitDao: UserJoinedHabitDao,
    private val habitCompletionDao: HabitCompletionDao,
    private val userHabitSettingsDao: UserHabitSettingsDao
) {
    
    fun getUserHabits(userId: String): Flow<List<HabitEntity>> {
        if (userId.isBlank()) {
            throw IllegalArgumentException("User ID cannot be blank")
        }
        return combine(
            habitDao.getUserHabits(userId),
            userJoinedHabitDao.getUserJoinedHabits(userId),
            habitDao.getPopularHabits()
        ) { personalHabits, joinedHabits, allCommunityHabits ->
            val joinedHabitIds = joinedHabits.map { it.habitId }
            val joinedCommunityHabits = allCommunityHabits.filter { it.id in joinedHabitIds }
            
            personalHabits + joinedCommunityHabits
        }
    }
    
    fun getPopularHabits(): Flow<List<HabitEntity>> {
        return habitDao.getPopularHabits()
    }
    
    fun getUserJoinedHabitIds(userId: String): Flow<List<String>> {
        return userJoinedHabitDao.getUserJoinedHabits(userId).map { joinedHabits ->
            joinedHabits.map { it.habitId }
        }
    }
    
    suspend fun createHabit(habitData: Map<String, Any>) {
        val habit = HabitEntity(
            id = UUID.randomUUID().toString(),
            userId = habitData["userId"] as String,
            title = habitData["title"] as String,
            frequency = habitData["frequency"] as String,
            reminderTime = habitData["reminderTime"] as String,
            isActive = habitData["isActive"] as? Boolean ?: true
        )
        habitDao.insertHabit(habit)
    }
    
    suspend fun joinHabit(habitId: String, userId: String) {
        if (userId.isBlank() || habitId.isBlank()) {
            throw IllegalArgumentException("User ID and Habit ID cannot be blank")
        }
        val joinedHabit = UserJoinedHabitEntity(
            id = "${userId}_${habitId}",
            userId = userId,
            habitId = habitId
        )
        userJoinedHabitDao.insertJoinedHabit(joinedHabit)
        habitDao.incrementParticipantCount(habitId)
    }
    
    suspend fun leaveHabit(habitId: String, userId: String) {
        userJoinedHabitDao.removeJoinedHabit(userId, habitId)
    }
    
    suspend fun deleteHabit(habitId: String) {
        if (habitId.isBlank()) {
            throw IllegalArgumentException("Habit ID cannot be blank")
        }
        habitDao.deleteHabit(habitId)
    }
    
    suspend fun updateHabit(habitId: String, title: String, frequency: String, reminderTime: String) {
        val existingHabit = habitDao.getHabitById(habitId)
        if (existingHabit != null) {
            val updatedHabit = existingHabit.copy(
                title = title,
                frequency = frequency,
                reminderTime = reminderTime
            )
            habitDao.updateHabit(updatedHabit)
        }
    }
    
    suspend fun toggleHabitCompletion(habitId: String, userId: String): Boolean {
        val today = java.time.LocalDate.now().toString()
        val existing = habitCompletionDao.getCompletion(habitId, userId, today)
        
        return if (existing != null) {
            habitCompletionDao.deleteCompletion(habitId, userId, today)
            false // Now uncompleted
        } else {
            val completion = com.kamsh.habithive.data.local.entity.HabitCompletionEntity(
                id = "${userId}_${habitId}_${today}",
                habitId = habitId,
                userId = userId,
                completedDate = today,
                completedAt = System.currentTimeMillis()
            )
            habitCompletionDao.insertCompletion(completion)
            true // Now completed
        }
    }
    
    fun getTodayCompletedHabits(userId: String): Flow<List<String>> {
        val today = java.time.LocalDate.now().toString()
        return habitCompletionDao.getTodayCompletedHabits(userId, today)
    }
    
    suspend fun updateCommunityHabitSettings(userId: String, habitId: String, reminderTime: String) {
        val settings = com.kamsh.habithive.data.local.entity.UserHabitSettingsEntity(
            id = "${userId}_${habitId}",
            userId = userId,
            habitId = habitId,
            customReminderTime = reminderTime
        )
        userHabitSettingsDao.insertOrUpdateSettings(settings)
    }
    
    suspend fun getCommunityHabitSettings(userId: String, habitId: String): com.kamsh.habithive.data.local.entity.UserHabitSettingsEntity? {
        return userHabitSettingsDao.getUserHabitSettings(userId, habitId)
    }
    
    suspend fun initializePopularHabits() {
        val popularHabits = listOf(
            HabitEntity(
                id = "habit_1",
                userId = "system",
                title = "Wake up at 6 AM",
                description = "Start your day early and productive",
                category = "HEALTH",
                frequency = "DAILY",
                reminderTime = "06:00",
                isPublic = true,
                participantCount = 1247,
                todayCompletions = 892
            ),
            HabitEntity(
                id = "habit_2",
                userId = "system",
                title = "Read 10 pages",
                description = "Build a daily reading habit",
                category = "LEARNING",
                frequency = "DAILY",
                reminderTime = "20:00",
                isPublic = true,
                participantCount = 856,
                todayCompletions = 623
            ),
            HabitEntity(
                id = "habit_3",
                userId = "system",
                title = "30-minute workout",
                description = "Stay fit with daily exercise",
                category = "FITNESS",
                frequency = "DAILY",
                reminderTime = "07:00",
                isPublic = true,
                participantCount = 2103,
                todayCompletions = 1456
            ),
            HabitEntity(
                id = "habit_4",
                userId = "system",
                title = "Drink 8 glasses of water",
                description = "Stay hydrated throughout the day",
                category = "HEALTH",
                frequency = "DAILY",
                reminderTime = "09:00",
                isPublic = true,
                participantCount = 1834,
                todayCompletions = 1203
            ),
            HabitEntity(
                id = "habit_5",
                userId = "system",
                title = "Meditate for 10 minutes",
                description = "Practice mindfulness and reduce stress",
                category = "MINDFULNESS",
                frequency = "DAILY",
                reminderTime = "18:00",
                isPublic = true,
                participantCount = 967,
                todayCompletions = 734
            ),
            HabitEntity(
                id = "habit_6",
                userId = "system",
                title = "Write in journal",
                description = "Reflect on your day and thoughts",
                category = "OTHER",
                frequency = "DAILY",
                reminderTime = "21:00",
                isPublic = true,
                participantCount = 542,
                todayCompletions = 387
            ),
            HabitEntity(
                id = "habit_7",
                userId = "system",
                title = "Learn new vocabulary",
                description = "Expand your language skills daily",
                category = "LEARNING",
                frequency = "DAILY",
                reminderTime = "12:00",
                isPublic = true,
                participantCount = 423,
                todayCompletions = 298
            ),
            HabitEntity(
                id = "habit_8",
                userId = "system",
                title = "Take 10,000 steps",
                description = "Stay active and reach your daily step goal",
                category = "FITNESS",
                frequency = "DAILY",
                reminderTime = "16:00",
                isPublic = true,
                participantCount = 1567,
                todayCompletions = 1089
            ),
            HabitEntity(
                id = "habit_9",
                userId = "system",
                title = "Practice gratitude",
                description = "Write down 3 things you're grateful for",
                category = "MINDFULNESS",
                frequency = "DAILY",
                reminderTime = "22:00",
                isPublic = true,
                participantCount = 789,
                todayCompletions = 567
            ),
            HabitEntity(
                id = "habit_10",
                userId = "system",
                title = "No phone before bed",
                description = "Improve sleep quality by avoiding screens",
                category = "HEALTH",
                frequency = "DAILY",
                reminderTime = "21:30",
                isPublic = true,
                participantCount = 1234,
                todayCompletions = 876
            )
        )
        
        popularHabits.forEach { habit ->
            habitDao.insertHabit(habit)
        }
    }
}