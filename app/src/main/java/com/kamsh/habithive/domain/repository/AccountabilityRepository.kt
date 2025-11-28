package com.kamsh.habithive.domain.repository

import com.kamsh.habithive.domain.entity.AccountabilityPair
import com.kamsh.habithive.domain.entity.CheckIn
import kotlinx.coroutines.flow.Flow

interface AccountabilityRepository {
    suspend fun findPartner(habitTitle: String, userId: String, penaltyAmount: Double): Result<AccountabilityPair?>
    suspend fun createPair(pair: AccountabilityPair): Result<Unit>
    fun getUserPairs(userId: String): Flow<List<AccountabilityPair>>
    suspend fun checkIn(checkIn: CheckIn): Result<Unit>
    fun getPairCheckIns(pairId: String): Flow<List<CheckIn>>
}