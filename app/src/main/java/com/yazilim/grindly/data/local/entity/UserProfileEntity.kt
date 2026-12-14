package com.yazilim.grindly.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profiles")
data class UserProfileEntity(
    @PrimaryKey
    val uid: String = LOCAL_GUEST_UID,
    val heroName: String = "",
    val email: String? = null,
    val avatarId: Int = 0,
    val selectedTitle: String = DEFAULT_TITLE_ID,
    val selectedFrameId: String = DEFAULT_FRAME_ID,
    val unlockedItemIds: String = "",
    val focusGoal: String = "",
    val level: Int = 1,
    val currentXp: Int = 0,
    val currentHp: Int = 100,
    val maxHp: Int = 100,
    val gold: Int = 50,
    val strPoints: Int = 0,
    val intPoints: Int = 0,
    val disPoints: Int = 0,
    val focPoints: Int = 0,
    val currentStreak: Int = 0,
    val bestStreak: Int = 0,
    val streakShieldCount: Int = 0,
    val isPro: Boolean = false,
    val isOnboardingComplete: Boolean = false,
    val lastActivityDate: String? = null,
    val lastResetDate: String? = null,
    val lastSyncTimestamp: Long = 0L
) {
    fun unlockedItemIdSet(): Set<String> = unlockedItemIds
        .split(",")
        .asSequence()
        .map(String::trim)
        .filter(String::isNotEmpty)
        .toSet()

    fun withUnlockedItem(itemId: String): UserProfileEntity {
        val updated = (unlockedItemIdSet() + itemId).sorted().joinToString(",")
        return copy(unlockedItemIds = updated)
    }

    companion object {
        const val LOCAL_GUEST_UID = "local_guest"
        const val DEFAULT_TITLE_ID = "title_rookie_warrior"
        const val DEFAULT_FRAME_ID = "frame_default"
    }
}
