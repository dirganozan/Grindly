package com.yazilim.grindly.data.repository

import androidx.room.withTransaction
import com.yazilim.grindly.data.local.ActiveSessionStore
import com.yazilim.grindly.data.local.GrindlyDatabase
import com.yazilim.grindly.data.local.dao.DailyActivityDao
import com.yazilim.grindly.data.local.dao.QuestDao
import com.yazilim.grindly.data.local.dao.UserProfileDao
import com.yazilim.grindly.data.local.entity.DailyActivityEntity
import com.yazilim.grindly.data.local.entity.QuestEntity
import com.yazilim.grindly.domain.engine.MidnightResetOutcome
import com.yazilim.grindly.domain.engine.RpgEngine
import com.yazilim.grindly.domain.model.Difficulty
import com.yazilim.grindly.domain.model.QuestType
import com.yazilim.grindly.domain.model.StatCategory
import com.yazilim.grindly.domain.repository.AddQuestResult
import com.yazilim.grindly.domain.repository.QuestRepository
import com.yazilim.grindly.domain.repository.QuestToggleResult
import com.yazilim.grindly.worker.GrindlyWorkScheduler
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import java.time.Clock
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton

@OptIn(ExperimentalCoroutinesApi::class)
@Singleton
class QuestRepositoryImpl @Inject constructor(
    private val database: GrindlyDatabase,
    private val questDao: QuestDao,
    private val userProfileDao: UserProfileDao,
    private val dailyActivityDao: DailyActivityDao,
    private val sessionStore: ActiveSessionStore,
    private val rpgEngine: RpgEngine,
    private val workScheduler: GrindlyWorkScheduler,
    private val clock: Clock
) : QuestRepository {

    override fun observeQuests(): Flow<List<QuestEntity>> =
        sessionStore.activeUid.flatMapLatest { uid ->
            questDao.observeQuests(uid)
        }

    override fun observeDailyQuestCount(): Flow<Int> =
        sessionStore.activeUid.flatMapLatest { uid ->
            questDao.observeDailyCount(uid)
        }

    override suspend fun addQuest(
        title: String,
        description: String?,
        type: QuestType,
        difficulty: Difficulty,
        statCategory: StatCategory,
        reminderTime: String?
    ): AddQuestResult {
        val uid = sessionStore.getActiveUidSnapshot()
        val profile = userProfileDao.getProfile(uid)

        if (type == QuestType.DAILY) {
            val activeDailies = questDao.countByType(uid, QuestType.DAILY)
            val isPro = profile?.isPro ?: false
            if (!rpgEngine.canCreateDailyQuest(activeDailies, isPro)) {
                return AddQuestResult.FreeDailyLimitReached
            }
        }

        val quest = QuestEntity(
            userId = uid,
            title = title.trim(),
            description = description?.trim()?.takeIf { it.isNotEmpty() },
            type = type,
            difficulty = difficulty,
            statCategory = statCategory,
            reminderTime = reminderTime?.takeIf { it.isNotBlank() },
            createdAt = clock.millis()
        )
        questDao.upsert(quest)
        quest.reminderTime?.let { time ->
            workScheduler.scheduleQuestReminder(quest.id, time)
        }
        return AddQuestResult.Success(quest)
    }

    override suspend fun updateQuest(quest: QuestEntity) {
        questDao.upsert(quest)
        if (!quest.reminderTime.isNullOrBlank()) {
            workScheduler.scheduleQuestReminder(quest.id, quest.reminderTime)
        } else {
            workScheduler.cancelQuestReminder(quest.id)
        }
    }

    override suspend fun deleteQuest(questId: String) {
        val uid = sessionStore.getActiveUidSnapshot()
        workScheduler.cancelQuestReminder(questId)
        questDao.deleteByIdForUser(questId, uid)
    }

    override suspend fun toggleQuestCompletion(questId: String): QuestToggleResult {
        val activeUid = sessionStore.getActiveUidSnapshot()
        val today = LocalDate.now(clock)
        val todayIso = today.toString()

        return database.withTransaction {
            val quest = questDao.getQuestById(questId) ?: return@withTransaction QuestToggleResult.NotFound
            if (quest.userId != activeUid) return@withTransaction QuestToggleResult.NotFound
            val profile = userProfileDao.getProfile(quest.userId) ?: return@withTransaction QuestToggleResult.NotFound

            val reward = rpgEngine.calculateQuestReward(
                difficulty = quest.difficulty,
                statCategory = quest.statCategory,
                isPro = profile.isPro,
                date = today
            )

            val existingActivity = dailyActivityDao.getByDate(quest.userId, todayIso)
                ?: DailyActivityEntity(userId = quest.userId, dateIso = todayIso)

            if (!quest.isCompletedToday) {
                val outcome = rpgEngine.applyReward(
                    profile = profile,
                    reward = reward,
                    activityDate = today
                )
                val updatedQuest = quest.copy(
                    isCompletedToday = true,
                    streakCount = if (quest.type == QuestType.DAILY) quest.streakCount + 1 else quest.streakCount,
                    completedAt = clock.millis()
                )
                val updatedActivity = existingActivity.copy(
                    questsCompleted = existingActivity.questsCompleted + 1,
                    xpEarned = existingActivity.xpEarned + reward.xp,
                    goldEarned = existingActivity.goldEarned + reward.gold
                )

                userProfileDao.upsert(outcome.updatedProfile)
                questDao.upsert(updatedQuest)
                dailyActivityDao.upsert(updatedActivity)
                QuestToggleResult.Completed(updatedQuest, outcome)
            } else {
                val revertedProfile = rpgEngine.revertReward(profile, reward)
                val updatedQuest = quest.copy(
                    isCompletedToday = false,
                    streakCount = if (quest.type == QuestType.DAILY) {
                        (quest.streakCount - 1).coerceAtLeast(0)
                    } else {
                        quest.streakCount
                    },
                    completedAt = null
                )
                val updatedActivity = existingActivity.copy(
                    questsCompleted = (existingActivity.questsCompleted - 1).coerceAtLeast(0),
                    xpEarned = (existingActivity.xpEarned - reward.xp).coerceAtLeast(0),
                    goldEarned = (existingActivity.goldEarned - reward.gold).coerceAtLeast(0)
                )

                userProfileDao.upsert(revertedProfile)
                questDao.upsert(updatedQuest)
                dailyActivityDao.upsert(updatedActivity)
                QuestToggleResult.Reverted(updatedQuest)
            }
        }
    }

    override suspend fun performMidnightResetIfNeeded(): MidnightResetOutcome? {
        val uid = sessionStore.getActiveUidSnapshot()
        val today = LocalDate.now(clock)
        val todayIso = today.toString()
        val yesterdayIso = today.minusDays(1).toString()

        return database.withTransaction {
            val profile = userProfileDao.getProfile(uid) ?: return@withTransaction null
            if (profile.lastResetDate == todayIso) {
                return@withTransaction null
            }

            // First-ever setup day: mark reset date without imposing penalties.
            if (profile.lastResetDate == null) {
                userProfileDao.upsert(profile.copy(lastResetDate = todayIso))
                return@withTransaction null
            }

            val missedDailies = questDao.countUncompletedDailies(uid)
            val yesterdayActivity = dailyActivityDao.getByDate(uid, yesterdayIso)
            val completedAnyYesterday =
                (yesterdayActivity?.questsCompleted ?: 0) > 0 ||
                    (yesterdayActivity?.focusMinutes ?: 0) > 0 ||
                    questDao.countCompletedToday(uid) > 0

            val outcome = rpgEngine.processMidnightReset(
                profile = profile,
                missedDailyCount = missedDailies,
                completedAnyYesterday = completedAnyYesterday,
                todayDate = today
            )

            questDao.resetMissedDailyStreaks(uid)
            questDao.resetDailyCompletions(uid)
            userProfileDao.upsert(outcome.updatedProfile)

            outcome
        }
    }
}
