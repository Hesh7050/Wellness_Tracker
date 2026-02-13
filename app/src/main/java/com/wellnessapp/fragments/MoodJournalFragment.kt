package com.wellnessapp.fragments

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.wellnessapp.R
import com.wellnessapp.adapters.MoodEntriesAdapter
import com.wellnessapp.data.DataManager
import com.wellnessapp.databinding.FragmentMoodJournalBinding
import com.wellnessapp.databinding.DialogAddMoodBinding
import com.wellnessapp.model.MoodEntry
import com.wellnessapp.model.MoodType
import java.text.SimpleDateFormat
import java.util.*

class MoodJournalFragment : Fragment() {
    private var _binding: FragmentMoodJournalBinding? = null
    private val binding get() = _binding!!
    
    private lateinit var dataManager: DataManager
    private lateinit var moodAdapter: MoodEntriesAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMoodJournalBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        dataManager = DataManager(requireContext())
        setupRecyclerView()
        setupFloatingActionButton()
        loadMoodEntries()
    }

    private fun setupRecyclerView() {
        moodAdapter = MoodEntriesAdapter(
            onMoodClick = { mood -> showMoodDetails(mood) },
            onMoodShare = { mood -> shareMood(mood) },
            onMoodEdit = { mood -> showEditMoodDialog(mood) },
            onMoodDelete = { mood -> showDeleteMoodDialog(mood) }
        )
        
        // Set data manager for CRUD operations
        moodAdapter.setDataManager(dataManager)
        
        binding.recyclerViewMoods.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = moodAdapter
        }
    }

    private fun setupFloatingActionButton() {
        binding.fabAddMood.setOnClickListener {
            showAddMoodDialog()
        }
    }

    private fun loadMoodEntries() {
        moodAdapter.refreshMoodEntries()
        
        val isEmpty = moodAdapter.itemCount == 0
        binding.textEmptyState.visibility = if (isEmpty) View.VISIBLE else View.GONE
        binding.recyclerViewMoods.visibility = if (isEmpty) View.GONE else View.VISIBLE
    }

    private fun showAddMoodDialog() {
        val dialogBinding = DialogAddMoodBinding.inflate(layoutInflater)
        var selectedMood = MoodType.NEUTRAL
        
        // Set up mood selection
        val moodButtons = listOf(
            dialogBinding.buttonHappy to MoodType.HAPPY,
            dialogBinding.buttonSad to MoodType.SAD,
            dialogBinding.buttonAngry to MoodType.ANGRY,
            dialogBinding.buttonCalm to MoodType.CALM,
            dialogBinding.buttonExcited to MoodType.EXCITED,
            dialogBinding.buttonTired to MoodType.TIRED,
            dialogBinding.buttonNeutral to MoodType.NEUTRAL,
            dialogBinding.buttonStressed to MoodType.STRESSED,
            dialogBinding.buttonGrateful to MoodType.GRATEFUL,
            dialogBinding.buttonLonely to MoodType.LONELY
        )
        
        moodButtons.forEach { (button, mood) ->
            button.setOnClickListener {
                // Reset all button states
                moodButtons.forEach { (btn, _) -> 
                    btn.isSelected = false
                    btn.alpha = 0.6f
                }
                // Select current button
                button.isSelected = true
                button.alpha = 1.0f
                selectedMood = mood
            }
        }
        
        // Set initial selection
        dialogBinding.buttonNeutral.isSelected = true
        dialogBinding.buttonNeutral.alpha = 1.0f
        
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.add_mood)
            .setView(dialogBinding.root)
            .setPositiveButton(R.string.save) { _, _ ->
                val note = dialogBinding.editTextNote.text.toString().trim()
                val moodEntry = MoodEntry(
                    id = UUID.randomUUID().toString(),
                    moodType = selectedMood,
                    note = note,
                    date = Date(),
                    timestamp = System.currentTimeMillis()
                )
                addMoodEntry(moodEntry)
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    private fun showMoodDetails(mood: MoodEntry) {
        val dateFormat = SimpleDateFormat("MMM dd, yyyy 'at' HH:mm", Locale.getDefault())
        val message = buildString {
            appendLine("Mood: ${mood.moodType.emoji} ${mood.moodType.name}")
            appendLine("Date: ${dateFormat.format(mood.date)}")
            if (mood.note.isNotEmpty()) {
                appendLine("Note: ${mood.note}")
            }
        }
        
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Mood Entry")
            .setMessage(message)
            .setPositiveButton(R.string.ok, null)
            .setNeutralButton("Share") { _, _ -> shareMood(mood) }
            .show()
    }

    private fun shareMood(mood: MoodEntry) {
        val dateFormat = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
        val shareText = buildString {
            appendLine("🌟 Mood Update")
            appendLine("${mood.moodType.emoji} ${mood.moodType.name}")
            appendLine("Date: ${dateFormat.format(mood.date)}")
            if (mood.note.isNotEmpty()) {
                appendLine("Note: ${mood.note}")
            }
            appendLine("Tracked with Wellness App 💪")
        }

        val shareIntent = Intent().apply {
            action = Intent.ACTION_SEND
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, shareText)
        }
        startActivity(Intent.createChooser(shareIntent, "Share Mood"))
    }

    private fun addMoodEntry(mood: MoodEntry) {
        moodAdapter.addMoodEntry(mood)
        updateEmptyState()
    }

    private fun showEditMoodDialog(mood: MoodEntry) {
        val dialogBinding = DialogAddMoodBinding.inflate(layoutInflater)
        var selectedMood = mood.moodType
        
        // Set up mood selection
        val moodButtons = listOf(
            dialogBinding.buttonHappy to MoodType.HAPPY,
            dialogBinding.buttonSad to MoodType.SAD,
            dialogBinding.buttonAngry to MoodType.ANGRY,
            dialogBinding.buttonCalm to MoodType.CALM,
            dialogBinding.buttonExcited to MoodType.EXCITED,
            dialogBinding.buttonTired to MoodType.TIRED,
            dialogBinding.buttonNeutral to MoodType.NEUTRAL,
            dialogBinding.buttonStressed to MoodType.STRESSED,
            dialogBinding.buttonGrateful to MoodType.GRATEFUL,
            dialogBinding.buttonLonely to MoodType.LONELY
        )
        
        moodButtons.forEach { (button, moodType) ->
            button.setOnClickListener {
                // Reset all button states
                moodButtons.forEach { (btn, _) -> 
                    btn.isSelected = false
                    btn.alpha = 0.6f
                }
                // Select current button
                button.isSelected = true
                button.alpha = 1.0f
                selectedMood = moodType
            }
        }
        
        // Set initial selection
        moodButtons.find { it.second == selectedMood }?.let { (button, _) ->
            button.isSelected = true
            button.alpha = 1.0f
        }
        
        // Pre-fill note
        dialogBinding.editTextNote.setText(mood.note)
        
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Edit Mood")
            .setView(dialogBinding.root)
            .setPositiveButton("Save") { _, _ ->
                val note = dialogBinding.editTextNote.text.toString().trim()
                val updatedMood = mood.copy(
                    moodType = selectedMood,
                    note = note
                )
                moodAdapter.updateMoodEntry(updatedMood)
                updateEmptyState()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showDeleteMoodDialog(mood: MoodEntry) {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Delete Mood Entry")
            .setMessage("Are you sure you want to delete this mood entry?")
            .setPositiveButton("Delete") { _, _ ->
                moodAdapter.deleteMoodEntry(mood)
                updateEmptyState()
                Toast.makeText(context, "Mood entry deleted", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun updateEmptyState() {
        val isEmpty = moodAdapter.itemCount == 0
        binding.textEmptyState.visibility = if (isEmpty) View.VISIBLE else View.GONE
        binding.recyclerViewMoods.visibility = if (isEmpty) View.GONE else View.VISIBLE
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
