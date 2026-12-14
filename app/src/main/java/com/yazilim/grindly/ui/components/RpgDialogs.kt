package com.yazilim.grindly.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.yazilim.grindly.R
import com.yazilim.grindly.data.local.DefaultShopCatalog
import com.yazilim.grindly.data.local.entity.UserProfileEntity
import com.yazilim.grindly.domain.engine.RpgEngine
import com.yazilim.grindly.ui.theme.GrindlyShapes
import com.yazilim.grindly.ui.theme.GrindlyTextStyles
import com.yazilim.grindly.ui.theme.GrindlyTheme

@Composable
fun resolveFrameLabel(frameId: String): String = when (frameId) {
    UserProfileEntity.DEFAULT_FRAME_ID -> stringResource(R.string.frame_default)
    DefaultShopCatalog.ITEM_FRAME_EMERALD -> stringResource(R.string.frame_emerald)
    DefaultShopCatalog.ITEM_FRAME_GILDED -> stringResource(R.string.frame_gilded)
    DefaultShopCatalog.ITEM_FRAME_MYSTIC_PULSE -> stringResource(R.string.frame_mystic_pulse)
    DefaultShopCatalog.ITEM_FRAME_OBSIDIAN_CROWN -> stringResource(R.string.frame_obsidian_crown)
    else -> frameId
}

@Composable
fun resolveShopItemName(itemId: String, fallback: String): String = when (itemId) {
    DefaultShopCatalog.ITEM_POTION_HP -> stringResource(R.string.shop_item_potion_hp_name)
    DefaultShopCatalog.ITEM_STREAK_SHIELD -> stringResource(R.string.shop_item_streak_shield_name)
    DefaultShopCatalog.ITEM_TITLE_SHADOW_MONK -> stringResource(R.string.title_shadow_monk)
    DefaultShopCatalog.ITEM_TITLE_IRON_WILL -> stringResource(R.string.title_iron_will)
    DefaultShopCatalog.ITEM_TITLE_CODE_MAGE -> stringResource(R.string.title_code_mage)
    DefaultShopCatalog.ITEM_TITLE_OBSIDIAN_LORD -> stringResource(R.string.title_obsidian_lord)
    DefaultShopCatalog.ITEM_FRAME_EMERALD -> stringResource(R.string.frame_emerald)
    DefaultShopCatalog.ITEM_FRAME_GILDED -> stringResource(R.string.frame_gilded)
    DefaultShopCatalog.ITEM_FRAME_MYSTIC_PULSE -> stringResource(R.string.frame_mystic_pulse)
    DefaultShopCatalog.ITEM_FRAME_OBSIDIAN_CROWN -> stringResource(R.string.frame_obsidian_crown)
    else -> fallback
}

@Composable
fun resolveShopItemDescription(itemId: String, fallback: String): String = when (itemId) {
    DefaultShopCatalog.ITEM_POTION_HP -> stringResource(R.string.shop_item_potion_hp_desc)
    DefaultShopCatalog.ITEM_STREAK_SHIELD -> stringResource(R.string.shop_item_streak_shield_desc)
    DefaultShopCatalog.ITEM_TITLE_SHADOW_MONK -> stringResource(R.string.shop_item_title_shadow_monk_desc)
    DefaultShopCatalog.ITEM_TITLE_IRON_WILL -> stringResource(R.string.shop_item_title_iron_will_desc)
    DefaultShopCatalog.ITEM_TITLE_CODE_MAGE -> stringResource(R.string.shop_item_title_code_mage_desc)
    DefaultShopCatalog.ITEM_TITLE_OBSIDIAN_LORD -> stringResource(R.string.shop_item_title_obsidian_lord_desc)
    DefaultShopCatalog.ITEM_FRAME_EMERALD -> stringResource(R.string.shop_item_frame_emerald_desc)
    DefaultShopCatalog.ITEM_FRAME_GILDED -> stringResource(R.string.shop_item_frame_gilded_desc)
    DefaultShopCatalog.ITEM_FRAME_MYSTIC_PULSE -> stringResource(R.string.shop_item_frame_mystic_pulse_desc)
    DefaultShopCatalog.ITEM_FRAME_OBSIDIAN_CROWN -> stringResource(R.string.shop_item_frame_obsidian_crown_desc)
    else -> fallback
}

