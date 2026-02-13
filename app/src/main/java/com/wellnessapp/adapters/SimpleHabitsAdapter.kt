package com.wellnessapp.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.recyclerview.widget.RecyclerView
import com.wellnessapp.R
import com.wellnessapp.model.Habit

class SimpleHabitsAdapter(
    private val habits: List<Habit>,
    private val onHabitClick: (Habit) -> Unit
) : RecyclerView.Adapter<SimpleHabitsAdapter.HabitViewHolder>() {

    class HabitViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val habitName: TextView = itemView.findViewById(R.id.text_habit_name)
        val habitTarget: TextView = itemView.findViewById(R.id.text_habit_target)
        val habitProgress: TextView = itemView.findViewById(R.id.text_habit_progress)
        val progressBar: ProgressBar = itemView.findViewById(R.id.progress_bar_habit)
        val habitIcon: ImageView = itemView.findViewById(R.id.image_habit_icon)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HabitViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_simple_habit, parent, false)
        return HabitViewHolder(view)
    }

    override fun onBindViewHolder(holder: HabitViewHolder, position: Int) {
        val habit = habits[position]
        
        holder.habitName.text = habit.name
        holder.habitTarget.text = "Target: ${habit.target} ${habit.unit}"
        holder.habitProgress.text = "0/${habit.target} ${habit.unit}"
        holder.progressBar.progress = 0
        holder.habitIcon.setImageResource(R.drawable.ic_habit)
        
        holder.itemView.setOnClickListener {
            onHabitClick(habit)
        }
    }

    override fun getItemCount(): Int = habits.size
}
