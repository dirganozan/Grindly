package com.yazilim.grindly.domain.billing

import com.yazilim.grindly.data.local.entity.DailyActivityEntity
import com.yazilim.grindly.data.local.entity.UserProfileEntity
import com.yazilim.grindly.domain.repository.UserRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SubscriptionManagerTest {

    @Test
    fun `subscribe activates Pro on UserRepository and cancelTestSubscription reverts it`() = runTest {
        val fakeUserRepo = InMemoryUserRepository()
        val fakeBilling = InMemoryBillingRepository()
        val manager = SubscriptionManager(fakeBilling, fakeUserRepo)

        assertFalse(fakeUserRepo.proStatus)

        val purchase = manager.subscribe(GrindlyProducts.PRO_YEARLY)
        assertEquals(BillingResult.Purchased(GrindlyProducts.PRO_YEARLY), purchase)
        assertTrue(fakeUserRepo.proStatus)

        val cancelled = manager.cancelTestSubscription()
        assertEquals(BillingResult.Cancelled, cancelled)
        assertFalse(fakeUserRepo.proStatus)
    }

    @Test
    fun `subscribe rejects unknown SKU without enabling Pro`() = runTest {
        val fakeUserRepo = InMemoryUserRepository()
        val fakeBilling = InMemoryBillingRepository()
        val manager = SubscriptionManager(fakeBilling, fakeUserRepo)

        val result = manager.subscribe("unknown_sku")
        assertTrue(result is BillingResult.Error)
        assertFalse(fakeUserRepo.proStatus)
    }

    @Test
    fun `restorePurchases synchronizes active entitlement to UserRepository`() = runTest {
        val fakeUserRepo = InMemoryUserRepository()
        val fakeBilling = InMemoryBillingRepository(initialPro = true)
        val manager = SubscriptionManager(fakeBilling, fakeUserRepo)

        assertFalse(fakeUserRepo.proStatus)
        val result = manager.restorePurchases()
        assertEquals(BillingResult.Restored(isProActive = true), result)
        assertTrue(fakeUserRepo.proStatus)
    }

    private class InMemoryBillingRepository(initialPro: Boolean = false) : BillingRepository {
        private val entitled = MutableStateFlow(initialPro)
        private val product = MutableStateFlow<String?>(if (initialPro) GrindlyProducts.PRO_MONTHLY else null)

        override val isTestMode: Boolean = true
        override val isProEntitled: Flow<Boolean> = entitled
        override val activeProductId: Flow<String?> = product
        override val availablePlans: Flow<List<SubscriptionPlan>> = flowOf(
            listOf(
                SubscriptionPlan(GrindlyProducts.PRO_MONTHLY, BillingPeriod.MONTHLY),
                SubscriptionPlan(GrindlyProducts.PRO_YEARLY, BillingPeriod.YEARLY, isBestValue = true)
            )
        )

        override suspend fun purchasePlan(productId: String): BillingResult {
            if (productId != GrindlyProducts.PRO_MONTHLY && productId != GrindlyProducts.PRO_YEARLY) {
                return BillingResult.Error("Invalid SKU")
            }
            entitled.value = true
            product.value = productId
            return BillingResult.Purchased(productId)
        }

        override suspend fun restorePurchases(): BillingResult =
            BillingResult.Restored(entitled.value)

        override suspend fun cancelTestSubscription(): BillingResult {
            entitled.value = false
            product.value = null
            return BillingResult.Cancelled
        }
    }

    private class InMemoryUserRepository : UserRepository {
        var proStatus: Boolean = false
        override val activeUid: Flow<String> = flowOf(UserProfileEntity.LOCAL_GUEST_UID)
        override val isCloudSyncAvailable: Boolean = false
        override fun observeActiveProfile(): Flow<UserProfileEntity?> = flowOf(null)
        override fun observeRecentActivities(days: Int): Flow<List<DailyActivityEntity>> = flowOf(emptyList())
        override suspend fun getActiveProfile(): UserProfileEntity? = null
        override suspend fun createOrUpdateHero(
            uid: String,
            heroName: String,
            avatarId: Int,
            focusGoal: String,
            email: String?
        ): UserProfileEntity = UserProfileEntity(uid = uid, heroName = heroName)

        override suspend fun equipTitle(titleId: String) = Unit
        override suspend fun equipAvatarFrame(frameId: String) = Unit
        override suspend fun setProStatus(isPro: Boolean) {
            proStatus = isPro
        }

        override suspend fun migrateGuestToAccount(newUid: String, email: String?) = Unit
        override suspend fun syncWithCloud(): Result<Long> = Result.success(0L)
        override suspend fun restoreFromCloud(uid: String): Result<Boolean> = Result.success(false)
        override suspend fun purgeUserData(uid: String, deleteCloudData: Boolean): Result<Unit> = Result.success(Unit)
    }
}
