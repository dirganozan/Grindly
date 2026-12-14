package com.yazilim.grindly.domain.billing

import com.yazilim.grindly.domain.repository.UserRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * High-level coordinator keeping billing entitlements strictly synchronized
 * with the local Room [com.yazilim.grindly.data.local.entity.UserProfileEntity.isPro] flag.
 */
@Singleton
class SubscriptionManager @Inject constructor(
    private val billingRepository: BillingRepository,
    private val userRepository: UserRepository
) {
    val isTestMode: Boolean get() = billingRepository.isTestMode
    val isProEntitled: Flow<Boolean> get() = billingRepository.isProEntitled
    val activeProductId: Flow<String?> get() = billingRepository.activeProductId
    val availablePlans: Flow<List<SubscriptionPlan>> get() = billingRepository.availablePlans

    suspend fun subscribe(productId: String): BillingResult {
        val result = billingRepository.purchasePlan(productId)
        if (result is BillingResult.Purchased) {
            userRepository.setProStatus(true)
        }
        return result
    }

    suspend fun restorePurchases(): BillingResult {
        val result = billingRepository.restorePurchases()
        if (result is BillingResult.Restored) {
            userRepository.setProStatus(result.isProActive)
        }
        return result
    }

    suspend fun cancelTestSubscription(): BillingResult {
        val result = billingRepository.cancelTestSubscription()
        if (result is BillingResult.Cancelled) {
            userRepository.setProStatus(false)
        }
        return result
    }
}
