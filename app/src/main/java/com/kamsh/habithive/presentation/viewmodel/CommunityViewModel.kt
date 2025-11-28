package com.kamsh.habithive.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope

import com.kamsh.habithive.data.repository.CommunityRepositoryImpl
import com.kamsh.habithive.domain.entity.Habit
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class CommunityViewModel(private val context: android.content.Context) : ViewModel() {
    private val database = com.kamsh.habithive.data.local.HabitHiveDatabase.getDatabase(context)
    private val localDataSource = com.kamsh.habithive.data.datasource.LocalHabitDataSource(database.habitDao(), database.userJoinedHabitDao(), database.habitCompletionDao(), database.userHabitSettingsDao())
    private val communityRepository = CommunityRepositoryImpl(localDataSource)
    
    private val _popularHabits = MutableStateFlow<List<Habit>>(getMockHabits())
    val popularHabits: StateFlow<List<Habit>> = _popularHabits
    
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading
    
    private val _joinedHabitIds = MutableStateFlow<List<String>>(emptyList())
    val joinedHabitIds: StateFlow<List<String>> = _joinedHabitIds
    
    init {
        initializeData()
        loadPopularHabits()
    }
    
    private fun initializeData() {
        viewModelScope.launch {
            localDataSource.initializePopularHabits()
        }
    }
    
    private fun loadPopularHabits() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                communityRepository.getPopularHabits().collect { habits ->
                    _popularHabits.value = if (habits.isEmpty()) getMockHabits() else habits
                    _isLoading.value = false
                }
            } catch (e: Exception) {
                _popularHabits.value = getMockHabits()
                _isLoading.value = false
            }
        }
    }
    
    private fun getMockHabits(): List<Habit> {
        return listOf(
            Habit(
                id = "habit_1",
                userId = "system",
                title = "Wake up at 6 AM",
                description = "Start your day early and productive",
                category = com.kamsh.habithive.domain.entity.HabitCategory.HEALTH,
                frequency = com.kamsh.habithive.domain.entity.HabitFrequency.DAILY,
                reminderTime = "06:00",
                isPublic = true,
                participantCount = 1247,
                todayCompletions = 892
            ),
            Habit(
                id = "habit_2",
                userId = "system",
                title = "Read 10 pages",
                description = "Build a daily reading habit",
                category = com.kamsh.habithive.domain.entity.HabitCategory.LEARNING,
                frequency = com.kamsh.habithive.domain.entity.HabitFrequency.DAILY,
                reminderTime = "20:00",
                isPublic = true,
                participantCount = 856,
                todayCompletions = 623
            ),
            Habit(
                id = "habit_3",
                userId = "system",
                title = "30-minute workout",
                description = "Stay fit with daily exercise",
                category = com.kamsh.habithive.domain.entity.HabitCategory.FITNESS,
                frequency = com.kamsh.habithive.domain.entity.HabitFrequency.DAILY,
                reminderTime = "07:00",
                isPublic = true,
                participantCount = 2103,
                todayCompletions = 1456
            ),
            Habit(
                id = "habit_4",
                userId = "system",
                title = "Drink 8 glasses of water",
                description = "Stay hydrated throughout the day",
                category = com.kamsh.habithive.domain.entity.HabitCategory.HEALTH,
                frequency = com.kamsh.habithive.domain.entity.HabitFrequency.DAILY,
                reminderTime = "09:00",
                isPublic = true,
                participantCount = 1834,
                todayCompletions = 1203
            ),
            Habit(
                id = "habit_5",
                userId = "system",
                title = "Meditate for 10 minutes",
                description = "Practice mindfulness and reduce stress",
                category = com.kamsh.habithive.domain.entity.HabitCategory.HEALTH,
                frequency = com.kamsh.habithive.domain.entity.HabitFrequency.DAILY,
                reminderTime = "18:00",
                isPublic = true,
                participantCount = 967,
                todayCompletions = 734
            ),
            Habit(
                id = "habit_6",
                userId = "system",
                title = "Write in journal",
                description = "Reflect on your day and thoughts",
                category = com.kamsh.habithive.domain.entity.HabitCategory.LEARNING,
                frequency = com.kamsh.habithive.domain.entity.HabitFrequency.DAILY,
                reminderTime = "21:00",
                isPublic = true,
                participantCount = 542,
                todayCompletions = 387
            ),
            Habit(
                id = "habit_7",
                userId = "system",
                title = "Learn new vocabulary",
                description = "Expand your language skills daily",
                category = com.kamsh.habithive.domain.entity.HabitCategory.LEARNING,
                frequency = com.kamsh.habithive.domain.entity.HabitFrequency.DAILY,
                reminderTime = "12:00",
                isPublic = true,
                participantCount = 423,
                todayCompletions = 298
            ),
            Habit(
                id = "habit_8",
                userId = "system",
                title = "Take 10,000 steps",
                description = "Stay active and reach your daily step goal",
                category = com.kamsh.habithive.domain.entity.HabitCategory.FITNESS,
                frequency = com.kamsh.habithive.domain.entity.HabitFrequency.DAILY,
                reminderTime = "16:00",
                isPublic = true,
                participantCount = 1567,
                todayCompletions = 1089
            ),
            Habit(
                id = "habit_9",
                userId = "system",
                title = "Practice gratitude",
                description = "Write down 3 things you're grateful for",
                category = com.kamsh.habithive.domain.entity.HabitCategory.HEALTH,
                frequency = com.kamsh.habithive.domain.entity.HabitFrequency.DAILY,
                reminderTime = "22:00",
                isPublic = true,
                participantCount = 789,
                todayCompletions = 567
            ),
            Habit(
                id = "habit_10",
                userId = "system",
                title = "No phone before bed",
                description = "Improve sleep quality by avoiding screens",
                category = com.kamsh.habithive.domain.entity.HabitCategory.HEALTH,
                frequency = com.kamsh.habithive.domain.entity.HabitFrequency.DAILY,
                reminderTime = "21:30",
                isPublic = true,
                participantCount = 1234,
                todayCompletions = 876
            )
        )
    }
    
    fun loadUserJoinedHabits(userId: String) {
        val sanitizedUserId = userId.replace("[^a-zA-Z0-9_-]".toRegex(), "")
        viewModelScope.launch {
            (communityRepository as CommunityRepositoryImpl).getUserJoinedHabitIds(sanitizedUserId).collect { joinedIds ->
                _joinedHabitIds.value = joinedIds
            }
        }
    }
    
    fun joinHabit(habitId: String, userId: String) {
        val sanitizedHabitId = habitId.replace("[^a-zA-Z0-9_-]".toRegex(), "")
        val sanitizedUserId = userId.replace("[^a-zA-Z0-9_-]".toRegex(), "")
        viewModelScope.launch {
            try {
                com.kamsh.habithive.util.Logger.d("Attempting to join habit")
                val result = communityRepository.joinHabit(sanitizedHabitId, sanitizedUserId)
                result.onSuccess {
                    com.kamsh.habithive.util.Logger.d("Successfully joined habit")
                    
                    // Schedule notifications for joined habit
                    val habit = _popularHabits.value.find { it.id == sanitizedHabitId }
                    if (habit != null) {
                        val reminderScheduler = com.kamsh.habithive.data.service.ReminderScheduler(context)
                        reminderScheduler.scheduleHabitReminder(habit, sanitizedUserId)
                    }
                    
                    // Refresh joined habits
                    loadUserJoinedHabits(sanitizedUserId)
                }.onFailure { error ->
                    com.kamsh.habithive.util.Logger.e("Failed to join habit", error)
                    // Re-throw Firebase auth errors to be handled by UI
                    if (error is com.google.firebase.auth.FirebaseAuthException) {
                        throw error
                    }
                }
            } catch (e: com.google.firebase.auth.FirebaseAuthException) {
                com.kamsh.habithive.util.Logger.e("Firebase auth error joining habit", e)
                throw e // Re-throw to be handled by UI
            } catch (e: Exception) {
                com.kamsh.habithive.util.Logger.e("Error joining habit", e)
            }
        }
    }
}