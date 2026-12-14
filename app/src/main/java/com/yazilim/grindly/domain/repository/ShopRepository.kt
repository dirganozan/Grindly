package com.yazilim.grindly.domain.repository

import com.yazilim.grindly.data.local.entity.ShopItemEntity
import kotlinx.coroutines.flow.Flow

sealed interface PurchaseResult {
    data class Success(val item: ShopItemEntity) : PurchaseResult
    data object InsufficientGold : PurchaseResult
    data object ProRequired : PurchaseResult
    data object AlreadyPurchased : PurchaseResult
    data object FullHp : PurchaseResult
    data object ItemNotFound : PurchaseResult
}

interface ShopRepository {
    fun observeShopItems(): Flow<List<ShopItemEntity>>
    suspend fun ensureCatalogSeeded()
    suspend fun purchaseItem(itemId: String): PurchaseResult
}
