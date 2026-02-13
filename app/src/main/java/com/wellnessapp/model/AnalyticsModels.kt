package com.wellnessapp.model

import java.util.Date

data class MoodAnalytics(
    val date: String,
    val averageIntensity: Float,
    val dominantMood: MoodType,
    val entryCount: Int
)

data class Achievement(
    val id: String = "",
    val title: String = "",
    val description: String = "",
    val icon: String = "",
    val category: AchievementCategory = AchievementCategory.STREAK,
    val requirement: Int = 0,
    val points: Int = 0,
    val isUnlocked: Boolean = false,
    val unlockedAt: Date? = null
)

enum class AchievementCategory {
    STREAK, COMPLETION, CONSISTENCY, MILESTONE, SPECIAL
}

data class WellnessInsight(
    val id: String = "",
    val type: InsightType = InsightType.STREAK,
    val title: String = "",
    val description: String = "",
    val data: Map<String, Any> = emptyMap(),
    val generatedAt: Date = Date(),
    val isRead: Boolean = false
)

enum class InsightType {
    STREAK, MOOD_TREND, HABIT_CORRELATION, WEEKLY_SUMMARY, MONTHLY_REPORT, ACHIEVEMENT
}
