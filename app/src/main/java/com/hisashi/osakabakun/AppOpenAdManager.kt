//package com.hisashi.osakabakun
//
//import android.app.Activity
//import android.app.Application
//import android.util.Log
//import com.google.android.gms.ads.AdError
//import com.google.android.gms.ads.AdRequest
//import com.google.android.gms.ads.FullScreenContentCallback
//import com.google.android.gms.ads.appopen.AppOpenAd
//import java.util.concurrent.TimeUnit
//
//object AppOpenAdManager {
//    private var ad: AppOpenAd? = null
//    private var lastShownAt: Long = 0L
//
//    private const val TEST_UNIT_ID = "ca-app-pub-3940256099942544/9257395921"
//    private val COOLDOWN_MS = TimeUnit.MINUTES.toMillis(15)
//
//    fun preload(app: Application) {
//        if (ad != null) return
//
//        AppOpenAd.load(
//            app,
//            TEST_UNIT_ID,
//            AdRequest.Builder().build(),
//            AppOpenAd.APP_OPEN_AD_ORIENTATION_PORTRAIT,
//            object : AppOpenAd.AppOpenAdLoadCallback() {
//                override fun onAdLoaded(loaded: AppOpenAd) {
//                    ad = loaded
//                    Log.d("AppOpen", "loaded")
//                }
//
//                override fun onAdFailedToLoad(error: com.google.android.gms.ads.LoadAdError) {
//                    Log.w("AppOpen", "load failed: $error")
//                }
//            }
//        )
//    }
//
//    fun tryShow(activity: Activity) {
//        val now = System.currentTimeMillis()
//        if (ad == null || now - lastShownAt < COOLDOWN_MS) return
//
//        // 閉じた後の再ロードなどをコールバックで処理
//        ad?.fullScreenContentCallback = object : FullScreenContentCallback() {
//            override fun onAdDismissedFullScreenContent() {
//                ad = null
//                lastShownAt = System.currentTimeMillis()
//                preload(activity.application)
//            }
//
//            override fun onAdFailedToShowFullScreenContent(adError: AdError) {
//                ad = null
//                Log.w("AppOpen", "show failed: $adError")
//            }
//
//            override fun onAdShowedFullScreenContent() {
//                Log.d("AppOpen", "shown")
//            }
//        }
//
//        ad?.show(activity)
//    }
//}
