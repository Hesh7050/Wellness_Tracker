package com.wellnessapp

import android.content.Intent
import android.os.Bundle
import android.widget.FrameLayout
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.wellnessapp.data.DataManager
import com.wellnessapp.fragments.WorkingDashboardFragment
import com.wellnessapp.fragments.SimpleHabitsFragment
import com.wellnessapp.fragments.SimpleMoodFragment
import com.wellnessapp.fragments.SimpleSettingsFragment
import com.wellnessapp.fragments.ProfileFragment

class SimpleMainActivity : AppCompatActivity() {
    
    private lateinit var fragmentContainer: FrameLayout
    private lateinit var bottomNavigation: BottomNavigationView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main_simple)
        
        try {
            // Check if user is logged in
            val dataManager = DataManager(this)
            if (!dataManager.isLoggedIn()) {
                // Redirect to login if not logged in
                val intent = Intent(this, LoginActivity::class.java)
                startActivity(intent)
                finish()
                return
            }
            
            fragmentContainer = findViewById(R.id.fragment_container)
            bottomNavigation = findViewById(R.id.bottom_navigation)
            
            setupBottomNavigation()
            
            // Load working dashboard fragment
            if (savedInstanceState == null) {
                supportFragmentManager.beginTransaction()
                    .replace(R.id.fragment_container, WorkingDashboardFragment())
                    .commit()
                
                // Set the dashboard as selected
                bottomNavigation.selectedItemId = R.id.nav_dashboard
            }
            
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }
    
    private fun setupBottomNavigation() {
        bottomNavigation.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_dashboard -> {
                    replaceFragment(WorkingDashboardFragment())
                    true
                }
                R.id.nav_habits -> {
                    replaceFragment(SimpleHabitsFragment())
                    true
                }
                R.id.nav_mood -> {
                    replaceFragment(SimpleMoodFragment())
                    true
                }
                R.id.nav_settings -> {
                    replaceFragment(SimpleSettingsFragment())
                    true
                }
                R.id.nav_profile -> {
                    replaceFragment(ProfileFragment())
                    true
                }
                else -> false
            }
        }
    }
    
    private fun replaceFragment(fragment: androidx.fragment.app.Fragment) {
        try {
            supportFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .commit()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
