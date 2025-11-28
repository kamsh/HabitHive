package com.kamsh.habithive.domain.usecase

import com.kamsh.habithive.domain.entity.Habit
import com.kamsh.habithive.domain.repository.HabitRepository
import kotlinx.coroutines.flow.Flow

class GetUserHabitsUseCase(private val habitRepository: HabitRepository) {
    operator fun invoke(userId: String): Flow<List<Habit>> {
        return habitRepository.getUserHabits(userId)
    }
}