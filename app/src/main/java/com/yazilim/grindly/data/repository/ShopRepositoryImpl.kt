package com.yazilim.grindly.data.repository

import androidx.room.withTransaction
import com.yazilim.grindly.data.local.ActiveSessionStore
import com.yazilim.grindly.data.local.DefaultShopCatalog
import com.yazilim.grindly.data.local.GrindlyDatabase
import com.yazilim.grindly.data.local.dao.ShopItemDao
import com.yazilim.grindly.data.local.dao.UserProfileDao
import com.yazilim.grindly.data.local.entity.ShopItemEntity
import com.yazilim.grindly.domain.engine.RpgEngine
import com.yazilim.grindly.domain.model.ItemType
import com.yazilim.grindly.domain.repository.PurchaseResult
import com.yazilim.grindly.domain.repository.ShopRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.onStart
import javax.inject.Inject
import javax.inject.Singleton

@OptIn(ExperimentalCoroutinesApi::class)
@Singleton
class ShopRepositoryImpl @Inject constructor(
    private val database: GrindlyDatabase,
    private val shopItemDao: ShopItemDao,
    private val userProfileDao: UserProfileDao,
    private val sessionStore: ActiveSessionStore,
    private val rpgEngine: RpgEngine
) : ShopRepository {

    override fun observeShopItems(): Flow<List<ShopItemEntity>> {
        val activeProfileFlow = sessionStore.activeUid.flatMapLatest { uid ->
            userProfileDao.observeProfile(uid)
        }
        return combine(
            shopItemDao.observeAll().onStart { ensureCatalogSeeded() },
            activeProfileFlow
        ) { catalogItems, profile ->
            val unlocked = profile?.unlockedItemIdSet().orEmpty()
            catalogItems.map { item ->
                val isConsumable = item.type == ItemType.POTION_HP || item.type == ItemType.STREAK_SHIELD
                item.copy(isPurchased = !isConsumable && item.id in unlocked)
            }
        }
    }

    override suspend fun ensureCatalogSeeded() {
        shopItemDao.insertAllIgnore(DefaultShopCatalog.defaultItems)
    }

    override suspend fun purchaseItem(itemId: String): PurchaseResult {
        val uid = sessionStore.getActiveUidSnapshot()
        ensureCatalogSeeded()

        return database.withTransaction {
            val item = shopItemDao.getById(itemId) ?: return@withTransaction PurchaseResult.ItemNotFound
            val profile = userProfileDao.getProfile(uid) ?: return@withTransaction PurchaseResult.ItemNotFound

            if (item.isProOnly && !profile.isPro) {
                return@withTransaction PurchaseResult.ProRequired
            }

            val isConsumable = item.type == ItemType.POTION_HP || item.type == ItemType.STREAK_SHIELD
            val alreadyOwned = item.id in profile.unlockedItemIdSet()
            if (!isConsumable && alreadyOwned) {
                return@withTransaction PurchaseResult.AlreadyPurchased
            }

            if (item.type == ItemType.POTION_HP && profile.currentHp >= profile.maxHp) {
                return@withTransaction PurchaseResult.FullHp
            }

            if (profile.gold < item.costGold) {
                return@withTransaction PurchaseResult.InsufficientGold
            }

            var updatedProfile = profile.copy(gold = profile.gold - item.costGold)

            when (item.type) {
                ItemType.POTION_HP -> {
                    updatedProfile = rpgEngine.applyHpPotion(updatedProfile)
                }

                ItemType.STREAK_SHIELD -> {
                    updatedProfile = updatedProfile.copy(
                        streakShieldCount = updatedProfile.streakShieldCount + 1
                    )
                }

                ItemType.TITLE -> {
                    updatedProfile = updatedProfile
                        .withUnlockedItem(item.id)
                        .copy(selectedTitle = item.id)
                }

                ItemType.AVATAR_FRAME -> {
                    updatedProfile = updatedProfile
                        .withUnlockedItem(item.id)
                        .copy(selectedFrameId = item.id)
                }
            }

            userProfileDao.upsert(updatedProfile)
            PurchaseResult.Success(item.copy(isPurchased = !isConsumable))
        }
    }
}
