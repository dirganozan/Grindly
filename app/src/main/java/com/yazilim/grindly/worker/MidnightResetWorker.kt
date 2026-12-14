package com.yazilim.grindly.worker

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.yazilim.grindly.domain.repository.QuestRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject

/**
 * Runs daily at local 00:00 via WorkManager:
 * - Resets completed DAILY quests for the new day.
 * - Deducts -15 HP per missed daily habit from yesterday.
 * - Handles anti-rage-quit KO recovery (XP=0, HP=50, level preserved) and Streak Shield consumption.
 * - Sends a localized notification if HP damage, KO, or Streak Shield activation occurred.
 */
@HiltWorker
class MidnightResetWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted workerParams: WorkerParameters,
    private val questRepository: QuestRepository,
    private val notificationHelper: GrindlyNotificationHelper
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        return runCatching {
            val outcome = questRepository.performMidnightResetIfNeeded()
            if (outcome != null) {
                notificationHelper.showMidnightSummaryIfNoteworthy(outcome)
            }
            Result.success()
        }.getOrElse {
            Result.retry()
        }
    }
}
