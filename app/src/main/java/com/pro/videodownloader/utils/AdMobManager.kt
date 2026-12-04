package com.pro.videodownloader.utils

import android.app.Activity
import android.content.Context
import android.util.Log
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback

/**
 * ============================================================
 * AdMobManager — Interstitial & Rewarded Ad Manager
 * ============================================================
 *
 * Handles loading and showing Interstitial and Rewarded ads.
 * (Banner ads are handled directly in Compose UI via AndroidView).
 *
 * Usage:
 *   - Call `loadInterstitial(context)` early (e.g. on Home Screen)
 *   - Call `showInterstitial(activity)` before transitions
 *   - Call `loadRewarded(context)` when user opens a reward feature
 *   - Call `showRewarded(activity) { rewardGranted -> ... }`
 */
object AdMobManager {

    private const val TAG = "AdMobManager"

    // ============================================================
    // INTERSTITIAL
    // ============================================================
    private var interstitialAd: InterstitialAd? = null
    private var isLoadingInterstitial = false

    fun loadInterstitial(context: Context) {
        if (interstitialAd != null || isLoadingInterstitial) return
        isLoadingInterstitial = true

        val adRequest = AdRequest.Builder().build()
        InterstitialAd.load(
            context,
            Constants.ADMOB_INTERSTITIAL_ID,
            adRequest,
            object : InterstitialAdLoadCallback() {
                override fun onAdLoaded(ad: InterstitialAd) {
                    isLoadingInterstitial = false
                    interstitialAd = ad
                    Log.d(TAG, "Interstitial loaded")
                    
                    ad.fullScreenContentCallback = object : FullScreenContentCallback() {
                        override fun onAdDismissedFullScreenContent() {
                            interstitialAd = null
                            Log.d(TAG, "Interstitial dismissed")
                        }
                        override fun onAdFailedToShowFullScreenContent(error: AdError) {
                            interstitialAd = null
                            Log.e(TAG, "Interstitial show failed: ${error.message}")
                        }
                    }
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    isLoadingInterstitial = false
                    interstitialAd = null
                    Log.e(TAG, "Interstitial load failed: ${error.message}")
                }
            }
        )
    }

    fun showInterstitial(activity: Activity, onDismiss: () -> Unit = {}) {
        val ad = interstitialAd
        if (ad != null) {
            ad.fullScreenContentCallback = object : FullScreenContentCallback() {
                override fun onAdDismissedFullScreenContent() {
                    interstitialAd = null
                    onDismiss()
                    // Pre-load next interstitial
                    loadInterstitial(activity)
                }
                override fun onAdFailedToShowFullScreenContent(error: AdError) {
                    interstitialAd = null
                    onDismiss()
                }
            }
            ad.show(activity)
        } else {
            // No ad ready; just proceed
            onDismiss()
        }
    }

    // ============================================================
    // REWARDED
    // ============================================================
    private var rewardedAd: RewardedAd? = null
    private var isLoadingRewarded = false

    fun loadRewarded(context: Context) {
        if (rewardedAd != null || isLoadingRewarded) return
        isLoadingRewarded = true

        val adRequest = AdRequest.Builder().build()
        RewardedAd.load(
            context,
            Constants.ADMOB_REWARDED_ID,
            adRequest,
            object : RewardedAdLoadCallback() {
                override fun onAdLoaded(ad: RewardedAd) {
                    isLoadingRewarded = false
                    rewardedAd = ad
                    Log.d(TAG, "Rewarded loaded")
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    isLoadingRewarded = false
                    rewardedAd = null
                    Log.e(TAG, "Rewarded load failed: ${error.message}")
                }
            }
        )
    }

    fun showRewarded(activity: Activity, onRewardEarned: () -> Unit, onDismiss: () -> Unit = {}) {
        val ad = rewardedAd
        if (ad != null) {
            var rewardEarned = false
            ad.fullScreenContentCallback = object : FullScreenContentCallback() {
                override fun onAdDismissedFullScreenContent() {
                    rewardedAd = null
                    onDismiss()
                    loadRewarded(activity)
                }
                override fun onAdFailedToShowFullScreenContent(error: AdError) {
                    rewardedAd = null
                    onDismiss()
                }
            }
            ad.show(activity) { rewardItem ->
                rewardEarned = true
                Log.d(TAG, "Reward earned: ${rewardItem.amount} ${rewardItem.type}")
                onRewardEarned()
            }
        } else {
            // Ad not ready — optionally grant reward anyway or show error
            onDismiss()
        }
    }
}
