package com.example.admob

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class AdMobConfig(
    val appId: String = "ca-app-pub-3940256099942544~3347511713",
    val bannerAdUnitId: String = "ca-app-pub-3940256099942544/6300978111",
    val interstitialAdUnitId: String = "ca-app-pub-3940256099942544/1033173712",
    val rewardedAdUnitId: String = "ca-app-pub-3940256099942544/5224354917",
    val isTestMode: Boolean = true,
    val isInitialized: Boolean = true
)

data class AdMobStats(
    val bannerImpressions: Int = 14,
    val interstitialImpressions: Int = 5,
    val rewardedImpressions: Int = 3,
    val totalRevenueEstimatedUsd: Double = 0.48,
    val lastAdEvent: String = "AdMob SDK Initialized in Test Mode"
)

class AdMobManager(private val context: Context) {

    private val _config = MutableStateFlow(AdMobConfig())
    val config: StateFlow<AdMobConfig> = _config.asStateFlow()

    private val _stats = MutableStateFlow(AdMobStats())
    val stats: StateFlow<AdMobStats> = _stats.asStateFlow()

    private val _isShowingInterstitial = MutableStateFlow(false)
    val isShowingInterstitial: StateFlow<Boolean> = _isShowingInterstitial.asStateFlow()

    private val _isShowingRewarded = MutableStateFlow(false)
    val isShowingRewarded: StateFlow<Boolean> = _isShowingRewarded.asStateFlow()

    private var onRewardedCompleted: (() -> Unit)? = null
    private var onInterstitialDismissed: (() -> Unit)? = null

    fun recordBannerImpression() {
        val current = _stats.value
        _stats.value = current.copy(
            bannerImpressions = current.bannerImpressions + 1,
            totalRevenueEstimatedUsd = current.totalRevenueEstimatedUsd + 0.002,
            lastAdEvent = "Banner Ad displayed on dashboard"
        )
    }

    fun showInterstitialAd(onDismiss: () -> Unit) {
        onInterstitialDismissed = onDismiss
        _isShowingInterstitial.value = true
        val current = _stats.value
        _stats.value = current.copy(
            interstitialImpressions = current.interstitialImpressions + 1,
            totalRevenueEstimatedUsd = current.totalRevenueEstimatedUsd + 0.025,
            lastAdEvent = "Interstitial Ad shown after video export"
        )
    }

    fun dismissInterstitial() {
        _isShowingInterstitial.value = false
        onInterstitialDismissed?.invoke()
        onInterstitialDismissed = null
    }

    fun showRewardedAd(onRewardEarned: () -> Unit) {
        onRewardedCompleted = onRewardEarned
        _isShowingRewarded.value = true
        val current = _stats.value
        _stats.value = current.copy(
            rewardedImpressions = current.rewardedImpressions + 1,
            totalRevenueEstimatedUsd = current.totalRevenueEstimatedUsd + 0.05,
            lastAdEvent = "Rewarded Video Ad triggered for Pro Unlock"
        )
    }

    fun completeRewardedAd() {
        _isShowingRewarded.value = false
        onRewardedCompleted?.invoke()
        onRewardedCompleted = null
    }

    fun dismissRewardedAdWithoutReward() {
        _isShowingRewarded.value = false
        onRewardedCompleted = null
    }

    fun toggleTestMode(enabled: Boolean) {
        _config.value = _config.value.copy(isTestMode = enabled)
    }

    fun updateCustomAdUnitIds(
        appId: String,
        bannerId: String,
        interstitialId: String,
        rewardedId: String
    ) {
        _config.value = _config.value.copy(
            appId = appId,
            bannerAdUnitId = bannerId,
            interstitialAdUnitId = interstitialId,
            rewardedAdUnitId = rewardedId
        )
    }
}
