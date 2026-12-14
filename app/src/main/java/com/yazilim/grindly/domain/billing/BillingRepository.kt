package com.yazilim.grindly.domain.billing

import kotlinx.coroutines.flow.Flow

/**
 * Abstraction layer for Grindly Pro subscriptions.
 * Currently backed by [com.yazilim.grindly.data.billing.FakeBillingRepository] for local testing.
 * Swap binding in RepositoryModule to a Google Play Billing / RevenueCat implementation for release.
 */
interface BillingRepository {
    val isTestMode: Boolean
    val isProEntitled: Flow<Boolean>
    val activeProductId: Flow<String?>
    val availablePlans: Flow<List<SubscriptionPlan>>

    suspend fun purchasePlan(productId: String): BillingResult
    suspend fun restorePurchases(): BillingResult
    suspend fun cancelTestSubscription(): BillingResult
}
