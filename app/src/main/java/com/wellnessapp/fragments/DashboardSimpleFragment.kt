package com.wellnessapp.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.wellnessapp.R
import com.wellnessapp.data.DataManager
import java.text.SimpleDateFormat
import java.util.*

class DashboardSimpleFragment : Fragment() {
    
    private lateinit var dataManager: DataManager

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.fragment_dashboard_simple, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        try {
            dataManager = DataManager(requireContext())
            updateDashboard(view)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun updateDashboard(view: View) {
        val habits = dataManager.getHabits()
        val todayProgress = dataManager.getTodayHabitCompletionPercentage()
        val completedHabits = habits.count { habit ->
            val progress = dataManager.getTodayHabitProgress(habit.id)
            progress.isCompleted
        }
        
        val moodEntries = dataManager.getMoodEntriesForDate(Date())
        val latestMood = moodEntries.maxByOrNull { it.timestamp }
        
        val stepCount = dataManager.getTodayStepCount()
        
        // Update habit progress
        view.findViewById<android.widget.TextView>(R.id.text_habit_progress).text = "$completedHabits/${habits.size} habits completed"
        view.findViewById<com.google.android.material.progressindicator.LinearProgressIndicator>(R.id.progress_bar_habits).progress = todayProgress.toInt()
        view.findViewById<android.widget.TextView>(R.id.text_habit_percentage).text = "${String.format("%.0f", todayProgress)}%"
        
        // Update mood
        if (latestMood != null) {
            view.findViewById<android.widget.TextView>(R.id.text_mood_emoji).text = latestMood.moodType.emoji
            view.findViewById<android.widget.TextView>(R.id.text_mood_type).text = latestMood.moodType.name.lowercase().replaceFirstChar { it.uppercase() }
            view.findViewById<android.widget.TextView>(R.id.text_mood_time).text = SimpleDateFormat("HH:mm", Locale.getDefault()).format(latestMood.date)
        } else {
            view.findViewById<android.widget.TextView>(R.id.text_mood_emoji).text = "😐"
            view.findViewById<android.widget.TextView>(R.id.text_mood_type).text = "No mood logged"
            view.findViewById<android.widget.TextView>(R.id.text_mood_time).text = "Tap to add"
        }
        
        // Update steps
        view.findViewById<android.widget.TextView>(R.id.text_step_count).text = "$stepCount steps"
    }
}
