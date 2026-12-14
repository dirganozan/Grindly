package com.yazilim.grindly.ui.profile

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.CloudSync
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.yazilim.grindly.R
import com.yazilim.grindly.data.local.entity.UserProfileEntity
import com.yazilim.grindly.domain.model.StatCategory
import com.yazilim.grindly.ui.components.GrindlyCard
import com.yazilim.grindly.ui.components.GrindlyGoldBadge
import com.yazilim.grindly.ui.components.GrindlyLevelBadge
import com.yazilim.grindly.ui.components.GrindlyPrimaryButton
import com.yazilim.grindly.ui.components.GrindlyProgressBar
import com.yazilim.grindly.ui.components.GrindlySecondaryButton
import com.yazilim.grindly.ui.components.HeroAvatar
import com.yazilim.grindly.ui.components.accentColor
import com.yazilim.grindly.ui.components.codeLabel
import com.yazilim.grindly.ui.components.displayName
import com.yazilim.grindly.ui.components.resolveFrameLabel
import com.yazilim.grindly.ui.components.resolveHeroTitleLabel
import com.yazilim.grindly.ui.theme.GrindlyShapes
import com.yazilim.grindly.ui.theme.GrindlyTextStyles
import com.yazilim.grindly.ui.theme.GrindlyTheme
import java.text.DateFormat
import java.util.Date

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HeroProfileScreen(
    onOpenLinkAccount: () -> Unit,
    onOpenShopForPro: () -> Unit,
    onSignedOut: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: HeroProfileViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current
    var showSignOutConfirm by remember { mutableStateOf(false) }
    var showDeleteAccountConfirm by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                ProfileEvent.SyncSuccess ->
                    snackbarHostState.showSnackbar(context.getString(R.string.profile_sync_success))

                ProfileEvent.SyncUnavailable ->
                    snackbarHostState.showSnackbar(context.getString(R.string.profile_sync_unavailable))

                is ProfileEvent.SyncError ->
                    snackbarHostState.showSnackbar(event.message)

                ProfileEvent.RecentLoginRequiredForDelete ->
                    snackbarHostState.showSnackbar(context.getString(R.string.profile_delete_reauth_required))

                is ProfileEvent.DeleteError ->
                    snackbarHostState.showSnackbar(event.message)

                ProfileEvent.SignedOut -> onSignedOut()
            }
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = GrindlyTheme.colors.background,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = stringResource(R.string.profile_title),
                style = MaterialTheme.typography.headlineMedium,
                color = GrindlyTheme.colors.textPrimary
            )

            // 1. Hero Identity Banner
            uiState.profile?.let { profile ->
                HeroIdentityCard(
                    profile = profile,
                    requiredXp = uiState.requiredXp
                )

                // 2. Attribute Distribution (Radar Chart + Stat Bars)
                AttributeDistributionCard(profile = profile)

                // 3. 30-Day GitHub-style Consistency Heatmap
                ConsistencyHeatmapCard(
                    days = uiState.heatmapDays,
                    activeDays = uiState.activeDaysLast30
                )

                // 4. Weekly & Monthly RPG Analytics Report
                AnalyticsReportCard(
                    isPro = profile.isPro,
                    last7 = uiState.last7DaysStats,
                    last30 = uiState.last30DaysStats,
                    onOpenShopForPro = onOpenShopForPro
                )

                // 5. Equipped Cosmetics
                GrindlyCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = stringResource(R.string.profile_cosmetics_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = GrindlyTheme.colors.textPrimary
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = stringResource(R.string.profile_titles_label),
                        style = MaterialTheme.typography.labelMedium,
                        color = GrindlyTheme.colors.textSecondary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        uiState.unlockedTitleIds.forEach { titleId ->
                            val selected = profile.selectedTitle == titleId
                            Box(
                                modifier = Modifier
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
                                    .clickable { viewModel.equipTitle(titleId) }
                                    .padding(horizontal = 12.dp, vertical = 8.dp)
                            ) {
                                Text(
                                    text = resolveHeroTitleLabel(titleId),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (selected) GrindlyTheme.colors.primaryAccent else GrindlyTheme.colors.textPrimary
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = stringResource(R.string.profile_frames_label),
                        style = MaterialTheme.typography.labelMedium,
                        color = GrindlyTheme.colors.textSecondary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        uiState.unlockedFrameIds.forEach { frameId ->
                            val selected = profile.selectedFrameId == frameId
                            Row(
                                modifier = Modifier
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
                                    .clickable { viewModel.equipFrame(frameId) }
                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                HeroAvatar(
                                    avatarId = profile.avatarId,
                                    frameId = frameId,
                                    size = 28.dp
                                )
                                Text(
                                    text = resolveFrameLabel(frameId),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (selected) GrindlyTheme.colors.primaryAccent else GrindlyTheme.colors.textPrimary
                                )
                            }
                        }
                    }
                }

                // 6. Account & Cloud Sync
                GrindlyCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = stringResource(R.string.profile_account_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = GrindlyTheme.colors.textPrimary
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = if (uiState.isGuest) Icons.Rounded.CloudOff else Icons.Rounded.CloudDone,
                            contentDescription = null,
                            tint = if (uiState.isGuest) GrindlyTheme.colors.goldText else GrindlyTheme.colors.xpBar,
                            modifier = Modifier.size(20.dp)
                        )
                        Column {
                            Text(
                                text = if (uiState.isGuest) {
                                    stringResource(R.string.profile_guest_status)
                                } else {
                                    stringResource(
                                        R.string.profile_cloud_status,
                                        uiState.accountEmail ?: profile.uid.take(10)
                                    )
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = GrindlyTheme.colors.textPrimary
                            )
                            val syncText = if (profile.lastSyncTimestamp > 0L) {
                                val fmt = DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT)
                                stringResource(R.string.profile_last_sync, fmt.format(Date(profile.lastSyncTimestamp)))
                            } else {
                                stringResource(R.string.profile_never_synced)
                            }
                            Text(
                                text = syncText,
                                style = MaterialTheme.typography.bodySmall,
                                color = GrindlyTheme.colors.textSecondary
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    if (uiState.isGuest) {
                        GrindlyPrimaryButton(
                            text = stringResource(R.string.profile_link_cta),
                            onClick = onOpenLinkAccount,
                            modifier = Modifier.fillMaxWidth()
                        )
                    } else {
                        GrindlyPrimaryButton(
                            text = stringResource(R.string.profile_sync_cta),
                            onClick = viewModel::triggerManualSync,
                            enabled = !uiState.isSyncing,
                            modifier = Modifier.fillMaxWidth()
                        )
                        if (uiState.isSyncing) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    strokeWidth = 2.dp,
                                    color = GrindlyTheme.colors.primaryAccent
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Icon(
                                    imageVector = Icons.Rounded.CloudSync,
                                    contentDescription = null,
                                    tint = GrindlyTheme.colors.primaryAccent,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    GrindlySecondaryButton(
                        text = stringResource(R.string.profile_sign_out_cta),
                        onClick = { showSignOutConfirm = true },
                        enabled = !uiState.isDeletingAccount,
                        accentColor = GrindlyTheme.colors.textPrimary,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    TextButton(
                        onClick = { showDeleteAccountConfirm = true },
                        enabled = !uiState.isDeletingAccount,
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    ) {
                        if (uiState.isDeletingAccount) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                strokeWidth = 2.dp,
                                color = GrindlyTheme.colors.hpBar
                            )
                        } else {
                            Text(
                                text = stringResource(R.string.profile_delete_account_cta),
                                color = GrindlyTheme.colors.hpBar,
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }

    if (showSignOutConfirm) {
        AlertDialog(
            onDismissRequest = { showSignOutConfirm = false },
            containerColor = GrindlyTheme.colors.surfaceElevated,
            title = {
                Text(
                    text = stringResource(R.string.profile_sign_out_confirm_title),
                    color = GrindlyTheme.colors.textPrimary
                )
            },
            text = {
                Text(
                    text = stringResource(R.string.profile_sign_out_confirm_body),
                    color = GrindlyTheme.colors.textSecondary
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showSignOutConfirm = false
                        viewModel.signOut()
                    }
                ) {
                    Text(
                        text = stringResource(R.string.profile_sign_out_cta),
                        color = GrindlyTheme.colors.hpBar
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showSignOutConfirm = false }) {
                    Text(
                        text = stringResource(R.string.cancel),
                        color = GrindlyTheme.colors.textSecondary
                    )
                }
            }
        )
    }

    if (showDeleteAccountConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteAccountConfirm = false },
            containerColor = GrindlyTheme.colors.surfaceElevated,
            title = {
                Text(
                    text = stringResource(R.string.profile_delete_confirm_title),
                    color = GrindlyTheme.colors.hpBar
                )
            },
            text = {
                Text(
                    text = stringResource(R.string.profile_delete_confirm_body),
                    color = GrindlyTheme.colors.textSecondary
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteAccountConfirm = false
                        viewModel.deleteAccountAndData()
                    }
                ) {
                    Text(
                        text = stringResource(R.string.profile_delete_confirm_cta),
                        color = GrindlyTheme.colors.hpBar
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteAccountConfirm = false }) {
                    Text(
                        text = stringResource(R.string.cancel),
                        color = GrindlyTheme.colors.textSecondary
                    )
                }
            }
        )
    }
}

@Composable
private fun HeroIdentityCard(
    profile: UserProfileEntity,
    requiredXp: Int
) {
    GrindlyCard(
        modifier = Modifier.fillMaxWidth(),
        elevated = true
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            HeroAvatar(
                avatarId = profile.avatarId,
                frameId = profile.selectedFrameId,
                size = 68.dp
            )
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = profile.heroName,
                        style = MaterialTheme.typography.titleLarge,
                        color = GrindlyTheme.colors.textPrimary
                    )
                    if (profile.isPro) {
                        Box(
                            modifier = Modifier
                                .clip(GrindlyShapes.Badge)
                                .background(GrindlyTheme.colors.goldContainer)
                                .border(1.dp, GrindlyTheme.colors.goldAccent, GrindlyShapes.Badge)
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.pro_badge),
                                style = MaterialTheme.typography.labelSmall,
                                color = GrindlyTheme.colors.goldAccent
                            )
                        }
                    }
                }
                Text(
                    text = resolveHeroTitleLabel(profile.selectedTitle),
                    style = MaterialTheme.typography.bodySmall,
                    color = GrindlyTheme.colors.textSecondary
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    GrindlyLevelBadge(level = profile.level)
                    GrindlyGoldBadge(gold = profile.gold)
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            MiniProfileStatPill(
                icon = Icons.Rounded.LocalFireDepartment,
                text = stringResource(R.string.streak_days, profile.currentStreak),
                tint = GrindlyTheme.colors.goldAccent,
                modifier = Modifier.weight(1f)
            )
            MiniProfileStatPill(
                icon = Icons.Rounded.WorkspacePremium,
                text = stringResource(R.string.profile_best_streak, profile.bestStreak),
                tint = GrindlyTheme.colors.primaryAccent,
                modifier = Modifier.weight(1f)
            )
            MiniProfileStatPill(
                icon = Icons.Rounded.Shield,
                text = stringResource(R.string.profile_shields_held, profile.streakShieldCount),
                tint = GrindlyTheme.colors.statInt,
                modifier = Modifier.weight(1f)
            )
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
private fun MiniProfileStatPill(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    text: String,
    tint: Color,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(GrindlyShapes.Badge)
            .background(GrindlyTheme.colors.surfaceCard)
            .border(1.dp, GrindlyTheme.colors.borderSubtle, GrindlyShapes.Badge)
            .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(14.dp)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = text,
            style = GrindlyTextStyles.counterSmall,
            color = GrindlyTheme.colors.textPrimary,
            maxLines = 1
        )
    }
}

