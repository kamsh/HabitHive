package com.kamsh.habithive.domain.repository

import com.kamsh.habithive.domain.entity.Habit
import kotlinx.coroutines.flow.Flow

interface CommunityRepository {
    fun getPopularHabits(): Flow<List<Habit>>
    suspend fun joinHabit(habitId: String, userId: String): Result<Unit>
}