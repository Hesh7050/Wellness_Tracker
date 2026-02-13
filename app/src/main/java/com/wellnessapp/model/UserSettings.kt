package com.wellnessapp.model

data class UserSettings(
    val hydrationReminderEnabled: Boolean = false,
    val hydrationIntervalMinutes: Int = 60,
    val stepCounterEnabled: Boolean = true,
    val shakeDetectionEnabled: Boolean = true,
    val theme: String = "light", // light, dark, system
    val notificationSound: Boolean = true,
    val notificationVibration: Boolean = true,
    val dailyGoal: Int = 5, // Number of habits to complete daily
    val weekStartDay: Int = 1 // 1 = Monday, 0 = Sunday
)
