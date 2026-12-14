package com.yazilim.grindly.worker

import java.time.Duration
import java.time.LocalTime
import java.time.ZonedDateTime

/**
 * Pure Kotlin scheduling math for midnight daily resets and quest reminders.
 */
object MidnightScheduleCalculator {

    private const val MIDNIGHT_BUFFER_SECONDS = 5L

    /**
     * Returns milliseconds until the next local 00:00:05 so the worker always runs
     * safely inside the new calendar day.
     */
    fun millisUntilNextMidnight(now: ZonedDateTime): Long {
        val nextMidnight = now.toLocalDate()
            .plusDays(1)
            .atTime(LocalTime.of(0, 0, MIDNIGHT_BUFFER_SECONDS.toInt()))
            .atZone(now.zone)
        return Duration.between(now, nextMidnight).toMillis().coerceAtLeast(1_000L)
    }

    /**
     * Parses `HH:mm` and returns milliseconds until the next occurrence (today if upcoming,
     * tomorrow if already passed). Returns null for malformed strings.
     */
    fun millisUntilNextDailyTime(timeHHmm: String, now: ZonedDateTime): Long? {
        val parts = timeHHmm.trim().split(":")
        if (parts.size != 2) return null
        val hour = parts[0].toIntOrNull() ?: return null
        val minute = parts[1].toIntOrNull() ?: return null
        if (hour !in 0..23 || minute !in 0..59) return null

        val targetTime = LocalTime.of(hour, minute)
        var targetDateTime = now.toLocalDate().atTime(targetTime).atZone(now.zone)
        if (!targetDateTime.isAfter(now)) {
            targetDateTime = targetDateTime.plusDays(1)
        }
        return Duration.between(now, targetDateTime).toMillis().coerceAtLeast(1_000L)
    }
}
