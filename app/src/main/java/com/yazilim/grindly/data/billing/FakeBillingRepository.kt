package com.yazilim.grindly.data.billing

import com.yazilim.grindly.BuildConfig
import com.yazilim.grindly.data.local.ActiveSessionStore
import com.yazilim.grindly.domain.billing.BillingPeriod
import com.yazilim.grindly.domain.billing.BillingRepository
import com.yazilim.grindly.domain.billing.BillingResult
import com.yazilim.grindly.domain.billing.GrindlyProducts
import com.yazilim.grindly.domain.billing.SubscriptionPlan
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Sandbox BillingRepository implementation wired to Google Play product IDs
 * (`grindly_pro_monthly`, `grindly_pro_yearly`).
 *
 * Security guard: sandbox purchases are strictly restricted to [BuildConfig.DEBUG]
 * so a release APK can never grant free Pro entitlements before Google Play Billing
 * or RevenueCat is bound in RepositoryModule.
 */
@Singleton
class FakeBillingRepository @Inject constructor(
    private val sessionStore: ActiveSessionStore
) : BillingRepository {

    override val isTestMode: Boolean = BuildConfig.DEBUG

    override val isProEntitled: Flow<Boolean> =
        if (BuildConfig.DEBUG) sessionStore.testProEntitled else flowOf(false)

    override val activeProductId: Flow<String?> =
        if (BuildConfig.DEBUG) sessionStore.testProProductId else flowOf(null)

    override val availablePlans: Flow<List<SubscriptionPlan>> = flowOf(
        listOf(
            SubscriptionPlan(
                productId = GrindlyProducts.PRO_MONTHLY,
                period = BillingPeriod.MONTHLY,
                isBestValue = false
            ),
            SubscriptionPlan(
                productId = GrindlyProducts.PRO_YEARLY,
                period = BillingPeriod.YEARLY,
                isBestValue = true
            )
        )
    )

    override suspend fun purchasePlan(productId: String): BillingResult {
        if (!BuildConfig.DEBUG) {
            return BillingResult.Error("Play Billing is not enabled for this release build.")
        }
        val validIds = setOf(GrindlyProducts.PRO_MONTHLY, GrindlyProducts.PRO_YEARLY)
        if (productId !in validIds) {
            return BillingResult.Error("Unknown product ID: $productId")
        }
        delay(350L)
        sessionStore.setTestProEntitlement(entitled = true, productId = productId)
        return BillingResult.Purchased(productId)
    }

    override suspend fun restorePurchases(): BillingResult {
        if (!BuildConfig.DEBUG) {
            return BillingResult.Error("Play Billing is not enabled for this release build.")
        }
        delay(250L)
        val active = sessionStore.testProEntitled.first()
        return BillingResult.Restored(isProActive = active)
    }

    override suspend fun cancelTestSubscription(): BillingResult {
        if (!BuildConfig.DEBUG) {
            return BillingResult.Error("Sandbox cancellation is only available in debug builds.")
        }
        sessionStore.setTestProEntitlement(entitled = false, productId = null)
        return BillingResult.Cancelled
    }
}
