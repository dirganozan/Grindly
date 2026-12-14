package com.yazilim.grindly.domain.repository

import com.yazilim.grindly.data.local.entity.DailyActivityEntity
import com.yazilim.grindly.data.local.entity.UserProfileEntity
import kotlinx.coroutines.flow.Flow

interface UserRepository {
    val activeUid: Flow<String>
    val isCloudSyncAvailable: Boolean

    fun observeActiveProfile(): Flow<UserProfileEntity?>
    fun observeRecentActivities(days: Int = 30): Flow<List<DailyActivityEntity>>

    suspend fun getActiveProfile(): UserProfileEntity?

    suspend fun createOrUpdateHero(
        uid: String,
        heroName: String,
        avatarId: Int,
        focusGoal: String,
        email: String? = null
    ): UserProfileEntity

    suspend fun equipTitle(titleId: String)
    suspend fun equipAvatarFrame(frameId: String)
    suspend fun setProStatus(isPro: Boolean)

    /**
     * Seamlessly migrates local_guest data (profile, quests, focus sessions, heatmap activities)
     * to a signed-in Firebase UID without losing any offline progress.
     */
    suspend fun migrateGuestToAccount(newUid: String, email: String?)

    suspend fun syncWithCloud(): Result<Long>
    suspend fun restoreFromCloud(uid: String): Result<Boolean>
    suspend fun purgeUserData(uid: String, deleteCloudData: Boolean): Result<Unit>
}
