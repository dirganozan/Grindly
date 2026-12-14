package com.yazilim.grindly.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.yazilim.grindly.data.local.entity.DailyActivityEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface DailyActivityDao {
    @Query(
        """
        SELECT * FROM daily_activities
        WHERE userId = :userId AND dateIso >= :fromDateIso
        ORDER BY dateIso ASC
        """
    )
    fun observeActivitiesSince(userId: String, fromDateIso: String): Flow<List<DailyActivityEntity>>

    @Query("SELECT * FROM daily_activities WHERE userId = :userId ORDER BY dateIso ASC")
    suspend fun getAllSnapshot(userId: String): List<DailyActivityEntity>

    @Query("SELECT * FROM daily_activities WHERE userId = :userId AND dateIso = :dateIso LIMIT 1")
    suspend fun getByDate(userId: String, dateIso: String): DailyActivityEntity?

    @Upsert
    suspend fun upsert(activity: DailyActivityEntity)

    @Upsert
    suspend fun upsertAll(activities: List<DailyActivityEntity>)

    @Query("DELETE FROM daily_activities WHERE userId = :userId")
    suspend fun deleteAllForUser(userId: String)

    @Query("UPDATE daily_activities SET userId = :newUserId WHERE userId = :oldUserId")
    suspend fun migrateUserId(oldUserId: String, newUserId: String)
}
