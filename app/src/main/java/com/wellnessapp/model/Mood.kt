package com.wellnessapp.model

import java.util.Date

enum class MoodType(val emoji: String, val color: Int, val category: MoodCategory) {
    HAPPY("😊", -0x4CAF50, MoodCategory.POSITIVE),
    EXCITED("🤩", -0x67FF, MoodCategory.POSITIVE),
    GRATEFUL("🙏", -0x743CB6, MoodCategory.POSITIVE),
    CALM("😌", -0x4CAF50, MoodCategory.NEUTRAL),
    NEUTRAL("😐", -0x8A8B, MoodCategory.NEUTRAL),
    TIRED("😴", -0x616162, MoodCategory.NEGATIVE),
    SAD("😢", -0xDE6900, MoodCategory.NEGATIVE),
    ANGRY("😠", -0x0BBCC, MoodCategory.NEGATIVE),
    STRESSED("😰", -0x0A9DE, MoodCategory.NEGATIVE),
    LONELY("😔", -0x9F8285, MoodCategory.NEGATIVE)
}

enum class MoodCategory {
    POSITIVE, NEUTRAL, NEGATIVE
}

data class MoodEntry(
    val id: String = "",
    val moodType: MoodType = MoodType.NEUTRAL,
    val intensity: Int = 5, // 1-10 scale
    val note: String = "",
    val tags: List<String> = emptyList(),
    val date: Date = Date(),
    val timestamp: Long = System.currentTimeMillis(),
    val weather: String? = null,
    val activities: List<String> = emptyList()
)
