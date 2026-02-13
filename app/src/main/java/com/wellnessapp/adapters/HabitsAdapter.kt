package com.wellnessapp.adapters

import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.view.LayoutInflater
import android.view.ViewGroup
import android.view.animation.AccelerateDecelerateInterpolator
import androidx.recyclerview.widget.RecyclerView
import com.wellnessapp.databinding.ItemHabitBinding
import com.wellnessapp.model.Habit
import com.wellnessapp.data.DataManager
import java.text.SimpleDateFormat
import java.util.*

class HabitsAdapter(
    private val onHabitClick: (Habit) -> Unit,
    private val onHabitEdit: (Habit) -> Unit,
    private val onHabitDelete: (Habit) -> Unit,
    private val onProgressUpdate: (Habit, Int) -> Unit
) : RecyclerView.Adapter<HabitsAdapter.HabitViewHolder>() {

    private lateinit var dataManager: DataManager
    private var habits: MutableList<Habit> = mutableListOf()

    fun setDataManager(dataManager: DataManager) {
        this.dataManager = dataManager
        // Initialize list from storage to keep adapter in sync
        refreshHabits()
    }

    // CRUD Operations
    fun addHabit(habit: Habit) {
        if (!::dataManager.isInitialized) return
        // Persist and update in-memory, avoid duplicates by id
        dataManager.addHabit(habit)
        val existingIndex = habits.indexOfFirst { it.id == habit.id }
        if (existingIndex != -1) {
            habits[existingIndex] = habit
            notifyItemChanged(existingIndex)
        } else {
            habits.add(habit)
            notifyItemInserted(habits.size - 1)
        }
    }

    fun updateHabit(habit: Habit) {
        if (!::dataManager.isInitialized) return
        dataManager.updateHabit(habit)
        val index = habits.indexOfFirst { it.id == habit.id }
        if (index != -1) {
            habits[index] = habit
            notifyItemChanged(index)
        }
    }

    fun deleteHabit(habit: Habit) {
        if (!::dataManager.isInitialized) return
        dataManager.deleteHabit(habit.id)
        val index = habits.indexOfFirst { it.id == habit.id }
        if (index != -1) {
            habits.removeAt(index)
            notifyItemRemoved(index)
        }
    }

    fun getHabitById(id: String): Habit? {
        return habits.find { it.id == id }
    }

    fun getAllHabits(): List<Habit> {
        return habits.toList()
    }

    fun refreshHabits() {
        if (!::dataManager.isInitialized) return
        val current = dataManager.getHabits().filter { it.isActive }
        habits.clear()
        habits.addAll(current)
        notifyDataSetChanged()
    }

    fun addHabits(newHabits: List<Habit>) {
        if (!::dataManager.isInitialized) return
        // Persist each and merge without duplicates
        newHabits.forEach { habit ->
            dataManager.addHabit(habit)
            val existingIndex = habits.indexOfFirst { it.id == habit.id }
            if (existingIndex != -1) {
                habits[existingIndex] = habit
            } else {
                habits.add(habit)
            }
        }
        notifyDataSetChanged()
    }

    // Replace the entire list with a new one, persisting as needed
    fun setHabits(replacement: List<Habit>) {
        if (!::dataManager.isInitialized) return
        replacement.forEach { dataManager.addHabit(it) }
        habits.clear()
        habits.addAll(replacement)
        notifyDataSetChanged()
    }

    private fun showHabitDetails(habit: Habit) {
        // This will be handled by the fragment's onHabitClick callback
        onHabitClick(habit)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HabitViewHolder {
        val binding = ItemHabitBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return HabitViewHolder(binding)
    }

    override fun onBindViewHolder(holder: HabitViewHolder, position: Int) {
        holder.bind(habits[position])
    }

    override fun getItemCount(): Int = habits.size

    inner class HabitViewHolder(private val binding: ItemHabitBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(habit: Habit) {
            binding.textHabitName.text = habit.name
            binding.textHabitTarget.text = "Target: ${habit.target} ${habit.unit}"

            // Get today's progress
            val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
            val progress = if (::dataManager.isInitialized) {
                dataManager.getHabitProgress(habit.id, today) ?: 
                    com.wellnessapp.model.HabitProgress(habitId = habit.id, date = today, target = habit.target)
            } else {
                com.wellnessapp.model.HabitProgress(habitId = habit.id, date = today, target = habit.target)
            }

            val currentProgress = progress.completed
            val target = habit.target
            val percentage = if (target > 0) (currentProgress.toFloat() / target.toFloat() * 100).toInt() else 0

            binding.textProgress.text = "Progress: $currentProgress/$target"
            binding.textPercentage.text = "$percentage%"
            binding.progressBar.progress = percentage

            // Add streak information
            if (habit.streak > 0) {
                binding.root.findViewById<android.widget.TextView>(com.wellnessapp.R.id.text_streak)?.text = "🔥 ${habit.streak} day streak"
            }

            // Set up click listeners
            binding.root.setOnClickListener { onHabitClick(habit) }
            binding.buttonEdit.setOnClickListener { onHabitEdit(habit) }
            binding.buttonDelete.setOnClickListener { onHabitDelete(habit) }
            
            // Add long click for detailed view
            binding.root.setOnLongClickListener {
                showHabitDetails(habit)
                true
            }

            // Set up progress buttons
            binding.buttonIncrease.setOnClickListener {
                val newProgress = (currentProgress + 1).coerceAtMost(target)
                onProgressUpdate(habit, newProgress)
                animateProgressUpdate()
            }

            binding.buttonDecrease.setOnClickListener {
                val newProgress = (currentProgress - 1).coerceAtLeast(0)
                onProgressUpdate(habit, newProgress)
                animateProgressUpdate()
            }

            // Disable buttons if habit is completed
            val isCompleted = currentProgress >= target
            binding.buttonIncrease.isEnabled = !isCompleted
            binding.buttonDecrease.isEnabled = currentProgress > 0

            // Add completion animation
            if (isCompleted) {
                animateCompletion()
            }
        }

        private fun animateProgressUpdate() {
            val scaleX = ObjectAnimator.ofFloat(binding.progressBar, "scaleX", 1f, 1.1f, 1f)
            val scaleY = ObjectAnimator.ofFloat(binding.progressBar, "scaleY", 1f, 1.1f, 1f)
            val animatorSet = AnimatorSet()
            animatorSet.playTogether(scaleX, scaleY)
            animatorSet.duration = 300
            animatorSet.interpolator = AccelerateDecelerateInterpolator()
            animatorSet.start()
        }

        private fun animateCompletion() {
            val alpha = ObjectAnimator.ofFloat(binding.root, "alpha", 1f, 0.8f, 1f)
            val scaleX = ObjectAnimator.ofFloat(binding.root, "scaleX", 1f, 1.05f, 1f)
            val scaleY = ObjectAnimator.ofFloat(binding.root, "scaleY", 1f, 1.05f, 1f)
            val animatorSet = AnimatorSet()
            animatorSet.playTogether(alpha, scaleX, scaleY)
            animatorSet.duration = 500
            animatorSet.interpolator = AccelerateDecelerateInterpolator()
            animatorSet.start()
        }
    }
}
