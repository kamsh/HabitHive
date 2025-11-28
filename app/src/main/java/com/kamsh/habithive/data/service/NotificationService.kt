package com.kamsh.habithive.data.service

import android.app.ActivityManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.kamsh.habithive.MainActivity
import com.kamsh.habithive.R
import kotlinx.coroutines.flow.first

class NotificationService(private val context: Context) {
    
    companion object {
        const val CHANNEL_ID = "habit_reminders"
        const val DAILY_REMINDER_ID = 1001
        const val SMART_NUDGE_ID = 1002
        const val STREAK_ALERT_ID = 1003
    }
    
    init {
        createNotificationChannel()
    }
    
    private fun createNotificationChannel() {
        // Verify Firebase auth is available
        val auth = com.google.firebase.auth.FirebaseAuth.getInstance()
        if (auth.currentUser == null) {
            com.kamsh.habithive.util.Logger.d("No authenticated user for notification channel")
            return
        }
        
        val channel = NotificationChannel(
            CHANNEL_ID,
            "Habit Reminders",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Daily habit reminders and streak alerts"
            enableVibration(true)
            enableLights(true)
            setShowBadge(true)
        }
        
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.createNotificationChannel(channel)
    }
    
    fun sendDailyReminder(habitTitle: String, participantCount: Int) {
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            if (androidx.core.content.ContextCompat.checkSelfPermission(
                context, android.Manifest.permission.POST_NOTIFICATIONS
            ) != android.content.pm.PackageManager.PERMISSION_GRANTED) return
        }
        
        val intent = Intent(context, MainActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(
            context, 0, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("Time for your habit!")
            .setContentText("Don't forget your $habitTitle habit today! $participantCount others already checked in 🚀")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()
        
        NotificationManagerCompat.from(context).notify(DAILY_REMINDER_ID, notification)
    }
    
    fun sendSmartNudge(habitTitle: String, usualTime: String) {
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            if (androidx.core.content.ContextCompat.checkSelfPermission(
                context, android.Manifest.permission.POST_NOTIFICATIONS
            ) != android.content.pm.PackageManager.PERMISSION_GRANTED) return
        }
        
        val intent = Intent(context, MainActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(
            context, 0, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("Habit reminder")
            .setContentText("Looks like you usually $habitTitle by $usualTime. Time to keep the streak alive 📚🔥")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()
        
        NotificationManagerCompat.from(context).notify(SMART_NUDGE_ID, notification)
    }
    
    fun sendStreakAlert(habitTitle: String, streakDays: Int) {
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            if (androidx.core.content.ContextCompat.checkSelfPermission(
                context, android.Manifest.permission.POST_NOTIFICATIONS
            ) != android.content.pm.PackageManager.PERMISSION_GRANTED) return
        }
        
        val intent = Intent(context, MainActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(
            context, 0, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_alert)
            .setContentTitle("⚠️ Streak Alert!")
            .setContentText("You're on a $streakDays-day streak for $habitTitle. Don't let it end tonight!")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()
        
        NotificationManagerCompat.from(context).notify(STREAK_ALERT_ID, notification)
    }
    
    suspend fun sendGroupedDailyReminder(reminderTime: String, userId: String) {
        // Get habits for this time slot from database
        val database = com.kamsh.habithive.data.local.HabitHiveDatabase.getDatabase(context)
        val habits = database.habitDao().getUserHabits(userId).first()
        val habitsAtTime = habits.filter { it.reminderTime == reminderTime }
        
        if (habitsAtTime.isEmpty()) return
        
        val intent = Intent(context, MainActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(
            context, 0, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        
        val (title, message) = when (habitsAtTime.size) {
            1 -> {
                val habit = habitsAtTime.first()
                "Time for your habit!" to "Don't forget your ${habit.title} habit today! 🚀"
            }
            else -> {
                "Time for ${habitsAtTime.size} habits!" to "Ready to tackle: ${habitsAtTime.take(2).joinToString(", ") { it.title }}${if (habitsAtTime.size > 2) " and ${habitsAtTime.size - 2} more" else ""} 💪"
            }
        }
        
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(title)
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()
        
        NotificationManagerCompat.from(context).notify(DAILY_REMINDER_ID, notification)
    }
    
    fun sendImmediateDailyReminder(reminderTime: String, habits: List<com.kamsh.habithive.domain.entity.Habit>) {
        try {
            com.kamsh.habithive.util.Logger.d("Sending immediate reminder for $reminderTime with ${habits.size} habits")
            
            if (habits.isEmpty()) {
                com.kamsh.habithive.util.Logger.d("No habits to notify about")
                return
            }
            
            // Check notification permission
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
                if (androidx.core.content.ContextCompat.checkSelfPermission(
                    context, android.Manifest.permission.POST_NOTIFICATIONS
                ) != android.content.pm.PackageManager.PERMISSION_GRANTED) {
                    com.kamsh.habithive.util.Logger.d("Notification permission not granted")
                    return
                }
            }
            
            val intent = Intent(context, MainActivity::class.java)
            val pendingIntent = PendingIntent.getActivity(
                context, 0, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            
            val (title, message) = when (habits.size) {
                1 -> {
                    val habit = habits.first()
                    "Habit Reminder" to "Time for ${habit.title}! Let's get it done 🚀"
                }
                else -> {
                    "${habits.size} Habits Ready!" to "Time for: ${habits.take(2).joinToString(", ") { it.title }}${if (habits.size > 2) " and ${habits.size - 2} more" else ""} 💪"
                }
            }
            
            val notificationId = System.currentTimeMillis().toInt() // Use timestamp for unique ID
            
            com.kamsh.habithive.util.Logger.d("Creating notification: $title - $message")
            
            val notification = NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle(title)
                .setContentText(message)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setCategory(NotificationCompat.CATEGORY_REMINDER)
                .setContentIntent(pendingIntent)
                .setAutoCancel(true)
                .setDefaults(NotificationCompat.DEFAULT_ALL)
                .setVibrate(longArrayOf(0, 250, 250, 250))
                .setFullScreenIntent(pendingIntent, false)
                .build()
            
            // Check if app is in foreground
            val activityManager = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
            val runningTasks = activityManager.getRunningTasks(1)
            val isAppInForeground = runningTasks.isNotEmpty() && 
                runningTasks[0].topActivity?.packageName == context.packageName
            
            if (isAppInForeground) {
                // Show toast when app is active
                android.os.Handler(android.os.Looper.getMainLooper()).post {
                    Toast.makeText(context, "$title: $message", Toast.LENGTH_LONG).show()
                }
                com.kamsh.habithive.util.Logger.d("App in foreground - showing toast instead")
            } else {
                // Show notification when app is in background
                NotificationManagerCompat.from(context).notify(notificationId, notification)
                com.kamsh.habithive.util.Logger.d("Notification sent with ID: $notificationId")
            }
            
        } catch (e: Exception) {
            com.kamsh.habithive.util.Logger.e("Error sending immediate reminder", e)
        }
    }
}