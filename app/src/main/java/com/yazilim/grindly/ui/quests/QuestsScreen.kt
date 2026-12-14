package com.yazilim.grindly.ui.quests

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.TaskAlt
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TimePickerDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.yazilim.grindly.R
import com.yazilim.grindly.data.local.entity.QuestEntity
import com.yazilim.grindly.data.local.entity.UserProfileEntity
import com.yazilim.grindly.domain.model.Difficulty
import com.yazilim.grindly.domain.model.QuestType
import com.yazilim.grindly.domain.model.StatCategory
import com.yazilim.grindly.ui.auth.grindlyTextFieldColors
import com.yazilim.grindly.ui.components.GrindlyCard
import com.yazilim.grindly.ui.components.GrindlyDifficultyBadge
import com.yazilim.grindly.ui.components.GrindlyGoldBadge
import com.yazilim.grindly.ui.components.GrindlyLevelBadge
import com.yazilim.grindly.ui.components.GrindlyPrimaryButton
import com.yazilim.grindly.ui.components.GrindlyProUpgradeDialog
import com.yazilim.grindly.ui.components.GrindlyProgressBar
import com.yazilim.grindly.ui.components.GrindlyStatBadge
import com.yazilim.grindly.ui.components.HeroAvatar
import com.yazilim.grindly.ui.components.LevelUpCelebrationDialog
import com.yazilim.grindly.ui.components.ProWeekendPill
import com.yazilim.grindly.ui.components.accentColor
import com.yazilim.grindly.ui.components.containerColor
import com.yazilim.grindly.ui.components.displayName
import com.yazilim.grindly.ui.components.resolveHeroTitleLabel
import com.yazilim.grindly.ui.theme.GrindlyShapes
import com.yazilim.grindly.ui.theme.GrindlyTextStyles
import com.yazilim.grindly.ui.theme.GrindlyTheme
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuestsScreen(
    onOpenShopForPro: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: QuestsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    var questPendingDelete by remember { mutableStateOf<QuestEntity?>(null) }

    LaunchedEffect(Unit) {
        viewModel.toastEvents.collect { event ->
            val message = when (event) {
                is QuestsToastEvent.RewardEarned -> context.getString(
                    R.string.quests_reward_toast,
                    event.outcome.xpEarned,
                    event.outcome.goldEarned,
                    event.outcome.statPointsEarned,
                    event.outcome.statCategory.name
                )

                QuestsToastEvent.QuestReverted -> context.getString(R.string.quests_reverted_toast)
            }
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(message)
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = GrindlyTheme.colors.background,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        floatingActionButton = {
            FloatingActionButton(
                onClick = viewModel::openAddQuestSheet,
                shape = GrindlyShapes.Card,
                containerColor = GrindlyTheme.colors.primaryAccent,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = stringResource(R.string.quests_add_fab)
                )
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 92.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Compact RPG Hero Header Card
            uiState.profile?.let { profile ->
                item(key = "hero_header") {
                    HeroHeaderCard(
                        profile = profile,
                        requiredXp = uiState.requiredXp,
                        isProWeekendActive = uiState.isProWeekendActive
                    )
                }
            }

            // Filter Chips + Daily Quota Strip
            item(key = "filter_row") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.nav_quests),
                            style = MaterialTheme.typography.titleLarge,
                            color = GrindlyTheme.colors.textPrimary
                        )
                        val isPro = uiState.profile?.isPro == true
                        Text(
                            text = if (isPro) {
                                stringResource(R.string.quests_daily_unlimited)
                            } else {
                                stringResource(
                                    R.string.quests_daily_slots,
                                    uiState.activeDailyCount,
                                    uiState.freeDailyLimit
                                )
                            },
                            style = GrindlyTextStyles.counterSmall,
                            color = if (!isPro && uiState.activeDailyCount >= uiState.freeDailyLimit) {
                                GrindlyTheme.colors.goldText
                            } else {
                                GrindlyTheme.colors.textSecondary
                            }
                        )
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        QuestFilterChip(
                            label = stringResource(R.string.filter_all),
                            selected = uiState.selectedFilter == QuestFilter.ALL,
                            onClick = { viewModel.selectFilter(QuestFilter.ALL) }
                        )
                        QuestFilterChip(
                            label = stringResource(R.string.filter_daily),
                            selected = uiState.selectedFilter == QuestFilter.DAILY,
                            onClick = { viewModel.selectFilter(QuestFilter.DAILY) }
                        )
                        QuestFilterChip(
                            label = stringResource(R.string.filter_one_time),
                            selected = uiState.selectedFilter == QuestFilter.ONE_TIME,
                            onClick = { viewModel.selectFilter(QuestFilter.ONE_TIME) }
                        )
                        QuestFilterChip(
                            label = stringResource(R.string.filter_completed),
                            selected = uiState.selectedFilter == QuestFilter.COMPLETED,
                            onClick = { viewModel.selectFilter(QuestFilter.COMPLETED) }
                        )
                    }
                }
            }

            if (uiState.filteredQuests.isEmpty()) {
                item(key = "empty_state") {
                    GrindlyCard(
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(24.dp)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.TaskAlt,
                                contentDescription = null,
                                tint = GrindlyTheme.colors.textMuted,
                                modifier = Modifier.size(36.dp)
                            )
                            Text(
                                text = stringResource(R.string.quests_empty_title),
                                style = MaterialTheme.typography.titleSmall,
                                color = GrindlyTheme.colors.textPrimary
                            )
                            Text(
                                text = stringResource(R.string.quests_empty_subtitle),
                                style = MaterialTheme.typography.bodySmall,
                                color = GrindlyTheme.colors.textSecondary
                            )
                        }
                    }
                }
            } else {
                items(
                    items = uiState.filteredQuests,
                    key = { it.id }
                ) { quest ->
                    QuestCardItem(
                        quest = quest,
                        isProWeekend = uiState.isProWeekendActive,
                        onToggle = {
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            viewModel.toggleQuest(quest.id)
                        },
                        onRequestDelete = { questPendingDelete = quest }
                    )
                }
            }
        }
    }

    // Add Quest Bottom Sheet
    if (uiState.showAddQuestSheet) {
        AddQuestBottomSheet(
            activeDailyCount = uiState.activeDailyCount,
            freeDailyLimit = uiState.freeDailyLimit,
            isPro = uiState.profile?.isPro == true,
            onDismiss = viewModel::dismissAddQuestSheet,
            onSubmit = viewModel::addQuest
        )
    }

    // Delete Confirmation Dialog
    questPendingDelete?.let { target ->
        AlertDialog(
            onDismissRequest = { questPendingDelete = null },
            containerColor = GrindlyTheme.colors.surfaceElevated,
            titleContentColor = GrindlyTheme.colors.textPrimary,
            textContentColor = GrindlyTheme.colors.textSecondary,
            title = { Text(stringResource(R.string.quests_delete_title)) },
            text = { Text(stringResource(R.string.quests_delete_body, target.title)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deleteQuest(target.id)
                        questPendingDelete = null
                    }
                ) {
                    Text(
                        text = stringResource(R.string.delete),
                        color = GrindlyTheme.colors.hpBar
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { questPendingDelete = null }) {
                    Text(
                        text = stringResource(R.string.cancel),
                        color = GrindlyTheme.colors.textSecondary
                    )
                }
            }
        )
    }

    // Level-Up Celebration Dialog
    uiState.levelUpState?.let { levelUp ->
        LevelUpCelebrationDialog(
            newLevel = levelUp.newLevel,
            levelsGained = levelUp.levelsGained,
            onDismiss = viewModel::dismissLevelUpDialog
        )
    }

    // Free Tier 5 Daily Limit -> Grindly Pro Upgrade Dialog
    if (uiState.showProLimitDialog) {
        GrindlyProUpgradeDialog(
            fromDailyLimit = true,
            onGoToShop = onOpenShopForPro,
            onDismiss = viewModel::dismissProLimitDialog
        )
    }
}