@Composable
private fun AttributeDistributionCard(profile: UserProfileEntity) {
    val statValues = listOf(
        StatCategory.STR to profile.strPoints,
        StatCategory.INT to profile.intPoints,
        StatCategory.DIS to profile.disPoints,
        StatCategory.FOC to profile.focPoints
    )
    val maxStat = statValues.maxOf { it.second }.coerceAtLeast(10)

    GrindlyCard(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = stringResource(R.string.profile_stats_title),
            style = MaterialTheme.typography.titleMedium,
            color = GrindlyTheme.colors.textPrimary
        )
        Spacer(modifier = Modifier.height(14.dp))

        // Diamond RPG Radar Chart
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(190.dp),
            contentAlignment = Alignment.Center
        ) {
            val gridColor = GrindlyTheme.colors.borderSubtle
            val fillColor = GrindlyTheme.colors.primaryAccent.copy(alpha = 0.28f)
            val strokeColor = GrindlyTheme.colors.primaryAccent

            val strNorm = (profile.strPoints.toFloat() / maxStat).coerceIn(0.12f, 1f)
            val intNorm = (profile.intPoints.toFloat() / maxStat).coerceIn(0.12f, 1f)
            val disNorm = (profile.disPoints.toFloat() / maxStat).coerceIn(0.12f, 1f)
            val focNorm = (profile.focPoints.toFloat() / maxStat).coerceIn(0.12f, 1f)

            Canvas(modifier = Modifier.size(156.dp)) {
                val center = Offset(size.width / 2f, size.height / 2f)
                val radius = (size.minDimension / 2f) - 10.dp.toPx()

                // 3 concentric diamond webs
                listOf(0.33f, 0.66f, 1.0f).forEach { ring ->
                    val r = radius * ring
                    val web = Path().apply {
                        moveTo(center.x, center.y - r)
                        lineTo(center.x + r, center.y)
                        lineTo(center.x, center.y + r)
                        lineTo(center.x - r, center.y)
                        close()
                    }
                    drawPath(web, color = gridColor, style = Stroke(width = 1.dp.toPx()))
                }

                // Cross axes
                drawLine(gridColor, Offset(center.x, center.y - radius), Offset(center.x, center.y + radius), 1.dp.toPx())
                drawLine(gridColor, Offset(center.x - radius, center.y), Offset(center.x + radius, center.y), 1.dp.toPx())

                val topPt = Offset(center.x, center.y - radius * strNorm)
                val rightPt = Offset(center.x + radius * intNorm, center.y)
                val bottomPt = Offset(center.x, center.y + radius * disNorm)
                val leftPt = Offset(center.x - radius * focNorm, center.y)

                val statPath = Path().apply {
                    moveTo(topPt.x, topPt.y)
                    lineTo(rightPt.x, rightPt.y)
                    lineTo(bottomPt.x, bottomPt.y)
                    lineTo(leftPt.x, leftPt.y)
                    close()
                }
                drawPath(statPath, color = fillColor)
                drawPath(statPath, color = strokeColor, style = Stroke(width = 2.dp.toPx()))

                listOf(topPt, rightPt, bottomPt, leftPt).forEach { pt ->
                    drawCircle(color = strokeColor, radius = 4.dp.toPx(), center = pt)
                }
            }

            // Axis Corner Labels
            Text(
                text = "STR",
                style = MaterialTheme.typography.labelSmall,
                color = GrindlyTheme.colors.statStr,
                modifier = Modifier.align(Alignment.TopCenter)
            )
            Text(
                text = "INT",
                style = MaterialTheme.typography.labelSmall,
                color = GrindlyTheme.colors.statInt,
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = 36.dp)
            )
            Text(
                text = "DIS",
                style = MaterialTheme.typography.labelSmall,
                color = GrindlyTheme.colors.statDis,
                modifier = Modifier.align(Alignment.BottomCenter)
            )
            Text(
                text = "FOC",
                style = MaterialTheme.typography.labelSmall,
                color = GrindlyTheme.colors.statFoc,
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .padding(start = 34.dp)
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Stat Progress Bars
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            statValues.forEach { (stat, points) ->
                GrindlyProgressBar(
                    label = "${stat.codeLabel()} · ${stat.displayName()}",
                    current = points,
                    max = maxStat,
                    fillColor = stat.accentColor(),
                    trackColor = GrindlyTheme.colors.background,
                    barHeight = 7.dp
                )
            }
        }
    }
}

