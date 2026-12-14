package com.yazilim.grindly.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.yazilim.grindly.R
import com.yazilim.grindly.ui.focus.FocusArenaScreen
import com.yazilim.grindly.ui.focus.FocusArenaViewModel
import com.yazilim.grindly.ui.profile.HeroProfileScreen
import com.yazilim.grindly.ui.quests.QuestsScreen
import com.yazilim.grindly.ui.shop.ShopScreen
import com.yazilim.grindly.ui.theme.GrindlyTheme

@Composable
fun MainShellScreen(
    onOpenLinkAccount: () -> Unit,
    onSignedOut: () -> Unit
) {
    var selectedTab by rememberSaveable { mutableStateOf(BottomNavTab.QUESTS) }
    var isFocusLocked by remember { mutableStateOf(false) }
    var pendingTabSwitch by remember { mutableStateOf<BottomNavTab?>(null) }

    // Shared FocusArenaViewModel scoped to MainAppRoute so timer state persists cleanly
    // and Focus Lock confirmation can cleanly forfeit the session when leaving Tab 2.
    val focusViewModel: FocusArenaViewModel = hiltViewModel()

    Scaffold(
        containerColor = GrindlyTheme.colors.background,
        bottomBar = {
            Column {
                HorizontalDivider(color = GrindlyTheme.colors.borderSubtle, thickness = 1.dp)
                NavigationBar(
                    containerColor = GrindlyTheme.colors.surfaceCard,
                    tonalElevation = 0.dp
                ) {
                    BottomNavTab.entries.forEach { tab ->
                        val selected = selectedTab == tab
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                if (tab != selectedTab) {
                                    if (selectedTab == BottomNavTab.FOCUS && isFocusLocked) {
                                        pendingTabSwitch = tab
                                    } else {
                                        selectedTab = tab
                                    }
                                }
                            },
                            icon = {
                                Icon(
                                    imageVector = tab.icon,
                                    contentDescription = stringResource(tab.labelRes)
                                )
                            },
                            label = {
                                Text(
                                    text = stringResource(tab.labelRes),
                                    style = MaterialTheme.typography.labelSmall
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = GrindlyTheme.colors.primaryAccent,
                                selectedTextColor = GrindlyTheme.colors.primaryAccent,
                                unselectedIconColor = GrindlyTheme.colors.textSecondary,
                                unselectedTextColor = GrindlyTheme.colors.textSecondary,
                                indicatorColor = GrindlyTheme.colors.primaryContainer
                            )
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (selectedTab) {
                BottomNavTab.QUESTS -> QuestsScreen(
                    onOpenShopForPro = { selectedTab = BottomNavTab.SHOP }
                )

                BottomNavTab.FOCUS -> FocusArenaScreen(
                    onFocusLockActiveChanged = { active -> isFocusLocked = active },
                    viewModel = focusViewModel
                )

                BottomNavTab.PROFILE -> HeroProfileScreen(
                    onOpenLinkAccount = onOpenLinkAccount,
                    onOpenShopForPro = { selectedTab = BottomNavTab.SHOP },
                    onSignedOut = onSignedOut
                )

                BottomNavTab.SHOP -> ShopScreen()
            }
        }
    }

    // Focus Lock Guard when trying to navigate away from Focus Arena via bottom bar
    pendingTabSwitch?.let { destination ->
        val reward = focusViewModel.uiState.value.previewReward
        AlertDialog(
            onDismissRequest = { pendingTabSwitch = null },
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
                        reward.xp,
                        reward.gold,
                        reward.statPoints
                    ),
                    color = GrindlyTheme.colors.textSecondary
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        focusViewModel.confirmAbandonSession()
                        isFocusLocked = false
                        selectedTab = destination
                        pendingTabSwitch = null
                    }
                ) {
                    Text(
                        text = stringResource(R.string.focus_lock_forfeit),
                        color = GrindlyTheme.colors.hpBar
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingTabSwitch = null }) {
                    Text(
                        text = stringResource(R.string.focus_lock_stay),
                        color = GrindlyTheme.colors.primaryAccent
                    )
                }
            }
        )
    }
}
