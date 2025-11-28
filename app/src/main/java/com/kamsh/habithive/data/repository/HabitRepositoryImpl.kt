package com.kamsh.habithive.data.repository

import com.kamsh.habithive.data.datasource.LocalHabitDataSource
import com.kamsh.habithive.domain.entity.Habit
import com.kamsh.habithive.domain.entity.HabitFrequency
import com.kamsh.habithive.domain.entity.HabitLog
import com.kamsh.habithive.domain.repository.HabitRepository
import com.kamsh.habithive.util.Logger
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class HabitRepositoryImpl(
    private val localHabitDataSource: LocalHabitDataSource
) : HabitRepository {
    
    override fun getUserHabits(userId: String): Flow<List<Habit>> {
        return localHabitDataSource.getUserHabits(userId).map { habitEntities ->
            habitEntities.map { entity ->
                Habit(
                    id = entity.id,
                    userId = entity.userId,
                    title = entity.title,
                    description = entity.description,
                    category = try {
                        com.kamsh.habithive.domain.entity.HabitCategory.valueOf(entity.category)
                    } catch (e: IllegalArgumentException) {
                        when (entity.category) {
                            "WELLNESS" -> com.kamsh.habithive.domain.entity.HabitCategory.MINDFULNESS
                            "PERSONAL" -> com.kamsh.habithive.domain.entity.HabitCategory.OTHER
                            else -> com.kamsh.habithive.domain.entity.HabitCategory.OTHER
                        }
                    },
                    frequency = HabitFrequency.valueOf(entity.frequency),
                    reminderTime = entity.reminderTime,
                    createdAt = entity.createdAt,
                    isActive = entity.isActive,
                    isPublic = entity.isPublic,
                    participantCount = entity.participantCount,
                    todayCompletions = entity.todayCompletions
                )
            }
        }
    }
    
    override suspend fun createHabit(habit: Habit): Result<Unit> {
        return try {
            val habitData = mapOf(
                "userId" to habit.userId,
                "title" to habit.title,
                "frequency" to habit.frequency.name,
                "reminderTime" to habit.reminderTime,
                "createdAt" to habit.createdAt,
                "isActive" to habit.isActive
            )
            localHabitDataSource.createHabit(habitData)
            Result.success(Unit)
        } catch (e: Exception) {
            Logger.e("Failed to create habit", e)
            Result.failure(e)
        }
    }
    
    override suspend fun logHabitCompletion(habitLog: HabitLog): Result<Unit> {
        return try {
            val logData = mapOf(
                "habitId" to habitLog.habitId,
                "userId" to habitLog.userId,
                "completedAt" to habitLog.completedAt,
                "note" to habitLog.note
            )
            // Log completion locally
            Result.success(Unit)
            Result.success(Unit)
        } catch (e: Exception) {
            Logger.e("Failed to log habit completion", e)
            Result.failure(e)
        }
    }
    
    override fun getHabitLogs(habitId: String): Flow<List<HabitLog>> {
        TODO("Not implemented yet")
    }
}