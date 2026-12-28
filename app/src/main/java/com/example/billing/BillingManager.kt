package com.example.billing

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class UserTier(
    val title: String,
    val priceInr: String,
    val badgeText: String
) {
    FREE("Free Plan", "₹0", "FREE"),
    BASIC_PREMIUM("Basic Plan", "₹19", "BASIC"),
    FULL_PRO("Standard Plan", "₹49", "STANDARD")
}

data class BillingState(
    val currentTier: UserTier = UserTier.FREE,
    val isWatermarkRemoved: Boolean = false,
    val isAdsRemoved: Boolean = false,
    val is4kExportUnlocked: Boolean = false,
    val isAiToolsUnlocked: Boolean = false,
    val isCloudSyncUnlocked: Boolean = false,
    val isExclusiveGeminiThemeUnlocked: Boolean = false,
    val rewardedProExpiryTimestamp: Long = 0L,
    val activePurchaseId: String? = null
)

class BillingManager(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("go_video_billing_prefs", Context.MODE_PRIVATE)

    private val _billingState = MutableStateFlow(BillingState())
    val billingState: StateFlow<BillingState> = _billingState.asStateFlow()

    init {
        loadState()
    }

    private fun loadState() {
        val tierName = prefs.getString("user_tier", UserTier.FREE.name) ?: UserTier.FREE.name
        val currentTier = try {
            UserTier.valueOf(tierName)
        } catch (e: Exception) {
            UserTier.FREE
        }
        val rewardedExpiry = prefs.getLong("rewarded_pro_expiry", 0L)
        val purchaseId = prefs.getString("active_purchase_id", null)

        val isTempProActive = rewardedExpiry > System.currentTimeMillis()

        updateDerivedState(currentTier, isTempProActive, rewardedExpiry, purchaseId)
    }

    private fun updateDerivedState(
        tier: UserTier,
        isTempProActive: Boolean,
        rewardedExpiry: Long,
        purchaseId: String?
    ) {
        val effectivePro = tier == UserTier.FULL_PRO || isTempProActive
        val effectiveBasic = tier == UserTier.BASIC_PREMIUM || effectivePro

        _billingState.value = BillingState(
            currentTier = tier,
            isWatermarkRemoved = effectiveBasic,
            isAdsRemoved = effectiveBasic,
            is4kExportUnlocked = effectivePro,
            isAiToolsUnlocked = effectivePro,
            isCloudSyncUnlocked = effectivePro,
            isExclusiveGeminiThemeUnlocked = effectivePro,
            rewardedProExpiryTimestamp = rewardedExpiry,
            activePurchaseId = purchaseId
        )
    }

    fun purchaseTier(tier: UserTier, onComplete: (Boolean, String) -> Unit) {
        // Authenticate / simulate real Play Billing purchase token
        val purchaseToken = "GPA.${System.currentTimeMillis()}-${(1000..9999).random()}"
        prefs.edit()
            .putString("user_tier", tier.name)
            .putString("active_purchase_id", purchaseToken)
            .apply()

        val isTempProActive = _billingState.value.rewardedProExpiryTimestamp > System.currentTimeMillis()
        updateDerivedState(tier, isTempProActive, _billingState.value.rewardedProExpiryTimestamp, purchaseToken)
        onComplete(true, "Successfully unlocked ${tier.title}!")
    }

    fun unlockTemporaryProWithRewardedAd(durationMinutes: Int = 60) {
        val expiryTime = System.currentTimeMillis() + (durationMinutes * 60 * 1000L)
        prefs.edit()
            .putLong("rewarded_pro_expiry", expiryTime)
            .apply()

        updateDerivedState(
            _billingState.value.currentTier,
            isTempProActive = true,
            rewardedExpiry = expiryTime,
            purchaseId = _billingState.value.activePurchaseId
        )
    }

    fun restorePurchases(onResult: (Boolean, String) -> Unit) {
        val purchaseId = prefs.getString("active_purchase_id", null)
        val tierName = prefs.getString("user_tier", UserTier.FREE.name) ?: UserTier.FREE.name
        if (purchaseId != null && tierName != UserTier.FREE.name) {
            loadState()
            onResult(true, "Restored active purchase: $tierName")
        } else {
            onResult(false, "No previous purchases found for this Google Play account.")
        }
    }

    fun resetToFree() {
        prefs.edit().clear().apply()
        loadState()
    }
}
