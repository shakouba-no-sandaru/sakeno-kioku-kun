// OsakabaApp.kt
// 今どの画面を表示するか管理する
// 下部ナビとメイン画面をまとめる親画面

package com.hisashi.osakabakun.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.hisashi.osakabakun.ui.navigation.BottomNavItem
import com.hisashi.osakabakun.ui.navigation.BottomNavigationBar
import com.hisashi.osakabakun.ui.screen.AiSuggestScreen
import com.hisashi.osakabakun.ui.screen.FavoriteScreen
import com.hisashi.osakabakun.ui.screen.SearchScreen
//import com.hisashi.osakabakun.ui.screen.SnackScreen

@Composable
fun OsakabaApp(
    bottomPadding: PaddingValues = PaddingValues()
) {
    var selectedRoute by remember { mutableStateOf(BottomNavItem.Search.route) }
    var showAbout by remember { mutableStateOf(false) }

    Scaffold(
        bottomBar = {
            BottomNavigationBar(
                selectedRoute = selectedRoute,
                onItemClick = { selectedRoute = it },
                        enabled = !showAbout
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(bottomPadding)
        ) {
            when (selectedRoute) {
                BottomNavItem.Search.route -> SearchScreen()
//                BottomNavItem.Snack.route -> SnackScreen()
                BottomNavItem.Favorite.route -> FavoriteScreen()
                BottomNavItem.Ai.route -> AiSuggestScreen(
                    showAbout = showAbout,
                    onShowAboutChange = {
                        showAbout = it
                    }
                )
            }
        }
    }
}