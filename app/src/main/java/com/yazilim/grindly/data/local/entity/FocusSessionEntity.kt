package com.yazilim.grindly.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(
    tableName = "focus_sessions",
    indices = [Index(value = ["userId"])]
)
data class FocusSessionEntity(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    val userId: String,
    val durationMinutes: Int,
    val xpEarned: Int,
    val goldEarned: Int,
    val completedAt: Long = System.currentTimeMillis()
)
