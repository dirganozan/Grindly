package com.yazilim.grindly.worker

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.ZoneId
import java.time.ZonedDateTime

class MidnightScheduleCalculatorTest {

    private val zone = ZoneId.of("Europe/Istanbul")

    @Test
    fun `millisUntilNextMidnight computes exact delay to 00_00_05 next day`() {
        val now = ZonedDateTime.of(2026, 12, 13, 23, 0, 0, 0, zone)
        val delayMs = MidnightScheduleCalculator.millisUntilNextMidnight(now)
        // 1 hour + 5 seconds = 3605 seconds
        assertEquals(3_605_000L, delayMs)
    }

    @Test
    fun `millisUntilNextMidnight right after midnight waits almost 24 hours`() {
        val now = ZonedDateTime.of(2026, 12, 13, 0, 0, 5, 0, zone)
        val delayMs = MidnightScheduleCalculator.millisUntilNextMidnight(now)
        assertEquals(86_400_000L, delayMs)
    }

    @Test
    fun `millisUntilNextDailyTime schedules today when target is in the future`() {
        val now = ZonedDateTime.of(2026, 12, 13, 8, 30, 0, 0, zone)
        val delayMs = MidnightScheduleCalculator.millisUntilNextDailyTime("09:00", now)
        assertEquals(1_800_000L, delayMs) // 30 minutes
    }

    @Test
    fun `millisUntilNextDailyTime schedules tomorrow when target already passed`() {
        val now = ZonedDateTime.of(2026, 12, 13, 10, 0, 0, 0, zone)
        val delayMs = MidnightScheduleCalculator.millisUntilNextDailyTime("09:00", now)
        assertEquals(23 * 3_600_000L, delayMs) // 23 hours
    }

    @Test
    fun `millisUntilNextDailyTime rejects malformed strings`() {
        val now = ZonedDateTime.of(2026, 12, 13, 10, 0, 0, 0, zone)
        assertNull(MidnightScheduleCalculator.millisUntilNextDailyTime("25:00", now))
        assertNull(MidnightScheduleCalculator.millisUntilNextDailyTime("09:99", now))
        assertNull(MidnightScheduleCalculator.millisUntilNextDailyTime("invalid", now))
    }
}
