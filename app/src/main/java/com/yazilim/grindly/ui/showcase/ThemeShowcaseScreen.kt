package com.yazilim.grindly.ui.showcase

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.yazilim.grindly.BuildConfig
import com.yazilim.grindly.R
import com.yazilim.grindly.domain.model.Difficulty
import com.yazilim.grindly.domain.model.StatCategory
import com.yazilim.grindly.ui.components.GrindlyCard
import com.yazilim.grindly.ui.components.GrindlyDifficultyBadge
import com.yazilim.grindly.ui.components.GrindlyGoldBadge
import com.yazilim.grindly.ui.components.GrindlyLevelBadge
import com.yazilim.grindly.ui.components.GrindlyPrimaryButton
import com.yazilim.grindly.ui.components.GrindlyProgressBar
import com.yazilim.grindly.ui.components.GrindlySecondaryButton
import com.yazilim.grindly.ui.components.GrindlyStatBadge
import com.yazilim.grindly.ui.theme.GrindlyShapes
import com.yazilim.grindly.ui.theme.GrindlyTextStyles
import com.yazilim.grindly.ui.theme.GrindlyTheme

/**
 * Milestone 1 interactive design-system verification screen.
 * Replaced by Auth/Onboarding & 4-tab App Shell in Milestones 3 & 4.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ThemeShowcaseScreen(
    modifier: Modifier = Modifier
) {
    var level by remember { mutableIntStateOf(3) }
    var xp by remember { mutableIntStateOf(85) }
    val requiredXp = 144
    var hp by remember { mutableIntStateOf(85) }
    var gold by remember { mutableIntStateOf(125) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(GrindlyTheme.colors.background)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header status strip
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.showcase_header_badge),
                style = MaterialTheme.typography.labelSmall,
                color = GrindlyTheme.colors.primaryAccent
            )
            Box(
                modifier = Modifier
                    .clip(GrindlyShapes.Badge)
                    .background(GrindlyTheme.colors.surfaceCard)
                    .border(1.dp, GrindlyTheme.colors.borderSubtle, GrindlyShapes.Badge)
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(
                    text = if (BuildConfig.HAS_GOOGLE_SERVICES) {
                        stringResource(R.string.showcase_firebase_connected)
                    } else {
                        stringResource(R.string.showcase_firebase_offline)
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = GrindlyTheme.colors.textSecondary
                )
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = stringResource(R.string.showcase_interactive_title),
                style = MaterialTheme.typography.headlineMedium,
                color = GrindlyTheme.colors.textPrimary
            )
            Text(
                text = stringResource(R.string.showcase_interactive_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = GrindlyTheme.colors.textSecondary
            )
        }

        // Compact RPG Hero Card Preview
        GrindlyCard(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(CircleShape)
                        .background(GrindlyTheme.colors.primaryContainer)
                        .border(1.5.dp, GrindlyTheme.colors.primaryAccent, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Shield,
                        contentDescription = null,
                        tint = GrindlyTheme.colors.primaryAccent,
                        modifier = Modifier.size(26.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.showcase_hero_sample_name),
                            style = MaterialTheme.typography.titleMedium,
                            color = GrindlyTheme.colors.textPrimary
                        )
                        GrindlyLevelBadge(level = level)
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.default_hero_title),
                            style = MaterialTheme.typography.bodySmall,
                            color = GrindlyTheme.colors.textSecondary
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.LocalFireDepartment,
                                contentDescription = null,
                                tint = GrindlyTheme.colors.goldAccent,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = stringResource(R.string.streak_days, 7),
                                style = GrindlyTextStyles.counterSmall,
                                color = GrindlyTheme.colors.goldText
                            )
                        }
                    }
                }
                GrindlyGoldBadge(gold = gold)
            }

            Spacer(modifier = Modifier.height(16.dp))

            GrindlyProgressBar(
                label = stringResource(R.string.xp_label),
                current = xp,
                max = requiredXp,
                fillColor = GrindlyTheme.colors.xpBar,
                trackColor = GrindlyTheme.colors.xpTrack
            )

            Spacer(modifier = Modifier.height(12.dp))

            GrindlyProgressBar(
                label = stringResource(R.string.hp_label),
                current = hp,
                max = 100,
                fillColor = GrindlyTheme.colors.hpBar,
                trackColor = GrindlyTheme.colors.hpTrack
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                GrindlyPrimaryButton(
                    text = stringResource(R.string.showcase_gain_xp),
                    onClick = {
                        val next = xp + 30
                        gold += 10
                        if (next >= requiredXp) {
                            level += 1
                            xp = next - requiredXp
                            hp = (hp + 25).coerceAtMost(100)
                        } else {
                            xp = next
                        }
                    },
                    modifier = Modifier.weight(1f)
                )
                GrindlySecondaryButton(
                    text = stringResource(R.string.showcase_take_damage),
                    onClick = { hp = (hp - 15).coerceAtLeast(0) },
                    accentColor = GrindlyTheme.colors.hpBar,
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            GrindlySecondaryButton(
                text = stringResource(R.string.showcase_heal_potion),
                onClick = { hp = (hp + 30).coerceAtMost(100) },
                accentColor = GrindlyTheme.colors.xpBar,
                modifier = Modifier.fillMaxWidth()
            )
        }

        // Stat Badges Card
        GrindlyCard(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = stringResource(R.string.showcase_stats_section),
                style = MaterialTheme.typography.titleSmall,
                color = GrindlyTheme.colors.textPrimary
            )
            Spacer(modifier = Modifier.height(12.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StatCategory.entries.forEach { stat ->
                    GrindlyStatBadge(stat = stat, showFullName = true)
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = stringResource(R.string.showcase_badges_section),
                style = MaterialTheme.typography.titleSmall,
                color = GrindlyTheme.colors.textPrimary
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Difficulty.entries.forEach { difficulty ->
                    GrindlyDifficultyBadge(difficulty = difficulty)
                }
            }
        }

        // Elevated Surface & Tabular Timer Preview
        GrindlyCard(
            modifier = Modifier.fillMaxWidth(),
            elevated = true,
            contentPadding = PaddingValues(20.dp)
        ) {
            Text(
                text = stringResource(R.string.showcase_timer_section),
                style = MaterialTheme.typography.labelMedium,
                color = GrindlyTheme.colors.textSecondary
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "25:00",
                style = GrindlyTextStyles.timerDisplay,
                color = GrindlyTheme.colors.textPrimary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "+40 XP  ·  +15 ${stringResource(R.string.gold_label)}  ·  +2 FOC",
                style = GrindlyTextStyles.counterMedium,
                color = GrindlyTheme.colors.goldText
            )
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF12151C)
@Composable
private fun ThemeShowcasePreview() {
    GrindlyTheme {
        ThemeShowcaseScreen()
    }
}
