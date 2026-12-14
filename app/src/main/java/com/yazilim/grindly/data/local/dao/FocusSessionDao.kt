package com.yazilim.grindly.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.yazilim.grindly.data.local.entity.FocusSessionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FocusSessionDao {
    @Query("SELECT * FROM focus_sessions WHERE userId = :userId ORDER BY completedAt DESC")
    fun observeSessions(userId: String): Flow<List<FocusSessionEntity>>

    @Query("SELECT * FROM focus_sessions WHERE userId = :userId ORDER BY completedAt DESC")
    suspend fun getSessionsSnapshot(userId: String): List<FocusSessionEntity>

    @Query("SELECT COALESCE(SUM(durationMinutes), 0) FROM focus_sessions WHERE userId = :userId")
    fun observeTotalFocusMinutes(userId: String): Flow<Int>

    @Query("SELECT COUNT(*) FROM focus_sessions WHERE userId = :userId AND completedAt >= :sinceMillis")
    suspend fun countSessionsSince(userId: String, sinceMillis: Long): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(session: FocusSessionEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(sessions: List<FocusSessionEntity>)

    @Query("DELETE FROM focus_sessions WHERE userId = :userId")
    suspend fun deleteAllForUser(userId: String)

    @Query("UPDATE focus_sessions SET userId = :newUserId WHERE userId = :oldUserId")
    suspend fun migrateUserId(oldUserId: String, newUserId: String)
}
