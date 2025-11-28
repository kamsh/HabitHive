package com.kamsh.habithive.domain.usecase

import com.kamsh.habithive.domain.entity.Habit
import com.kamsh.habithive.domain.repository.HabitRepository

class CreateHabitUseCase(private val habitRepository: HabitRepository) {
    suspend operator fun invoke(habit: Habit): Result<Unit> {
        return habitRepository.createHabit(habit)
    }
}