package com.wellnessapp.analytics

import com.wellnessapp.data.DataManager
import com.wellnessapp.model.*
import java.text.SimpleDateFormat
import java.util.*

class WellnessAnalytics(private val dataManager: DataManager) {
    
    private val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    
    // Streak calculations
    fun calculateHabitStreak(habitId: String): Int {
        val habits = dataManager.getHabits()
        val habit = habits.find { it.id == habitId } ?: return 0
        
        val calendar = Calendar.getInstance()
        var streak = 0
        
        // Check consecutive days backwards
        repeat(30) { // Check last 30 days max
            val date = dateFormat.format(calendar.time)
            val progress = dataManager.getHabitProgress(habitId, date)
            
            if (progress?.isCompleted == true) {
                streak++
            } else {
                return@repeat
            }
            
            calendar.add(Calendar.DAY_OF_YEAR, -1)
        }
        
        return streak
    }
    
    fun updateAllStreaks() {
        val habits = dataManager.getHabits()
        val updatedHabits = habits.map { habit ->
            val currentStreak = calculateHabitStreak(habit.id)
            val longestStreak = maxOf(habit.longestStreak, currentStreak)
            
            habit.copy(
                streak = currentStreak,
                longestStreak = longestStreak
            )
        }
        dataManager.saveHabits(updatedHabits)
    }
    
    // Mood analytics
    fun getMoodTrend(days: Int = 7): List<MoodAnalytics> {
        val moods = dataManager.getMoodEntries()
        val calendar = Calendar.getInstance()
        val trend = mutableListOf<MoodAnalytics>()
        
        repeat(days) {
            val date = dateFormat.format(calendar.time)
            val dayMoods = moods.filter { 
                dateFormat.format(it.date) == date 
            }
            
            if (dayMoods.isNotEmpty()) {
                val avgIntensity = dayMoods.map { it.intensity }.average().toFloat()
                val dominantMood = dayMoods.groupBy { it.moodType }
                    .maxByOrNull { it.value.size }?.key ?: MoodType.NEUTRAL
                
                trend.add(MoodAnalytics(date, avgIntensity, dominantMood, dayMoods.size))
            }
            
            calendar.add(Calendar.DAY_OF_YEAR, -1)
        }
        
        return trend.reversed()
    }
    
    // Achievement checking
    fun checkAchievements(): List<Achievement> {
        val habits = dataManager.getHabits()
        val achievements = mutableListOf<Achievement>()
        
        // Streak achievements
        val maxStreak = habits.maxOfOrNull { it.streak } ?: 0
        if (maxStreak >= 7) {
            achievements.add(Achievement(
                id = "streak_7",
                title = "Week Warrior",
                description = "Maintained a 7-day streak!",
                icon = "🔥",
                category = AchievementCategory.STREAK,
                requirement = 7,
                points = 100
            ))
        }
        
        if (maxStreak >= 30) {
            achievements.add(Achievement(
                id = "streak_30",
                title = "Month Master",
                description = "Maintained a 30-day streak!",
                icon = "🏆",
                category = AchievementCategory.STREAK,
                requirement = 30,
                points = 500
            ))
        }
        
        // Completion achievements
        val totalCompletions = habits.sumOf { it.totalCompletions }
        if (totalCompletions >= 100) {
            achievements.add(Achievement(
                id = "completion_100",
                title = "Century Club",
                description = "Completed 100 habits!",
                icon = "💯",
                category = AchievementCategory.COMPLETION,
                requirement = 100,
                points = 200
            ))
        }
        
        return achievements
    }
    
    // Weekly insights
    fun generateWeeklyInsights(): List<WellnessInsight> {
        val insights = mutableListOf<WellnessInsight>()
        val habits = dataManager.getHabits()
        val moods = dataManager.getMoodEntries()
        
        // Habit completion rate
        val completedHabits = habits.count { habit ->
            val today = dateFormat.format(Date())
            val progress = dataManager.getHabitProgress(habit.id, today)
            progress?.isCompleted == true
        }
        
        val completionRate = if (habits.isNotEmpty()) {
            (completedHabits.toFloat() / habits.size) * 100f
        } else 0f
        
        insights.add(WellnessInsight(
            id = "weekly_completion",
            type = InsightType.WEEKLY_SUMMARY,
            title = "Weekly Progress",
            description = "You completed ${completedHabits}/${habits.size} habits this week (${String.format("%.1f", completionRate)}%)",
            data = mapOf(
                "completed" to completedHabits,
                "total" to habits.size,
                "rate" to completionRate
            )
        ))
        
        // Mood trend
        val moodTrend = getMoodTrend(7)
        val avgMood = moodTrend.map { it.averageIntensity }.average().toFloat()
        
        insights.add(WellnessInsight(
            id = "weekly_mood",
            type = InsightType.MOOD_TREND,
            title = "Mood Summary",
            description = "Your average mood this week was ${String.format("%.1f", avgMood)}/10",
            data = mapOf(
                "average" to avgMood,
                "trend" to moodTrend
            )
        ))
        
        return insights
    }
    
    // Points calculation
    fun calculatePoints(habit: Habit, progress: HabitProgress): Int {
        val basePoints = habit.difficulty.points
        val streakBonus = habit.streak * 2
        val completionBonus = if (progress.isCompleted) 10 else 0
        
        return basePoints + streakBonus + completionBonus
    }
}
