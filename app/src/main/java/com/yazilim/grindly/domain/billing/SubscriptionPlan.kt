package com.yazilim.grindly.domain.billing

object GrindlyProducts {
    const val PRO_MONTHLY = "grindly_pro_monthly"
    const val PRO_YEARLY = "grindly_pro_yearly"
}

enum class BillingPeriod {
    MONTHLY,
    YEARLY
}

data class SubscriptionPlan(
    val productId: String,
    val period: BillingPeriod,
    val isBestValue: Boolean = false
)

sealed interface BillingResult {
    data class Purchased(val productId: String) : BillingResult
    data class Restored(val isProActive: Boolean) : BillingResult
    data object Cancelled : BillingResult
    data class Error(val message: String) : BillingResult
}
