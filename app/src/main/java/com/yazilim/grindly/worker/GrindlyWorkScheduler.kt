package com.yazilim.grindly.worker

import android.content.Context
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import dagger.hilt.android.qualifiers.ApplicationContext
import java.time.Clock
import java.time.ZonedDateTime
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GrindlyWorkScheduler @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val clock: Clock
) {
    private fun workManager(): WorkManager = WorkManager.getInstance(context)

    fun scheduleMidnightReset() {
        val now = ZonedDateTime.now(clock)
        val initialDelayMs = MidnightScheduleCalculator.millisUntilNextMidnight(now)

        val request = PeriodicWorkRequestBuilder<MidnightResetWorker>(24, TimeUnit.HOURS)
            .setInitialDelay(initialDelayMs, TimeUnit.MILLISECONDS)
            .addTag(TAG_MIDNIGHT_RESET)
            .build()

        workManager().enqueueUniquePeriodicWork(
            UNIQUE_MIDNIGHT_WORK,
            ExistingPeriodicWorkPolicy.UPDATE,
            request
        )
    }

    fun scheduleQuestReminder(questId: String, reminderTime: String) {
        val now = ZonedDateTime.now(clock)
        val initialDelayMs = MidnightScheduleCalculator.millisUntilNextDailyTime(reminderTime, now)
            ?: return

        val request = PeriodicWorkRequestBuilder<QuestReminderWorker>(24, TimeUnit.HOURS)
            .setInitialDelay(initialDelayMs, TimeUnit.MILLISECONDS)
            .setInputData(workDataOf(QuestReminderWorker.KEY_QUEST_ID to questId))
            .addTag(TAG_QUEST_REMINDER)
            .build()

        workManager().enqueueUniquePeriodicWork(
            reminderWorkName(questId),
            ExistingPeriodicWorkPolicy.UPDATE,
            request
        )
    }

    fun cancelQuestReminder(questId: String) {
        workManager().cancelUniqueWork(reminderWorkName(questId))
    }

    fun cancelAllQuestReminders() {
        workManager().cancelAllWorkByTag(TAG_QUEST_REMINDER)
    }

    private fun reminderWorkName(questId: String): String = "grindly_quest_reminder_$questId"

    companion object {
        const val UNIQUE_MIDNIGHT_WORK = "grindly_midnight_reset_work"
        const val TAG_MIDNIGHT_RESET = "midnight_reset"
        const val TAG_QUEST_REMINDER = "quest_reminder"
    }
}
