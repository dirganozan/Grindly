package com.yazilim.grindly.data.repository

import androidx.room.withTransaction
import com.yazilim.grindly.data.local.ActiveSessionStore
import com.yazilim.grindly.data.local.GrindlyDatabase
import com.yazilim.grindly.data.local.dao.DailyActivityDao
import com.yazilim.grindly.data.local.dao.FocusSessionDao
import com.yazilim.grindly.data.local.dao.UserProfileDao
import com.yazilim.grindly.data.local.entity.DailyActivityEntity
import com.yazilim.grindly.data.local.entity.FocusSessionEntity
import com.yazilim.grindly.domain.engine.ComputedReward
import com.yazilim.grindly.domain.engine.RewardOutcome
import com.yazilim.grindly.domain.engine.RpgEngine
import com.yazilim.grindly.domain.repository.FocusRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import java.time.Clock
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton

@OptIn(ExperimentalCoroutinesApi::class)
@Singleton
class FocusRepositoryImpl @Inject constructor(
    private val database: GrindlyDatabase,
    private val focusSessionDao: FocusSessionDao,
    private val userProfileDao: UserProfileDao,
    private val dailyActivityDao: DailyActivityDao,
    private val sessionStore: ActiveSessionStore,
    private val rpgEngine: RpgEngine,
    private val clock: Clock
) : FocusRepository {

    override fun observeFocusSessions(): Flow<List<FocusSessionEntity>> =
        sessionStore.activeUid.flatMapLatest { uid ->
            focusSessionDao.observeSessions(uid)
        }

    override fun observeTotalFocusMinutes(): Flow<Int> =
        sessionStore.activeUid.flatMapLatest { uid ->
            focusSessionDao.observeTotalFocusMinutes(uid)
        }

    override suspend fun previewReward(durationMinutes: Int): ComputedReward {
        val uid = sessionStore.getActiveUidSnapshot()
        val isPro = userProfileDao.getProfile(uid)?.isPro ?: false
        return rpgEngine.calculateFocusReward(
            durationMinutes = durationMinutes,
            isPro = isPro,
            date = LocalDate.now(clock)
        )
    }

    override suspend fun completeFocusSession(durationMinutes: Int): RewardOutcome? {
        val uid = sessionStore.getActiveUidSnapshot()
        val today = LocalDate.now(clock)
        val todayIso = today.toString()

        return database.withTransaction {
            val profile = userProfileDao.getProfile(uid) ?: return@withTransaction null
            val reward = rpgEngine.calculateFocusReward(
                durationMinutes = durationMinutes,
                isPro = profile.isPro,
                date = today
            )
            val outcome = rpgEngine.applyReward(
                profile = profile,
                reward = reward,
                activityDate = today
            )

            val session = FocusSessionEntity(
                userId = uid,
                durationMinutes = durationMinutes,
                xpEarned = reward.xp,
                goldEarned = reward.gold,
                completedAt = clock.millis()
            )
            val existingActivity = dailyActivityDao.getByDate(uid, todayIso)
                ?: DailyActivityEntity(userId = uid, dateIso = todayIso)

            val updatedActivity = existingActivity.copy(
                focusMinutes = existingActivity.focusMinutes + durationMinutes,
                xpEarned = existingActivity.xpEarned + reward.xp,
                goldEarned = existingActivity.goldEarned + reward.gold
            )

            userProfileDao.upsert(outcome.updatedProfile)
            focusSessionDao.insert(session)
            dailyActivityDao.upsert(updatedActivity)

            outcome
        }
    }
}
