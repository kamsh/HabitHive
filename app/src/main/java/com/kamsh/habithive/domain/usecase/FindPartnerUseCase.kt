package com.kamsh.habithive.domain.usecase

import com.kamsh.habithive.domain.entity.AccountabilityPair
import com.kamsh.habithive.domain.repository.AccountabilityRepository

class FindPartnerUseCase(private val repository: AccountabilityRepository) {
    suspend operator fun invoke(habitTitle: String, userId: String, penaltyAmount: Double): Result<AccountabilityPair?> {
        return repository.findPartner(habitTitle, userId, penaltyAmount)
    }
}