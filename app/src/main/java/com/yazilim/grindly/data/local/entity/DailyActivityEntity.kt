package com.yazilim.grindly.data.local.entity

import androidx.room.Entity

/**
 * Daily aggregate log for the 30-day GitHub-style consistency heatmap
 * and Pro weekly/monthly RPG analytics.
 */
@Entity(
    tableName = "daily_activities",
    primaryKeys = ["userId", "dateIso"]
)
data class DailyActivityEntity(
    val userId: String,
    val dateIso: String,
    val questsCompleted: Int = 0,
    val focusMinutes: Int = 0,
    val xpEarned: Int = 0,
    val goldEarned: Int = 0
)
