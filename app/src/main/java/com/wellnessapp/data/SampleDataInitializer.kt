package com.wellnessapp.data

import com.wellnessapp.model.Habit
import com.wellnessapp.model.MoodEntry
import com.wellnessapp.model.MoodType
import com.wellnessapp.model.User
import java.util.*

class SampleDataInitializer(private val dataManager: DataManager) {
    
    fun initializeSampleData() {
        // Create demo user account if it doesn't exist
        if (dataManager.getUser("demo") == null) {
            val demoUser = User(
                id = "demo_user_001",
                name = "Demo User",
                email = "demo@wellnessapp.com",
                username = "demo",
                password = "demo123",
                createdAt = System.currentTimeMillis()
            )
            dataManager.saveUser(demoUser)
        }
        
        // Only initialize if no data exists
        if (dataManager.getHabits().isEmpty()) {
            initializeSampleHabits()
        }
        
        if (dataManager.getMoodEntries().isEmpty()) {
            initializeSampleMoods()
        }
    }
    
    private fun initializeSampleHabits() {
        val sampleHabits = listOf(
            Habit(
                id = "habit_1",
                name = "Drink Water",
                target = 8,
                unit = "glasses",
                createdAt = Date(),
                isActive = true
            ),
            Habit(
                id = "habit_2", 
                name = "Exercise",
                target = 30,
                unit = "minutes",
                createdAt = Date(),
                isActive = true
            ),
            Habit(
                id = "habit_3",
                name = "Meditation",
                target = 10,
                unit = "minutes", 
                createdAt = Date(),
                isActive = true
            ),
            Habit(
                id = "habit_4",
                name = "Read Books",
                target = 20,
                unit = "pages",
                createdAt = Date(),
                isActive = true
            ),
            Habit(
                id = "habit_5",
                name = "Take Steps",
                target = 10000,
                unit = "steps",
                createdAt = Date(),
                isActive = true
            )
        )
        
        dataManager.saveHabits(sampleHabits)
    }
    
    private fun initializeSampleMoods() {
        val sampleMoods = listOf(
            MoodEntry(
                id = "mood_1",
                moodType = MoodType.HAPPY,
                note = "Feeling great today!",
                date = Date(),
                timestamp = System.currentTimeMillis() - 86400000 // Yesterday
            ),
            MoodEntry(
                id = "mood_2",
                moodType = MoodType.CALM,
                note = "Peaceful morning meditation",
                date = Date(),
                timestamp = System.currentTimeMillis() - 3600000 // 1 hour ago
            )
        )
        
        sampleMoods.forEach { mood ->
            dataManager.saveMoodEntry(mood)
        }
    }
}
