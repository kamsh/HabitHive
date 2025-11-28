package com.kamsh.habithive.data.worker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.kamsh.habithive.data.service.NotificationService

class HabitReminderWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {
    
    override suspend fun doWork(): Result {
        return try {
            val notificationType = inputData.getString("notification_type") ?: "daily"
            val notificationService = NotificationService(applicationContext)
            
            when (notificationType) {
                "daily" -> {
                    val habitTitle = inputData.getString("habit_title") ?: return Result.failure()
                    val participantCount = inputData.getInt("participant_count", 0)
                    notificationService.sendDailyReminder(habitTitle, participantCount)
                }
                "grouped_daily" -> {
                    val reminderTime = inputData.getString("reminder_time") ?: return Result.failure()
                    val userId = inputData.getString("user_id") ?: return Result.failure()
                    notificationService.sendGroupedDailyReminder(reminderTime, userId)
                }
                "nudge" -> {
                    val habitTitle = inputData.getString("habit_title") ?: return Result.failure()
                    val usualTime = inputData.getString("usual_time") ?: "evening"
                    notificationService.sendSmartNudge(habitTitle, usualTime)
                }
                "streak" -> {
                    val habitTitle = inputData.getString("habit_title") ?: return Result.failure()
                    val streakDays = inputData.getInt("streak_days", 0)
                    notificationService.sendStreakAlert(habitTitle, streakDays)
                }
            }
            
            Result.success()
        } catch (e: Exception) {
            com.kamsh.habithive.util.Logger.e("HabitReminderWorker failed", e)
            Result.failure()
        }
    }
}