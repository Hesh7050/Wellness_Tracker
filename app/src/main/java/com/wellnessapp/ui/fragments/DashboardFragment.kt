package com.wellnessapp.ui.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.wellnessapp.R
import com.wellnessapp.analytics.WellnessAnalytics
import com.wellnessapp.data.DataManager

class DashboardFragment : Fragment() {
    private lateinit var dataManager: DataManager
    private lateinit var analytics: WellnessAnalytics
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.fragment_dashboard, container, false)
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        dataManager = DataManager(requireContext())
        analytics = WellnessAnalytics(dataManager)
        
        loadDashboardData()
    }
    
    private fun loadDashboardData() {
        // Update streaks
        analytics.updateAllStreaks()
        
        // Load today's progress
        val todayProgress = dataManager.getTodayHabitCompletionPercentage()
        
        // Load habits summary
        val habits = dataManager.getHabits()
        val completedToday = habits.count { habit ->
            val today = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault()).format(java.util.Date())
            val progress = dataManager.getHabitProgress(habit.id, today)
            progress?.isCompleted == true
        }
        
        // Load mood trend
        val moodTrend = analytics.getMoodTrend(7)
        
        // Load achievements
        val achievements = analytics.checkAchievements()
        
        // Load insights
        val insights = analytics.generateWeeklyInsights()
        
        // Load streak info
        val maxStreak = habits.maxOfOrNull { it.streak } ?: 0
    }
}