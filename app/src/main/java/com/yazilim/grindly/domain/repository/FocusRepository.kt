package com.yazilim.grindly.domain.repository

import com.yazilim.grindly.data.local.entity.FocusSessionEntity
import com.yazilim.grindly.domain.engine.ComputedReward
import com.yazilim.grindly.domain.engine.RewardOutcome
import kotlinx.coroutines.flow.Flow

interface FocusRepository {
    fun observeFocusSessions(): Flow<List<FocusSessionEntity>>
    fun observeTotalFocusMinutes(): Flow<Int>

    suspend fun previewReward(durationMinutes: Int): ComputedReward
    suspend fun completeFocusSession(durationMinutes: Int): RewardOutcome?
}
