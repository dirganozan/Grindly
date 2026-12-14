package com.yazilim.grindly.domain.repository

import com.yazilim.grindly.data.local.entity.QuestEntity
import com.yazilim.grindly.domain.engine.MidnightResetOutcome
import com.yazilim.grindly.domain.engine.RewardOutcome
import com.yazilim.grindly.domain.model.Difficulty
import com.yazilim.grindly.domain.model.QuestType
import com.yazilim.grindly.domain.model.StatCategory
import kotlinx.coroutines.flow.Flow

sealed interface AddQuestResult {
    data class Success(val quest: QuestEntity) : AddQuestResult
    data object FreeDailyLimitReached : AddQuestResult
}

sealed interface QuestToggleResult {
    data class Completed(val quest: QuestEntity, val outcome: RewardOutcome) : QuestToggleResult
    data class Reverted(val quest: QuestEntity) : QuestToggleResult
    data object NotFound : QuestToggleResult
}

interface QuestRepository {
    fun observeQuests(): Flow<List<QuestEntity>>
    fun observeDailyQuestCount(): Flow<Int>

    suspend fun addQuest(
        title: String,
        description: String?,
        type: QuestType,
        difficulty: Difficulty,
        statCategory: StatCategory,
        reminderTime: String?
    ): AddQuestResult

    suspend fun updateQuest(quest: QuestEntity)
    suspend fun deleteQuest(questId: String)

    suspend fun toggleQuestCompletion(questId: String): QuestToggleResult

    /**
     * Executes midnight reset across active profile (or all local profiles) idempotently once per calendar day.
     */
    suspend fun performMidnightResetIfNeeded(): MidnightResetOutcome?
}
