package com.yazilim.grindly.data.repository

import androidx.room.withTransaction
import com.yazilim.grindly.data.local.ActiveSessionStore
import com.yazilim.grindly.data.local.GrindlyDatabase
import com.yazilim.grindly.data.local.dao.DailyActivityDao
import com.yazilim.grindly.data.local.dao.FocusSessionDao
import com.yazilim.grindly.data.local.dao.QuestDao
import com.yazilim.grindly.data.local.dao.UserProfileDao
import com.yazilim.grindly.data.local.entity.DailyActivityEntity
import com.yazilim.grindly.data.local.entity.UserProfileEntity
import com.yazilim.grindly.data.remote.CloudSyncService
import com.yazilim.grindly.data.remote.CloudUserSnapshot
import com.yazilim.grindly.domain.repository.UserRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import java.time.Clock
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton

@OptIn(ExperimentalCoroutinesApi::class)
@Singleton
class UserRepositoryImpl @Inject constructor(
    private val database: GrindlyDatabase,
    private val userProfileDao: UserProfileDao,
    private val questDao: QuestDao,
    private val focusSessionDao: FocusSessionDao,
    private val dailyActivityDao: DailyActivityDao,
    private val sessionStore: ActiveSessionStore,
    private val cloudSyncService: CloudSyncService,
    private val clock: Clock
) : UserRepository {

    override val activeUid: Flow<String> = sessionStore.activeUid

    override val isCloudSyncAvailable: Boolean
        get() = cloudSyncService.isCloudAvailable

    override fun observeActiveProfile(): Flow<UserProfileEntity?> =
        sessionStore.activeUid.flatMapLatest { uid ->
            userProfileDao.observeProfile(uid)
        }

    override fun observeRecentActivities(days: Int): Flow<List<DailyActivityEntity>> {
        val safeDays = days.coerceAtLeast(1)
        val fromIso = LocalDate.now(clock).minusDays((safeDays - 1).toLong()).toString()
        return sessionStore.activeUid.flatMapLatest { uid ->
            dailyActivityDao.observeActivitiesSince(uid, fromIso)
        }
    }

    override suspend fun getActiveProfile(): UserProfileEntity? {
        val uid = sessionStore.getActiveUidSnapshot()
        return userProfileDao.getProfile(uid)
    }

    override suspend fun createOrUpdateHero(
        uid: String,
        heroName: String,
        avatarId: Int,
        focusGoal: String,
        email: String?
    ): UserProfileEntity {
        val existing = userProfileDao.getProfile(uid)
        val todayIso = LocalDate.now(clock).toString()
        val profile = (existing ?: UserProfileEntity(uid = uid, lastResetDate = todayIso)).copy(
            heroName = heroName.trim(),
            avatarId = avatarId,
            focusGoal = focusGoal,
            email = email ?: existing?.email,
            isOnboardingComplete = true
        )
        userProfileDao.upsert(profile)
        return profile
    }

    override suspend fun equipTitle(titleId: String) {
        val profile = getActiveProfile() ?: return
        userProfileDao.upsert(profile.copy(selectedTitle = titleId))
    }

    override suspend fun equipAvatarFrame(frameId: String) {
        val profile = getActiveProfile() ?: return
        userProfileDao.upsert(profile.copy(selectedFrameId = frameId))
    }

    override suspend fun setProStatus(isPro: Boolean) {
        val profile = getActiveProfile() ?: return
        userProfileDao.upsert(profile.copy(isPro = isPro))
    }

    override suspend fun migrateGuestToAccount(newUid: String, email: String?) {
        if (newUid == UserProfileEntity.LOCAL_GUEST_UID) return

        database.withTransaction {
            val guestProfile = userProfileDao.getProfile(UserProfileEntity.LOCAL_GUEST_UID)
            val existingTarget = userProfileDao.getProfile(newUid)

            if (guestProfile != null && existingTarget == null) {
                userProfileDao.upsert(
                    guestProfile.copy(
                        uid = newUid,
                        email = email ?: guestProfile.email
                    )
                )
                questDao.migrateUserId(UserProfileEntity.LOCAL_GUEST_UID, newUid)
                focusSessionDao.migrateUserId(UserProfileEntity.LOCAL_GUEST_UID, newUid)
                dailyActivityDao.migrateUserId(UserProfileEntity.LOCAL_GUEST_UID, newUid)
                userProfileDao.deleteByUid(UserProfileEntity.LOCAL_GUEST_UID)
            } else if (existingTarget != null && email != null && existingTarget.email != email) {
                userProfileDao.upsert(existingTarget.copy(email = email))
            }
        }
        sessionStore.setActiveSession(uid = newUid, isGuest = false)
    }

    override suspend fun syncWithCloud(): Result<Long> {
        val uid = sessionStore.getActiveUidSnapshot()
        val profile = userProfileDao.getProfile(uid)
            ?: return Result.failure(IllegalStateException("No active profile found."))

        val snapshot = CloudUserSnapshot(
            profile = profile,
            quests = questDao.getQuestsSnapshot(uid),
            focusSessions = focusSessionDao.getSessionsSnapshot(uid),
            dailyActivities = dailyActivityDao.getAllSnapshot(uid)
        )

        return cloudSyncService.pushSnapshot(snapshot).onSuccess { syncTime ->
            userProfileDao.upsert(profile.copy(lastSyncTimestamp = syncTime))
        }
    }

    override suspend fun restoreFromCloud(uid: String): Result<Boolean> {
        return cloudSyncService.pullSnapshot(uid).map { snapshot ->
            if (snapshot == null) return@map false
            database.withTransaction {
                userProfileDao.upsert(snapshot.profile)
                if (snapshot.quests.isNotEmpty()) {
                    questDao.upsertAll(snapshot.quests)
                }
                if (snapshot.focusSessions.isNotEmpty()) {
                    focusSessionDao.insertAll(snapshot.focusSessions)
                }
                if (snapshot.dailyActivities.isNotEmpty()) {
                    dailyActivityDao.upsertAll(snapshot.dailyActivities)
                }
            }
            true
        }
    }

    override suspend fun purgeUserData(uid: String, deleteCloudData: Boolean): Result<Unit> {
        if (deleteCloudData && uid != UserProfileEntity.LOCAL_GUEST_UID && cloudSyncService.isCloudAvailable) {
            val cloudResult = cloudSyncService.deleteUserData(uid)
            if (cloudResult.isFailure) {
                return cloudResult
            }
        }
        database.withTransaction {
            questDao.deleteAllForUser(uid)
            focusSessionDao.deleteAllForUser(uid)
            dailyActivityDao.deleteAllForUser(uid)
            userProfileDao.deleteByUid(uid)
        }
        return Result.success(Unit)
    }
}
