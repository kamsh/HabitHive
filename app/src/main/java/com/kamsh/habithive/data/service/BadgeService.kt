package com.kamsh.habithive.data.service

import com.kamsh.habithive.data.local.dao.HabitCompletionDao
import com.kamsh.habithive.data.local.dao.UserBadgeDao
import com.kamsh.habithive.data.local.entity.UserBadgeEntity
import com.kamsh.habithive.domain.entity.BadgeType

class BadgeService(
    private val userBadgeDao: UserBadgeDao,
    private val habitCompletionDao: HabitCompletionDao
) {
    
    suspend fun checkAndAwardBadges(userId: String, habitId: String) {
        // Check for streak badges
        val streak = calculateCurrentStreak(userId, habitId)
        
        when {
            streak >= 100 -> awardBadge(userId, BadgeType.STREAK_100)
            streak >= 30 -> awardBadge(userId, BadgeType.STREAK_30)
            streak >= 7 -> awardBadge(userId, BadgeType.STREAK_7)
        }
    }
    
    private suspend fun awardBadge(userId: String, badgeType: BadgeType) {
        val existing = userBadgeDao.getBadge(userId, badgeType.name)
        if (existing == null) {
            val badge = UserBadgeEntity(
                id = "${userId}_${badgeType.name}",
                userId = userId,
                badgeType = badgeType.name
            )
            userBadgeDao.insertBadge(badge)
        }
    }
    
    private suspend fun calculateCurrentStreak(userId: String, habitId: String): Int {
        var streak = 0
        var currentDate = java.time.LocalDate.now()
        
        while (streak < 365) { // Limit to prevent infinite loop
            val dateString = currentDate.toString()
            val completion = habitCompletionDao.getCompletion(habitId, userId, dateString)
            
            if (completion != null) {
                streak++
                currentDate = currentDate.minusDays(1)
            } else {
                break
            }
        }
        
        return streak
    }
}