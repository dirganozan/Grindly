package com.yazilim.grindly.ui.onboarding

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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.yazilim.grindly.R
import com.yazilim.grindly.domain.validation.HeroNameValidationError
import com.yazilim.grindly.domain.validation.InputValidators
import com.yazilim.grindly.ui.auth.grindlyTextFieldColors
import com.yazilim.grindly.ui.components.GrindlyCard
import com.yazilim.grindly.ui.components.GrindlyGoldBadge
import com.yazilim.grindly.ui.components.GrindlyLevelBadge
import com.yazilim.grindly.ui.components.GrindlyStatBadge
import com.yazilim.grindly.ui.components.HeroAvatar
import com.yazilim.grindly.ui.components.HeroAvatarCatalog
import com.yazilim.grindly.ui.theme.GrindlyShapes
import com.yazilim.grindly.ui.theme.GrindlyTheme

@Composable
fun HeroCreationScreen(
    onHeroCreated: () -> Unit,
    viewModel: HeroCreationViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            if (event is HeroCreationEvent.Completed) {
                onHeroCreated()
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(GrindlyTheme.colors.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = stringResource(R.string.onboarding_badge),
                style = MaterialTheme.typography.labelSmall,
                color = GrindlyTheme.colors.primaryAccent
            )
            Text(
                text = stringResource(R.string.onboarding_title),
                style = MaterialTheme.typography.headlineMedium,
                color = GrindlyTheme.colors.textPrimary
            )
            Text(
                text = stringResource(R.string.onboarding_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = GrindlyTheme.colors.textSecondary
            )
        }

        // Live Hero Preview Card
        GrindlyCard(
            modifier = Modifier.fillMaxWidth(),
            elevated = true,
            borderColor = GrindlyTheme.colors.primaryAccent.copy(alpha = 0.45f)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                HeroAvatar(
                    avatarId = uiState.selectedAvatarId,
                    size = 58.dp
                )
                Spacer(modifier = Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = uiState.heroName.trim().ifBlank {
                                stringResource(R.string.onboarding_hero_name_label)
                            },
                            style = MaterialTheme.typography.titleMedium,
                            color = GrindlyTheme.colors.textPrimary
                        )
                        GrindlyLevelBadge(level = 1)
                    }
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = stringResource(R.string.default_hero_title),
                        style = MaterialTheme.typography.bodySmall,
                        color = GrindlyTheme.colors.textSecondary
                    )
                }
                GrindlyGoldBadge(gold = 50)
            }
        }

        // Hero Name Input
        val nameErrorText = when (uiState.heroNameError) {
            HeroNameValidationError.EMPTY -> stringResource(R.string.val_hero_name_empty)
            HeroNameValidationError.TOO_SHORT -> stringResource(R.string.val_hero_name_short)
            HeroNameValidationError.TOO_LONG -> stringResource(R.string.val_hero_name_long)
            null -> null
        }

        GrindlyCard(modifier = Modifier.fillMaxWidth()) {
            OutlinedTextField(
                value = uiState.heroName,
                onValueChange = viewModel::onHeroNameChanged,
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = GrindlyShapes.Control,
                label = { Text(stringResource(R.string.onboarding_hero_name_label)) },
                placeholder = { Text(stringResource(R.string.onboarding_hero_name_placeholder)) },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.Badge,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                },
                isError = nameErrorText != null,
                supportingText = {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = nameErrorText.orEmpty(),
                            color = GrindlyTheme.colors.hpBar
                        )
                        Text(
                            text = "${uiState.heroName.trim().length}/${InputValidators.MAX_HERO_NAME_LENGTH}",
                            color = GrindlyTheme.colors.textMuted
                        )
                    }
                },
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Words,
                    imeAction = ImeAction.Done
                ),
                keyboardActions = KeyboardActions(onDone = { viewModel.createHero() }),
                colors = grindlyTextFieldColors()
            )
        }

        // Starting Avatar Emblem Selector (3 x 2 Grid)
        GrindlyCard(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = stringResource(R.string.onboarding_avatar_section),
                style = MaterialTheme.typography.titleSmall,
                color = GrindlyTheme.colors.textPrimary
            )
            Spacer(modifier = Modifier.height(12.dp))
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                HeroAvatarCatalog.emblems.chunked(3).forEach { rowEmblems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        rowEmblems.forEach { emblem ->
                            val selected = uiState.selectedAvatarId == emblem.id
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(GrindlyShapes.Control)
                                    .background(
                                        if (selected) {
                                            GrindlyTheme.colors.primaryContainer.copy(alpha = 0.7f)
                                        } else {
                                            GrindlyTheme.colors.background
                                        }
                                    )
                                    .border(
                                        width = if (selected) 1.5.dp else 1.dp,
                                        color = if (selected) {
                                            GrindlyTheme.colors.primaryAccent
                                        } else {
                                            GrindlyTheme.colors.borderSubtle
                                        },
                                        shape = GrindlyShapes.Control
                                    )
                                    .clickable { viewModel.onAvatarSelected(emblem.id) }
                                    .padding(vertical = 12.dp, horizontal = 6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                HeroAvatar(avatarId = emblem.id, size = 44.dp)
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = stringResource(emblem.nameRes),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (selected) {
                                        GrindlyTheme.colors.textPrimary
                                    } else {
                                        GrindlyTheme.colors.textSecondary
                                    },
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        }

        // Focus Goal Selector
        GrindlyCard(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = stringResource(R.string.onboarding_goal_section),
                style = MaterialTheme.typography.titleSmall,
                color = GrindlyTheme.colors.textPrimary
            )
            Spacer(modifier = Modifier.height(12.dp))
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                FocusGoalOption.entries.forEach { goal ->
                    val selected = uiState.selectedGoal == goal
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(GrindlyShapes.Control)
                            .background(
                                if (selected) {
                                    GrindlyTheme.colors.primaryContainer.copy(alpha = 0.65f)
                                } else {
                                    GrindlyTheme.colors.background
                                }
                            )
                            .border(
                                width = if (selected) 1.5.dp else 1.dp,
                                color = if (selected) {
                                    GrindlyTheme.colors.primaryAccent
                                } else {
                                    GrindlyTheme.colors.borderSubtle
                                },
                                shape = GrindlyShapes.Control
                            )
                            .clickable { viewModel.onGoalSelected(goal) }
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(GrindlyShapes.Control)
                                .background(GrindlyTheme.colors.surfaceElevated),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = goal.icon,
                                contentDescription = null,
                                tint = if (selected) {
                                    GrindlyTheme.colors.primaryAccent
                                } else {
                                    GrindlyTheme.colors.textSecondary
                                },
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(goal.titleRes),
                                style = MaterialTheme.typography.titleSmall,
                                color = GrindlyTheme.colors.textPrimary
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = stringResource(goal.subtitleRes),
                                style = MaterialTheme.typography.bodySmall,
                                color = GrindlyTheme.colors.textSecondary
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                goal.primaryStats.forEach { stat ->
                                    GrindlyStatBadge(stat = stat)
                                }
                            }
                        }
                        if (selected) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = GrindlyTheme.colors.primaryAccent,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }
            }
        }

        // Starter Quests Switch
        GrindlyCard(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.onboarding_starter_toggle_title),
                        style = MaterialTheme.typography.titleSmall,
                        color = GrindlyTheme.colors.textPrimary
                    )
                    Text(
                        text = stringResource(R.string.onboarding_starter_toggle_subtitle),
                        style = MaterialTheme.typography.bodySmall,
                        color = GrindlyTheme.colors.textSecondary
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Switch(
                    checked = uiState.addStarterQuests,
                    onCheckedChange = viewModel::onToggleStarterQuests,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                        checkedTrackColor = GrindlyTheme.colors.primaryAccent,
                        uncheckedThumbColor = GrindlyTheme.colors.textSecondary,
                        uncheckedTrackColor = GrindlyTheme.colors.background
                    )
                )
            }
        }

        // Submit Button
        Button(
            onClick = viewModel::createHero,
            enabled = !uiState.isSubmitting,
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
            shape = GrindlyShapes.Control,
            colors = ButtonDefaults.buttonColors(
                containerColor = GrindlyTheme.colors.primaryAccent,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ),
            elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp)
        ) {
            if (uiState.isSubmitting) {
                CircularProgressIndicator(
                    modifier = Modifier.size(22.dp),
                    strokeWidth = 2.dp,
                    color = MaterialTheme.colorScheme.onPrimary
                )
            } else {
                Text(
                    text = stringResource(R.string.onboarding_begin_cta),
                    style = MaterialTheme.typography.titleSmall
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}
