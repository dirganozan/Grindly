package com.yazilim.grindly.domain.engine

import com.yazilim.grindly.data.local.entity.UserProfileEntity
import com.yazilim.grindly.domain.model.Difficulty
import com.yazilim.grindly.domain.model.StatCategory
import java.time.DayOfWeek
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.pow
import kotlin.math.roundToInt

data class ComputedReward(
    val xp: Int,
    val gold: Int,
    val statCategory: StatCategory,
    val statPoints: Int,
    val weekendBonusApplied: Boolean
)

data class RewardOutcome(
    val updatedProfile: UserProfileEntity,
    val xpEarned: Int,
    val goldEarned: Int,
    val statCategory: StatCategory,
    val statPointsEarned: Int,
    val levelsGained: Int,
    val weekendBonusApplied: Boolean
) {
    val didLevelUp: Boolean get() = levelsGained > 0
}

data class MidnightResetOutcome(
    val updatedProfile: UserProfileEntity,
    val missedDailyCount: Int,
    val hpLost: Int,
    val wasKnockedOut: Boolean,
    val streakShieldUsed: Boolean,
    val streakBroken: Boolean
)

/**
 * Pure Kotlin RPG calculation engine encapsulating Grindly's XP curve,
 * quest/focus scaling, Pro Weekend 2x XP, HP damage/knockout recovery,
 * streaks, Streak Shield, and healing potions.
 */
@Singleton
class RpgEngine @Inject constructor() {

    fun requiredXpForLevel(level: Int): Int {
        val safeLevel = level.coerceAtLeast(1)
        return floor(100.0 * 1.2.pow(safeLevel - 1)).toInt()
    }

    fun isWeekend(date: LocalDate): Boolean =
        date.dayOfWeek == DayOfWeek.SATURDAY || date.dayOfWeek == DayOfWeek.SUNDAY

    fun isProWeekendBonusActive(isPro: Boolean, date: LocalDate): Boolean =
        isPro && isWeekend(date)

    fun calculateQuestReward(
        difficulty: Difficulty,
        statCategory: StatCategory,
        isPro: Boolean,
        date: LocalDate
    ): ComputedReward {
        val weekendBonus = isProWeekendBonusActive(isPro, date)
        val xpMultiplier = if (weekendBonus) 2 else 1
        return ComputedReward(
            xp = difficulty.xpReward * xpMultiplier,
            gold = difficulty.goldReward,
            statCategory = statCategory,
            statPoints = difficulty.statPoints,
            weekendBonusApplied = weekendBonus
        )
    }

    /**
     * Base 25-minute focus session awards +40 XP, +15 Gold, +2 FOC.
     * Scales proportionally for 15, 45, and 60 minute sessions (or custom durations).
     */
    fun calculateFocusReward(
        durationMinutes: Int,
        isPro: Boolean,
        date: LocalDate
    ): ComputedReward {
        val safeMinutes = durationMinutes.coerceAtLeast(1)
        val ratio = safeMinutes.toDouble() / BASE_FOCUS_MINUTES.toDouble()
        val baseXp = (BASE_FOCUS_XP * ratio).roundToInt().coerceAtLeast(1)
        val gold = (BASE_FOCUS_GOLD * ratio).roundToInt().coerceAtLeast(1)
        val focPoints = max(1, (BASE_FOCUS_FOC * ratio).roundToInt())

        val weekendBonus = isProWeekendBonusActive(isPro, date)
        val finalXp = if (weekendBonus) baseXp * 2 else baseXp

        return ComputedReward(
            xp = finalXp,
            gold = gold,
            statCategory = StatCategory.FOC,
            statPoints = focPoints,
            weekendBonusApplied = weekendBonus
        )
    }

    fun applyReward(
        profile: UserProfileEntity,
        reward: ComputedReward,
        activityDate: LocalDate
    ): RewardOutcome {
        var currentLevel = profile.level.coerceAtLeast(1)
        var currentXp = profile.currentXp + reward.xp
        var currentHp = profile.currentHp
        var levelsGained = 0

        while (currentXp >= requiredXpForLevel(currentLevel)) {
            currentXp -= requiredXpForLevel(currentLevel)
            currentLevel += 1
            levelsGained += 1
            currentHp = (currentHp + LEVEL_UP_HP_HEAL).coerceAtMost(profile.maxHp)
        }

        val todayIso = activityDate.toString()
        val yesterdayIso = activityDate.minusDays(1).toString()
        val (newStreak, newLastActivityDate) = when (profile.lastActivityDate) {
            todayIso -> profile.currentStreak.coerceAtLeast(1) to todayIso
            yesterdayIso -> (profile.currentStreak + 1) to todayIso
            else -> 1 to todayIso
        }
        val newBestStreak = max(profile.bestStreak, newStreak)

        val updated = profile.copy(
            level = currentLevel,
            currentXp = currentXp,
            currentHp = currentHp,
            gold = profile.gold + reward.gold,
            strPoints = profile.strPoints + if (reward.statCategory == StatCategory.STR) reward.statPoints else 0,
            intPoints = profile.intPoints + if (reward.statCategory == StatCategory.INT) reward.statPoints else 0,
            disPoints = profile.disPoints + if (reward.statCategory == StatCategory.DIS) reward.statPoints else 0,
            focPoints = profile.focPoints + if (reward.statCategory == StatCategory.FOC) reward.statPoints else 0,
            currentStreak = newStreak,
            bestStreak = newBestStreak,
            lastActivityDate = newLastActivityDate
        )

        return RewardOutcome(
            updatedProfile = updated,
            xpEarned = reward.xp,
            goldEarned = reward.gold,
            statCategory = reward.statCategory,
            statPointsEarned = reward.statPoints,
            levelsGained = levelsGained,
            weekendBonusApplied = reward.weekendBonusApplied
        )
    }

