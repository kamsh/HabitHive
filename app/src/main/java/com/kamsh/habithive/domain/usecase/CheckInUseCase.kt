package com.kamsh.habithive.domain.usecase

import com.kamsh.habithive.domain.entity.CheckIn
import com.kamsh.habithive.domain.repository.AccountabilityRepository

class CheckInUseCase(private val repository: AccountabilityRepository) {
    suspend operator fun invoke(checkIn: CheckIn): Result<Unit> {
        return repository.checkIn(checkIn)
    }
}