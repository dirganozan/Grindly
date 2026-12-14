package com.yazilim.grindly.ui.components

import androidx.annotation.StringRes
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.yazilim.grindly.R
import com.yazilim.grindly.data.local.DefaultShopCatalog
import com.yazilim.grindly.data.local.entity.UserProfileEntity
import com.yazilim.grindly.ui.theme.GrindlyTheme
import com.yazilim.grindly.ui.theme.ObsidianGold
import com.yazilim.grindly.ui.theme.ObsidianGoldSoft
import com.yazilim.grindly.ui.theme.ObsidianPrimary
import com.yazilim.grindly.ui.theme.ObsidianXp
import com.yazilim.grindly.ui.theme.StatDisColor
import com.yazilim.grindly.ui.theme.StatFocColor
import com.yazilim.grindly.ui.theme.StatIntColor
import com.yazilim.grindly.ui.theme.StatStrColor

data class HeroAvatarEmblem(
    val id: Int,
    @param:StringRes val nameRes: Int,
    val icon: ImageVector,
    val tint: Color
)

object HeroAvatarCatalog {
    val emblems: List<HeroAvatarEmblem> = listOf(
        HeroAvatarEmblem(0, R.string.avatar_shield, Icons.Rounded.Shield, ObsidianPrimary),
        HeroAvatarEmblem(1, R.string.avatar_bolt, Icons.Rounded.Bolt, ObsidianGold),
        HeroAvatarEmblem(2, R.string.avatar_grimoire, Icons.AutoMirrored.Rounded.MenuBook, StatIntColor),
        HeroAvatarEmblem(3, R.string.avatar_ember, Icons.Rounded.LocalFireDepartment, StatStrColor),
        HeroAvatarEmblem(4, R.string.avatar_compass, Icons.Rounded.Explore, StatFocColor),
        HeroAvatarEmblem(5, R.string.avatar_star, Icons.Rounded.AutoAwesome, StatDisColor)
    )

    fun byId(id: Int): HeroAvatarEmblem = emblems.getOrElse(id) { emblems.first() }
}

@Composable
fun resolveHeroTitleLabel(titleId: String): String = when (titleId) {
    UserProfileEntity.DEFAULT_TITLE_ID -> stringResource(R.string.default_hero_title)
    DefaultShopCatalog.ITEM_TITLE_SHADOW_MONK -> stringResource(R.string.title_shadow_monk)
    DefaultShopCatalog.ITEM_TITLE_IRON_WILL -> stringResource(R.string.title_iron_will)
    DefaultShopCatalog.ITEM_TITLE_CODE_MAGE -> stringResource(R.string.title_code_mage)
    DefaultShopCatalog.ITEM_TITLE_OBSIDIAN_LORD -> stringResource(R.string.title_obsidian_lord)
    else -> titleId.ifBlank { stringResource(R.string.default_hero_title) }
}

@Composable
fun HeroAvatar(
    avatarId: Int,
    frameId: String = UserProfileEntity.DEFAULT_FRAME_ID,
    size: Dp = 56.dp,
    modifier: Modifier = Modifier
) {
    val emblem = HeroAvatarCatalog.byId(avatarId)
    val isAnimatedFrame =
        frameId == DefaultShopCatalog.ITEM_FRAME_MYSTIC_PULSE ||
            frameId == DefaultShopCatalog.ITEM_FRAME_OBSIDIAN_CROWN

    val pulseAlpha: Float = if (isAnimatedFrame) {
        val transition = rememberInfiniteTransition(label = "avatar_frame_pulse")
        val value by transition.animateFloat(
            initialValue = 0.55f,
            targetValue = 1.0f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1600, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "frame_alpha"
        )
        value
    } else {
        1f
    }

    val borderBrush: Brush = when (frameId) {
        DefaultShopCatalog.ITEM_FRAME_EMERALD -> Brush.linearGradient(
            listOf(ObsidianXp, ObsidianXp.copy(alpha = 0.45f))
        )

        DefaultShopCatalog.ITEM_FRAME_GILDED -> Brush.linearGradient(
            listOf(ObsidianGold, ObsidianGoldSoft)
        )

        DefaultShopCatalog.ITEM_FRAME_MYSTIC_PULSE -> Brush.linearGradient(
            listOf(
                ObsidianPrimary.copy(alpha = pulseAlpha),
                StatIntColor.copy(alpha = pulseAlpha),
                StatDisColor.copy(alpha = pulseAlpha)
            )
        )

        DefaultShopCatalog.ITEM_FRAME_OBSIDIAN_CROWN -> Brush.linearGradient(
            listOf(
                ObsidianGold.copy(alpha = pulseAlpha),
                ObsidianPrimary.copy(alpha = pulseAlpha),
                ObsidianGoldSoft.copy(alpha = pulseAlpha)
            )
        )

        else -> Brush.linearGradient(
            listOf(emblem.tint.copy(alpha = 0.85f), GrindlyTheme.colors.borderSubtle)
        )
    }

    val borderWidth = if (frameId == UserProfileEntity.DEFAULT_FRAME_ID) 1.5.dp else 2.5.dp

    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(GrindlyTheme.colors.surfaceElevated)
            .border(width = borderWidth, brush = borderBrush, shape = CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = emblem.icon,
            contentDescription = stringResource(emblem.nameRes),
            tint = emblem.tint,
            modifier = Modifier.size(size * 0.5f)
        )
    }
}
