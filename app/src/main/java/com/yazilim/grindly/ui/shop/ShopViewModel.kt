package com.yazilim.grindly.ui.shop

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yazilim.grindly.data.local.entity.ShopItemEntity
import com.yazilim.grindly.data.local.entity.UserProfileEntity
import com.yazilim.grindly.domain.billing.BillingResult
import com.yazilim.grindly.domain.billing.GrindlyProducts
import com.yazilim.grindly.domain.billing.SubscriptionManager
import com.yazilim.grindly.domain.model.ItemType
import com.yazilim.grindly.domain.repository.PurchaseResult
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
import javax.inject.Inject

enum class ProPlanOption(val productId: String) {
    MONTHLY(GrindlyProducts.PRO_MONTHLY),
    YEARLY(GrindlyProducts.PRO_YEARLY)
}

data class ShopUiState(
    val profile: UserProfileEntity? = null,
    val consumables: List<ShopItemEntity> = emptyList(),
    val titles: List<ShopItemEntity> = emptyList(),
    val frames: List<ShopItemEntity> = emptyList(),
    val selectedProPlan: ProPlanOption = ProPlanOption.YEARLY,
    val isBillingBusy: Boolean = false,
    val isBillingTestMode: Boolean = true
)

sealed interface ShopToastEvent {
    data class Purchased(val itemId: String, val fallbackName: String) : ShopToastEvent
    data class Equipped(val itemId: String, val fallbackName: String) : ShopToastEvent
    data object InsufficientGold : ShopToastEvent
    data object FullHp : ShopToastEvent
    data object AlreadyOwned : ShopToastEvent
    data object ProRequired : ShopToastEvent
    data object ProActivated : ShopToastEvent
    data object ProRestored : ShopToastEvent
    data object ProRestoreEmpty : ShopToastEvent
    data object ProDeactivatedTest : ShopToastEvent
    data class BillingError(val message: String) : ShopToastEvent
}

@HiltViewModel
class ShopViewModel @Inject constructor(
    private val userRepository: UserRepository,
    private val shopRepository: ShopRepository,
    private val subscriptionManager: SubscriptionManager
) : ViewModel() {

    private val selectedPlan = MutableStateFlow(ProPlanOption.YEARLY)
    private val isBillingBusy = MutableStateFlow(false)
    private val _events = Channel<ShopToastEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    val uiState: StateFlow<ShopUiState> = combine(
        userRepository.observeActiveProfile(),
        shopRepository.observeShopItems(),
        selectedPlan,
        isBillingBusy
    ) { profile, items, plan, busy ->
        ShopUiState(
            profile = profile,
            consumables = items.filter {
                it.type == ItemType.POTION_HP || it.type == ItemType.STREAK_SHIELD
            },
            titles = items.filter { it.type == ItemType.TITLE },
            frames = items.filter { it.type == ItemType.AVATAR_FRAME },
            selectedProPlan = plan,
            isBillingBusy = busy,
            isBillingTestMode = subscriptionManager.isTestMode
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ShopUiState()
    )

    fun selectProPlan(plan: ProPlanOption) {
        selectedPlan.value = plan
    }

    fun onItemAction(item: ShopItemEntity) {
        viewModelScope.launch {
            val isCosmetic = item.type == ItemType.TITLE || item.type == ItemType.AVATAR_FRAME
            if (isCosmetic && item.isPurchased) {
                when (item.type) {
                    ItemType.TITLE -> userRepository.equipTitle(item.id)
                    ItemType.AVATAR_FRAME -> userRepository.equipAvatarFrame(item.id)
                    else -> Unit
                }
                _events.send(ShopToastEvent.Equipped(item.id, item.name))
                return@launch
            }

            when (shopRepository.purchaseItem(item.id)) {
                is PurchaseResult.Success -> _events.send(ShopToastEvent.Purchased(item.id, item.name))
                PurchaseResult.InsufficientGold -> _events.send(ShopToastEvent.InsufficientGold)
                PurchaseResult.FullHp -> _events.send(ShopToastEvent.FullHp)
                PurchaseResult.AlreadyPurchased -> _events.send(ShopToastEvent.AlreadyOwned)
                PurchaseResult.ProRequired -> _events.send(ShopToastEvent.ProRequired)
                PurchaseResult.ItemNotFound -> Unit
            }
        }
    }

    fun onSubscribeClicked() {
        if (isBillingBusy.value) return
        viewModelScope.launch {
            isBillingBusy.value = true
            val result = subscriptionManager.subscribe(selectedPlan.value.productId)
            isBillingBusy.value = false
            when (result) {
                is BillingResult.Purchased -> _events.send(ShopToastEvent.ProActivated)
                is BillingResult.Error -> _events.send(ShopToastEvent.BillingError(result.message))
                else -> Unit
            }
        }
    }

    fun onRestorePurchasesClicked() {
        if (isBillingBusy.value) return
        viewModelScope.launch {
            isBillingBusy.value = true
            val result = subscriptionManager.restorePurchases()
            isBillingBusy.value = false
            when (result) {
                is BillingResult.Restored -> {
                    if (result.isProActive) {
                        _events.send(ShopToastEvent.ProRestored)
                    } else {
                        _events.send(ShopToastEvent.ProRestoreEmpty)
                    }
                }

                is BillingResult.Error -> _events.send(ShopToastEvent.BillingError(result.message))
                else -> Unit
            }
        }
    }

    fun onCancelTestProClicked() {
        if (isBillingBusy.value) return
        viewModelScope.launch {
            isBillingBusy.value = true
            subscriptionManager.cancelTestSubscription()
            isBillingBusy.value = false
            _events.send(ShopToastEvent.ProDeactivatedTest)
        }
    }
}
