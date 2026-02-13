package com.wellnessapp.fragments

import android.app.AlertDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.wellnessapp.R
import com.wellnessapp.adapters.HabitsAdapter
import com.wellnessapp.data.DataManager
import com.wellnessapp.databinding.FragmentHabitsBinding
import com.wellnessapp.databinding.DialogAddHabitBinding
import com.wellnessapp.model.Habit
import java.text.SimpleDateFormat
import java.util.*

class HabitsFragment : Fragment() {
    private var _binding: FragmentHabitsBinding? = null
    private val binding get() = _binding!!
    
    private lateinit var dataManager: DataManager
    private lateinit var habitsAdapter: HabitsAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHabitsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        try {
            dataManager = DataManager(requireContext())
            setupRecyclerView()
            setupFloatingActionButton()
            loadHabits()
            updateProgressSummary()
        } catch (e: Exception) {
            e.printStackTrace()
            android.widget.Toast.makeText(context, "Error initializing habits fragment: ${e.message}", android.widget.Toast.LENGTH_LONG).show()
        }
    }

    private fun setupRecyclerView() {
        habitsAdapter = HabitsAdapter(
            onHabitClick = { habit -> showHabitDetails(habit) },
            onHabitEdit = { habit -> showEditHabitDialog(habit) },
            onHabitDelete = { habit -> showDeleteConfirmation(habit) },
            onProgressUpdate = { habit, progress -> updateHabitProgress(habit, progress) }
        )
        
        // Set the data manager for the adapter
        habitsAdapter.setDataManager(dataManager)
        
        binding.recyclerViewHabits.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = habitsAdapter
        }
    }

    private fun setupFloatingActionButton() {
        binding.fabAddHabit.setOnClickListener {
            showAddHabitDialog()
        }
    }

    private fun loadHabits() {
        habitsAdapter.refreshHabits()
        updateEmptyState()
        updateProgressSummary()
    }

    private fun updateEmptyState() {
        val isEmpty = habitsAdapter.itemCount == 0
        binding.textEmptyState.visibility = if (isEmpty) View.VISIBLE else View.GONE
        binding.recyclerViewHabits.visibility = if (isEmpty) View.GONE else View.VISIBLE
    }

    private fun updateProgressSummary() {
        val todayProgress = dataManager.getTodayHabitCompletionPercentage()
        val habits = habitsAdapter.getAllHabits()
        val completedHabits = habits.count { habit ->
            val progress = dataManager.getTodayHabitProgress(habit.id)
            progress.isCompleted
        }
        
        binding.textProgressSummary.text = getString(
            R.string.today_progress,
            completedHabits,
            habits.size,
            String.format("%.1f", todayProgress)
        )
        
        binding.progressBarOverall.progress = todayProgress.toInt()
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

    private fun showEditHabitDialog(habit: Habit) {
        val dialogBinding = DialogAddHabitBinding.inflate(layoutInflater)
        dialogBinding.editTextHabitName.setText(habit.name)
        dialogBinding.editTextTarget.setText(habit.target.toString())
        
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Edit Habit")
            .setView(dialogBinding.root)
            .setPositiveButton(R.string.save) { _, _ ->
                val name = dialogBinding.editTextHabitName.text.toString().trim()
                val target = dialogBinding.editTextTarget.text.toString().toIntOrNull() ?: 1
                
                if (name.isNotEmpty()) {
                    val updatedHabit = habit.copy(name = name, target = target)
                    updateHabit(updatedHabit)
                } else {
                    Toast.makeText(context, "Please enter a habit name", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    private fun showDeleteConfirmation(habit: Habit) {
        AlertDialog.Builder(requireContext())
            .setTitle("Delete Habit")
            .setMessage("Are you sure you want to delete '${habit.name}'? This action cannot be undone.")
            .setPositiveButton(R.string.delete) { _, _ ->
                deleteHabit(habit)
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    private fun showHabitDetails(habit: Habit) {
        val progress = dataManager.getTodayHabitProgress(habit.id)
        val message = buildString {
            appendLine("Habit: ${habit.name}")
            appendLine("Target: ${habit.target} ${habit.unit}")
            appendLine("Today's Progress: ${progress.completed}/${habit.target}")
            appendLine("Completion: ${String.format("%.1f", progress.progressPercentage)}%")
        }
        
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Habit Details")
            .setMessage(message)
            .setPositiveButton(R.string.ok, null)
            .show()
    }

    private fun addHabit(habit: Habit) {
        habitsAdapter.addHabit(habit)
        updateEmptyState()
        updateProgressSummary()
    }

    private fun updateHabit(habit: Habit) {
        habitsAdapter.updateHabit(habit)
        updateEmptyState()
        updateProgressSummary()
    }

    private fun deleteHabit(habit: Habit) {
        habitsAdapter.deleteHabit(habit)
        updateEmptyState()
        updateProgressSummary()
    }

    private fun updateHabitProgress(habit: Habit, newProgress: Int) {
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        val progress = dataManager.getHabitProgress(habit.id, today) ?: 
            com.wellnessapp.model.HabitProgress(habitId = habit.id, date = today)
        
        val updatedProgress = progress.copy(completed = newProgress, target = habit.target)
        dataManager.saveHabitProgress(updatedProgress)
        
        habitsAdapter.notifyDataSetChanged()
        updateProgressSummary()
    }

    fun refreshData() {
        loadHabits()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