@Composable
private fun ConsistencyHeatmapCard(
    days: List<HeatmapDay>,
    activeDays: Int
) {
    val level0 = GrindlyTheme.colors.background
    val level1 = Color(0xFF1A3A31)
    val level2 = Color(0xFF21644E)
    val level3 = Color(0xFF2B9A74)
    val level4 = GrindlyTheme.colors.xpBar

    fun colorForScore(score: Int): Color = when {
        score <= 0 -> level0
        score == 1 -> level1
        score == 2 -> level2
        score <= 4 -> level3
        else -> level4
    }

    GrindlyCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.profile_heatmap_title),
                style = MaterialTheme.typography.titleMedium,
                color = GrindlyTheme.colors.textPrimary
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = stringResource(R.string.profile_heatmap_active_days, activeDays),
            style = MaterialTheme.typography.bodySmall,
            color = GrindlyTheme.colors.textSecondary
        )
        Spacer(modifier = Modifier.height(12.dp))

        // 30 cells: 5 rows x 6 columns
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            days.chunked(10).forEach { rowDays ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    rowDays.forEach { day ->
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1f)
                                .clip(RoundedCornerShape(6.dp))
                                .background(colorForScore(day.score))
                                .border(
                                    width = 1.dp,
                                    color = GrindlyTheme.colors.borderSubtle.copy(alpha = 0.7f),
                                    shape = RoundedCornerShape(6.dp)
                                )
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.profile_heatmap_less),
                style = MaterialTheme.typography.labelSmall,
                color = GrindlyTheme.colors.textMuted
            )
            Spacer(modifier = Modifier.width(6.dp))
            listOf(level0, level1, level2, level3, level4).forEach { swatch ->
                Box(
                    modifier = Modifier
                        .size(12.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(swatch)
                        .border(0.5.dp, GrindlyTheme.colors.borderSubtle, RoundedCornerShape(3.dp))
                )
                Spacer(modifier = Modifier.width(4.dp))
            }
            Text(
                text = stringResource(R.string.profile_heatmap_more),
                style = MaterialTheme.typography.labelSmall,
                color = GrindlyTheme.colors.textMuted
            )
        }
    }
}