    /**
     * Safely reverses an accidental quest completion on the same day.
     * Clamps values at 0 and never downgrades the hero's level.
     */
    fun revertReward(
        profile: UserProfileEntity,
        reward: ComputedReward
    ): UserProfileEntity {
        return profile.copy(
            currentXp = (profile.currentXp - reward.xp).coerceAtLeast(0),
            gold = (profile.gold - reward.gold).coerceAtLeast(0),
            strPoints = (profile.strPoints - if (reward.statCategory == StatCategory.STR) reward.statPoints else 0).coerceAtLeast(0),
            intPoints = (profile.intPoints - if (reward.statCategory == StatCategory.INT) reward.statPoints else 0).coerceAtLeast(0),
            disPoints = (profile.disPoints - if (reward.statCategory == StatCategory.DIS) reward.statPoints else 0).coerceAtLeast(0),
            focPoints = (profile.focPoints - if (reward.statCategory == StatCategory.FOC) reward.statPoints else 0).coerceAtLeast(0)
        )
    }

    /**
     * Runs midnight daily reset calculation for a day rollover:
     * - Deducts -15 HP per uncompleted DAILY quest from yesterday.
     * - If HP reaches <= 0: resets currentXp to 0, keeps level unchanged (anti-rage-quit),
     *   and restores HP to 50.
     * - Evaluates yesterday's activity for streak preservation; automatically consumes
     *   a Streak Shield if available when a day was missed.
     */
    fun processMidnightReset(
        profile: UserProfileEntity,
        missedDailyCount: Int,
        completedAnyYesterday: Boolean,
        todayDate: LocalDate
    ): MidnightResetOutcome {
        val safeMissed = missedDailyCount.coerceAtLeast(0)
        val damage = safeMissed * MISSED_DAILY_HP_PENALTY
        val rawHp = profile.currentHp - damage

        val wasKnockedOut = rawHp <= 0
        val finalHp = if (wasKnockedOut) DEATH_RECOVERY_HP else rawHp
        val finalXp = if (wasKnockedOut) 0 else profile.currentXp

        val yesterdayIso = todayDate.minusDays(1).toString()
        val wasActiveYesterday = completedAnyYesterday || profile.lastActivityDate == yesterdayIso

        var finalStreak = profile.currentStreak
        var finalShields = profile.streakShieldCount
        var finalLastActivityDate = profile.lastActivityDate
        var shieldUsed = false
        var streakBroken = false

        if (!wasActiveYesterday && profile.currentStreak > 0) {
            if (profile.streakShieldCount > 0) {
                finalShields = profile.streakShieldCount - 1
                finalLastActivityDate = yesterdayIso
                shieldUsed = true
            } else {
                finalStreak = 0
                streakBroken = true
            }
        }

        val updated = profile.copy(
            currentXp = finalXp,
            currentHp = finalHp,
            currentStreak = finalStreak,
            streakShieldCount = finalShields,
            lastActivityDate = finalLastActivityDate,
            lastResetDate = todayDate.toString()
        )

        return MidnightResetOutcome(
            updatedProfile = updated,
            missedDailyCount = safeMissed,
            hpLost = damage,
            wasKnockedOut = wasKnockedOut,
            streakShieldUsed = shieldUsed,
            streakBroken = streakBroken
        )
    }

    fun applyHpPotion(profile: UserProfileEntity): UserProfileEntity =
        profile.copy(
            currentHp = (profile.currentHp + HP_POTION_HEAL).coerceAtMost(profile.maxHp)
        )

    fun canCreateDailyQuest(activeDailyCount: Int, isPro: Boolean): Boolean =
        isPro || activeDailyCount < FREE_DAILY_QUEST_LIMIT

    companion object {
        const val FREE_DAILY_QUEST_LIMIT = 5
        const val DEFAULT_MAX_HP = 100
        const val LEVEL_UP_HP_HEAL = 25
        const val MISSED_DAILY_HP_PENALTY = 15
        const val DEATH_RECOVERY_HP = 50
        const val HP_POTION_HEAL = 30

        const val BASE_FOCUS_MINUTES = 25
        const val BASE_FOCUS_XP = 40
        const val BASE_FOCUS_GOLD = 15
        const val BASE_FOCUS_FOC = 2

        val FOCUS_PRESET_MINUTES = listOf(15, 25, 45, 60)
    }
}
