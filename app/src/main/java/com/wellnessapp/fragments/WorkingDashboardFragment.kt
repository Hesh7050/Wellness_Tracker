package com.wellnessapp.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.fragment.app.Fragment
import com.wellnessapp.R
import com.wellnessapp.data.DataManager
import com.wellnessapp.data.SampleDataInitializer
import java.text.SimpleDateFormat
import java.util.*

class WorkingDashboardFragment : Fragment() {
    
    private lateinit var dataManager: DataManager

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.fragment_working_dashboard, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        try {
            dataManager = DataManager(requireContext())
            
            // Initialize sample data if needed
            val sampleDataInitializer = SampleDataInitializer(dataManager)
            sampleDataInitializer.initializeSampleData()
            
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
        view.findViewById<TextView>(R.id.text_habit_progress).text = "$completedHabits/${habits.size} habits completed"
        view.findViewById<ProgressBar>(R.id.progress_bar_habits).progress = todayProgress.toInt()
        view.findViewById<TextView>(R.id.text_habit_percentage).text = "${String.format("%.0f", todayProgress)}%"
        
        // Update mood
        if (latestMood != null) {
            view.findViewById<TextView>(R.id.text_mood_emoji).text = latestMood.moodType.emoji
            view.findViewById<TextView>(R.id.text_mood_type).text = latestMood.moodType.name.lowercase().replaceFirstChar { it.uppercase() }
            view.findViewById<TextView>(R.id.text_mood_time).text = SimpleDateFormat("HH:mm", Locale.getDefault()).format(latestMood.date)
        } else {
            view.findViewById<TextView>(R.id.text_mood_emoji).text = "😐"
            view.findViewById<TextView>(R.id.text_mood_type).text = "No mood logged"
            view.findViewById<TextView>(R.id.text_mood_time).text = "Tap to add"
        }
        
        // Update steps
        view.findViewById<TextView>(R.id.text_step_count).text = "$stepCount steps"
        
        // Set click listeners
        view.findViewById<Button>(R.id.btn_add_habit).setOnClickListener {
            navigateToHabits()
        }
        
        view.findViewById<Button>(R.id.btn_log_mood).setOnClickListener {
            navigateToMood()
        }
    }
    
    private fun navigateToHabits() {
        try {
            // Get the parent activity and navigate to habits
            val activity = requireActivity()
            if (activity is com.wellnessapp.SimpleMainActivity) {
                // Use reflection to access the private method or create a public method
                // For now, let's use a different approach - find the bottom navigation and trigger it
                val bottomNav = activity.findViewById<com.google.android.material.bottomnavigation.BottomNavigationView>(R.id.bottom_navigation)
                bottomNav.selectedItemId = R.id.nav_habits
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
    
    private fun navigateToMood() {
        try {
            // Get the parent activity and navigate to mood
            val activity = requireActivity()
            if (activity is com.wellnessapp.SimpleMainActivity) {
                // Use reflection to access the private method or create a public method
                // For now, let's use a different approach - find the bottom navigation and trigger it
                val bottomNav = activity.findViewById<com.google.android.material.bottomnavigation.BottomNavigationView>(R.id.bottom_navigation)
                bottomNav.selectedItemId = R.id.nav_mood
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
