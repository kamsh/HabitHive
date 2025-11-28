package com.kamsh.habithive.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kamsh.habithive.domain.entity.Habit
import com.kamsh.habithive.domain.entity.HabitFrequency
import com.kamsh.habithive.domain.entity.HabitLog
import com.kamsh.habithive.domain.usecase.CreateHabitUseCase
import com.kamsh.habithive.domain.usecase.GetUserHabitsUseCase
import com.kamsh.habithive.domain.repository.HabitRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class HabitViewModel(private val context: android.content.Context) : ViewModel() {
    private val database = com.kamsh.habithive.data.local.HabitHiveDatabase.getDatabase(context)
    private val localDataSource = com.kamsh.habithive.data.datasource.LocalHabitDataSource(database.habitDao(), database.userJoinedHabitDao(), database.habitCompletionDao(), database.userHabitSettingsDao())
    private val habitRepository = com.kamsh.habithive.data.repository.HabitRepositoryImpl(localDataSource)
    private val getUserHabitsUseCase = GetUserHabitsUseCase(habitRepository)
    private val createHabitUseCase = CreateHabitUseCase(habitRepository)
    
    private val _habits = MutableStateFlow<List<Habit>>(emptyList())
    val habits: StateFlow<List<Habit>> = _habits
    
    private val _completedHabitIds = MutableStateFlow<List<String>>(emptyList())
    val completedHabitIds: StateFlow<List<String>> = _completedHabitIds
    
    fun loadUserHabits(userId: String) {
        val sanitizedUserId = userId.replace("[^a-zA-Z0-9_-]".toRegex(), "")
        viewModelScope.launch {
            getUserHabitsUseCase(sanitizedUserId).collect {
                _habits.value = it
            }
        }
        
        viewModelScope.launch {
            localDataSource.getTodayCompletedHabits(sanitizedUserId).collect {
                _completedHabitIds.value = it
            }
        }
    }
    
    fun refreshHabits(userId: String) {
        loadUserHabits(userId)
    }
    
    fun deleteHabit(habitId: String) {
        val sanitizedHabitId = habitId.replace("[^a-zA-Z0-9_-]".toRegex(), "")
        viewModelScope.launch {
            localDataSource.deleteHabit(sanitizedHabitId)
        }
    }
    
    fun updateHabit(habitId: String, title: String, frequency: com.kamsh.habithive.domain.entity.HabitFrequency, reminderTime: String) {
        viewModelScope.launch {
            localDataSource.updateHabit(habitId, title, frequency.name, reminderTime)
            
            // Update WorkManager notifications for personal habits too
            val reminderScheduler = com.kamsh.habithive.data.service.ReminderScheduler(context)
            reminderScheduler.cancelHabitReminders(habitId, getCurrentUserId())
            
            val updatedHabit = _habits.value.find { it.id == habitId }?.copy(
                title = title,
                frequency = frequency,
                reminderTime = reminderTime
            )
            if (updatedHabit != null) {
                reminderScheduler.scheduleHabitReminder(updatedHabit, getCurrentUserId())
            }
        }
    }
    
    private fun getCurrentUserId(): String {
        return com.google.firebase.auth.FirebaseAuth.getInstance().currentUser?.uid ?: ""
    }
    
    fun leaveHabit(habitId: String, userId: String) {
        viewModelScope.launch {
            localDataSource.leaveHabit(habitId, userId)
        }
    }
    
    fun createHabit(userId: String, title: String, frequency: HabitFrequency, reminderTime: String) {
        viewModelScope.launch {
            val habit = Habit(
                id = "",
                userId = userId,
                title = title,
                frequency = frequency,
                reminderTime = reminderTime
            )
            createHabitUseCase(habit)
            
            // Schedule notifications for new habit
            val reminderScheduler = com.kamsh.habithive.data.service.ReminderScheduler(context)
            reminderScheduler.scheduleHabitReminder(habit, userId)
        }
    }
    
    fun toggleHabitCompletion(habitId: String, userId: String) {
        viewModelScope.launch {
            localDataSource.toggleHabitCompletion(habitId, userId)
        }
    }
    
    fun updateCommunityHabitSettings(userId: String, habitId: String, reminderTime: String) {
        viewModelScope.launch {
            localDataSource.updateCommunityHabitSettings(userId, habitId, reminderTime)
            
            // Update WorkManager notifications with new time
            val reminderScheduler = com.kamsh.habithive.data.service.ReminderScheduler(context)
            reminderScheduler.cancelHabitReminders(habitId, userId)
            
            // Create updated habit with new reminder time for scheduling
            val updatedHabit = _habits.value.find { it.id == habitId }?.copy(reminderTime = reminderTime)
            if (updatedHabit != null) {
                reminderScheduler.scheduleHabitReminder(updatedHabit, userId)
            }
        }
    }
    
    fun triggerAllReminders(userId: String) {
        viewModelScope.launch {
            try {
                com.kamsh.habithive.util.Logger.d("Triggering reminders for ${_habits.value.size} habits")
                val notificationService = com.kamsh.habithive.data.service.NotificationService(context)
                val userHabits = _habits.value
                
                if (userHabits.isEmpty()) {
                    com.kamsh.habithive.util.Logger.d("No habits to remind about")
                    return@launch
                }
                
                // Group habits by reminder time and send notifications
                val habitsByTime = userHabits.groupBy { it.reminderTime }
                com.kamsh.habithive.util.Logger.d("Grouped into ${habitsByTime.size} time slots")
                
                habitsByTime.forEach { (reminderTime, habits) ->
                    com.kamsh.habithive.util.Logger.d("Sending notification for $reminderTime with ${habits.size} habits")
                    notificationService.sendImmediateDailyReminder(reminderTime, habits)
                }
            } catch (e: Exception) {
                com.kamsh.habithive.util.Logger.e("Error triggering reminders", e)
            }
        }
    }
    
    fun clearHabits() {
        _habits.value = emptyList()
        _completedHabitIds.value = emptyList()
    }
}