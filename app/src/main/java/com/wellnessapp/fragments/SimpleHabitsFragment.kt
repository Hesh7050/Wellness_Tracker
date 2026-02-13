package com.wellnessapp.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.wellnessapp.R
import com.wellnessapp.data.DataManager
import com.wellnessapp.data.SampleDataInitializer
import com.wellnessapp.databinding.DialogAddHabitBinding
import com.wellnessapp.model.Habit
import java.text.SimpleDateFormat
import java.util.*

class SimpleHabitsFragment : Fragment() {
    
    private lateinit var dataManager: DataManager
    private lateinit var habitsRecyclerView: RecyclerView
    private lateinit var progressSummary: TextView
    private lateinit var progressBar: ProgressBar
    private lateinit var emptyState: TextView
    private lateinit var fabAddHabit: FloatingActionButton
    
    private val habits = mutableListOf<Habit>()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.fragment_simple_habits, container, false)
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
            loadHabits()
            updateProgressSummary()
            
            
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(context, "Error in SimpleHabitsFragment: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }
    
    private fun setupViews(view: View) {
        habitsRecyclerView = view.findViewById(R.id.recycler_view_habits)
        progressSummary = view.findViewById(R.id.text_progress_summary)
        progressBar = view.findViewById(R.id.progress_bar_overall)
        emptyState = view.findViewById(R.id.text_empty_state)
        fabAddHabit = view.findViewById(R.id.fab_add_habit)
        
        fabAddHabit.setOnClickListener {
            showAddHabitDialog()
        }
    }
    
    private fun setupRecyclerView() {
        habitsRecyclerView.layoutManager = LinearLayoutManager(context)
        habitsRecyclerView.adapter = com.wellnessapp.adapters.SimpleHabitsAdapter(habits) { habit ->
            showHabitDetails(habit)
        }
    }
    
    private fun loadHabits() {
        habits.clear()
        habits.addAll(dataManager.getHabits().filter { it.isActive })
        
        if (habits.isEmpty()) {
            emptyState.visibility = View.VISIBLE
            habitsRecyclerView.visibility = View.GONE
        } else {
            emptyState.visibility = View.GONE
            habitsRecyclerView.visibility = View.VISIBLE
        }
        
        habitsRecyclerView.adapter?.notifyDataSetChanged()
    }
    
    private fun updateProgressSummary() {
        val todayProgress = dataManager.getTodayHabitCompletionPercentage()
        val completedHabits = habits.count { habit ->
            val progress = dataManager.getTodayHabitProgress(habit.id)
            progress.isCompleted
        }
        
        progressSummary.text = "Today's Progress: $completedHabits/${habits.size} (${String.format("%.1f", todayProgress)}%)"
        progressBar.progress = todayProgress.toInt()
    }
    
    private fun showHabitDetails(habit: Habit) {
        // TODO: Implement habit details dialog
        // For now, just show a simple toast
        Toast.makeText(context, "Habit: ${habit.name}", Toast.LENGTH_SHORT).show()
    }
    
    private fun showAddHabitDialog() {
        val dialogBinding = DialogAddHabitBinding.inflate(layoutInflater)
        
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.add_habit)
            .setView(dialogBinding.root)
            .setPositiveButton(R.string.save) { _, _ ->
                val name = dialogBinding.editTextHabitName.text.toString().trim()
                val target = dialogBinding.editTextTarget.text.toString().toIntOrNull() ?: 1
                
                if (name.isNotEmpty()) {
                    val habit = Habit(
                        id = UUID.randomUUID().toString(),
                        name = name,
                        target = target,
                        unit = "times"
                    )
                    addHabit(habit)
                } else {
                    Toast.makeText(context, "Please enter a habit name", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }
    
    private fun addHabit(habit: Habit) {
        val updatedHabits = habits + habit
        dataManager.saveHabits(updatedHabits)
        loadHabits()
        updateProgressSummary()
    }
    
    fun refreshData() {
        loadHabits()
        updateProgressSummary()
    }
}
