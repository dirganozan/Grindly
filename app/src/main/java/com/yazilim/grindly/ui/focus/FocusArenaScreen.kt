package com.yazilim.grindly.ui.focus

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.view.WindowManager
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.yazilim.grindly.R
import com.yazilim.grindly.domain.engine.RpgEngine
import com.yazilim.grindly.ui.components.GrindlyCard
import com.yazilim.grindly.ui.components.GrindlyPrimaryButton
import com.yazilim.grindly.ui.components.GrindlySecondaryButton
import com.yazilim.grindly.ui.components.LevelUpCelebrationDialog
import com.yazilim.grindly.ui.components.ProWeekendPill
import com.yazilim.grindly.ui.theme.GrindlyShapes
import com.yazilim.grindly.ui.theme.GrindlyTextStyles
import com.yazilim.grindly.ui.theme.GrindlyTheme
import java.text.DateFormat
import java.util.Date
import java.util.Locale

@Composable
fun FocusArenaScreen(
    onFocusLockActiveChanged: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: FocusArenaViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current

    // Report Focus Lock state to MainShell so switching bottom nav tabs is guarded
    LaunchedEffect(uiState.isSessionActive) {
        onFocusLockActiveChanged(uiState.isSessionActive)
    }

    // Keep screen awake during active Pomodoro countdown (FLAG_KEEP_SCREEN_ON)
    DisposableEffect(uiState.isRunning) {
        val window = context.findActivity()?.window
        if (uiState.isRunning) {
            window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        } else {
            window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
        onDispose {
            window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }

    // Focus Lock Mode: intercept system Back button mid-session
    BackHandler(enabled = uiState.isSessionActive) {
        viewModel.requestAbandon()
    }

    val animatedProgress by animateFloatAsState(
        targetValue = uiState.progress,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "focus_ring_progress"
    )

    val minutesPart = uiState.remainingSeconds / 60
    val secondsPart = uiState.remainingSeconds % 60
    val formattedCountdown = String.format(Locale.US, "%02d:%02d", minutesPart, secondsPart)

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(GrindlyTheme.colors.background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.focus_title),
                    style = MaterialTheme.typography.headlineMedium,
                    color = GrindlyTheme.colors.textPrimary
                )
                Text(
                    text = stringResource(R.string.focus_subtitle),
                    style = MaterialTheme.typography.bodySmall,
                    color = GrindlyTheme.colors.textSecondary
                )
            }
            if (uiState.isSessionActive) {
                Row(
                    modifier = Modifier
                        .clip(GrindlyShapes.Badge)
                        .background(GrindlyTheme.colors.primaryContainer)
                        .border(1.dp, GrindlyTheme.colors.primaryAccent.copy(alpha = 0.6f), GrindlyShapes.Badge)
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Lock,
                        contentDescription = null,
                        tint = GrindlyTheme.colors.primaryAccent,
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = stringResource(R.string.focus_lock_badge),
                        style = MaterialTheme.typography.labelSmall,
                        color = GrindlyTheme.colors.primaryAccent
                    )
                }
            }
        }

        // Circular Progress Ring Timer Card
        GrindlyCard(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(vertical = 26.dp, horizontal = 20.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                val trackColor = GrindlyTheme.colors.surfaceElevated
                val ringColor = if (uiState.status == FocusTimerStatus.PAUSED) {
                    GrindlyTheme.colors.goldAccent
                } else {
                    GrindlyTheme.colors.primaryAccent
                }

                Box(
                    modifier = Modifier.size(236.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val strokeWidth = 14.dp.toPx()
                        val inset = strokeWidth / 2f
                        val arcSize = Size(size.width - strokeWidth, size.height - strokeWidth)
                        val topLeft = Offset(inset, inset)

                        drawArc(
                            color = trackColor,
                            startAngle = -90f,
                            sweepAngle = 360f,
                            useCenter = false,
                            topLeft = topLeft,
                            size = arcSize,
                            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                        )
                        drawArc(
                            color = ringColor,
                            startAngle = -90f,
                            sweepAngle = 360f * animatedProgress,
                            useCenter = false,
                            topLeft = topLeft,
                            size = arcSize,
                            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                        )
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = formattedCountdown,
                            style = GrindlyTextStyles.timerDisplay,
                            color = GrindlyTheme.colors.textPrimary
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = when (uiState.status) {
                                FocusTimerStatus.IDLE -> stringResource(R.string.focus_ready_status)
                                FocusTimerStatus.RUNNING -> stringResource(R.string.focus_running_status)
                                FocusTimerStatus.PAUSED -> stringResource(R.string.focus_paused_status)
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = if (uiState.isRunning) {
                                GrindlyTheme.colors.primaryAccent
                            } else {
                                GrindlyTheme.colors.textSecondary
                            }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(22.dp))

                // Preset Duration Chips (15 / 25 / 45 / 60 min)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    RpgEngine.FOCUS_PRESET_MINUTES.forEach { preset ->
                        val selected = uiState.selectedMinutes == preset
                        val enabled = !uiState.isSessionActive
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(GrindlyShapes.Control)
                                .background(
                                    if (selected) GrindlyTheme.colors.primaryContainer
                                    else GrindlyTheme.colors.background
                                )
                                .border(
                                    width = if (selected) 1.5.dp else 1.dp,
                                    color = if (selected) GrindlyTheme.colors.primaryAccent else GrindlyTheme.colors.borderSubtle,
                                    shape = GrindlyShapes.Control
                                )
                                .clickable(enabled = enabled) {
                                    viewModel.selectPreset(preset)
                                }
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "$preset:00",
                                style = GrindlyTextStyles.counterMedium,
                                color = when {
                                    selected -> GrindlyTheme.colors.primaryAccent
                                    enabled -> GrindlyTheme.colors.textPrimary
                                    else -> GrindlyTheme.colors.textMuted
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                // Reward Preview Strip
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(GrindlyShapes.Control)
                        .background(GrindlyTheme.colors.surfaceElevated)
                        .border(1.dp, GrindlyTheme.colors.borderSubtle, GrindlyShapes.Control)
                        .padding(14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.focus_reward_preview_title),
                            style = MaterialTheme.typography.labelMedium,
                            color = GrindlyTheme.colors.textSecondary
                        )
                        if (uiState.previewReward.weekendBonusApplied) {
                            ProWeekendPill()
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        RewardMetric(
                            value = "+${uiState.previewReward.xp}",
                            label = stringResource(R.string.xp_label),
                            color = GrindlyTheme.colors.xpBar
                        )
                        RewardMetric(
                            value = "+${uiState.previewReward.gold}",
                            label = stringResource(R.string.gold_label),
                            color = GrindlyTheme.colors.goldText
                        )
                        RewardMetric(
                            value = "+${uiState.previewReward.statPoints}",
                            label = stringResource(R.string.stat_foc_code),
                            color = GrindlyTheme.colors.statFoc
                        )
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                // Action Buttons
                when (uiState.status) {
                    FocusTimerStatus.IDLE -> {
                        GrindlyPrimaryButton(
                            text = stringResource(R.string.focus_start_cta),
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                viewModel.startOrResume()
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    FocusTimerStatus.RUNNING -> {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            GrindlySecondaryButton(
                                text = stringResource(R.string.focus_pause_cta),
                                onClick = viewModel::pause,
                                modifier = Modifier.weight(1f)
                            )
                            GrindlySecondaryButton(
                                text = stringResource(R.string.focus_give_up_cta),
                                onClick = viewModel::requestAbandon,
                                accentColor = GrindlyTheme.colors.hpBar,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    FocusTimerStatus.PAUSED -> {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            GrindlyPrimaryButton(
                                text = stringResource(R.string.focus_resume_cta),
                                onClick = viewModel::startOrResume,
                                modifier = Modifier.weight(1f)
                            )
                            GrindlySecondaryButton(
                                text = stringResource(R.string.focus_give_up_cta),
                                onClick = viewModel::requestAbandon,
                                accentColor = GrindlyTheme.colors.hpBar,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }

        // Recent Completed Focus Sessions
        GrindlyCard(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.focus_recent_title),
                    style = MaterialTheme.typography.titleSmall,
                    color = GrindlyTheme.colors.textPrimary
                )
                Text(
                    text = stringResource(R.string.focus_total_time, uiState.totalFocusMinutes),
                    style = GrindlyTextStyles.counterSmall,
                    color = GrindlyTheme.colors.statFoc
                )
            }
            Spacer(modifier = Modifier.height(10.dp))

            if (uiState.recentSessions.isEmpty()) {
                Text(
                    text = stringResource(R.string.focus_recent_empty),
                    style = MaterialTheme.typography.bodySmall,
                    color = GrindlyTheme.colors.textSecondary
                )
            } else {
                val dateFormatter = DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT)
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    uiState.recentSessions.forEach { session ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(GrindlyShapes.Control)
                                .background(GrindlyTheme.colors.background)
                                .border(1.dp, GrindlyTheme.colors.borderSubtle, GrindlyShapes.Control)
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Timer,
                                    contentDescription = null,
                                    tint = GrindlyTheme.colors.statFoc,
                                    modifier = Modifier.size(18.dp)
                                )
                                Column {
                                    Text(
                                        text = stringResource(R.string.focus_session_row, session.durationMinutes),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = GrindlyTheme.colors.textPrimary
                                    )
                                    Text(
                                        text = dateFormatter.format(Date(session.completedAt)),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = GrindlyTheme.colors.textMuted
                                    )
                                }
                            }
                            Text(
                                text = "+${session.xpEarned} XP · +${session.goldEarned} G",
                                style = GrindlyTextStyles.counterSmall,
                                color = GrindlyTheme.colors.goldText
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))
    }

    // Focus Lock Abandon Warning Dialog
    if (uiState.showExitWarningDialog) {
        AlertDialog(
            onDismissRequest = viewModel::dismissExitWarning,
            containerColor = GrindlyTheme.colors.surfaceElevated,
            icon = {
                Icon(
                    imageVector = Icons.Rounded.WarningAmber,
                    contentDescription = null,
                    tint = GrindlyTheme.colors.hpBar
                )
            },
            title = {
                Text(
                    text = stringResource(R.string.focus_lock_dialog_title),
                    color = GrindlyTheme.colors.textPrimary
                )
            },
            text = {
                Text(
                    text = stringResource(
                        R.string.focus_lock_dialog_body,
                        uiState.previewReward.xp,
                        uiState.previewReward.gold,
                        uiState.previewReward.statPoints
                    ),
                    color = GrindlyTheme.colors.textSecondary
                )
            },
            confirmButton = {
                TextButton(onClick = viewModel::confirmAbandonSession) {
                    Text(
                        text = stringResource(R.string.focus_lock_forfeit),
                        color = GrindlyTheme.colors.hpBar
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = viewModel::dismissExitWarning) {
                    Text(
                        text = stringResource(R.string.focus_lock_stay),
                        color = GrindlyTheme.colors.primaryAccent
                    )
                }
            }
        )
    }

    // Focus Session Complete / Level-Up Celebration
    uiState.completionBanner?.let { completed ->
        if (completed.outcome.didLevelUp) {
            LevelUpCelebrationDialog(
                newLevel = completed.outcome.updatedProfile.level,
                levelsGained = completed.outcome.levelsGained,
                onDismiss = viewModel::dismissCompletionBanner
            )
        } else {
            AlertDialog(
                onDismissRequest = viewModel::dismissCompletionBanner,
                containerColor = GrindlyTheme.colors.surfaceElevated,
                title = {
                    Text(
                        text = stringResource(R.string.focus_complete_title),
                        color = GrindlyTheme.colors.xpBar
                    )
                },
                text = {
                    Text(
                        text = stringResource(
                            R.string.focus_complete_body,
                            completed.durationMinutes,
                            completed.outcome.xpEarned,
                            completed.outcome.goldEarned,
                            completed.outcome.statPointsEarned
                        ),
                        color = GrindlyTheme.colors.textPrimary
                    )
                },
                confirmButton = {
                    TextButton(onClick = viewModel::dismissCompletionBanner) {
                        Text(
                            text = stringResource(R.string.level_up_continue),
                            color = GrindlyTheme.colors.primaryAccent
                        )
                    }
                }
            )
        }
    }
}

@Composable
private fun RewardMetric(
    value: String,
    label: String,
    color: androidx.compose.ui.graphics.Color
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = GrindlyTextStyles.statValue,
            color = color
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = GrindlyTheme.colors.textSecondary
        )
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