@Composable
fun LevelUpCelebrationDialog(
    newLevel: Int,
    levelsGained: Int,
    onDismiss: () -> Unit
) {
    var popped by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { popped = true }

    val scale by animateFloatAsState(
        targetValue = if (popped) 1f else 0.72f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "level_up_scale"
    )

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .scale(scale),
            shape = GrindlyShapes.Card,
            color = GrindlyTheme.colors.surfaceElevated,
            border = BorderStroke(1.5.dp, GrindlyTheme.colors.goldAccent.copy(alpha = 0.7f))
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                        .background(GrindlyTheme.colors.goldContainer)
                        .border(2.dp, GrindlyTheme.colors.goldAccent, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.EmojiEvents,
                        contentDescription = null,
                        tint = GrindlyTheme.colors.goldAccent,
                        modifier = Modifier.size(38.dp)
                    )
                }
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = stringResource(R.string.level_up_badge),
                    style = MaterialTheme.typography.labelMedium,
                    color = GrindlyTheme.colors.goldAccent
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = stringResource(R.string.level_up_title, newLevel),
                    style = MaterialTheme.typography.headlineMedium,
                    color = GrindlyTheme.colors.textPrimary,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(8.dp))
                val hpRestored = (levelsGained.coerceAtLeast(1) * RpgEngine.LEVEL_UP_HP_HEAL)
                Text(
                    text = stringResource(R.string.level_up_subtitle, newLevel, hpRestored),
                    style = MaterialTheme.typography.bodyMedium,
                    color = GrindlyTheme.colors.textSecondary,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(14.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    GrindlyLevelBadge(level = newLevel)
                    Box(
                        modifier = Modifier
                            .clip(GrindlyShapes.Badge)
                            .background(GrindlyTheme.colors.xpTrack)
                            .border(1.dp, GrindlyTheme.colors.xpBar.copy(alpha = 0.4f), GrindlyShapes.Badge)
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "+$hpRestored HP",
                            style = GrindlyTextStyles.counterSmall,
                            color = GrindlyTheme.colors.xpBar
                        )
                    }
                }
                Spacer(modifier = Modifier.height(20.dp))
                GrindlyPrimaryButton(
                    text = stringResource(R.string.level_up_continue),
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
fun GrindlyProUpgradeDialog(
    fromDailyLimit: Boolean,
    onGoToShop: () -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = GrindlyShapes.Card,
            color = GrindlyTheme.colors.surfaceElevated,
            border = BorderStroke(1.5.dp, GrindlyTheme.colors.primaryAccent.copy(alpha = 0.7f))
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(GrindlyTheme.colors.primaryContainer)
                            .border(1.dp, GrindlyTheme.colors.primaryAccent, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.WorkspacePremium,
                            contentDescription = null,
                            tint = GrindlyTheme.colors.goldAccent,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Column {
                        Text(
                            text = stringResource(R.string.pro_dialog_badge),
                            style = MaterialTheme.typography.labelSmall,
                            color = GrindlyTheme.colors.goldAccent
                        )
                        Text(
                            text = if (fromDailyLimit) {
                                stringResource(R.string.pro_dialog_limit_title)
                            } else {
                                stringResource(R.string.pro_dialog_unlock_title)
                            },
                            style = MaterialTheme.typography.titleMedium,
                            color = GrindlyTheme.colors.textPrimary
                        )
                    }
                }

                Text(
                    text = if (fromDailyLimit) {
                        stringResource(R.string.pro_dialog_limit_subtitle)
                    } else {
                        stringResource(R.string.pro_dialog_unlock_subtitle)
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = GrindlyTheme.colors.textSecondary
                )

                val perks = listOf(
                    R.string.pro_perk_1,
                    R.string.pro_perk_2,
                    R.string.pro_perk_3,
                    R.string.pro_perk_4
                )

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    perks.forEach { perkRes ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = GrindlyTheme.colors.xpBar,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = stringResource(perkRes),
                                style = MaterialTheme.typography.bodySmall,
                                color = GrindlyTheme.colors.textPrimary
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                GrindlyPrimaryButton(
                    text = stringResource(R.string.pro_dialog_cta),
                    onClick = {
                        onDismiss()
                        onGoToShop()
                    },
                    modifier = Modifier.fillMaxWidth()
                )
                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                ) {
                    Text(
                        text = stringResource(R.string.close),
                        color = GrindlyTheme.colors.textSecondary
                    )
                }
            }
        }
    }
}

@Composable
fun ProWeekendPill(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .clip(GrindlyShapes.Badge)
            .background(GrindlyTheme.colors.goldContainer)
            .border(1.dp, GrindlyTheme.colors.goldAccent.copy(alpha = 0.55f), GrindlyShapes.Badge)
            .padding(horizontal = 8.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Rounded.AutoAwesome,
            contentDescription = null,
            tint = GrindlyTheme.colors.goldAccent,
            modifier = Modifier.size(13.dp)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = stringResource(R.string.weekend_2x_xp),
            style = MaterialTheme.typography.labelSmall,
            color = GrindlyTheme.colors.goldAccent
        )
    }
}