@Composable
private fun HeroHeaderCard(
    profile: UserProfileEntity,
    requiredXp: Int,
    isProWeekendActive: Boolean
) {
    GrindlyCard(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            HeroAvatar(
                avatarId = profile.avatarId,
                frameId = profile.selectedFrameId,
                size = 54.dp
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = profile.heroName.ifBlank { stringResource(R.string.app_name) },
                        style = MaterialTheme.typography.titleMedium,
                        color = GrindlyTheme.colors.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    GrindlyLevelBadge(level = profile.level)
                }
                Spacer(modifier = Modifier.height(3.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = resolveHeroTitleLabel(profile.selectedTitle),
                        style = MaterialTheme.typography.bodySmall,
                        color = GrindlyTheme.colors.textSecondary
                    )
                    if (profile.currentStreak > 0) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.LocalFireDepartment,
                                contentDescription = null,
                                tint = GrindlyTheme.colors.goldAccent,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "${profile.currentStreak}d",
                                style = GrindlyTextStyles.counterSmall,
                                color = GrindlyTheme.colors.goldText
                            )
                        }
                    }
                    if (profile.streakShieldCount > 0) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Shield,
                                contentDescription = null,
                                tint = GrindlyTheme.colors.statInt,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = "${profile.streakShieldCount}",
                                style = GrindlyTextStyles.counterSmall,
                                color = GrindlyTheme.colors.statInt
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            GrindlyGoldBadge(gold = profile.gold)
        }

        if (isProWeekendActive) {
            Spacer(modifier = Modifier.height(10.dp))
            ProWeekendPill()
        }

        Spacer(modifier = Modifier.height(14.dp))

        GrindlyProgressBar(
            label = stringResource(R.string.xp_label),
            current = profile.currentXp,
            max = requiredXp,
            fillColor = GrindlyTheme.colors.xpBar,
            trackColor = GrindlyTheme.colors.xpTrack
        )
        Spacer(modifier = Modifier.height(10.dp))
        GrindlyProgressBar(
            label = stringResource(R.string.hp_label),
            current = profile.currentHp,
            max = profile.maxHp,
            fillColor = GrindlyTheme.colors.hpBar,
            trackColor = GrindlyTheme.colors.hpTrack
        )
    }
}

