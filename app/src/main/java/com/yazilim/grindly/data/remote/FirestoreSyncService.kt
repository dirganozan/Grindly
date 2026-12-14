package com.yazilim.grindly.data.remote

import android.content.Context
import com.google.firebase.FirebaseApp
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.yazilim.grindly.BuildConfig
import com.yazilim.grindly.data.local.entity.DailyActivityEntity
import com.yazilim.grindly.data.local.entity.FocusSessionEntity
import com.yazilim.grindly.data.local.entity.QuestEntity
import com.yazilim.grindly.data.local.entity.UserProfileEntity
import com.yazilim.grindly.domain.model.Difficulty
import com.yazilim.grindly.domain.model.QuestType
import com.yazilim.grindly.domain.model.StatCategory
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Hybrid Cloud Firestore sync implementation.
 * Safe when google-services.json is absent: gracefully reports isCloudAvailable = false
 * without crashing, and activates automatically once google-services.json is added.
 */
@Singleton
class FirestoreSyncService @Inject constructor(
    @param:ApplicationContext private val context: Context
) : CloudSyncService {

    override val isCloudAvailable: Boolean
        get() = BuildConfig.HAS_GOOGLE_SERVICES && runCatching {
            FirebaseApp.getApps(context).isNotEmpty()
        }.getOrDefault(false)

    private fun firestoreOrNull(): FirebaseFirestore? {
        if (!isCloudAvailable) return null
        return runCatching { FirebaseFirestore.getInstance() }.getOrNull()
    }

    override suspend fun pushSnapshot(snapshot: CloudUserSnapshot): Result<Long> {
        val db = firestoreOrNull()
            ?: return Result.failure(IllegalStateException("Firebase is not configured yet."))

        if (snapshot.profile.uid == UserProfileEntity.LOCAL_GUEST_UID) {
            return Result.failure(IllegalStateException("Guest profile cannot be synced before linking an account."))
        }

        return runCatching {
            val syncTime = System.currentTimeMillis()
            val userRef = db.collection(COLLECTION_USERS).document(snapshot.profile.uid)

            val profileMap = mapOf(
                "uid" to snapshot.profile.uid,
                "heroName" to snapshot.profile.heroName,
                "email" to snapshot.profile.email,
                "avatarId" to snapshot.profile.avatarId,
                "selectedTitle" to snapshot.profile.selectedTitle,
                "selectedFrameId" to snapshot.profile.selectedFrameId,
                "unlockedItemIds" to snapshot.profile.unlockedItemIds,
                "focusGoal" to snapshot.profile.focusGoal,
                "level" to snapshot.profile.level,
                "currentXp" to snapshot.profile.currentXp,
                "currentHp" to snapshot.profile.currentHp,
                "maxHp" to snapshot.profile.maxHp,
                "gold" to snapshot.profile.gold,
                "strPoints" to snapshot.profile.strPoints,
                "intPoints" to snapshot.profile.intPoints,
                "disPoints" to snapshot.profile.disPoints,
                "focPoints" to snapshot.profile.focPoints,
                "currentStreak" to snapshot.profile.currentStreak,
                "bestStreak" to snapshot.profile.bestStreak,
                "streakShieldCount" to snapshot.profile.streakShieldCount,
                "isPro" to snapshot.profile.isPro,
                "isOnboardingComplete" to snapshot.profile.isOnboardingComplete,
                "lastActivityDate" to snapshot.profile.lastActivityDate,
                "lastResetDate" to snapshot.profile.lastResetDate,
                "lastSyncTimestamp" to syncTime
            )

            val batch = db.batch()
            batch.set(userRef, profileMap, SetOptions.merge())

            snapshot.quests.forEach { quest ->
                val questDoc = userRef.collection(SUB_QUESTS).document(quest.id)
                batch.set(
                    questDoc,
                    mapOf(
                        "id" to quest.id,
                        "userId" to quest.userId,
                        "title" to quest.title,
                        "description" to quest.description,
                        "type" to quest.type.name,
                        "difficulty" to quest.difficulty.name,
                        "statCategory" to quest.statCategory.name,
                        "isCompletedToday" to quest.isCompletedToday,
                        "streakCount" to quest.streakCount,
                        "reminderTime" to quest.reminderTime,
                        "createdAt" to quest.createdAt,
                        "completedAt" to quest.completedAt
                    ),
                    SetOptions.merge()
                )
            }

            snapshot.focusSessions.take(100).forEach { session ->
                val sessionDoc = userRef.collection(SUB_FOCUS_SESSIONS).document(session.id)
                batch.set(
                    sessionDoc,
                    mapOf(
                        "id" to session.id,
                        "userId" to session.userId,
                        "durationMinutes" to session.durationMinutes,
                        "xpEarned" to session.xpEarned,
                        "goldEarned" to session.goldEarned,
                        "completedAt" to session.completedAt
                    ),
                    SetOptions.merge()
                )
            }

            snapshot.dailyActivities.takeLast(60).forEach { activity ->
                val activityDoc = userRef.collection(SUB_DAILY_ACTIVITIES).document(activity.dateIso)
                batch.set(
                    activityDoc,
                    mapOf(
                        "userId" to activity.userId,
                        "dateIso" to activity.dateIso,
                        "questsCompleted" to activity.questsCompleted,
                        "focusMinutes" to activity.focusMinutes,
                        "xpEarned" to activity.xpEarned,
                        "goldEarned" to activity.goldEarned
                    ),
                    SetOptions.merge()
                )
            }

            batch.commit().await()
            syncTime
        }
    }

    override suspend fun pullSnapshot(uid: String): Result<CloudUserSnapshot?> {
        val db = firestoreOrNull()
            ?: return Result.failure(IllegalStateException("Firebase is not configured yet."))

        return runCatching {
            val userRef = db.collection(COLLECTION_USERS).document(uid)
            val profileDoc = userRef.get().await()
            if (!profileDoc.exists()) return@runCatching null

            val profile = UserProfileEntity(
                uid = uid,
                heroName = profileDoc.getString("heroName").orEmpty(),
                email = profileDoc.getString("email"),
                avatarId = (profileDoc.getLong("avatarId") ?: 0L).toInt(),
                selectedTitle = profileDoc.getString("selectedTitle") ?: UserProfileEntity.DEFAULT_TITLE_ID,
                selectedFrameId = profileDoc.getString("selectedFrameId") ?: UserProfileEntity.DEFAULT_FRAME_ID,
                unlockedItemIds = profileDoc.getString("unlockedItemIds").orEmpty(),
                focusGoal = profileDoc.getString("focusGoal").orEmpty(),
                level = (profileDoc.getLong("level") ?: 1L).toInt(),
                currentXp = (profileDoc.getLong("currentXp") ?: 0L).toInt(),
                currentHp = (profileDoc.getLong("currentHp") ?: 100L).toInt(),
                maxHp = (profileDoc.getLong("maxHp") ?: 100L).toInt(),
                gold = (profileDoc.getLong("gold") ?: 50L).toInt(),
                strPoints = (profileDoc.getLong("strPoints") ?: 0L).toInt(),
                intPoints = (profileDoc.getLong("intPoints") ?: 0L).toInt(),
                disPoints = (profileDoc.getLong("disPoints") ?: 0L).toInt(),
                focPoints = (profileDoc.getLong("focPoints") ?: 0L).toInt(),
                currentStreak = (profileDoc.getLong("currentStreak") ?: 0L).toInt(),
                bestStreak = (profileDoc.getLong("bestStreak") ?: 0L).toInt(),
                streakShieldCount = (profileDoc.getLong("streakShieldCount") ?: 0L).toInt(),
                isPro = profileDoc.getBoolean("isPro") ?: false,
                isOnboardingComplete = profileDoc.getBoolean("isOnboardingComplete") ?: true,
                lastActivityDate = profileDoc.getString("lastActivityDate"),
                lastResetDate = profileDoc.getString("lastResetDate"),
                lastSyncTimestamp = profileDoc.getLong("lastSyncTimestamp") ?: System.currentTimeMillis()
            )

            val quests = userRef.collection(SUB_QUESTS).get().await().documents.mapNotNull { doc ->
                val title = doc.getString("title") ?: return@mapNotNull null
                QuestEntity(
                    id = doc.getString("id") ?: doc.id,
                    userId = uid,
                    title = title,
                    description = doc.getString("description"),
                    type = runCatching { QuestType.valueOf(doc.getString("type").orEmpty()) }
                        .getOrDefault(QuestType.DAILY),
                    difficulty = runCatching { Difficulty.valueOf(doc.getString("difficulty").orEmpty()) }
                        .getOrDefault(Difficulty.MEDIUM),
                    statCategory = runCatching { StatCategory.valueOf(doc.getString("statCategory").orEmpty()) }
                        .getOrDefault(StatCategory.DIS),
                    isCompletedToday = doc.getBoolean("isCompletedToday") ?: false,
                    streakCount = (doc.getLong("streakCount") ?: 0L).toInt(),
                    reminderTime = doc.getString("reminderTime"),
                    createdAt = doc.getLong("createdAt") ?: System.currentTimeMillis(),
                    completedAt = doc.getLong("completedAt")
                )
            }

            val focusSessions = userRef.collection(SUB_FOCUS_SESSIONS).get().await().documents.map { doc ->
                FocusSessionEntity(
                    id = doc.getString("id") ?: doc.id,
                    userId = uid,
                    durationMinutes = (doc.getLong("durationMinutes") ?: 25L).toInt(),
                    xpEarned = (doc.getLong("xpEarned") ?: 40L).toInt(),
                    goldEarned = (doc.getLong("goldEarned") ?: 15L).toInt(),
                    completedAt = doc.getLong("completedAt") ?: System.currentTimeMillis()
                )
            }

            val activities = userRef.collection(SUB_DAILY_ACTIVITIES).get().await().documents.map { doc ->
                DailyActivityEntity(
                    userId = uid,
                    dateIso = doc.getString("dateIso") ?: doc.id,
                    questsCompleted = (doc.getLong("questsCompleted") ?: 0L).toInt(),
                    focusMinutes = (doc.getLong("focusMinutes") ?: 0L).toInt(),
                    xpEarned = (doc.getLong("xpEarned") ?: 0L).toInt(),
                    goldEarned = (doc.getLong("goldEarned") ?: 0L).toInt()
                )
            }

            CloudUserSnapshot(
                profile = profile,
                quests = quests,
                focusSessions = focusSessions,
                dailyActivities = activities
            )
        }
    }

    override suspend fun deleteUserData(uid: String): Result<Unit> {
        val db = firestoreOrNull()
            ?: return Result.failure(IllegalStateException("Firebase is not configured yet."))

        if (uid == UserProfileEntity.LOCAL_GUEST_UID) {
            return Result.success(Unit)
        }

        return runCatching {
            val userRef = db.collection(COLLECTION_USERS).document(uid)
            val refsToDelete = buildList {
                addAll(userRef.collection(SUB_QUESTS).get().await().documents.map { it.reference })
                addAll(userRef.collection(SUB_FOCUS_SESSIONS).get().await().documents.map { it.reference })
                addAll(userRef.collection(SUB_DAILY_ACTIVITIES).get().await().documents.map { it.reference })
                add(userRef)
            }
            refsToDelete.chunked(400).forEach { chunk ->
                val batch = db.batch()
                chunk.forEach { ref -> batch.delete(ref) }
                batch.commit().await()
            }
        }
    }

    private companion object {
        const val COLLECTION_USERS = "users"
        const val SUB_QUESTS = "quests"
        const val SUB_FOCUS_SESSIONS = "focus_sessions"
        const val SUB_DAILY_ACTIVITIES = "daily_activities"
    }
}
