package com.wellnessapp.notification

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.wellnessapp.data.DataManager
import com.wellnessapp.service.HydrationReminderService

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (Intent.ACTION_BOOT_COMPLETED == intent.action) {
            val settings = DataManager(context).getUserSettings()
            if (settings.hydrationReminderEnabled) {
                HydrationReminderService(context).startHydrationReminders()
            }
        }
    }
}





