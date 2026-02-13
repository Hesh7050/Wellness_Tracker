package com.wellnessapp.service

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import com.wellnessapp.data.DataManager
import com.wellnessapp.notification.HydrationReminderReceiver
import java.util.*

class HydrationReminderService(private val context: Context) {
    
    private val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
    private val dataManager = DataManager(context)
    
    fun startHydrationReminders() {
        val settings = dataManager.getUserSettings()
        if (!settings.hydrationReminderEnabled) return
        
        val intervalMillis = settings.hydrationIntervalMinutes * 60 * 1000L
        
        val intent = Intent(context, HydrationReminderReceiver::class.java).apply {
            action = "com.wellnessapp.HYDRATION_REMINDER"
        }
        
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        
        // Set repeating alarm with exact timing for better reliability
        alarmManager.setRepeating(
            AlarmManager.RTC_WAKEUP,
            System.currentTimeMillis() + intervalMillis,
            intervalMillis,
            pendingIntent
        )
    }
    
    fun stopHydrationReminders() {
        val intent = Intent(context, HydrationReminderReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        
        alarmManager.cancel(pendingIntent)
    }
    
    fun updateHydrationReminders() {
        stopHydrationReminders()
        startHydrationReminders()
    }
    
    fun scheduleSmartReminder() {
        val settings = dataManager.getUserSettings()
        if (!settings.hydrationReminderEnabled) return
        
        // Smart scheduling based on user activity patterns
        val calendar = Calendar.getInstance()
        val currentHour = calendar.get(Calendar.HOUR_OF_DAY)
        
        // Schedule reminders during active hours (8 AM - 10 PM)
        val activeHours = (8..22).toList()
        if (currentHour in activeHours) {
            startHydrationReminders()
        }
    }
}