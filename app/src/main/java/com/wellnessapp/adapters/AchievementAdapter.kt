package com.wellnessapp.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.wellnessapp.R
import com.wellnessapp.model.Achievement

class AchievementAdapter(
    private var achievements: List<Achievement>
) : RecyclerView.Adapter<AchievementAdapter.AchievementViewHolder>() {
    
    class AchievementViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val icon: TextView = itemView.findViewById(R.id.text_achievement_icon)
        val title: TextView = itemView.findViewById(R.id.text_achievement_title)
        val description: TextView = itemView.findViewById(R.id.text_achievement_description)
        val points: TextView = itemView.findViewById(R.id.text_achievement_points)
    }
    
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AchievementViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_achievement, parent, false)
        return AchievementViewHolder(view)
    }
    
    override fun onBindViewHolder(holder: AchievementViewHolder, position: Int) {
        val achievement = achievements[position]
        
        holder.icon.text = achievement.icon
        holder.title.text = achievement.title
        holder.description.text = achievement.description
        holder.points.text = "+${achievement.points}"
        
        // Animate unlocked achievements
        if (achievement.isUnlocked) {
            holder.itemView.alpha = 1f
            holder.itemView.scaleX = 1f
            holder.itemView.scaleY = 1f
        } else {
            holder.itemView.alpha = 0.5f
            holder.itemView.scaleX = 0.9f
            holder.itemView.scaleY = 0.9f
        }
    }
    
    override fun getItemCount(): Int = achievements.size
    
    fun updateAchievements(newAchievements: List<Achievement>) {
        achievements = newAchievements
        notifyDataSetChanged()
    }
}
