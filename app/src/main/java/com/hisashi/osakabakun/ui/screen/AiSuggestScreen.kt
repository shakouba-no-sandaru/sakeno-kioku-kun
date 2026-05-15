// AiSuggestScreen.kt
// AI提案画面

package com.hisashi.osakabakun.ui.screen

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.hisashi.osakabakun.ui.common.AdBanner
import kotlinx.coroutines.delay
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.clickable
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import android.app.Activity
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material3.AlertDialog
import androidx.compose.foundation.layout.Row

// 本番
//private const val TEST_BANNER_AD_UNIT_ID = "ca-app-pub-6635018536050983/4831342232"

// テスト
private const val TEST_BANNER_AD_UNIT_ID = "ca-app-pub-3940256099942544/9214589741"

@Composable
fun AiSuggestScreen(
    showAbout: Boolean,
    onShowAboutChange: (Boolean) -> Unit
) {
    val context = LocalContext.current

    var showPopup by remember { mutableStateOf(false) }
    var popupMessage by remember { mutableStateOf("") }
    var showPrivacyPolicy by remember { mutableStateOf(false) }
    var popupId by remember { mutableStateOf(0) }
    val activity = LocalContext.current as? Activity
    var showExitDialog by remember { mutableStateOf(false) }

    LaunchedEffect(popupId) {
        if (showPopup) {
            delay(5000)
            showPopup = false
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFFAF6F0))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    top = 48.dp,
                    start = 16.dp,
                    end = 16.dp,
                    bottom = 16.dp
                )
        ) {
            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "案内所",
                style = MaterialTheme.typography.headlineLarge,
                color = Color(0xFF000000),
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(8.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(Color(0xFFCCCCCC))
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "AIへの相談や、開発者へのお問い合わせができます",
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFF444444),
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(24.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.Top
            ) {

                Button(
                    onClick = {
                        popupMessage = "AI機能は現在準備中です"
                        showPopup = true
                        popupId++
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(150.dp),
                    shape = RoundedCornerShape(3.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFE57373),
                        contentColor = Color.White
                    )
                ) {
                    Text(
                        text = "AIに尋ねてみる（準備中）",
                        style = MaterialTheme.typography.titleMedium
                    )
                }

                Spacer(modifier = Modifier.height(18.dp))

                Button(
                    onClick = {
                        popupMessage = "開発者へのお問い合わせは現在準備中です"
                        showPopup = true
                        popupId++
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(150.dp),
                    shape = RoundedCornerShape(3.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF64B5F6),
                        contentColor = Color.White
                    )
                ) {
                    Text(
                        text = "開発者に尋ねてみる（準備中）",
                        style = MaterialTheme.typography.titleMedium
                    )
                }

                Spacer(modifier = Modifier.height(18.dp))

                Button(
                    onClick = {
                        onShowAboutChange(!showAbout)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(64.dp),
                    shape = RoundedCornerShape(3.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF888888),
                        contentColor = Color.White
                    )
                ) {
                    Text(
                        text = "このアプリについて",
                        style = MaterialTheme.typography.titleMedium
                    )
                }

                Spacer(modifier = Modifier.height(18.dp))

                Button(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(64.dp),
                    shape = RoundedCornerShape(3.dp),
                    contentPadding = PaddingValues(
                        horizontal = 16.dp,
                        vertical = 6.dp
                    ),
                    onClick = {
                        showExitDialog = true
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF8B0000),
                        contentColor = Color.White
                    )
                ) {
                    Text(
                        text = "アプリを終了",
                        style = MaterialTheme.typography.titleMedium
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))


            }
        }
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(50.dp),
            contentAlignment = Alignment.Center
        ) {
            AdBanner(
                adUnitId = TEST_BANNER_AD_UNIT_ID
            )
        }
        AnimatedVisibility(
            visible = showPopup,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 24.dp, vertical = 320.dp),
                contentAlignment = Alignment.BottomCenter
            ) {
                Card(
                    shape = RoundedCornerShape(3.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xCC333333)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(90.dp)
                ) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = popupMessage,
                            color = Color.White,
                            style = MaterialTheme.typography.bodyMedium,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
        if (showExitDialog) {

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0x99000000))
                    .clickable(
                        enabled = true,
                        indication = null,
                        interactionSource = remember {
                            androidx.compose.foundation.interaction.MutableInteractionSource()
                        }
                    ) {}
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(3.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color.White
                    )
                ) {

                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {

                        Text(
                            text = "アプリを終了しますか？",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color(0xFF222222)
                        )

                        Spacer(modifier = Modifier.height(24.dp))

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {

                            Button(
                                modifier = Modifier.weight(1f),
                                onClick = {
                                    showExitDialog = false
                                },
                                shape = RoundedCornerShape(3.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFF777777),
                                    contentColor = Color.White
                                )
                            ) {
                                Text("終了しない")
                            }

                            Button(
                                modifier = Modifier.weight(1f),
                                onClick = {
                                    showExitDialog = false
                                    activity?.finish()
                                },
                                shape = RoundedCornerShape(3.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFFB00020),
                                    contentColor = Color.White
                                )
                            ) {
                                Text("終了する")
                            }
                        }
                    }
                }
            }
        }
        if (showAbout) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(700.dp)
                    .background(Color(0x99000000))
                    .clickable(
                        enabled = true,
                        indication = null,
                        interactionSource = remember {
                            androidx.compose.foundation.interaction.MutableInteractionSource()
                        }
                    ) {}
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(3.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFFFFFFFF)
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(30.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "このアプリについて",
                            style = MaterialTheme.typography.titleLarge,
                            color = Color(0xFF222222)
                        )

                        Spacer(modifier = Modifier.height(20.dp))

                        Text(
                            text = "酒の記憶くんは、お酒を探したり、気になるお酒や飲んだお酒を記録するためのアプリです。",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFF444444)
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                            text = "※お酒は20歳になってから。",
                            color = Color(0xFFB00020)
                        )

                        Text(
                            text = "※飲酒は適量でお楽しみください。",
                            color = Color(0xFFB00020)
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                            text = "Version 1.0.0",
                            color = Color(0xFF777777)
                        )

                        Spacer(modifier = Modifier.height(20.dp))

                        Button(
                            onClick = {
                                showPrivacyPolicy = true
                            },
                            shape = RoundedCornerShape(3.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF64B5F6),
                                contentColor = Color.White
                            )
                        ) {
                            Text("プライバシーポリシー")
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        Button(
                            onClick = {
                                onShowAboutChange(false)
                            },
                            shape = RoundedCornerShape(3.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF777777),
                                contentColor = Color.White
                            )
                        ) {
                            Text("OK")
                        }
                    }
                }
            }
        }

        if (showPrivacyPolicy) {

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(700.dp)
                    .background(Color(0x99000000))
                    .clickable(
                        enabled = true,
                        indication = null,
                        interactionSource = remember {
                            androidx.compose.foundation.interaction.MutableInteractionSource()
                        }
                    ) {}
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(3.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color.White
                    )
                ) {

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp)
                    ) {

                        Text(
                            text = "プライバシーポリシー",
                            style = MaterialTheme.typography.titleLarge,
                            color = Color(0xFF222222)
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        val privacyScrollState = rememberScrollState()

                        Box(
                            modifier = Modifier
                                .weight(1f, fill = false)
                                .height(360.dp)
                                .verticalScroll(privacyScrollState)
                        ) {

                            Text(
                                text =
                                    "プライバシーポリシー\n\n" +

                                            "本アプリ「酒の記憶くん」（以下、「本アプリ」）では、ユーザーのプライバシーを尊重し、適切な情報管理に努めます。\n\n" +

                                            "■ 個人情報について\n\n" +

                                            "本アプリでは、ユーザー登録機能を提供しておらず、氏名・住所・メールアドレス等の個人情報を取得していません。\n\n" +

                                            "■ 広告配信について\n\n" +

                                            "本アプリでは、第三者配信の広告サービス「Google AdMob」を利用しています。\n\n" +

                                            "広告配信事業者は、広告の表示および最適化のため、広告IDや端末情報等を利用する場合があります。\n\n" +

                                            "■ アプリ内データについて\n\n" +

                                            "「気になる」「飲んだ」などの記録データは、ユーザーの端末内に保存されます。\n\n" +

                                            "これらの情報が開発者へ送信されることはありません。\n\n" +

                                            "■ 外部通信について\n\n" +

                                            "本アプリでは、広告配信のためにインターネット通信を行う場合があります。\n\n" +

                                            "■ 未成年者の利用について\n\n" +

                                            "20歳未満の飲酒は法律で禁止されています。\n\n" +

                                            "本アプリは未成年者への飲酒を推奨するものではありません。\n\n" +

                                            "■ 免責事項\n\n" +

                                            "本アプリの利用によって発生した損害・トラブル等について、開発者は責任を負いかねます。\n\n" +

                                            "■ お問い合わせについて\n\n" +

                                            "現在、お問い合わせ機能は準備中です。\n\n" +

                                            "■ プライバシーポリシーの変更\n\n" +

                                            "本ポリシーは、必要に応じて変更される場合があります。",

                                style = MaterialTheme.typography.bodyMedium,
                                color = Color(0xFF444444)
                            )
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        Box(
                            modifier = Modifier.fillMaxWidth(),
                            contentAlignment = Alignment.Center
                        ) {

                            Button(
                                onClick = {
                                    showPrivacyPolicy = false
                                },
                                shape = RoundedCornerShape(3.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFF777777),
                                    contentColor = Color.White
                                )
                            ) {
                                Text("OK")
                            }
                        }
                    }
                }
            }
        }
    }
}