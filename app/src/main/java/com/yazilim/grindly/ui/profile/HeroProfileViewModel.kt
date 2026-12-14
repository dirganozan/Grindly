package com.yazilim.grindly.ui.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yazilim.grindly.data.local.entity.DailyActivityEntity
import com.yazilim.grindly.data.local.entity.ShopItemEntity
import com.yazilim.grindly.data.local.entity.UserProfileEntity
import com.yazilim.grindly.domain.engine.RpgEngine
import com.yazilim.grindly.domain.model.ItemType
import com.yazilim.grindly.domain.repository.AuthRepository
import com.yazilim.grindly.domain.repository.DeleteAccountResult
import com.yazilim.grindly.domain.repository.FocusRepository
import com.yazilim.grindly.domain.repository.ShopRepository
import com.yazilim.grindly.domain.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.Clock
import java.time.LocalDate
import javax.inject.Inject

data class HeatmapDay(
    val dateIso: String,
    val score: Int
)

data class PeriodStats(
    val questsCompleted: Int = 0,
    val focusMinutes: Int = 0,
    val xpEarned: Int = 0
)

data class HeroProfileUiState(
    val profile: UserProfileEntity? = null,
    val requiredXp: Int = 100,
    val isGuest: Boolean = true,
    val accountEmail: String? = null,
    val isCloudSyncAvailable: Boolean = false,
    val isSyncing: Boolean = false,
    val isDeletingAccount: Boolean = false,
    val heatmapDays: List<HeatmapDay> = emptyList(),
    val activeDaysLast30: Int = 0,
    val last7DaysStats: PeriodStats = PeriodStats(),
    val last30DaysStats: PeriodStats = PeriodStats(),
    val totalFocusMinutes: Int = 0,
    val unlockedTitleIds: List<String> = listOf(UserProfileEntity.DEFAULT_TITLE_ID),
    val unlockedFrameIds: List<String> = listOf(UserProfileEntity.DEFAULT_FRAME_ID)
)

sealed interface ProfileEvent {
    data object SyncSuccess : ProfileEvent
    data object SyncUnavailable : ProfileEvent
    data class SyncError(val message: String) : ProfileEvent
    data object RecentLoginRequiredForDelete : ProfileEvent
    data class DeleteError(val message: String) : ProfileEvent
    data object SignedOut : ProfileEvent
}

@HiltViewModel
class HeroProfileViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val userRepository: UserRepository,
    focusRepository: FocusRepository,
    shopRepository: ShopRepository,
    private val rpgEngine: RpgEngine,
    private val clock: Clock
) : ViewModel() {

    private val isSyncing = MutableStateFlow(false)
    private val isDeletingAccount = MutableStateFlow(false)
    private val _events = Channel<ProfileEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    val uiState: StateFlow<HeroProfileUiState> = combine(
        userRepository.observeActiveProfile(),
        userRepository.observeRecentActivities(days = 30),
        shopRepository.observeShopItems(),
        authRepository.observeCurrentUser(),
        combine(
            focusRepository.observeTotalFocusMinutes(),
            isSyncing,
            isDeletingAccount
        ) { mins, sync, deleting -> Triple(mins, sync, deleting) }
    ) { profile, activities, shopItems, authUser, focusAndSync ->
        val today = LocalDate.now(clock)
        val activityMap = activities.associateBy(DailyActivityEntity::dateIso)

        val heatmap = (29 downTo 0).map { daysAgo ->
            val iso = today.minusDays(daysAgo.toLong()).toString()
            val entry = activityMap[iso]
            val score = (entry?.questsCompleted ?: 0) + ((entry?.focusMinutes ?: 0) / 25)
            HeatmapDay(dateIso = iso, score = score)
        }

        val last7Cutoff = today.minusDays(6).toString()
        val last7Entries = activities.filter { it.dateIso >= last7Cutoff }

        val unlockedTitles = buildList {
            add(UserProfileEntity.DEFAULT_TITLE_ID)
            shopItems
                .filter { it.type == ItemType.TITLE && it.isPurchased }
                .forEach { add(it.id) }
        }
        val unlockedFrames = buildList {
            add(UserProfileEntity.DEFAULT_FRAME_ID)
            shopItems
                .filter { it.type == ItemType.AVATAR_FRAME && it.isPurchased }
                .forEach { add(it.id) }
        }

        HeroProfileUiState(
            profile = profile,
            requiredXp = rpgEngine.requiredXpForLevel(profile?.level ?: 1),
            isGuest = authUser?.isGuest ?: true,
            accountEmail = authUser?.email ?: profile?.email,
            isCloudSyncAvailable = userRepository.isCloudSyncAvailable,
            isSyncing = focusAndSync.second,
            isDeletingAccount = focusAndSync.third,
            heatmapDays = heatmap,
            activeDaysLast30 = heatmap.count { it.score > 0 },
            last7DaysStats = PeriodStats(
                questsCompleted = last7Entries.sumOf(DailyActivityEntity::questsCompleted),
                focusMinutes = last7Entries.sumOf(DailyActivityEntity::focusMinutes),
                xpEarned = last7Entries.sumOf(DailyActivityEntity::xpEarned)
            ),
            last30DaysStats = PeriodStats(
                questsCompleted = activities.sumOf(DailyActivityEntity::questsCompleted),
                focusMinutes = activities.sumOf(DailyActivityEntity::focusMinutes),
                xpEarned = activities.sumOf(DailyActivityEntity::xpEarned)
            ),
            totalFocusMinutes = focusAndSync.first,
            unlockedTitleIds = unlockedTitles,
            unlockedFrameIds = unlockedFrames
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = HeroProfileUiState()
    )

    fun equipTitle(titleId: String) {
        viewModelScope.launch {
            userRepository.equipTitle(titleId)
        }
    }

    fun equipFrame(frameId: String) {
        viewModelScope.launch {
            userRepository.equipAvatarFrame(frameId)
        }
    }

    fun triggerManualSync() {
        viewModelScope.launch {
            if (!userRepository.isCloudSyncAvailable) {
                _events.send(ProfileEvent.SyncUnavailable)
                return@launch
            }
            isSyncing.value = true
            val result = userRepository.syncWithCloud()
            isSyncing.value = false
            result.fold(
                onSuccess = { _events.send(ProfileEvent.SyncSuccess) },
                onFailure = { err ->
                    _events.send(ProfileEvent.SyncError(err.localizedMessage ?: "Sync failed."))
                }
            )
        }
    }

    fun signOut() {
        viewModelScope.launch {
            authRepository.signOut()
            _events.send(ProfileEvent.SignedOut)
        }
    }

    fun deleteAccountAndData() {
        if (isDeletingAccount.value) return
        viewModelScope.launch {
            isDeletingAccount.value = true
            val result = authRepository.deleteAccountAndData()
            isDeletingAccount.value = false
            when (result) {
                DeleteAccountResult.Deleted -> _events.send(ProfileEvent.SignedOut)
                DeleteAccountResult.RecentLoginRequired ->
                    _events.send(ProfileEvent.RecentLoginRequiredForDelete)

                is DeleteAccountResult.Error ->
                    _events.send(ProfileEvent.DeleteError(result.message))
            }
        }
    }
}
