package com.yazilim.grindly.worker

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.yazilim.grindly.data.local.dao.QuestDao
import com.yazilim.grindly.domain.model.QuestType
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject

@HiltWorker
class QuestReminderWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted workerParams: WorkerParameters,
    private val questDao: QuestDao,
    private val notificationHelper: GrindlyNotificationHelper
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        val questId = inputData.getString(KEY_QUEST_ID) ?: return Result.success()
        val quest = questDao.getQuestById(questId) ?: return Result.success()

        if (!quest.isCompletedToday) {
            notificationHelper.showQuestReminder(
                questId = quest.id,
                questTitle = quest.title,
                isDaily = quest.type == QuestType.DAILY
            )
        }
        return Result.success()
    }

    companion object {
        const val KEY_QUEST_ID = "quest_id"
    }
}
