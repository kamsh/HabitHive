package com.kamsh.habithive.data.repository

import com.kamsh.habithive.data.datasource.LocalHabitDataSource
import com.kamsh.habithive.domain.entity.Habit
import com.kamsh.habithive.domain.entity.HabitCategory
import com.kamsh.habithive.domain.entity.HabitFrequency
import com.kamsh.habithive.domain.repository.CommunityRepository
import com.kamsh.habithive.util.Logger
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class CommunityRepositoryImpl(
    private val localHabitDataSource: LocalHabitDataSource
) : CommunityRepository {
    
    override fun getPopularHabits(): Flow<List<Habit>> {
        return localHabitDataSource.getPopularHabits().map { habitEntities ->
            habitEntities.map { entity ->
                Habit(
                    id = entity.id,
                    userId = entity.userId,
                    title = entity.title,
                    description = entity.description,
                    category = HabitCategory.valueOf(entity.category),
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
    
    fun getUserJoinedHabitIds(userId: String): Flow<List<String>> {
        return localHabitDataSource.getUserJoinedHabitIds(userId)
    }
    
    override suspend fun joinHabit(habitId: String, userId: String): Result<Unit> {
        return try {
            localHabitDataSource.joinHabit(habitId, userId)
            Result.success(Unit)
        } catch (e: Exception) {
            Logger.e("Failed to join habit", e)
            Result.failure(e)
        }
    }
}