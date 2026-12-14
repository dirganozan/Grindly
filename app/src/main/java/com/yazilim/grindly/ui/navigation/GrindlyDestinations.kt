package com.yazilim.grindly.ui.navigation

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Checklist
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.ui.graphics.vector.ImageVector
import com.yazilim.grindly.R
import kotlinx.serialization.Serializable

@Serializable
data object SplashRoute

@Serializable
data class AuthRoute(val isLinkingGuest: Boolean = false)

@Serializable
data object HeroCreationRoute

@Serializable
data object MainAppRoute

enum class BottomNavTab(
    @param:StringRes val labelRes: Int,
    val icon: ImageVector
) {
    QUESTS(R.string.nav_quests, Icons.Rounded.Checklist),
    FOCUS(R.string.nav_focus, Icons.Rounded.Timer),
    PROFILE(R.string.nav_profile, Icons.Rounded.Person),
    SHOP(R.string.nav_shop, Icons.Rounded.Storefront)
}
