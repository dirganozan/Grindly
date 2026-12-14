package com.yazilim.grindly.data.remote

import com.yazilim.grindly.data.local.entity.DailyActivityEntity
import com.yazilim.grindly.data.local.entity.FocusSessionEntity
import com.yazilim.grindly.data.local.entity.QuestEntity
import com.yazilim.grindly.data.local.entity.UserProfileEntity

data class CloudUserSnapshot(
    val profile: UserProfileEntity,
    val quests: List<QuestEntity>,
    val focusSessions: List<FocusSessionEntity>,
    val dailyActivities: List<DailyActivityEntity>
)

interface CloudSyncService {
    val isCloudAvailable: Boolean

    suspend fun pushSnapshot(snapshot: CloudUserSnapshot): Result<Long>

    suspend fun pullSnapshot(uid: String): Result<CloudUserSnapshot?>

    suspend fun deleteUserData(uid: String): Result<Unit>
}
