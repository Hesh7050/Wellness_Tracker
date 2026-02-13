package com.wellnessapp.model

import java.util.Date

data class Habit(
    val id: String = "",
    val name: String = "",
    val description: String = "",
    val target: Int = 1,
    val unit: String = "times",
    val category: HabitCategory = HabitCategory.GENERAL,
    val difficulty: Difficulty = Difficulty.EASY,
    val createdAt: Date = Date(),
    val isActive: Boolean = true,
    val streak: Int = 0,
    val longestStreak: Int = 0,
    val totalCompletions: Int = 0,
    val points: Int = 0
)

enum class HabitCategory(val displayName: String, val emoji: String) {
    HEALTH("Health", "🏥"),
    FITNESS("Fitness", "💪"),
    MIND("Mindfulness", "🧘"),
    PRODUCTIVITY("Productivity", "📈"),
    SOCIAL("Social", "👥"),
    LEARNING("Learning", "📚"),
    GENERAL("General", "⭐")
}

enum class Difficulty(val displayName: String, val points: Int) {
    EASY("Easy", 10),
    MEDIUM("Medium", 20),
    HARD("Hard", 30),
    EXPERT("Expert", 50)
}

data class HabitProgress(
    val habitId: String = "",
    val date: String = "", // Format: yyyy-MM-dd
    val completed: Int = 0,
    val target: Int = 1,
    val lastUpdated: Date = Date(),
    val notes: String = "",
    val mood: MoodType? = null
) {
    val progressPercentage: Float
        get() = if (target > 0) (completed.toFloat() / target.toFloat()) * 100f else 0f
    
    val isCompleted: Boolean
        get() = completed >= target
}
