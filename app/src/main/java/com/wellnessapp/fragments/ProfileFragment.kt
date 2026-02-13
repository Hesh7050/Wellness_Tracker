package com.wellnessapp.fragments

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.fragment.app.Fragment
import com.wellnessapp.LoginActivity
import com.wellnessapp.R
import com.wellnessapp.data.DataManager
import com.wellnessapp.data.SampleDataInitializer
import com.wellnessapp.model.User
import java.text.SimpleDateFormat
import java.util.*

class ProfileFragment : Fragment() {
    
    private lateinit var dataManager: DataManager
    private lateinit var textUserName: TextView
    private lateinit var textUserEmail: TextView
    private lateinit var textUserUsername: TextView
    private lateinit var textMemberSince: TextView
    private lateinit var textTotalHabits: TextView
    private lateinit var textTotalMoods: TextView
    private lateinit var btnLogout: Button
    private lateinit var btnEditProfile: Button
    private lateinit var userAvatar: ImageView

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.fragment_profile, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        try {
            dataManager = DataManager(requireContext())
            
            // Initialize sample data if needed
            val sampleDataInitializer = SampleDataInitializer(dataManager)
            sampleDataInitializer.initializeSampleData()
            
            setupViews(view)
            loadUserProfile()
            setupClickListeners()
            
            
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(context, "Error in ProfileFragment: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }
    
    private fun setupViews(view: View) {
        textUserName = view.findViewById(R.id.text_user_name)
        textUserEmail = view.findViewById(R.id.text_user_email)
        textUserUsername = view.findViewById(R.id.text_user_username)
        textMemberSince = view.findViewById(R.id.text_member_since)
        textTotalHabits = view.findViewById(R.id.text_total_habits)
        textTotalMoods = view.findViewById(R.id.text_total_moods)
        btnLogout = view.findViewById(R.id.btn_logout)
        btnEditProfile = view.findViewById(R.id.btn_edit_profile)
        userAvatar = view.findViewById(R.id.user_avatar)
    }
    
    private fun loadUserProfile() {
        val currentUser = dataManager.getCurrentUser()
        
        if (currentUser != null) {
            // Display user information
            textUserName.text = currentUser.name
            textUserEmail.text = currentUser.email
            textUserUsername.text = "@${currentUser.username}"
            
            // Format member since date
            val dateFormat = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
            textMemberSince.text = "Member since ${dateFormat.format(Date(currentUser.createdAt))}"
            
            // Calculate user stats
            val totalHabits = dataManager.getHabits().size
            val totalMoods = dataManager.getMoodEntries().size
            
            textTotalHabits.text = "$totalHabits habits created"
            textTotalMoods.text = "$totalMoods moods logged"
            
            // Set user avatar (using first letter of name)
            // val firstLetter = currentUser.name.firstOrNull()?.uppercase() ?: "U"
            userAvatar.setImageResource(R.drawable.ic_person) // You can customize this
            
        } else {
            // No user logged in - this shouldn't happen due to login check
            textUserName.text = "No User"
            textUserEmail.text = "No email"
            textUserUsername.text = "@unknown"
            textMemberSince.text = "Not available"
            textTotalHabits.text = "0 habits"
            textTotalMoods.text = "0 moods"
        }
    }
    
    private fun setupClickListeners() {
        btnLogout.setOnClickListener {
            // Show confirmation dialog
            android.app.AlertDialog.Builder(requireContext())
                .setTitle("Logout")
                .setMessage("Are you sure you want to logout?")
                .setPositiveButton("Yes") { _, _ ->
                    performLogout()
                }
                .setNegativeButton("Cancel", null)
                .show()
        }
        
        btnEditProfile.setOnClickListener {
        }
    }
    
    private fun performLogout() {
        try {
            // Clear current user session
            dataManager.logout()
            
            
            // Navigate to login activity
            val intent = Intent(requireContext(), LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            requireActivity().finish()
            
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(context, "Error during logout: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }
    
    override fun onResume() {
        super.onResume()
        // Refresh profile data when fragment becomes visible
        loadUserProfile()
    }
}
