// BottomNavItem.kt
// 下のアイコン情報を定義する

package com.hisashi.osakabakun.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.painterResource
import com.hisashi.osakabakun.R

sealed class BottomNavItem(
    val route: String,
    val label: String,
    val icon: @Composable () -> Painter
) {
    data object Search : BottomNavItem(
        route = "search",
        label = "酒を探す",
        icon = { painterResource(id = R.drawable.kensaku) }
    )

    data object Favorite : BottomNavItem(
        route = "favorite",
        label = "酒の記憶",
        icon = { painterResource(id = R.drawable.kiroku) }
    )

    data object Ai : BottomNavItem(
        route = "ai",
        label = "案内所",
        icon = { painterResource(id = R.drawable.ai) }
    )
}