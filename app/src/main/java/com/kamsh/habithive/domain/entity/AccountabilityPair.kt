package com.kamsh.habithive.domain.entity

data class AccountabilityPair(
    val id: String,
    val habitTitle: String,
    val user1Id: String,
    val user2Id: String,
    val user1Name: String,
    val user2Name: String,
    val penaltyAmount: Double,
    val startDate: Long,
    val endDate: Long,
    val status: PairStatus = PairStatus.ACTIVE,
    val createdAt: Long = System.currentTimeMillis()
)

enum class PairStatus {
    PENDING, ACTIVE, COMPLETED, CANCELLED
}