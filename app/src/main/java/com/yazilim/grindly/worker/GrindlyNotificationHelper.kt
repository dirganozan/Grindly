package com.yazilim.grindly.worker

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.yazilim.grindly.MainActivity
import com.yazilim.grindly.R
import com.yazilim.grindly.domain.engine.MidnightResetOutcome
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GrindlyNotificationHelper @Inject constructor(
    @param:ApplicationContext private val context: Context
) {
    fun ensureChannelsCreated() {
        val manager = context.getSystemService(NotificationManager::class.java) ?: return

        val midnightChannel = NotificationChannel(
            CHANNEL_MIDNIGHT_RESET,
            context.getString(R.string.notif_channel_midnight_name),
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = context.getString(R.string.notif_channel_midnight_desc)
        }

        val reminderChannel = NotificationChannel(
            CHANNEL_QUEST_REMINDERS,
            context.getString(R.string.notif_channel_reminder_name),
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = context.getString(R.string.notif_channel_reminder_desc)
        }

        manager.createNotificationChannel(midnightChannel)
        manager.createNotificationChannel(reminderChannel)
    }

    fun showMidnightSummaryIfNoteworthy(outcome: MidnightResetOutcome) {
        if (!canPostNotifications()) return
        if (outcome.hpLost <= 0 && !outcome.wasKnockedOut && !outcome.streakShieldUsed) return

        ensureChannelsCreated()

        val title = when {
            outcome.wasKnockedOut -> context.getString(R.string.notif_midnight_ko_title)
            outcome.streakShieldUsed -> context.getString(R.string.notif_midnight_shield_title)
            else -> context.getString(R.string.notif_midnight_damage_title, outcome.hpLost)
        }
        val body = when {
            outcome.wasKnockedOut -> context.getString(
                R.string.notif_midnight_ko_body,
                outcome.updatedProfile.level
            )

            outcome.streakShieldUsed -> context.getString(
                R.string.notif_midnight_shield_body,
                outcome.updatedProfile.currentStreak
            )

            else -> context.getString(
                R.string.notif_midnight_damage_body,
                outcome.missedDailyCount,
                outcome.hpLost,
                outcome.updatedProfile.currentHp
            )
        }

        val notification = NotificationCompat.Builder(context, CHANNEL_MIDNIGHT_RESET)
            .setSmallIcon(R.drawable.ic_launcher_monochrome)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setVisibility(NotificationCompat.VISIBILITY_PRIVATE)
            .setAutoCancel(true)
            .setContentIntent(createLaunchPendingIntent())
            .build()

        runCatching {
            NotificationManagerCompat.from(context).notify(NOTIF_ID_MIDNIGHT, notification)
        }
    }

    fun showQuestReminder(questId: String, questTitle: String, isDaily: Boolean) {
        if (!canPostNotifications()) return
        ensureChannelsCreated()

        val title = context.getString(R.string.notif_reminder_title)
        val body = if (isDaily) {
            context.getString(R.string.notif_reminder_daily_body, questTitle)
        } else {
            context.getString(R.string.notif_reminder_onetime_body, questTitle)
        }

        val notification = NotificationCompat.Builder(context, CHANNEL_QUEST_REMINDERS)
            .setSmallIcon(R.drawable.ic_launcher_monochrome)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setVisibility(NotificationCompat.VISIBILITY_PRIVATE)
            .setAutoCancel(true)
            .setContentIntent(createLaunchPendingIntent())
            .build()

        runCatching {
            NotificationManagerCompat.from(context).notify(questId.hashCode(), notification)
        }
    }

    private fun canPostNotifications(): Boolean {
        if (!NotificationManagerCompat.from(context).areNotificationsEnabled()) return false
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            return ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        }
        return true
    }

    private fun createLaunchPendingIntent(): PendingIntent {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        return PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    companion object {
        const val CHANNEL_MIDNIGHT_RESET = "grindly_midnight_reset"
        const val CHANNEL_QUEST_REMINDERS = "grindly_quest_reminders"
        private const val NOTIF_ID_MIDNIGHT = 4001
    }
}