@Composable
private fun QuestFilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val bg by animateColorAsState(
        targetValue = if (selected) GrindlyTheme.colors.primaryContainer else GrindlyTheme.colors.surfaceCard,
        label = "chip_bg"
    )
    val border by animateColorAsState(
        targetValue = if (selected) GrindlyTheme.colors.primaryAccent else GrindlyTheme.colors.borderSubtle,
        label = "chip_border"
    )
    val textColor by animateColorAsState(
        targetValue = if (selected) GrindlyTheme.colors.primaryAccent else GrindlyTheme.colors.textSecondary,
        label = "chip_text"
    )

    Box(
        modifier = Modifier
            .clip(GrindlyShapes.Control)
            .background(bg)
            .border(1.dp, border, GrindlyShapes.Control)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = textColor
        )
    }
}

@Composable
private fun QuestCardItem(
    quest: QuestEntity,
    isProWeekend: Boolean,
    onToggle: () -> Unit,
    onRequestDelete: () -> Unit
) {
    val checkScale by animateFloatAsState(
        targetValue = if (quest.isCompletedToday) 1f else 0.92f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "quest_check_scale"
    )

    val xpShown = if (isProWeekend) quest.difficulty.xpReward * 2 else quest.difficulty.xpReward

    GrindlyCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onToggle),
        borderColor = if (quest.isCompletedToday) {
            GrindlyTheme.colors.xpBar.copy(alpha = 0.45f)
        } else {
            GrindlyTheme.colors.borderSubtle
        },
        contentPadding = PaddingValues(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top
        ) {
            // Spring animated RPG Checkbox
            Box(
                modifier = Modifier
                    .padding(top = 2.dp)
                    .size(28.dp)
                    .scale(checkScale)
                    .clip(GrindlyShapes.Badge)
                    .background(
                        if (quest.isCompletedToday) {
                            GrindlyTheme.colors.xpBar
                        } else {
                            GrindlyTheme.colors.background
                        }
                    )
                    .border(
                        width = 1.5.dp,
                        color = if (quest.isCompletedToday) {
                            GrindlyTheme.colors.xpBar
                        } else {
                            GrindlyTheme.colors.borderSubtle
                        },
                        shape = GrindlyShapes.Badge
                    )
                    .clickable(onClick = onToggle),
                contentAlignment = Alignment.Center
            ) {
                if (quest.isCompletedToday) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = null,
                        tint = GrindlyTheme.colors.background,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = quest.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = if (quest.isCompletedToday) {
                        GrindlyTheme.colors.textMuted
                    } else {
                        GrindlyTheme.colors.textPrimary
                    },
                    textDecoration = if (quest.isCompletedToday) TextDecoration.LineThrough else TextDecoration.None
                )

                if (!quest.description.isNullOrBlank()) {
                    Text(
                        text = quest.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = GrindlyTheme.colors.textSecondary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // Badges Row
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    GrindlyStatBadge(stat = quest.statCategory)
                    GrindlyDifficultyBadge(difficulty = quest.difficulty)
                    if (quest.type == QuestType.DAILY) {
                        Row(
                            modifier = Modifier
                                .clip(GrindlyShapes.Badge)
                                .background(GrindlyTheme.colors.surfaceElevated)
                                .padding(horizontal = 6.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Repeat,
                                contentDescription = null,
                                tint = GrindlyTheme.colors.textSecondary,
                                modifier = Modifier.size(12.dp)
                            )
                            if (quest.streakCount > 0) {
                                Spacer(modifier = Modifier.width(3.dp))
                                Text(
                                    text = "${quest.streakCount}",
                                    style = GrindlyTextStyles.counterSmall,
                                    color = GrindlyTheme.colors.goldText
                                )
                            }
                        }
                    }
                    if (!quest.reminderTime.isNullOrBlank()) {
                        Row(
                            modifier = Modifier
                                .clip(GrindlyShapes.Badge)
                                .background(GrindlyTheme.colors.surfaceElevated)
                                .padding(horizontal = 6.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.NotificationsActive,
                                contentDescription = null,
                                tint = GrindlyTheme.colors.primaryAccent,
                                modifier = Modifier.size(12.dp)
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = quest.reminderTime,
                                style = GrindlyTextStyles.counterSmall,
                                color = GrindlyTheme.colors.textSecondary
                            )
                        }
                    }
                }

                // Reward preview line
                Text(
                    text = "+$xpShown XP  ·  +${quest.difficulty.goldReward} ${stringResource(R.string.gold_label)}  ·  +${quest.difficulty.statPoints} ${quest.statCategory.name}",
                    style = GrindlyTextStyles.counterSmall,
                    color = if (quest.isCompletedToday) {
                        GrindlyTheme.colors.xpBar
                    } else {
                        GrindlyTheme.colors.goldText
                    }
                )
            }

            IconButton(
                onClick = onRequestDelete,
                modifier = Modifier.size(32.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.DeleteOutline,
                    contentDescription = stringResource(R.string.delete),
                    tint = GrindlyTheme.colors.textMuted,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddQuestBottomSheet(
    activeDailyCount: Int,
    freeDailyLimit: Int,
    isPro: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (
        title: String,
        description: String?,
        type: QuestType,
        difficulty: Difficulty,
        statCategory: StatCategory,
        reminderTime: String?
    ) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var titleError by remember { mutableStateOf(false) }
    var selectedType by remember { mutableStateOf(QuestType.DAILY) }
    var selectedDifficulty by remember { mutableStateOf(Difficulty.MEDIUM) }
    var selectedStat by remember { mutableStateOf(StatCategory.INT) }
    var reminderEnabled by remember { mutableStateOf(false) }
    var reminderHour by remember { mutableStateOf(9) }
    var reminderMinute by remember { mutableStateOf(0) }
    var showTimePicker by remember { mutableStateOf(false) }

    val formattedReminder = String.format(Locale.US, "%02d:%02d", reminderHour, reminderMinute)
    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { /* Graceful: reminder saves either way and notifies when permitted */ }
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = GrindlyTheme.colors.surfaceElevated,
        shape = GrindlyShapes.Modal
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = stringResource(R.string.quests_sheet_title),
                style = MaterialTheme.typography.headlineSmall,
                color = GrindlyTheme.colors.textPrimary
            )

            OutlinedTextField(
                value = title,
                onValueChange = {
                    title = it
                    titleError = false
                },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = GrindlyShapes.Control,
                label = { Text(stringResource(R.string.quests_title_label)) },
                placeholder = { Text(stringResource(R.string.quests_title_placeholder)) },
                isError = titleError,
                supportingText = if (titleError) {
                    { Text(stringResource(R.string.quests_title_error), color = GrindlyTheme.colors.hpBar) }
                } else {
                    null
                },
                colors = grindlyTextFieldColors()
            )

            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                modifier = Modifier.fillMaxWidth(),
                maxLines = 2,
                shape = GrindlyShapes.Control,
                label = { Text(stringResource(R.string.quests_desc_label)) },
                placeholder = { Text(stringResource(R.string.quests_desc_placeholder)) },
                colors = grindlyTextFieldColors()
            )

            // Quest Type
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = stringResource(R.string.quests_type_label),
                        style = MaterialTheme.typography.labelLarge,
                        color = GrindlyTheme.colors.textPrimary
                    )
                    if (!isPro) {
                        Text(
                            text = stringResource(R.string.quests_daily_slots, activeDailyCount, freeDailyLimit),
                            style = GrindlyTextStyles.counterSmall,
                            color = GrindlyTheme.colors.textSecondary
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    QuestType.entries.forEach { type ->
                        val selected = selectedType == type
                        val label = if (type == QuestType.DAILY) {
                            stringResource(R.string.quest_type_daily)
                        } else {
                            stringResource(R.string.quest_type_one_time)
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(GrindlyShapes.Control)
                                .background(
                                    if (selected) GrindlyTheme.colors.primaryContainer
                                    else GrindlyTheme.colors.surfaceCard
                                )
                                .border(
                                    width = if (selected) 1.5.dp else 1.dp,
                                    color = if (selected) GrindlyTheme.colors.primaryAccent else GrindlyTheme.colors.borderSubtle,
                                    shape = GrindlyShapes.Control
                                )
                                .clickable { selectedType = type }
                                .padding(vertical = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (selected) GrindlyTheme.colors.primaryAccent else GrindlyTheme.colors.textSecondary
                            )
                        }
                    }
                }
            }

            // Difficulty
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = stringResource(R.string.quests_difficulty_label),
                    style = MaterialTheme.typography.labelLarge,
                    color = GrindlyTheme.colors.textPrimary
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Difficulty.entries.forEach { diff ->
                        val selected = selectedDifficulty == diff
                        val accent = diff.accentColor()
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(GrindlyShapes.Control)
                                .background(if (selected) diff.containerColor() else GrindlyTheme.colors.surfaceCard)
                                .border(
                                    width = if (selected) 1.5.dp else 1.dp,
                                    color = if (selected) accent else GrindlyTheme.colors.borderSubtle,
                                    shape = GrindlyShapes.Control
                                )
                                .clickable { selectedDifficulty = diff }
                                .padding(vertical = 10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = diff.displayName(),
                                style = MaterialTheme.typography.labelMedium,
                                color = if (selected) accent else GrindlyTheme.colors.textPrimary
                            )
                            Text(
                                text = "+${diff.xpReward}XP / +${diff.goldReward}G",
                                style = GrindlyTextStyles.counterSmall,
                                color = GrindlyTheme.colors.textSecondary
                            )
                        }
                    }
                }
            }

            // Stat Category
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = stringResource(R.string.quests_stat_label),
                    style = MaterialTheme.typography.labelLarge,
                    color = GrindlyTheme.colors.textPrimary
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    StatCategory.entries.forEach { stat ->
                        val selected = selectedStat == stat
                        val accent = stat.accentColor()
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(GrindlyShapes.Control)
                                .background(if (selected) stat.containerColor() else GrindlyTheme.colors.surfaceCard)
                                .border(
                                    width = if (selected) 1.5.dp else 1.dp,
                                    color = if (selected) accent else GrindlyTheme.colors.borderSubtle,
                                    shape = GrindlyShapes.Control
                                )
                                .clickable { selectedStat = stat }
                                .padding(vertical = 10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = stat.name,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (selected) accent else GrindlyTheme.colors.textPrimary
                            )
                            Text(
                                text = stat.displayName(),
                                style = MaterialTheme.typography.labelSmall,
                                color = GrindlyTheme.colors.textSecondary,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            // Optional Reminder Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(GrindlyShapes.Control)
                    .background(GrindlyTheme.colors.surfaceCard)
                    .border(1.dp, GrindlyTheme.colors.borderSubtle, GrindlyShapes.Control)
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.NotificationsActive,
                        contentDescription = null,
                        tint = if (reminderEnabled) GrindlyTheme.colors.primaryAccent else GrindlyTheme.colors.textMuted,
                        modifier = Modifier.size(20.dp)
                    )
                    Column {
                        Text(
                            text = stringResource(R.string.quests_reminder_label),
                            style = MaterialTheme.typography.labelLarge,
                            color = GrindlyTheme.colors.textPrimary
                        )
                        Text(
                            text = if (reminderEnabled) formattedReminder else stringResource(R.string.quests_reminder_none),
                            style = GrindlyTextStyles.counterSmall,
                            color = GrindlyTheme.colors.textSecondary
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (reminderEnabled) {
                        TextButton(onClick = { showTimePicker = true }) {
                            Text(
                                text = stringResource(R.string.quests_reminder_pick),
                                color = GrindlyTheme.colors.primaryAccent
                            )
                        }
                    }
                    Switch(
                        checked = reminderEnabled,
                        onCheckedChange = { enabled ->
                            reminderEnabled = enabled
                            if (enabled) {
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                }
                                showTimePicker = true
                            }
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                            checkedTrackColor = GrindlyTheme.colors.primaryAccent
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            GrindlyPrimaryButton(
                text = stringResource(R.string.quests_create_cta),
                onClick = {
                    if (title.isBlank()) {
                        titleError = true
                    } else {
                        onSubmit(
                            title,
                            description.takeIf { it.isNotBlank() },
                            selectedType,
                            selectedDifficulty,
                            selectedStat,
                            if (reminderEnabled) formattedReminder else null
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(12.dp))
        }
    }

    if (showTimePicker) {
        val pickerState = rememberTimePickerState(
            initialHour = reminderHour,
            initialMinute = reminderMinute,
            is24Hour = true
        )
        AlertDialog(
            onDismissRequest = { showTimePicker = false },
            containerColor = GrindlyTheme.colors.surfaceElevated,
            title = {
                Text(
                    text = stringResource(R.string.quests_reminder_pick),
                    color = GrindlyTheme.colors.textPrimary
                )
            },
            text = {
                TimePicker(
                    state = pickerState,
                    colors = TimePickerDefaults.colors(
                        clockDialColor = GrindlyTheme.colors.surfaceCard,
                        selectorColor = GrindlyTheme.colors.primaryAccent,
                        timeSelectorSelectedContainerColor = GrindlyTheme.colors.primaryContainer,
                        timeSelectorUnselectedContainerColor = GrindlyTheme.colors.surfaceCard,
                        timeSelectorSelectedContentColor = GrindlyTheme.colors.textPrimary,
                        timeSelectorUnselectedContentColor = GrindlyTheme.colors.textSecondary
                    )
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        reminderHour = pickerState.hour
                        reminderMinute = pickerState.minute
                        showTimePicker = false
                    }
                ) {
                    Text(stringResource(R.string.save), color = GrindlyTheme.colors.primaryAccent)
                }
            },
            dismissButton = {
                TextButton(onClick = { showTimePicker = false }) {
                    Text(stringResource(R.string.cancel), color = GrindlyTheme.colors.textSecondary)
                }
            }
        )
    }
}
