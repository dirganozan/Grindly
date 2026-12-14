package com.yazilim.grindly.ui.shop

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.yazilim.grindly.R
import com.yazilim.grindly.data.local.DefaultShopCatalog
import com.yazilim.grindly.data.local.entity.ShopItemEntity
import com.yazilim.grindly.data.local.entity.UserProfileEntity
import com.yazilim.grindly.domain.model.ItemType
import com.yazilim.grindly.ui.components.GrindlyCard
import com.yazilim.grindly.ui.components.GrindlyGoldBadge
import com.yazilim.grindly.ui.components.GrindlyPrimaryButton
import com.yazilim.grindly.ui.components.HeroAvatar
import com.yazilim.grindly.ui.components.resolveShopItemDescription
import com.yazilim.grindly.ui.components.resolveShopItemName
import com.yazilim.grindly.ui.theme.GrindlyShapes
import com.yazilim.grindly.ui.theme.GrindlyTextStyles
import com.yazilim.grindly.ui.theme.GrindlyTheme

@Composable
fun ShopScreen(
    modifier: Modifier = Modifier,
    viewModel: ShopViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            val message = when (event) {
                is ShopToastEvent.Purchased -> context.getString(
                    R.string.shop_msg_purchased,
                    resolveShopItemNameNonComposable(context, event.itemId, event.fallbackName)
                )

                is ShopToastEvent.Equipped -> context.getString(
                    R.string.shop_msg_equipped,
                    resolveShopItemNameNonComposable(context, event.itemId, event.fallbackName)
                )

                ShopToastEvent.InsufficientGold -> context.getString(R.string.shop_msg_insufficient_gold)
                ShopToastEvent.FullHp -> context.getString(R.string.shop_msg_full_hp)
                ShopToastEvent.AlreadyOwned -> context.getString(R.string.shop_msg_already_owned)
                ShopToastEvent.ProRequired -> context.getString(R.string.shop_msg_pro_required)
                ShopToastEvent.ProActivated -> context.getString(R.string.shop_pro_msg_activated)
                ShopToastEvent.ProRestored -> context.getString(R.string.shop_pro_msg_restored)
                ShopToastEvent.ProRestoreEmpty -> context.getString(R.string.shop_pro_msg_restore_empty)
                ShopToastEvent.ProDeactivatedTest -> context.getString(R.string.shop_pro_msg_deactivated)
                is ShopToastEvent.BillingError -> event.message
            }
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(message)
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = GrindlyTheme.colors.background,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { innerPadding ->
        val profile = uiState.profile
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header + Gold Wallet
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.shop_title),
                        style = MaterialTheme.typography.headlineMedium,
                        color = GrindlyTheme.colors.textPrimary
                    )
                    Text(
                        text = stringResource(R.string.shop_subtitle),
                        style = MaterialTheme.typography.bodySmall,
                        color = GrindlyTheme.colors.textSecondary
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                GrindlyGoldBadge(gold = profile?.gold ?: 0)
            }

            // Quick Inventory Strip (HP & Streak Shields)
            if (profile != null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .clip(GrindlyShapes.Control)
                            .background(GrindlyTheme.colors.surfaceCard)
                            .border(1.dp, GrindlyTheme.colors.borderSubtle, GrindlyShapes.Control)
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Favorite,
                            contentDescription = null,
                            tint = GrindlyTheme.colors.hpBar,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "${stringResource(R.string.hp_label)}: ${profile.currentHp}/${profile.maxHp}",
                            style = GrindlyTextStyles.counterMedium,
                            color = GrindlyTheme.colors.textPrimary
                        )
                    }
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .clip(GrindlyShapes.Control)
                            .background(GrindlyTheme.colors.surfaceCard)
                            .border(1.dp, GrindlyTheme.colors.borderSubtle, GrindlyShapes.Control)
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Shield,
                            contentDescription = null,
                            tint = GrindlyTheme.colors.statInt,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = stringResource(R.string.profile_shields_held, profile.streakShieldCount),
                            style = GrindlyTextStyles.counterMedium,
                            color = GrindlyTheme.colors.textPrimary
                        )
                    }
                }
            }

            // Grindly Pro Subscription Hero Card
            GrindlyProCard(
                isPro = profile?.isPro == true,
                isBusy = uiState.isBillingBusy,
                isTestMode = uiState.isBillingTestMode,
                selectedPlan = uiState.selectedProPlan,
                onSelectPlan = viewModel::selectProPlan,
                onSubscribe = viewModel::onSubscribeClicked,
                onRestore = viewModel::onRestorePurchasesClicked,
                onCancelTest = viewModel::onCancelTestProClicked
            )

            // Consumables Section
            ShopSectionHeader(title = stringResource(R.string.shop_section_consumables))
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                uiState.consumables.forEach { item ->
                    ShopItemRowCard(
                        item = item,
                        profile = profile,
                        onAction = {
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            viewModel.onItemAction(item)
                        }
                    )
                }
            }

            // Titles Section
            ShopSectionHeader(title = stringResource(R.string.shop_section_titles))
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                uiState.titles.forEach { item ->
                    ShopItemRowCard(
                        item = item,
                        profile = profile,
                        onAction = {
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            viewModel.onItemAction(item)
                        }
                    )
                }
            }

            // Avatar Frames Section
            ShopSectionHeader(title = stringResource(R.string.shop_section_frames))
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                uiState.frames.forEach { item ->
                    ShopItemRowCard(
                        item = item,
                        profile = profile,
                        onAction = {
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            viewModel.onItemAction(item)
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

@Composable
private fun ShopSectionHeader(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        color = GrindlyTheme.colors.textPrimary
    )
}

@Composable
private fun ShopItemRowCard(
    item: ShopItemEntity,
    profile: UserProfileEntity?,
    onAction: () -> Unit
) {
    val isEquipped = when (item.type) {
        ItemType.TITLE -> profile?.selectedTitle == item.id
        ItemType.AVATAR_FRAME -> profile?.selectedFrameId == item.id
        else -> false
    }
    val lockedByPro = item.isProOnly && profile?.isPro != true

    GrindlyCard(
        modifier = Modifier.fillMaxWidth(),
        borderColor = when {
            isEquipped -> GrindlyTheme.colors.xpBar.copy(alpha = 0.6f)
            item.isProOnly -> GrindlyTheme.colors.goldText.copy(alpha = 0.45f)
            else -> GrindlyTheme.colors.borderSubtle
        },
        contentPadding = PaddingValues(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Item Icon / Live Avatar Frame Preview
            when (item.type) {
                ItemType.AVATAR_FRAME -> {
                    HeroAvatar(
                        avatarId = profile?.avatarId ?: 0,
                        frameId = item.id,
                        size = 48.dp
                    )
                }

                ItemType.POTION_HP -> {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(GrindlyTheme.colors.hpTrack)
                            .border(1.dp, GrindlyTheme.colors.hpBar.copy(alpha = 0.5f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Favorite,
                            contentDescription = null,
                            tint = GrindlyTheme.colors.hpBar,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }

                ItemType.STREAK_SHIELD -> {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(GrindlyTheme.colors.statIntContainer)
                            .border(1.dp, GrindlyTheme.colors.statInt.copy(alpha = 0.5f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Shield,
                            contentDescription = null,
                            tint = GrindlyTheme.colors.statInt,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }

                ItemType.TITLE -> {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(GrindlyTheme.colors.primaryContainer)
                            .border(1.dp, GrindlyTheme.colors.primaryAccent.copy(alpha = 0.5f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Badge,
                            contentDescription = null,
                            tint = GrindlyTheme.colors.primaryAccent,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = resolveShopItemName(item.id, item.name),
                        style = MaterialTheme.typography.titleSmall,
                        color = GrindlyTheme.colors.textPrimary
                    )
                    if (item.isProOnly) {
                        Box(
                            modifier = Modifier
                                .clip(GrindlyShapes.Badge)
                                .background(GrindlyTheme.colors.goldContainer)
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.shop_pro_only),
                                style = MaterialTheme.typography.labelSmall,
                                color = GrindlyTheme.colors.goldAccent
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = resolveShopItemDescription(item.id, item.description),
                    style = MaterialTheme.typography.bodySmall,
                    color = GrindlyTheme.colors.textSecondary
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            // Action CTA Button
            val buttonLabel = when {
                isEquipped -> stringResource(R.string.shop_equipped)
                item.isPurchased -> stringResource(R.string.shop_equip)
                else -> stringResource(R.string.shop_buy_cta, item.costGold)
            }

            Button(
                onClick = onAction,
                enabled = !isEquipped,
                shape = GrindlyShapes.Control,
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = when {
                        isEquipped -> GrindlyTheme.colors.xpTrack
                        item.isPurchased -> GrindlyTheme.colors.primaryContainer
                        lockedByPro -> GrindlyTheme.colors.surfaceElevated
                        else -> GrindlyTheme.colors.goldContainer
                    },
                    contentColor = when {
                        isEquipped -> GrindlyTheme.colors.xpBar
                        item.isPurchased -> GrindlyTheme.colors.primaryAccent
                        lockedByPro -> GrindlyTheme.colors.textMuted
                        else -> GrindlyTheme.colors.goldText
                    },
                    disabledContainerColor = GrindlyTheme.colors.xpTrack,
                    disabledContentColor = GrindlyTheme.colors.xpBar
                ),
                border = BorderStroke(
                    width = 1.dp,
                    color = when {
                        isEquipped -> GrindlyTheme.colors.xpBar.copy(alpha = 0.5f)
                        item.isPurchased -> GrindlyTheme.colors.primaryAccent.copy(alpha = 0.5f)
                        lockedByPro -> GrindlyTheme.colors.borderSubtle
                        else -> GrindlyTheme.colors.goldText.copy(alpha = 0.55f)
                    }
                ),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp)
            ) {
                if (lockedByPro && !item.isPurchased) {
                    Icon(
                        imageVector = Icons.Rounded.Lock,
                        contentDescription = null,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                }
                Text(
                    text = buttonLabel,
                    style = GrindlyTextStyles.counterSmall
                )
            }
        }
    }
}

@Composable
private fun GrindlyProCard(
    isPro: Boolean,
    isBusy: Boolean,
    isTestMode: Boolean,
    selectedPlan: ProPlanOption,
    onSelectPlan: (ProPlanOption) -> Unit,
    onSubscribe: () -> Unit,
    onRestore: () -> Unit,
    onCancelTest: () -> Unit
) {
    GrindlyCard(
        modifier = Modifier.fillMaxWidth(),
        elevated = true,
        borderColor = GrindlyTheme.colors.goldAccent.copy(alpha = 0.6f),
        contentPadding = PaddingValues(18.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(GrindlyTheme.colors.goldContainer)
                    .border(1.dp, GrindlyTheme.colors.goldAccent, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.WorkspacePremium,
                    contentDescription = null,
                    tint = GrindlyTheme.colors.goldAccent,
                    modifier = Modifier.size(24.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.shop_pro_card_title),
                    style = MaterialTheme.typography.titleLarge,
                    color = GrindlyTheme.colors.goldAccent
                )
                Text(
                    text = stringResource(R.string.shop_pro_card_subtitle),
                    style = MaterialTheme.typography.bodySmall,
                    color = GrindlyTheme.colors.textSecondary
                )
            }
            if (isTestMode) {
                Box(
                    modifier = Modifier
                        .clip(GrindlyShapes.Badge)
                        .background(GrindlyTheme.colors.surfaceCard)
                        .border(1.dp, GrindlyTheme.colors.borderSubtle, GrindlyShapes.Badge)
                        .padding(horizontal = 6.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = stringResource(R.string.shop_pro_test_badge),
                        style = MaterialTheme.typography.labelSmall,
                        color = GrindlyTheme.colors.textMuted
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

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

        Spacer(modifier = Modifier.height(16.dp))

        if (isPro) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(GrindlyShapes.Control)
                    .background(GrindlyTheme.colors.xpTrack)
                    .border(1.dp, GrindlyTheme.colors.xpBar.copy(alpha = 0.6f), GrindlyShapes.Control)
                    .padding(12.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stringResource(R.string.shop_pro_active_banner),
                    style = MaterialTheme.typography.labelLarge,
                    color = GrindlyTheme.colors.xpBar
                )
            }
            if (isTestMode) {
                Spacer(modifier = Modifier.height(6.dp))
                TextButton(
                    onClick = onCancelTest,
                    enabled = !isBusy,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                ) {
                    Text(
                        text = stringResource(R.string.shop_pro_test_switch_free),
                        color = GrindlyTheme.colors.textSecondary,
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ProPlanSelectorTile(
                    title = stringResource(R.string.shop_pro_monthly_title),
                    price = stringResource(R.string.shop_pro_monthly_price),
                    badge = null,
                    selected = selectedPlan == ProPlanOption.MONTHLY,
                    onClick = { onSelectPlan(ProPlanOption.MONTHLY) },
                    modifier = Modifier.weight(1f)
                )
                ProPlanSelectorTile(
                    title = stringResource(R.string.shop_pro_yearly_title),
                    price = stringResource(R.string.shop_pro_yearly_price),
                    badge = stringResource(R.string.shop_pro_save_badge),
                    selected = selectedPlan == ProPlanOption.YEARLY,
                    onClick = { onSelectPlan(ProPlanOption.YEARLY) },
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(modifier = Modifier.height(14.dp))
            if (isBusy) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        strokeWidth = 2.5.dp,
                        color = GrindlyTheme.colors.primaryAccent
                    )
                }
            } else {
                GrindlyPrimaryButton(
                    text = stringResource(R.string.shop_pro_subscribe_cta),
                    onClick = onSubscribe,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            TextButton(
                onClick = onRestore,
                enabled = !isBusy,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            ) {
                Text(
                    text = stringResource(R.string.shop_pro_restore_cta),
                    color = GrindlyTheme.colors.textSecondary,
                    style = MaterialTheme.typography.labelMedium
                )
            }
        }
    }
}

@Composable
private fun ProPlanSelectorTile(
    title: String,
    price: String,
    badge: String?,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(GrindlyShapes.Control)
            .background(if (selected) GrindlyTheme.colors.primaryContainer else GrindlyTheme.colors.surfaceCard)
            .border(
                width = if (selected) 1.5.dp else 1.dp,
                color = if (selected) GrindlyTheme.colors.primaryAccent else GrindlyTheme.colors.borderSubtle,
                shape = GrindlyShapes.Control
            )
            .clickable(onClick = onClick)
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                color = GrindlyTheme.colors.textSecondary
            )
            if (badge != null) {
                Box(
                    modifier = Modifier
                        .clip(GrindlyShapes.Badge)
                        .background(GrindlyTheme.colors.goldContainer)
                        .padding(horizontal = 5.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = badge,
                        style = MaterialTheme.typography.labelSmall,
                        color = GrindlyTheme.colors.goldAccent
                    )
                }
            }
        }
        Text(
            text = price,
            style = GrindlyTextStyles.counterLarge,
            color = GrindlyTheme.colors.textPrimary
        )
    }
}

private fun resolveShopItemNameNonComposable(
    context: android.content.Context,
    itemId: String,
    fallback: String
): String = when (itemId) {
    DefaultShopCatalog.ITEM_POTION_HP -> context.getString(R.string.shop_item_potion_hp_name)
    DefaultShopCatalog.ITEM_STREAK_SHIELD -> context.getString(R.string.shop_item_streak_shield_name)
    DefaultShopCatalog.ITEM_TITLE_SHADOW_MONK -> context.getString(R.string.title_shadow_monk)
    DefaultShopCatalog.ITEM_TITLE_IRON_WILL -> context.getString(R.string.title_iron_will)
    DefaultShopCatalog.ITEM_TITLE_CODE_MAGE -> context.getString(R.string.title_code_mage)
    DefaultShopCatalog.ITEM_TITLE_OBSIDIAN_LORD -> context.getString(R.string.title_obsidian_lord)
    DefaultShopCatalog.ITEM_FRAME_EMERALD -> context.getString(R.string.frame_emerald)
    DefaultShopCatalog.ITEM_FRAME_GILDED -> context.getString(R.string.frame_gilded)
    DefaultShopCatalog.ITEM_FRAME_MYSTIC_PULSE -> context.getString(R.string.frame_mystic_pulse)
    DefaultShopCatalog.ITEM_FRAME_OBSIDIAN_CROWN -> context.getString(R.string.frame_obsidian_crown)
    else -> fallback
}
