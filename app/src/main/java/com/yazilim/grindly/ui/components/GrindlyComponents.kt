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
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.yazilim.grindly.R
import com.yazilim.grindly.domain.model.Difficulty
import com.yazilim.grindly.domain.model.StatCategory
import com.yazilim.grindly.ui.theme.GrindlyShapes
import com.yazilim.grindly.ui.theme.GrindlyTextStyles
import com.yazilim.grindly.ui.theme.GrindlyTheme

@Composable
fun GrindlyCard(
    modifier: Modifier = Modifier,
    elevated: Boolean = false,
    borderColor: Color = GrindlyTheme.colors.borderSubtle,
    shape: Shape = GrindlyShapes.Card,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    val containerColor = if (elevated) {
        GrindlyTheme.colors.surfaceElevated
    } else {
        GrindlyTheme.colors.surfaceCard
    }
    Surface(
        modifier = modifier,
        shape = shape,
        color = containerColor,
        border = BorderStroke(1.dp, borderColor),
        shadowElevation = 0.dp,
        tonalElevation = 0.dp
    ) {
        Column(
            modifier = Modifier.padding(contentPadding),
            content = content
        )
    }
}

@Composable
fun GrindlyProgressBar(
    label: String,
    current: Int,
    max: Int,
    fillColor: Color,
    trackColor: Color,
    modifier: Modifier = Modifier,
    barHeight: Dp = 8.dp
) {
    val safeMax = max.coerceAtLeast(1)
    val targetFraction = (current.toFloat() / safeMax.toFloat()).coerceIn(0f, 1f)
    val animatedFraction by animateFloatAsState(
        targetValue = targetFraction,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "${label}_progress"
    )

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = fillColor
            )
            Text(
                text = "$current / $safeMax",
                style = GrindlyTextStyles.counterSmall,
                color = GrindlyTheme.colors.textSecondary
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(barHeight)
                .clip(GrindlyShapes.Pill)
                .background(trackColor)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(animatedFraction)
                    .fillMaxHeight()
                    .clip(GrindlyShapes.Pill)
                    .background(fillColor)
            )
        }
    }
}

@Composable
fun StatCategory.accentColor(): Color = when (this) {
    StatCategory.STR -> GrindlyTheme.colors.statStr
    StatCategory.INT -> GrindlyTheme.colors.statInt
    StatCategory.DIS -> GrindlyTheme.colors.statDis
    StatCategory.FOC -> GrindlyTheme.colors.statFoc
}

@Composable
fun StatCategory.containerColor(): Color = when (this) {
    StatCategory.STR -> GrindlyTheme.colors.statStrContainer
    StatCategory.INT -> GrindlyTheme.colors.statIntContainer
    StatCategory.DIS -> GrindlyTheme.colors.statDisContainer
    StatCategory.FOC -> GrindlyTheme.colors.statFocContainer
}

@Composable
fun StatCategory.codeLabel(): String = when (this) {
    StatCategory.STR -> stringResource(R.string.stat_str_code)
    StatCategory.INT -> stringResource(R.string.stat_int_code)
    StatCategory.DIS -> stringResource(R.string.stat_dis_code)
    StatCategory.FOC -> stringResource(R.string.stat_foc_code)
}

@Composable
fun StatCategory.displayName(): String = when (this) {
    StatCategory.STR -> stringResource(R.string.stat_str_name)
    StatCategory.INT -> stringResource(R.string.stat_int_name)
    StatCategory.DIS -> stringResource(R.string.stat_dis_name)
    StatCategory.FOC -> stringResource(R.string.stat_foc_name)
}

@Composable
fun Difficulty.accentColor(): Color = when (this) {
    Difficulty.EASY -> GrindlyTheme.colors.difficultyEasy
    Difficulty.MEDIUM -> GrindlyTheme.colors.difficultyMedium
    Difficulty.HARD -> GrindlyTheme.colors.difficultyHard
}

