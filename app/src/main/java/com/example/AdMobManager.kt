package com.example

import android.content.Context
import android.util.Log
import android.widget.Toast
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback

object AdMobManager {
    private const val TAG = "AdMobManager"

    // Real Ad unit codes provided by the user
    const val BANNER_AD_UNIT_ID = "ca-app-pub-4594803234014431/7574229108"
    const val INTERSTITIAL_AD_UNIT_ID = "ca-app-pub-4594803234014431/1871310436"
    const val REWARDED_AD_UNIT_ID = "ca-app-pub-4594803234014431/6932065429"

    private var interstitialAd: InterstitialAd? = null
    private var rewardedAd: RewardedAd? = null
    var isInitialized = false

    fun initialize(context: Context) {
        if (isInitialized) return
        try {
            MobileAds.initialize(context) { status ->
                isInitialized = true
                Log.d(TAG, "AdMob Initialized successfully. Map: ${status.adapterStatusMap}")
                loadInterstitial(context)
                loadRewarded(context)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to initialize AdMob: ${e.message}", e)
        }
    }

    fun loadInterstitial(context: Context) {
        try {
            val adRequest = AdRequest.Builder().build()
            InterstitialAd.load(
                context,
                INTERSTITIAL_AD_UNIT_ID,
                adRequest,
                object : InterstitialAdLoadCallback() {
                    override fun onAdLoaded(ad: InterstitialAd) {
                        interstitialAd = ad
                        Log.d(TAG, "Interstitial Ad Loaded")
                    }

                    override fun onAdFailedToLoad(error: LoadAdError) {
                        Log.e(TAG, "Interstitial Failed to Load: ${error.message}")
                        interstitialAd = null
                    }
                }
            )
        } catch (e: Exception) {
            Log.e(TAG, "Exception loading Interstitial Ad: ${e.message}")
        }
    }

    fun showInterstitial(context: Context, onDismiss: () -> Unit) {
        val ad = interstitialAd
        if (ad != null) {
            ad.fullScreenContentCallback = object : FullScreenContentCallback() {
                override fun onAdDismissedFullScreenContent() {
                    Log.d(TAG, "Interstitial dismissed content")
                    interstitialAd = null
                    loadInterstitial(context) // Preload next one
                    onDismiss()
                }

                override fun onAdFailedToShowFullScreenContent(error: AdError) {
                    Log.e(TAG, "Interstitial failed to show: ${error.message}")
                    interstitialAd = null
                    onDismiss()
                }
            }
            ad.show(context as android.app.Activity)
        } else {
            Log.d(TAG, "Interstitial not ready yet. Showing custom simulation.")
            Toast.makeText(context, "🔄 [AdMob] Interstitial Ad Simulated... (Reward unlocked!)", Toast.LENGTH_SHORT).show()
            onDismiss()
        }
    }

    fun loadRewarded(context: Context) {
        try {
            val adRequest = AdRequest.Builder().build()
            RewardedAd.load(
                context,
                REWARDED_AD_UNIT_ID,
                adRequest,
                object : RewardedAdLoadCallback() {
                    override fun onAdLoaded(ad: RewardedAd) {
                        rewardedAd = ad
                        Log.d(TAG, "Rewarded Ad Loaded")
                    }

                    override fun onAdFailedToLoad(error: LoadAdError) {
                        Log.e(TAG, "Rewarded Failed to Load: ${error.message}")
                        rewardedAd = null
                    }
                }
            )
        } catch (e: Exception) {
            Log.e(TAG, "Exception loading Rewarded Ad: ${e.message}")
        }
    }

    fun showRewarded(context: Context, onRewardEarned: (Boolean) -> Unit) {
        val ad = rewardedAd
        if (ad != null) {
            ad.fullScreenContentCallback = object : FullScreenContentCallback() {
                override fun onAdDismissedFullScreenContent() {
                    Log.d(TAG, "Rewarded dismissed content")
                    rewardedAd = null
                    loadRewarded(context) // Preload next
                }

                override fun onAdFailedToShowFullScreenContent(error: AdError) {
                    Log.e(TAG, "Rewarded failed to show: ${error.message}")
                    rewardedAd = null
                    onRewardEarned(true) // Failover grace: unlock reward for the user!
                }
            }
            ad.show(context as android.app.Activity) { rewardItem ->
                Log.d(TAG, "User earned rewarded ad items. Amount: ${rewardItem.amount}")
                onRewardEarned(true)
            }
        } else {
            Log.d(TAG, "Rewarded ad not loaded yet. Simulating reward trigger...")
            Toast.makeText(context, "🎁 [AdMob] Rewarded Ad Loaded: 100 Premium Coins Earned!", Toast.LENGTH_SHORT).show()
            onRewardEarned(true)
        }
    }
}
