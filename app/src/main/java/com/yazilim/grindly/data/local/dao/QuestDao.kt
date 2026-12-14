package com.yazilim.grindly.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.yazilim.grindly.data.local.entity.QuestEntity
import com.yazilim.grindly.domain.model.QuestType
import kotlinx.coroutines.flow.Flow

@Dao
interface QuestDao {
    @Query(
        """
        SELECT * FROM quests
        WHERE userId = :userId
        ORDER BY isCompletedToday ASC, type ASC, createdAt DESC
        """
    )
    fun observeQuests(userId: String): Flow<List<QuestEntity>>

    @Query("SELECT * FROM quests WHERE userId = :userId")
    suspend fun getQuestsSnapshot(userId: String): List<QuestEntity>

    @Query("SELECT * FROM quests WHERE id = :questId LIMIT 1")
    suspend fun getQuestById(questId: String): QuestEntity?

    @Query("SELECT COUNT(*) FROM quests WHERE userId = :userId AND type = :type")
    suspend fun countByType(userId: String, type: QuestType): Int

    @Query("SELECT COUNT(*) FROM quests WHERE userId = :userId AND type = 'DAILY'")
    fun observeDailyCount(userId: String): Flow<Int>

    @Query("SELECT COUNT(*) FROM quests WHERE userId = :userId AND type = 'DAILY' AND isCompletedToday = 0")
    suspend fun countUncompletedDailies(userId: String): Int

    @Query("SELECT COUNT(*) FROM quests WHERE userId = :userId AND isCompletedToday = 1")
    suspend fun countCompletedToday(userId: String): Int

    @Query("UPDATE quests SET isCompletedToday = 0 WHERE userId = :userId AND type = 'DAILY'")
    suspend fun resetDailyCompletions(userId: String)

    @Query("UPDATE quests SET streakCount = 0 WHERE userId = :userId AND type = 'DAILY' AND isCompletedToday = 0")
    suspend fun resetMissedDailyStreaks(userId: String)

    @Upsert
    suspend fun upsert(quest: QuestEntity)

    @Upsert
    suspend fun upsertAll(quests: List<QuestEntity>)

    @Query("DELETE FROM quests WHERE id = :questId AND userId = :userId")
    suspend fun deleteByIdForUser(questId: String, userId: String)

    @Query("DELETE FROM quests WHERE userId = :userId")
    suspend fun deleteAllForUser(userId: String)

    @Query("UPDATE quests SET userId = :newUserId WHERE userId = :oldUserId")
    suspend fun migrateUserId(oldUserId: String, newUserId: String)
}
