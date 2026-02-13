package com.wellnessapp.data

import android.content.Context
import android.content.SharedPreferences
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.wellnessapp.model.*
import java.text.SimpleDateFormat
import java.util.*

class DataManager(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("wellness_app", Context.MODE_PRIVATE)
    private val gson = Gson()
    private val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

    // Habit Management
    fun addHabit(habit: Habit) {
        val current = getHabits()
        val updated = current.filter { it.id != habit.id } + habit
        saveHabits(updated)
    }

    fun updateHabit(habit: Habit) {
        val current = getHabits()
        val updated = current.map { if (it.id == habit.id) habit else it }
        saveHabits(updated)
    }

    fun deleteHabit(habitId: String) {
        val current = getHabits()
        val updated = current.filter { it.id != habitId }
        saveHabits(updated)

        // Clean up associated progress entries stored per-date
        val editor = prefs.edit()
        prefs.all.keys.forEach { key ->
            if (key.startsWith("habit_progress_${habitId}_")) {
                editor.remove(key)
            }
        }
        editor.apply()
    }

    fun getHabitById(habitId: String): Habit? {
        return getHabits().firstOrNull { it.id == habitId }
    }

    fun saveHabits(habits: List<Habit>) {
        val json = gson.toJson(habits)
        prefs.edit().putString("habits", json).apply()
    }

    fun getHabits(): List<Habit> {
        val json = prefs.getString("habits", null)
        return if (json != null) {
            val type = object : TypeToken<List<Habit>>() {}.type
            gson.fromJson(json, type) ?: emptyList()
        } else {
            emptyList()
        }
    }

    fun saveHabitProgress(progress: HabitProgress) {
        val key = "habit_progress_${progress.habitId}_${progress.date}"
        val json = gson.toJson(progress)
        prefs.edit().putString(key, json).apply()
    }

    fun getHabitProgress(habitId: String, date: String): HabitProgress? {
        val key = "habit_progress_${habitId}_$date"
        val json = prefs.getString(key, null)
        return if (json != null) {
            gson.fromJson(json, HabitProgress::class.java)
        } else {
            null
        }
    }

    fun getTodayHabitProgress(habitId: String): HabitProgress {
        val today = dateFormat.format(Date())
        return getHabitProgress(habitId, today) ?: HabitProgress(habitId = habitId, date = today)
    }

    fun getAllHabitProgressForDate(date: String): List<HabitProgress> {
        val allKeys = prefs.all.keys
        val progressList = mutableListOf<HabitProgress>()
        
        allKeys.forEach { key ->
            if (key.startsWith("habit_progress_") && key.endsWith("_$date")) {
                val json = prefs.getString(key, null)
                if (json != null) {
                    val progress = gson.fromJson(json, HabitProgress::class.java)
                    progressList.add(progress)
                }
            }
        }
        
        return progressList
    }

    // Mood Management
    fun addMoodEntry(entry: MoodEntry) {
        saveMoodEntry(entry)
    }

    fun updateMoodEntry(entry: MoodEntry) {
        saveMoodEntry(entry)
    }

    fun deleteMoodEntry(id: String) {
        prefs.edit().remove("mood_${id}").apply()
        val updated = getMoodEntries().filter { it.id != id }
        saveMoodEntries(updated)
    }

    fun getMoodEntryById(id: String): MoodEntry? {
        val json = prefs.getString("mood_${id}", null)
        if (json != null) {
            return gson.fromJson(json, MoodEntry::class.java)
        }
        return getMoodEntries().firstOrNull { it.id == id }
    }

    fun saveMoodEntry(mood: MoodEntry) {
        val key = "mood_${mood.id}"
        val json = gson.toJson(mood)
        prefs.edit().putString(key, json).apply()
        
        // Also save to a list for easy retrieval
        val existingMoods = getMoodEntries()
        val updatedMoods = existingMoods.filter { it.id != mood.id } + mood
        saveMoodEntries(updatedMoods)
    }

    fun getMoodEntries(): List<MoodEntry> {
        val json = prefs.getString("mood_entries", null)
        return if (json != null) {
            val type = object : TypeToken<List<MoodEntry>>() {}.type
            gson.fromJson(json, type) ?: emptyList()
        } else {
            emptyList()
        }
    }

    private fun saveMoodEntries(moods: List<MoodEntry>) {
        val json = gson.toJson(moods)
        prefs.edit().putString("mood_entries", json).apply()
    }

    fun getMoodEntriesForDate(date: Date): List<MoodEntry> {
        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val targetDate = dateFormat.format(date)
        
        return getMoodEntries().filter { mood ->
            dateFormat.format(mood.date) == targetDate
        }
    }

    // User Settings
    fun saveUserSettings(settings: UserSettings) {
        val json = gson.toJson(settings)
        prefs.edit().putString("user_settings", json).apply()
    }

    fun getUserSettings(): UserSettings {
        val json = prefs.getString("user_settings", null)
        return if (json != null) {
            gson.fromJson(json, UserSettings::class.java) ?: UserSettings()
        } else {
            UserSettings()
        }
    }

    // Step Counter
    fun saveStepCount(date: String, steps: Int) {
        prefs.edit().putInt("steps_$date", steps).apply()
    }

    fun getStepCount(date: String): Int {
        return prefs.getInt("steps_$date", 0)
    }

    fun getTodayStepCount(): Int {
        val today = dateFormat.format(Date())
        return getStepCount(today)
    }

    // Daily Statistics
    fun getTodayHabitCompletionPercentage(): Float {
        val habits = getHabits()
        if (habits.isEmpty()) return 0f
        
        val today = dateFormat.format(Date())
        val completedHabits = habits.count { habit ->
            val progress = getHabitProgress(habit.id, today)
            progress?.isCompleted == true
        }
        
        return (completedHabits.toFloat() / habits.size) * 100f
    }

    fun getWeeklyHabitCompletionPercentage(): Float {
        val habits = getHabits()
        if (habits.isEmpty()) return 0f
        
        val calendar = Calendar.getInstance()
        val weekProgress = mutableListOf<Float>()
        
        // Get last 7 days
        repeat(7) {
            val date = dateFormat.format(calendar.time)
            val completedHabits = habits.count { habit ->
                val progress = getHabitProgress(habit.id, date)
                progress?.isCompleted == true
            }
            weekProgress.add((completedHabits.toFloat() / habits.size) * 100f)
            calendar.add(Calendar.DAY_OF_YEAR, -1)
        }
        
        return weekProgress.average().toFloat()
    }

    // Utility methods
    fun clearAllData() {
        prefs.edit().clear().apply()
    }

    fun exportData(): String {
        val calendar = Calendar.getInstance()
        
        // Get step data for the last 30 days
        val stepData = mutableMapOf<String, Int>()
        repeat(30) {
            val date = dateFormat.format(calendar.time)
            stepData[date] = getStepCount(date)
            calendar.add(Calendar.DAY_OF_YEAR, -1)
        }
        
        // Get habit progress for the last 30 days
        val habitProgressData = mutableMapOf<String, List<HabitProgress>>()
        calendar.time = Date() // Reset to today
        repeat(30) {
            val date = dateFormat.format(calendar.time)
            habitProgressData[date] = getAllHabitProgressForDate(date)
            calendar.add(Calendar.DAY_OF_YEAR, -1)
        }
        
        val data = mapOf(
            "app_name" to "Wellness Tracker",
            "export_date" to Date().toString(),
            "export_version" to "1.0",
            "user_settings" to getUserSettings(),
            "habits" to getHabits(),
            "mood_entries" to getMoodEntries(),
            "step_data" to stepData,
            "habit_progress_data" to habitProgressData,
            "statistics" to mapOf(
                "today_habit_completion_percentage" to getTodayHabitCompletionPercentage(),
                "weekly_habit_completion_percentage" to getWeeklyHabitCompletionPercentage(),
                "total_habits" to getHabits().size,
                "total_mood_entries" to getMoodEntries().size
            )
        )
        return gson.toJson(data)
    }
    
    // User Authentication
    fun saveUser(user: User) {
        val json = gson.toJson(user)
        prefs.edit().putString("user_${user.username}", json).apply()
    }
    
    fun getUser(username: String): User? {
        val json = prefs.getString("user_$username", null)
        return if (json != null) {
            gson.fromJson(json, User::class.java)
        } else {
            null
        }
    }
    
    fun setCurrentUser(user: User) {
        val json = gson.toJson(user)
        prefs.edit().putString("current_user", json).apply()
    }
    
    fun getCurrentUser(): User? {
        val json = prefs.getString("current_user", null)
        return if (json != null) {
            gson.fromJson(json, User::class.java)
        } else {
            null
        }
    }
    
    fun logout() {
        prefs.edit().remove("current_user").apply()
    }
    
    fun isLoggedIn(): Boolean {
        return getCurrentUser() != null
    }
}
