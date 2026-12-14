package com.yazilim.grindly.domain.engine

import com.yazilim.grindly.data.local.entity.UserProfileEntity
import com.yazilim.grindly.domain.model.Difficulty
import com.yazilim.grindly.domain.model.StatCategory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.time.LocalDate

class RpgEngineTest {

    private lateinit var engine: RpgEngine
    private val weekday = LocalDate.of(2026, 12, 10) // Thursday
    private val saturday = LocalDate.of(2026, 12, 12) // Saturday
    private val sunday = LocalDate.of(2026, 12, 13) // Sunday

    @Before
    fun setUp() {
        engine = RpgEngine()
    }

    @Test
    fun `requiredXpForLevel follows exponential level curve`() {
        assertEquals(100, engine.requiredXpForLevel(1))
        assertEquals(120, engine.requiredXpForLevel(2))
        assertEquals(144, engine.requiredXpForLevel(3))
        assertEquals(172, engine.requiredXpForLevel(4))
        assertEquals(207, engine.requiredXpForLevel(5))
    }

    @Test
    fun `quest rewards match spec difficulties and pro weekend 2x XP`() {
        val easy = engine.calculateQuestReward(Difficulty.EASY, StatCategory.STR, isPro = false, date = weekday)
        assertEquals(15, easy.xp)
        assertEquals(5, easy.gold)
        assertEquals(1, easy.statPoints)
        assertFalse(easy.weekendBonusApplied)

        val medium = engine.calculateQuestReward(Difficulty.MEDIUM, StatCategory.INT, isPro = false, date = saturday)
        assertEquals(30, medium.xp)
        assertEquals(10, medium.gold)
        assertFalse(medium.weekendBonusApplied)

        val hardProWeekend = engine.calculateQuestReward(Difficulty.HARD, StatCategory.DIS, isPro = true, date = sunday)
        assertEquals(100, hardProWeekend.xp) // 50 * 2
        assertEquals(20, hardProWeekend.gold)
        assertEquals(3, hardProWeekend.statPoints)
        assertTrue(hardProWeekend.weekendBonusApplied)
    }

    @Test
    fun `focus rewards scale proportionally from 25 min base`() {
        val f15 = engine.calculateFocusReward(15, isPro = false, date = weekday)
        assertEquals(24, f15.xp)
        assertEquals(9, f15.gold)
        assertEquals(1, f15.statPoints)
        assertEquals(StatCategory.FOC, f15.statCategory)

        val f25 = engine.calculateFocusReward(25, isPro = false, date = weekday)
        assertEquals(40, f25.xp)
        assertEquals(15, f25.gold)
        assertEquals(2, f25.statPoints)

        val f45 = engine.calculateFocusReward(45, isPro = false, date = weekday)
        assertEquals(72, f45.xp)
        assertEquals(27, f45.gold)
        assertEquals(4, f45.statPoints)

        val f60 = engine.calculateFocusReward(60, isPro = false, date = weekday)
        assertEquals(96, f60.xp)
        assertEquals(36, f60.gold)
        assertEquals(5, f60.statPoints)

        val f25ProWeekend = engine.calculateFocusReward(25, isPro = true, date = saturday)
        assertEquals(80, f25ProWeekend.xp)
        assertEquals(15, f25ProWeekend.gold)
        assertTrue(f25ProWeekend.weekendBonusApplied)
    }

    @Test
    fun `applyReward levels up with XP overflow and heals +25 HP capped at maxHp`() {
        val hero = UserProfileEntity(
            heroName = "Arden",
            level = 1,
            currentXp = 90,
            currentHp = 60,
            maxHp = 100,
            gold = 50
        )
        val reward = engine.calculateQuestReward(Difficulty.MEDIUM, StatCategory.INT, isPro = false, date = weekday)
        val outcome = engine.applyReward(hero, reward, weekday)

        assertTrue(outcome.didLevelUp)
        assertEquals(1, outcome.levelsGained)
        assertEquals(2, outcome.updatedProfile.level)
        assertEquals(20, outcome.updatedProfile.currentXp) // 90 + 30 - 100
        assertEquals(85, outcome.updatedProfile.currentHp) // 60 + 25
        assertEquals(60, outcome.updatedProfile.gold)
        assertEquals(2, outcome.updatedProfile.intPoints)
        assertEquals(1, outcome.updatedProfile.currentStreak)
    }

