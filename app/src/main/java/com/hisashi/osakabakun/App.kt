package com.hisashi.osakabakun

import android.app.Application
import com.google.android.gms.ads.MobileAds

class App : Application() {
    override fun onCreate() {
        super.onCreate()
        // ここは初期化だけ。広告リクエストはまだ行わない
        MobileAds.initialize(this)
    }
}
