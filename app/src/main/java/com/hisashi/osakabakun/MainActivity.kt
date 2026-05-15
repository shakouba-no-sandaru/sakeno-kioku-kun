// MainActivity.kt
// OsakabaApp() を呼ぶ

package com.hisashi.osakabakun

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.hisashi.osakabakun.ui.OsakabaApp
import com.hisashi.osakabakun.ui.theme.OsakabaKunTheme
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import kotlinx.coroutines.delay
import androidx.compose.ui.draw.alpha
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.ui.res.painterResource
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen


class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)

        WindowCompat.setDecorFitsSystemWindows(window, false)

        val controller = WindowInsetsControllerCompat(window, window.decorView)
        controller.hide(
            WindowInsetsCompat.Type.systemBars()
        )
        controller.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE

        setContent {
            OsakabaKunTheme {
                SplashToMainApp()
            }
        }
    }

    override fun onResume() {
        super.onResume()
        // AppOpenAdManager.tryShow(this)
    }
}

@Composable
fun BannerAd() {
    val testBannerId = "ca-app-pub-3940256099942544/6300978111"
    AndroidView(
        modifier = Modifier
            .fillMaxWidth()
            .height(AdSize.BANNER.height.dp),
        factory = { ctx ->
            AdView(ctx).apply {
                setAdSize(AdSize.BANNER)
                adUnitId = testBannerId
                loadAd(AdRequest.Builder().build())
            }
        }
    )
}

@Composable
fun SplashToMainApp() {
    var showMain by remember { mutableStateOf(false) }

    if (showMain) {
        OsakabaApp()
    } else {
        SplashScreen(
            onFinished = {
                showMain = true
            }
        )
    }
}


@Composable
fun SplashScreen(onFinished: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFFFFFFF)),
        contentAlignment = Alignment.Center
    ) {
        FadeInOutLogo(
            onFinished = onFinished
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Image(
                    painter = painterResource(id = R.drawable.osakaba_logo),
                    contentDescription = "ロゴ",
                    modifier = Modifier.size(500.dp)
                )
            }
        }
    }
}

@Composable
fun FadeInOutLogo(
    durationIn: Int = 1000,
    durationOut: Int = 1000,
    delayMillis: Int = 2500,
    onFinished: () -> Unit,
    content: @Composable () -> Unit
) {
    var visible by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        visible = true           // フェードイン
        delay(delayMillis.toLong())       // 表示時間
        visible = false          // フェードアウト
        delay(durationOut.toLong())
        onFinished()             // 次画面へ
    }

    val alpha by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = tween(
            durationMillis = if (visible) durationIn else durationOut
        ),
        label = "fadeInOut"
    )

    Box(
        modifier = Modifier.alpha(alpha),
        contentAlignment = Alignment.Center
    ) {
        content()
    }
}