    @Test
    fun `applyReward supports multi-level jump and caps HP at maxHp`() {
        val hero = UserProfileEntity(
            level = 1,
            currentXp = 0,
            currentHp = 90,
            maxHp = 100
        )
        val hugeReward = ComputedReward(
            xp = 250, // Lv1 needs 100, Lv2 needs 120 -> Lv3 with 30 XP left
            gold = 50,
            statCategory = StatCategory.STR,
            statPoints = 5,
            weekendBonusApplied = false
        )
        val outcome = engine.applyReward(hero, hugeReward, weekday)

        assertEquals(2, outcome.levelsGained)
        assertEquals(3, outcome.updatedProfile.level)
        assertEquals(30, outcome.updatedProfile.currentXp)
        assertEquals(100, outcome.updatedProfile.currentHp)
    }

    @Test
    fun `midnight reset deducts 15 HP per missed daily quest`() {
        val hero = UserProfileEntity(
            level = 4,
            currentXp = 80,
            currentHp = 100,
            currentStreak = 5,
            lastActivityDate = weekday.minusDays(1).toString()
        )
        val result = engine.processMidnightReset(
            profile = hero,
            missedDailyCount = 2,
            completedAnyYesterday = true,
            todayDate = weekday
        )

        assertEquals(30, result.hpLost)
        assertEquals(70, result.updatedProfile.currentHp)
        assertEquals(80, result.updatedProfile.currentXp)
        assertEquals(4, result.updatedProfile.level)
        assertEquals(5, result.updatedProfile.currentStreak)
        assertFalse(result.wasKnockedOut)
        assertFalse(result.streakBroken)
    }

    @Test
    fun `knockout at HP 0 or below resets XP to 0 restores HP to 50 and never drops level`() {
        val hero = UserProfileEntity(
            level = 7,
            currentXp = 195,
            currentHp = 30,
            currentStreak = 3,
            lastActivityDate = weekday.minusDays(2).toString()
        )
        val result = engine.processMidnightReset(
            profile = hero,
            missedDailyCount = 3, // -45 HP -> -15 <= 0
            completedAnyYesterday = false,
            todayDate = weekday
        )

        assertTrue(result.wasKnockedOut)
        assertEquals(7, result.updatedProfile.level) // anti-rage-quit: level preserved
        assertEquals(0, result.updatedProfile.currentXp)
        assertEquals(50, result.updatedProfile.currentHp)
        assertTrue(result.streakBroken)
        assertEquals(0, result.updatedProfile.currentStreak)
    }

    @Test
    fun `streak shield protects missed day and preserves streak`() {
        val hero = UserProfileEntity(
            level = 3,
            currentHp = 100,
            currentStreak = 12,
            streakShieldCount = 2,
            lastActivityDate = weekday.minusDays(2).toString()
        )
        val result = engine.processMidnightReset(
            profile = hero,
            missedDailyCount = 1,
            completedAnyYesterday = false,
            todayDate = weekday
        )

        assertTrue(result.streakShieldUsed)
        assertFalse(result.streakBroken)
        assertEquals(12, result.updatedProfile.currentStreak)
        assertEquals(1, result.updatedProfile.streakShieldCount)
        assertEquals(weekday.minusDays(1).toString(), result.updatedProfile.lastActivityDate)
    }

    @Test
    fun `free daily limit allows 5 active dailies and Pro is unlimited`() {
        assertTrue(engine.canCreateDailyQuest(activeDailyCount = 4, isPro = false))
        assertFalse(engine.canCreateDailyQuest(activeDailyCount = 5, isPro = false))
        assertTrue(engine.canCreateDailyQuest(activeDailyCount = 5, isPro = true))
        assertTrue(engine.canCreateDailyQuest(activeDailyCount = 25, isPro = true))
    }

    @Test
    fun `hp potion heals +30 capped at maxHp and revert clamps safely at zero`() {
        val injured = UserProfileEntity(currentHp = 85, maxHp = 100)
        assertEquals(100, engine.applyHpPotion(injured).currentHp)

        val lowHero = UserProfileEntity(level = 2, currentXp = 10, gold = 5, strPoints = 1)
        val reward = engine.calculateQuestReward(Difficulty.HARD, StatCategory.STR, isPro = false, date = weekday)
        val reverted = engine.revertReward(lowHero, reward)

        assertEquals(2, reverted.level)
        assertEquals(0, reverted.currentXp)
        assertEquals(0, reverted.gold)
        assertEquals(0, reverted.strPoints)
    }
}
