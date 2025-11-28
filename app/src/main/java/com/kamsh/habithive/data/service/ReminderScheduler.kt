package com.kamsh.habithive.data.service

import android.content.Context
import androidx.work.*
import com.kamsh.habithive.data.worker.HabitReminderWorker
import com.kamsh.habithive.domain.entity.Habit
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.concurrent.TimeUnit

class ReminderScheduler(private val context: Context) {
    
    private val workManager = WorkManager.getInstance(context)
    
    fun scheduleHabitReminder(habit: Habit, userId: String) {
        // Cancel existing individual reminder
        workManager.cancelAllWorkByTag("habit_${habit.id}_${userId}")
        
        // Schedule grouped reminder by time
        scheduleGroupedReminder(habit.reminderTime, userId)
    }
    
    private fun scheduleGroupedReminder(reminderTime: String, userId: String) {
        val time = LocalTime.parse(reminderTime, DateTimeFormatter.ofPattern("HH:mm"))
        val now = LocalTime.now()
        
        val delayMinutes = if (time.isAfter(now)) {
            (time.toSecondOfDay() - now.toSecondOfDay()) / 60
        } else {
            // Schedule for next day
            ((24 * 60 * 60) - now.toSecondOfDay() + time.toSecondOfDay()) / 60
        }
        
        val inputData = Data.Builder()
            .putString("reminder_time", reminderTime)
            .putString("user_id", userId)
            .putString("notification_type", "grouped_daily")
            .build()
        
        val reminderWork = OneTimeWorkRequestBuilder<HabitReminderWorker>()
            .setInitialDelay(delayMinutes.toLong(), TimeUnit.MINUTES)
            .setInputData(inputData)
            .addTag("grouped_${reminderTime}_${userId}")
            .build()
        
        workManager.enqueueUniqueWork(
            "reminder_${reminderTime}_${userId}",
            ExistingWorkPolicy.REPLACE,
            reminderWork
        )
    }
    
    fun scheduleSmartNudge(habit: Habit, userId: String, delayMinutes: Int = 30) {
        val inputData = Data.Builder()
            .putString("habit_title", habit.title)
            .putString("usual_time", habit.reminderTime)
            .putString("notification_type", "nudge")
            .build()
        
        val nudgeWork = OneTimeWorkRequestBuilder<HabitReminderWorker>()
            .setInitialDelay(delayMinutes.toLong(), TimeUnit.MINUTES)
            .setInputData(inputData)
            .addTag("nudge_${habit.id}_${userId}")
            .build()
        
        workManager.enqueue(nudgeWork)
    }
    
    fun scheduleStreakAlert(habit: Habit, userId: String, streakDays: Int) {
        val reminderTime = LocalTime.parse(habit.reminderTime, DateTimeFormatter.ofPattern("HH:mm"))
        val alertTime = reminderTime.minusHours(1) // 1 hour before reminder
        val now = LocalTime.now()
        
        val delayMinutes = if (alertTime.isAfter(now)) {
            (alertTime.toSecondOfDay() - now.toSecondOfDay()) / 60
        } else {
            // Schedule for next day
            ((24 * 60 * 60) - now.toSecondOfDay() + alertTime.toSecondOfDay()) / 60
        }
        
        val inputData = Data.Builder()
            .putString("habit_title", habit.title)
            .putInt("streak_days", streakDays)
            .putString("notification_type", "streak")
            .build()
        
        val streakWork = OneTimeWorkRequestBuilder<HabitReminderWorker>()
            .setInitialDelay(delayMinutes.toLong(), TimeUnit.MINUTES)
            .setInputData(inputData)
            .addTag("streak_${habit.id}_${userId}")
            .build()
        
        workManager.enqueue(streakWork)
    }
    
    fun cancelHabitReminders(habitId: String, userId: String) {
        workManager.cancelAllWorkByTag("habit_${habitId}_${userId}")
        workManager.cancelAllWorkByTag("nudge_${habitId}_${userId}")
        workManager.cancelAllWorkByTag("streak_${habitId}_${userId}")
    }
}