package com.wellnessapp.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.wellnessapp.R
import com.wellnessapp.model.MoodEntry
import java.text.SimpleDateFormat
import java.util.*

class SimpleMoodAdapter(
    private val moodEntries: List<MoodEntry>
) : RecyclerView.Adapter<SimpleMoodAdapter.MoodViewHolder>() {

    class MoodViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val moodEmoji: TextView = itemView.findViewById(R.id.text_mood_emoji)
        val moodType: TextView = itemView.findViewById(R.id.text_mood_type)
        val moodNote: TextView = itemView.findViewById(R.id.text_mood_note)
        val moodTime: TextView = itemView.findViewById(R.id.text_mood_time)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MoodViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_simple_mood, parent, false)
        return MoodViewHolder(view)
    }

    override fun onBindViewHolder(holder: MoodViewHolder, position: Int) {
        val moodEntry = moodEntries[position]
        
        holder.moodEmoji.text = moodEntry.moodType.emoji
        holder.moodType.text = moodEntry.moodType.name.lowercase().replaceFirstChar { it.uppercase() }
        holder.moodNote.text = moodEntry.note
        holder.moodTime.text = SimpleDateFormat("MMM dd, HH:mm", Locale.getDefault()).format(moodEntry.date)
    }

    override fun getItemCount(): Int = moodEntries.size
}