@Composable
fun Difficulty.containerColor(): Color = when (this) {
    Difficulty.EASY -> GrindlyTheme.colors.difficultyEasyContainer
    Difficulty.MEDIUM -> GrindlyTheme.colors.difficultyMediumContainer
    Difficulty.HARD -> GrindlyTheme.colors.difficultyHardContainer
}

@Composable
fun Difficulty.displayName(): String = when (this) {
    Difficulty.EASY -> stringResource(R.string.difficulty_easy)
    Difficulty.MEDIUM -> stringResource(R.string.difficulty_medium)
    Difficulty.HARD -> stringResource(R.string.difficulty_hard)
}

@Composable
fun GrindlyStatBadge(
    stat: StatCategory,
    modifier: Modifier = Modifier,
    showFullName: Boolean = false
) {
    val accent = stat.accentColor()
    val container = stat.containerColor()
    val text = if (showFullName) "${stat.codeLabel()} · ${stat.displayName()}" else stat.codeLabel()

    Box(
        modifier = modifier
            .clip(GrindlyShapes.Badge)
            .background(container)
            .border(1.dp, accent.copy(alpha = 0.35f), GrindlyShapes.Badge)
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = accent
        )
    }
}

@Composable
fun GrindlyDifficultyBadge(
    difficulty: Difficulty,
    modifier: Modifier = Modifier
) {
    val accent = difficulty.accentColor()
    val container = difficulty.containerColor()

    Box(
        modifier = modifier
            .clip(GrindlyShapes.Badge)
            .background(container)
            .border(1.dp, accent.copy(alpha = 0.35f), GrindlyShapes.Badge)
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Text(
            text = difficulty.displayName(),
            style = MaterialTheme.typography.labelSmall,
            color = accent
        )
    }
}

@Composable
fun GrindlyLevelBadge(
    level: Int,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(GrindlyShapes.Badge)
            .background(GrindlyTheme.colors.primaryContainer)
            .border(
                width = 1.dp,
                color = GrindlyTheme.colors.primaryAccent.copy(alpha = 0.5f),
                shape = GrindlyShapes.Badge
            )
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(
            text = stringResource(R.string.level_short, level),
            style = GrindlyTextStyles.levelBadge,
            color = GrindlyTheme.colors.primaryAccent
        )
    }
}

@Composable
fun GrindlyGoldBadge(
    gold: Int,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(GrindlyShapes.Badge)
            .background(GrindlyTheme.colors.goldContainer)
            .border(
                width = 1.dp,
                color = GrindlyTheme.colors.goldText.copy(alpha = 0.4f),
                shape = GrindlyShapes.Badge
            )
            .padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Rounded.MonetizationOn,
            contentDescription = stringResource(R.string.gold_label),
            tint = GrindlyTheme.colors.goldText,
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(5.dp))
        Text(
            text = gold.toString(),
            style = GrindlyTextStyles.counterMedium,
            color = GrindlyTheme.colors.goldText
        )
    }
}

@Composable
fun GrindlyPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    Button(
        onClick = onClick,
        modifier = modifier.height(50.dp),
        enabled = enabled,
        shape = GrindlyShapes.Control,
        colors = ButtonDefaults.buttonColors(
            containerColor = GrindlyTheme.colors.primaryAccent,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            disabledContainerColor = GrindlyTheme.colors.surfaceElevated,
            disabledContentColor = GrindlyTheme.colors.textMuted
        ),
        elevation = ButtonDefaults.buttonElevation(
            defaultElevation = 0.dp,
            pressedElevation = 0.dp
        )
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge
        )
    }
}

@Composable
fun GrindlySecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    accentColor: Color = GrindlyTheme.colors.textPrimary
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.height(50.dp),
        enabled = enabled,
        shape = GrindlyShapes.Control,
        border = BorderStroke(1.dp, GrindlyTheme.colors.borderSubtle),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = GrindlyTheme.colors.surfaceElevated,
            contentColor = accentColor
        )
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge
        )
    }
}
