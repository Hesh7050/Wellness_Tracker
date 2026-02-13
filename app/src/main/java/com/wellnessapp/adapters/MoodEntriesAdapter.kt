package com.wellnessapp.adapters

import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.view.LayoutInflater
import android.view.ViewGroup
import android.view.animation.AccelerateDecelerateInterpolator
import androidx.recyclerview.widget.RecyclerView
import com.wellnessapp.databinding.ItemMoodBinding
import com.wellnessapp.model.MoodEntry
import com.wellnessapp.data.DataManager
import java.text.SimpleDateFormat
import java.util.*

class MoodEntriesAdapter(
    private val onMoodClick: (MoodEntry) -> Unit,
    private val onMoodShare: (MoodEntry) -> Unit,
    private val onMoodEdit: (MoodEntry) -> Unit,
    private val onMoodDelete: (MoodEntry) -> Unit
) : RecyclerView.Adapter<MoodEntriesAdapter.MoodViewHolder>() {

    private lateinit var dataManager: DataManager
    private var moodEntries: MutableList<MoodEntry> = mutableListOf()

    fun setDataManager(dataManager: DataManager) {
        this.dataManager = dataManager
        // Initialize list in newest-first order
        refreshMoodEntries()
    }

    // CRUD Operations
    fun addMoodEntry(moodEntry: MoodEntry) {
        if (!::dataManager.isInitialized) return
        dataManager.addMoodEntry(moodEntry)
        val existingIndex = moodEntries.indexOfFirst { it.id == moodEntry.id }
        if (existingIndex != -1) {
            moodEntries[existingIndex] = moodEntry
            notifyItemChanged(existingIndex)
        } else {
            moodEntries.add(0, moodEntry)
            notifyItemInserted(0)
        }
    }

    fun updateMoodEntry(moodEntry: MoodEntry) {
        if (!::dataManager.isInitialized) return
        dataManager.updateMoodEntry(moodEntry)
        val index = moodEntries.indexOfFirst { it.id == moodEntry.id }
        if (index != -1) {
            moodEntries[index] = moodEntry
            notifyItemChanged(index)
        }
    }

    fun deleteMoodEntry(moodEntry: MoodEntry) {
        if (!::dataManager.isInitialized) return
        dataManager.deleteMoodEntry(moodEntry.id)
        val index = moodEntries.indexOfFirst { it.id == moodEntry.id }
        if (index != -1) {
            moodEntries.removeAt(index)
            notifyItemRemoved(index)
        }
    }

    fun getMoodEntryById(id: String): MoodEntry? {
        return moodEntries.find { it.id == id }
    }

    fun getAllMoodEntries(): List<MoodEntry> {
        return moodEntries.toList()
    }

    fun refreshMoodEntries() {
        if (!::dataManager.isInitialized) return
        moodEntries.clear()
        moodEntries.addAll(dataManager.getMoodEntries().sortedByDescending { it.timestamp })
        notifyDataSetChanged()
    }

    fun addMoodEntries(newEntries: List<MoodEntry>) {
        if (!::dataManager.isInitialized) return
        newEntries.forEach { entry ->
            dataManager.addMoodEntry(entry)
            val existingIndex = moodEntries.indexOfFirst { it.id == entry.id }
            if (existingIndex != -1) {
                moodEntries[existingIndex] = entry
            } else {
                moodEntries.add(entry)
            }
        }
        moodEntries.sortByDescending { it.timestamp }
        notifyDataSetChanged()
    }

    // Replace all entries with a new list, persisting and keeping newest-first order
    fun setMoodEntries(replacement: List<MoodEntry>) {
        if (!::dataManager.isInitialized) return
        replacement.forEach { dataManager.addMoodEntry(it) }
        moodEntries.clear()
        moodEntries.addAll(replacement.sortedByDescending { it.timestamp })
        notifyDataSetChanged()
    }

    fun getMoodEntriesByDate(date: Date): List<MoodEntry> {
        val dateFormat = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault())
        val targetDate = dateFormat.format(date)
        return moodEntries.filter { 
            dateFormat.format(it.date) == targetDate 
        }
    }

    private fun showMoodDetails(mood: MoodEntry) {
        // This will be handled by the fragment's onMoodClick callback
        onMoodClick(mood)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MoodViewHolder {
        val binding = ItemMoodBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return MoodViewHolder(binding)
    }

    override fun onBindViewHolder(holder: MoodViewHolder, position: Int) {
        holder.bind(moodEntries[position])
    }

    override fun getItemCount(): Int = moodEntries.size

    inner class MoodViewHolder(private val binding: ItemMoodBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(mood: MoodEntry) {
            binding.textMoodEmoji.text = mood.moodType.emoji
            binding.textMoodType.text = mood.moodType.name.lowercase().replaceFirstChar { it.uppercase() }
            
            val dateFormat = SimpleDateFormat("MMM dd 'at' HH:mm", Locale.getDefault())
            val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
            val moodDate = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(mood.date)
            
            val timeText = if (moodDate == today) {
                "Today at ${SimpleDateFormat("HH:mm", Locale.getDefault()).format(mood.date)}"
            } else {
                dateFormat.format(mood.date)
            }
            binding.textMoodDate.text = timeText

            if (mood.note.isNotEmpty()) {
                binding.textMoodNote.text = mood.note
                binding.textMoodNote.visibility = android.view.View.VISIBLE
            } else {
                binding.textMoodNote.visibility = android.view.View.GONE
            }

            // Add intensity indicator
            val intensityText = "Intensity: ${mood.intensity}/10"
            binding.root.findViewById<android.widget.TextView>(com.wellnessapp.R.id.text_intensity)?.text = intensityText

            // Set mood category color
            val categoryColor = when (mood.moodType.category) {
                com.wellnessapp.model.MoodCategory.POSITIVE -> android.graphics.Color.parseColor("#4CAF50")
                com.wellnessapp.model.MoodCategory.NEUTRAL -> android.graphics.Color.parseColor("#FF9800")
                com.wellnessapp.model.MoodCategory.NEGATIVE -> android.graphics.Color.parseColor("#F44336")
            }
            binding.root.setCardBackgroundColor(categoryColor)

            // Set up click listeners
            binding.root.setOnClickListener { onMoodClick(mood) }
            binding.buttonShare.setOnClickListener { onMoodShare(mood) }
            binding.buttonEdit.setOnClickListener { onMoodEdit(mood) }
            binding.buttonDelete.setOnClickListener { onMoodDelete(mood) }
            
            // Add long click for detailed view
            binding.root.setOnLongClickListener {
                showMoodDetails(mood)
                true
            }

            // Add entry animation
            animateEntry()
        }

        private fun animateEntry() {
            val alpha = ObjectAnimator.ofFloat(binding.root, "alpha", 0f, 1f)
            val translationY = ObjectAnimator.ofFloat(binding.root, "translationY", 50f, 0f)
            val animatorSet = AnimatorSet()
            animatorSet.playTogether(alpha, translationY)
            animatorSet.duration = 300
            animatorSet.interpolator = AccelerateDecelerateInterpolator()
            animatorSet.start()
        }
    }
}
