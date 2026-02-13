package com.wellnessapp

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.wellnessapp.databinding.ActivityMainBinding
import com.wellnessapp.fragments.DashboardSimpleFragment
import com.wellnessapp.fragments.HabitsFragment
import com.wellnessapp.fragments.MoodJournalFragment
import com.wellnessapp.fragments.SettingsFragment
import com.wellnessapp.data.DataManager
import com.wellnessapp.data.SampleDataInitializer
import com.wellnessapp.service.StepCounterService

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private lateinit var dataManager: DataManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        try {
            setContentView(R.layout.activity_main_simple)
            binding = ActivityMainBinding.inflate(layoutInflater)

            dataManager = DataManager(this)
            
            // Initialize sample data on first launch
            val sampleDataInitializer = SampleDataInitializer(dataManager)
            sampleDataInitializer.initializeSampleData()

            setupBottomNavigation()
            setupToolbar()
            
            // Load default fragment
            if (savedInstanceState == null) {
                try {
                    supportFragmentManager.beginTransaction()
                        .replace(R.id.fragment_container, DashboardSimpleFragment())
                        .commit()
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }

            // Start step counter service if enabled
            val settings = dataManager.getUserSettings()
            if (settings.stepCounterEnabled) {
                startService(Intent(this, StepCounterService::class.java))
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun setupBottomNavigation() {
        // Check if we're in landscape or tablet mode
        val isLandscape = resources.configuration.orientation == android.content.res.Configuration.ORIENTATION_LANDSCAPE
        val isTablet = resources.configuration.smallestScreenWidthDp >= 600
        
        if (isLandscape || isTablet) {
            // Use NavigationView for landscape/tablet
            try {
                binding.navigationView?.setNavigationItemSelectedListener { item ->
                    when (item.itemId) {
                        R.id.nav_dashboard -> {
                            replaceFragment(DashboardSimpleFragment())
                            true
                        }
                        R.id.nav_habits -> {
                            replaceFragment(HabitsFragment())
                            true
                        }
                        R.id.nav_mood -> {
                            replaceFragment(MoodJournalFragment())
                            true
                        }
                        R.id.nav_settings -> {
                            replaceFragment(SettingsFragment())
                            true
                        }
                        else -> false
                    }
                }
            } catch (e: Exception) {
                // Fallback to bottom navigation if navigation view is not available
                setupBottomNavigationFallback()
            }
        } else {
            // Use BottomNavigationView for portrait phone
            setupBottomNavigationFallback()
        }
    }
    
    private fun setupBottomNavigationFallback() {
        binding.bottomNavigation?.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_dashboard -> {
                    replaceFragment(DashboardSimpleFragment())
                    true
                }
                R.id.nav_habits -> {
                    replaceFragment(HabitsFragment())
                    true
                }
                R.id.nav_mood -> {
                    replaceFragment(MoodJournalFragment())
                    true
                }
                R.id.nav_settings -> {
                    replaceFragment(SettingsFragment())
                    true
                }
                else -> false
            }
        }
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.title = getString(R.string.app_name)
    }

    private fun replaceFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, fragment)
            .commit()
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.main_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_share -> {
                shareWellnessData()
                true
            }
            R.id.action_export -> {
                exportData()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    private fun shareWellnessData() {
        val todayProgress = dataManager.getTodayHabitCompletionPercentage()
        val moodEntries = dataManager.getMoodEntriesForDate(java.util.Date())
        val latestMood = moodEntries.maxByOrNull { it.timestamp }
        
        val shareText = buildString {
            appendLine("🌟 Wellness Update for Today")
            appendLine("Habit Completion: ${String.format("%.1f", todayProgress)}%")
            if (latestMood != null) {
                appendLine("Current Mood: ${latestMood.moodType.emoji}")
            }
            appendLine("Keep up the great work! 💪")
        }

        val shareIntent = Intent().apply {
            action = Intent.ACTION_SEND
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, shareText)
        }
        startActivity(Intent.createChooser(shareIntent, "Share Wellness Update"))
    }

    private fun exportData() {
        val data = dataManager.exportData()
        val exportIntent = Intent().apply {
            action = Intent.ACTION_SEND
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, data)
            putExtra(Intent.EXTRA_SUBJECT, "Wellness Data Export")
        }
        startActivity(Intent.createChooser(exportIntent, "Export Data"))
    }

    fun switchToHabits() {
        replaceFragment(HabitsFragment())
        binding.bottomNavigation?.selectedItemId = R.id.nav_habits
    }
    
    fun switchToMood() {
        replaceFragment(MoodJournalFragment())
        binding.bottomNavigation?.selectedItemId = R.id.nav_mood
    }
    
    fun switchToDashboard() {
        replaceFragment(DashboardSimpleFragment())
        binding.bottomNavigation?.selectedItemId = R.id.nav_dashboard
    }

    override fun onResume() {
        super.onResume()
        // Update UI when returning to app
        val currentFragment = supportFragmentManager.findFragmentById(R.id.fragment_container)
        if (currentFragment is HabitsFragment) {
            currentFragment.refreshData()
        } else if (currentFragment is DashboardSimpleFragment) {
            // Refresh dashboard data
        }
    }
}