@Composable
private fun AnalyticsReportCard(
    isPro: Boolean,
    last7: PeriodStats,
    last30: PeriodStats,
    onOpenShopForPro: () -> Unit
) {
    GrindlyCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.profile_analytics_title),
                style = MaterialTheme.typography.titleMedium,
                color = GrindlyTheme.colors.textPrimary
            )
            if (!isPro) {
                Box(
                    modifier = Modifier
                        .clip(GrindlyShapes.Badge)
                        .background(GrindlyTheme.colors.goldContainer)
                        .clickable(onClick = onOpenShopForPro)
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = stringResource(R.string.pro_badge),
                        style = MaterialTheme.typography.labelSmall,
                        color = GrindlyTheme.colors.goldAccent
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = stringResource(R.string.profile_analytics_7d),
            style = MaterialTheme.typography.labelMedium,
            color = GrindlyTheme.colors.textSecondary
        )
        Spacer(modifier = Modifier.height(8.dp))
        PeriodStatsRow(stats = last7)

        Spacer(modifier = Modifier.height(14.dp))

        Text(
            text = stringResource(R.string.profile_analytics_30d),
            style = MaterialTheme.typography.labelMedium,
            color = GrindlyTheme.colors.textSecondary
        )
        Spacer(modifier = Modifier.height(8.dp))

        if (isPro) {
            PeriodStatsRow(stats = last30)
        } else {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(GrindlyShapes.Control)
                    .background(GrindlyTheme.colors.background)
                    .border(1.dp, GrindlyTheme.colors.goldText.copy(alpha = 0.35f), GrindlyShapes.Control)
                    .clickable(onClick = onOpenShopForPro)
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Lock,
                    contentDescription = null,
                    tint = GrindlyTheme.colors.goldText,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = stringResource(R.string.profile_analytics_pro_lock),
                    style = MaterialTheme.typography.bodySmall,
                    color = GrindlyTheme.colors.textSecondary
                )
            }
        }
    }
}

@Composable
private fun PeriodStatsRow(stats: PeriodStats) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(GrindlyShapes.Control)
            .background(GrindlyTheme.colors.background)
            .border(1.dp, GrindlyTheme.colors.borderSubtle, GrindlyShapes.Control)
            .padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        AnalyticsCell(
            value = stats.questsCompleted.toString(),
            label = stringResource(R.string.profile_analytics_quests),
            color = GrindlyTheme.colors.primaryAccent
        )
        AnalyticsCell(
            value = stats.focusMinutes.toString(),
            label = stringResource(R.string.profile_analytics_focus_min),
            color = GrindlyTheme.colors.statFoc
        )
        AnalyticsCell(
            value = stats.xpEarned.toString(),
            label = stringResource(R.string.profile_analytics_xp),
            color = GrindlyTheme.colors.xpBar
        )
    }
}

@Composable
private fun AnalyticsCell(
    value: String,
    label: String,
    color: Color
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
