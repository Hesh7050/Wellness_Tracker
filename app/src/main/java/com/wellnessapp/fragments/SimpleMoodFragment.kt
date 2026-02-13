package com.wellnessapp.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.wellnessapp.R
import com.wellnessapp.data.DataManager
import com.wellnessapp.data.SampleDataInitializer
import com.wellnessapp.model.MoodEntry
import com.wellnessapp.model.MoodType
import java.text.SimpleDateFormat
import java.util.*

class SimpleMoodFragment : Fragment() {
    
    private lateinit var dataManager: DataManager
    private lateinit var moodRecyclerView: RecyclerView
    private lateinit var fabAddMood: FloatingActionButton
    private lateinit var emptyState: TextView
    
    private val moodEntries = mutableListOf<MoodEntry>()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.fragment_simple_mood, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        try {
            dataManager = DataManager(requireContext())
            
            // Initialize sample data if needed
            val sampleDataInitializer = SampleDataInitializer(dataManager)
            sampleDataInitializer.initializeSampleData()
            
            setupViews(view)
            setupRecyclerView()
            loadMoodEntries()
            
            
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(context, "Error in SimpleMoodFragment: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }
    
    private fun setupViews(view: View) {
        moodRecyclerView = view.findViewById(R.id.recycler_view_moods)
        fabAddMood = view.findViewById(R.id.fab_add_mood)
        emptyState = view.findViewById(R.id.text_empty_state)
        
        fabAddMood.setOnClickListener {
            showAddMoodDialog()
        }
    }
    
    private fun setupRecyclerView() {
        moodRecyclerView.layoutManager = LinearLayoutManager(context)
        moodRecyclerView.adapter = com.wellnessapp.adapters.SimpleMoodAdapter(moodEntries)
    }
    
    private fun loadMoodEntries() {
        moodEntries.clear()
        moodEntries.addAll(dataManager.getMoodEntries())
        
        if (moodEntries.isEmpty()) {
            emptyState.visibility = View.VISIBLE
            moodRecyclerView.visibility = View.GONE
        } else {
            emptyState.visibility = View.GONE
            moodRecyclerView.visibility = View.VISIBLE
        }
        
        moodRecyclerView.adapter?.notifyDataSetChanged()
    }
    
    private fun showAddMoodDialog() {
        val moodTypes = MoodType.values()
        val moodNames = moodTypes.map { "${it.emoji} ${it.name.lowercase().replaceFirstChar { char -> char.uppercase() }}" }
        
        AlertDialog.Builder(requireContext())
            .setTitle("Select Your Mood")
            .setItems(moodNames.toTypedArray()) { _, which ->
                val selectedMood = moodTypes[which]
                addMoodEntry(selectedMood)
            }
            .setNegativeButton("Cancel") { dialog, _ ->
                dialog.dismiss()
            }
            .show()
    }
    
    private fun addMoodEntry(moodType: MoodType) {
        val moodEntry = MoodEntry(
            id = UUID.randomUUID().toString(),
            moodType = moodType,
            note = "Feeling ${moodType.name.lowercase()}",
            date = Date(),
            timestamp = System.currentTimeMillis()
        )
        
        dataManager.addMoodEntry(moodEntry)
        loadMoodEntries()
        
    }
}
