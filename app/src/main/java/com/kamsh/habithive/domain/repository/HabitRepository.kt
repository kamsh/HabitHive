package com.kamsh.habithive.domain.repository

import com.kamsh.habithive.domain.entity.Habit
import com.kamsh.habithive.domain.entity.HabitLog
import kotlinx.coroutines.flow.Flow

interface HabitRepository {
    fun getUserHabits(userId: String): Flow<List<Habit>>
    suspend fun createHabit(habit: Habit): Result<Unit>
    suspend fun logHabitCompletion(habitLog: HabitLog): Result<Unit>
    fun getHabitLogs(habitId: String): Flow<List<HabitLog>>
}