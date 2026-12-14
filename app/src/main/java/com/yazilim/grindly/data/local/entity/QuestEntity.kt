package com.yazilim.grindly.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.yazilim.grindly.domain.model.Difficulty
import com.yazilim.grindly.domain.model.QuestType
import com.yazilim.grindly.domain.model.StatCategory
import java.util.UUID

@Entity(
    tableName = "quests",
    indices = [Index(value = ["userId"])]
)
data class QuestEntity(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    val userId: String,
    val title: String,
    val description: String? = null,
    val type: QuestType,
    val difficulty: Difficulty,
    val statCategory: StatCategory,
    val isCompletedToday: Boolean = false,
    val streakCount: Int = 0,
    val reminderTime: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val completedAt: Long? = null
)
