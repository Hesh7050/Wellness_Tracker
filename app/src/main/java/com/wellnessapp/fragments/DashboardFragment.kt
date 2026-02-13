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

class DashboardFragment : Fragment() {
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
            updateDashboard()
        } catch (e: Exception) {
            e.printStackTrace()
            android.widget.Toast.makeText(context, "Error in DashboardFragment: ${e.message}", android.widget.Toast.LENGTH_LONG).show()
        }
    }

    private fun updateDashboard() {
        val habits = dataManager.getHabits()
        val todayProgress = dataManager.getTodayHabitCompletionPercentage()
        val completedHabits = habits.count { habit ->
            val progress = dataManager.getTodayHabitProgress(habit.id)
            progress.isCompleted
        }
        
        val moodEntries = dataManager.getMoodEntriesForDate(Date())
        val latestMood = moodEntries.maxByOrNull { it.timestamp }
        
        // Update UI elements if they exist
        view?.let { rootView ->
            rootView.findViewById<android.widget.TextView>(R.id.text_habits_completed)?.text = 
                "Completed: $completedHabits/${habits.size}"
            
            rootView.findViewById<android.widget.TextView>(R.id.text_progress_percentage)?.text = 
                "${String.format("%.1f", todayProgress)}%"
            
            rootView.findViewById<android.widget.TextView>(R.id.text_mood_emoji)?.text = 
                latestMood?.moodType?.emoji ?: "😐"
            
            rootView.findViewById<android.widget.TextView>(R.id.text_mood_description)?.text = 
                "Feeling ${latestMood?.moodType?.name?.lowercase() ?: "neutral"}"
            
            rootView.findViewById<android.widget.TextView>(R.id.text_current_streak)?.text = 
                "Max Streak: ${habits.maxOfOrNull { it.streak } ?: 0} days"
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
    }
}