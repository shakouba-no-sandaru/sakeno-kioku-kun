// FavoriteScreen.kt
// お気に入り画面

package com.hisashi.osakabakun.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.hisashi.osakabakun.data.AlcoholJsonLoader
import com.hisashi.osakabakun.data.DrunkDataStore
import com.hisashi.osakabakun.data.FavoriteDataStore
import com.hisashi.osakabakun.model.AlcoholItem
import com.hisashi.osakabakun.ui.common.AdBanner
import com.hisashi.osakabakun.ui.common.getAlcoholIcon
import com.hisashi.osakabakun.ui.theme.getAlcoholColorSet
import kotlinx.coroutines.launch
import java.text.Collator
import java.util.Locale
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.ui.draw.scale
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.LaunchedEffect
import kotlinx.coroutines.delay
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.ui.res.painterResource
import com.hisashi.osakabakun.ui.theme.AlcoholColorSet
import androidx.compose.material3.Button
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.key
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.foundation.layout.offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.foundation.interaction.MutableInteractionSource
import com.hisashi.osakabakun.data.MemoDataStore
import com.hisashi.osakabakun.data.AlcoholMemo
import com.hisashi.osakabakun.R
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.material3.Surface
import androidx.compose.material3.Checkbox
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.rememberScrollState

// 本番
//private const val TEST_BANNER_AD_UNIT_ID = "ca-app-pub-6635018536050983/4831342232"

// テスト
private const val TEST_BANNER_AD_UNIT_ID = "ca-app-pub-3940256099942544/9214589741"

private data class FavoritePopupMessageItem(
    val id: Long,
    val message: String,
    val color: Color,
    val isConfirm: Boolean = false,
    val onYes: (() -> Unit)? = null,
    val onNo: (() -> Unit)? = null,
    val isExiting: Boolean = false
)

private enum class FavoriteTab {
    FAVORITE,
    DRUNK
}

enum class SortType {
    NAME,
    TYPE
}

@Composable
fun FavoriteScreen() {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    val alcoholList = remember {
        AlcoholJsonLoader.loadAlcoholList(context)
    }

    val favoriteDataStore = remember { FavoriteDataStore(context) }
    val favoriteIds by favoriteDataStore.favoriteIdsFlow.collectAsState(initial = emptySet())

    val drunkDataStore = remember { DrunkDataStore(context) }
    val drunkIds by drunkDataStore.drunkIdsFlow.collectAsState(initial = emptySet())

    val memoDataStore = remember { MemoDataStore(context) }
    val memoMap by memoDataStore.memoMapFlow.collectAsState(initial = emptyMap())

    val favoriteList = alcoholList.filter { it.id in favoriteIds }
    val drunkList = alcoholList.filter { it.id in drunkIds }

    var selectedTab by remember { mutableStateOf(FavoriteTab.FAVORITE) }
    val popupMessages = remember { mutableStateListOf<FavoritePopupMessageItem>() }

    var confirmTargetItemId by remember { mutableStateOf<Int?>(null) }


    val isInteractionLocked =
        popupMessages.any { it.isConfirm }

    fun showPopupMessage(
        message: String,
        color: Color
    ) {
        val popup = FavoritePopupMessageItem(
            id = System.nanoTime(),
            message = message,
            color = color
        )

        popupMessages.add(popup)

        if (popupMessages.size > 3) {
            val oldest = popupMessages.first()

            val oldestIndex = popupMessages.indexOfFirst {
                it.id == oldest.id
            }

            if (oldestIndex != -1) {
                popupMessages[oldestIndex] =
                    popupMessages[oldestIndex].copy(
                        isExiting = true
                    )
            }

            coroutineScope.launch {
                delay(300)
                popupMessages.removeAll {
                    it.id == oldest.id
                }
            }
        }

        coroutineScope.launch {
            delay(6000)

            val index = popupMessages.indexOfFirst {
                it.id == popup.id
            }

            if (index != -1) {
                popupMessages[index] =
                    popupMessages[index].copy(
                        isExiting = true
                    )

                delay(300)

                popupMessages.removeAll {
                    it.id == popup.id
                }
            }
        }
    }

    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFFAF6F0))
                .padding(
                    top = 48.dp,
                    start = 16.dp,
                    end = 16.dp,
                    bottom = 16.dp
                )
        ) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "酒の記憶",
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

            Spacer(modifier = Modifier.height(12.dp))

            val tabItems = listOf(
                FavoriteTab.FAVORITE to "気になる（${favoriteList.size}）",
                FavoriteTab.DRUNK to "飲んだ（${drunkList.size}）"
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                tabItems.forEach { (tab, label) ->

                    val isSelected = selectedTab == tab

                    val textScale by animateFloatAsState(
                        targetValue = if (isSelected) 1.04f else 1.0f,
                        label = ""
                    )

                    val lineAlpha by animateFloatAsState(
                        targetValue = if (isSelected) 1f else 0f,
                        label = ""
                    )

                    val lineScaleX by animateFloatAsState(
                        targetValue = if (isSelected) 1f else 0.6f,
                        label = ""
                    )

                    Column(
                        modifier = Modifier
                            .clickable(
                                enabled = !isInteractionLocked,
                                indication = null,
                                interactionSource = remember { MutableInteractionSource() }
                            ) {
                                selectedTab = tab
                            }
                            .padding(horizontal = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Column(
                            modifier = Modifier.width(IntrinsicSize.Max),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = label,
                                color = if (isSelected) Color(0xFF000000) else Color(0xFFAAAAAA),
                                style = MaterialTheme.typography.labelMedium,
                                modifier = Modifier
                                    .wrapContentWidth()
                                    .padding(horizontal = 4.dp)
                                    .scale(textScale)
                            )

                            Spacer(modifier = Modifier.height(6.dp))

                            Box(
                                modifier = Modifier.height(3.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .scale(scaleX = lineScaleX, scaleY = 1f)
                                        .height(3.dp)
                                        .background(Color(0xFF888888).copy(alpha = lineAlpha))
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            when (selectedTab) {
                FavoriteTab.FAVORITE -> {
                    AlcoholManageList(
                        modifier = Modifier.weight(1f),
                        title = "気になっている酒",
                        items = favoriteList,
                        memoMap = memoMap,
                        onSaveMemo = { itemId, rating, tags, memo ->
                            coroutineScope.launch {
                                memoDataStore.saveMemo(
                                    itemId = itemId,
                                    rating = rating,
                                    tags = tags,
                                    memo = memo
                                )
                            }
                        },
                        emptyMessage = "...気になる酒はまだないんだ...",
                        buttonText = "解除",
                        onActionClick = { item ->
                            val popup = FavoritePopupMessageItem(
                                id = System.nanoTime(),
                                message = "【${item.name}】を解除しますか？",
                                color = Color(0xFFD6A300),
                                isConfirm = true,
                                onYes = {
                                    coroutineScope.launch {
                                        favoriteDataStore.toggleFavorite(item.id)

                                        showPopupMessage(
                                            message = "【${item.name}】を気になるから解除しました",
                                            color = Color(0xFFB00020)
                                        )
                                    }
                                },
                                onNo = {}
                            )

                            popupMessages.add(popup)
                        },
                        onPromoteClick = { item ->

                            val popup = FavoritePopupMessageItem(
                                id = System.nanoTime(),
                                message = "【${item.name}】を「飲んだ」にしますか？",
                                color = Color(0xFFD6A300),
                                isConfirm = true,

                                onYes = {
                                    coroutineScope.launch {

                                        favoriteDataStore.remove(item.id)

                                        if (item.id !in drunkIds) {
                                            drunkDataStore.toggleDrunk(item.id)
                                        }

                                        showPopupMessage(
                                            message = "【${item.name}】を飲んだへ登録しました",
                                            color = Color(0xFF2E7D32)
                                        )
                                    }
                                },

                                onNo = {}
                            )

                            popupMessages.add(popup)
                        },
                        removeButtonOnColorSelector = { it.favoriteRemoveButtonOnColor },
                        isInteractionLocked = isInteractionLocked,
                        confirmTargetItemId = confirmTargetItemId
                    )
                }

                FavoriteTab.DRUNK -> {
                    AlcoholManageList(
                        modifier = Modifier.weight(1f),
                        title = "飲んだことがある酒",
                        items = drunkList,
                        memoMap = memoMap,
                        onSaveMemo = { itemId, rating, tags, memo ->
                            coroutineScope.launch {
                                memoDataStore.saveMemo(
                                    itemId = itemId,
                                    rating = rating,
                                    tags = tags,
                                    memo = memo
                                )
                            }
                        },
                        emptyMessage = "...飲んだ酒はまだないんだ...",
                        buttonText = "解除",
                        onActionClick = { item ->

                            val popup = FavoritePopupMessageItem(
                                id = System.nanoTime(),
                                message = "【${item.name}】を解除しますか？",
                                color = Color(0xFFD6A300),
                                isConfirm = true,

                                onYes = {
                                    coroutineScope.launch {

                                        drunkDataStore.toggleDrunk(item.id)

                                        showPopupMessage(
                                            message = "【${item.name}】を飲んだから解除しました",
                                            color = Color(0xFFB00020)
                                        )
                                    }
                                },

                                onNo = {}
                            )

                            popupMessages.add(popup)
                        },
                        removeButtonOnColorSelector = { it.drunkRemoveButtonOnColor },
                        isInteractionLocked = isInteractionLocked,
                        confirmTargetItemId = confirmTargetItemId
                    )
                }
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
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 16.dp),
            contentAlignment = Alignment.BottomCenter
        ) {
            val popupHeight = 72.dp
            val popupGap = 8.dp
            val popupStep = popupHeight + popupGap

            popupMessages.forEachIndexed { index, popup ->

                key(popup.id) {

                    val fromBottomIndex =
                        popupMessages.lastIndex - index

                    val targetOffset =
                        popupMessages
                            .drop(index + 1)
                            .sumOf { item ->
                                val height = if (item.isConfirm) 120 else 72
                                height + 8
                            }
                            .dp

                    val currentPopupHeight =
                        if (popup.isConfirm) 120.dp else 72.dp

                    var currentOffset by remember(popup.id) {
                        mutableStateOf(
                            if (fromBottomIndex == 0)
                                targetOffset - currentPopupHeight
                            else
                                targetOffset
                        )
                    }

                    LaunchedEffect(targetOffset) {
                        currentOffset = targetOffset
                    }

                    val animatedOffset by animateDpAsState(
                        targetValue = currentOffset,
                        animationSpec = tween(durationMillis = 450),
                        label = ""
                    )

                    val exitOffset by animateDpAsState(
                        targetValue = if (popup.isExiting) currentPopupHeight else 0.dp,
                        animationSpec = tween(durationMillis = 700),
                        label = ""
                    )

                    val alpha by animateFloatAsState(
                        targetValue = if (popup.isExiting) 0f else 1f,
                        animationSpec = tween(durationMillis = 700),
                        label = ""
                    )

                    Card(
                        shape = RoundedCornerShape(3.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = popup.color.copy(alpha = 0.85f)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(currentPopupHeight)
                            .offset {
                                IntOffset(
                                    x = 0,
                                    y = (-animatedOffset + exitOffset).roundToPx()
                                )
                            }
                            .alpha(alpha)
                    ) {
                        if (popup.isConfirm) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = popup.message,
                                    color = Color.White,
                                    style = MaterialTheme.typography.bodyLarge
                                )

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 6.dp),
                                    horizontalArrangement = Arrangement.spacedBy(
                                        10.dp,
                                        Alignment.End
                                    )
                                ) {
                                    Button(
                                        shape = RoundedCornerShape(6.dp),
                                        contentPadding = PaddingValues(
                                            horizontal = 14.dp,
                                            vertical = 4.dp
                                        ),
                                        onClick = {

                                            popup.onNo?.invoke()

                                            confirmTargetItemId = null

                                            val removeIndex =
                                                popupMessages.indexOfFirst {
                                                    it.id == popup.id
                                                }

                                            if (removeIndex != -1) {

                                                popupMessages[removeIndex] =
                                                    popupMessages[removeIndex].copy(
                                                        isExiting = true
                                                    )

                                                coroutineScope.launch {

                                                    delay(300)

                                                    popupMessages.removeAll {
                                                        it.id == popup.id
                                                    }
                                                }
                                            }
                                        },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = Color(0xFF777777),
                                            contentColor = Color.White
                                        )
                                    ) {
                                        Text(
                                            text = "いいえ",
                                            style = MaterialTheme.typography.labelMedium
                                        )
                                    }

                                    Spacer(modifier = Modifier.width(8.dp))

                                    Button(
                                        shape = RoundedCornerShape(6.dp),
                                        contentPadding = PaddingValues(
                                            horizontal = 14.dp,
                                            vertical = 4.dp
                                        ),
                                        onClick = {

                                            popup.onYes?.invoke()

                                            confirmTargetItemId = null

                                            val removeIndex =
                                                popupMessages.indexOfFirst {
                                                    it.id == popup.id
                                                }

                                            if (removeIndex != -1) {

                                                popupMessages[removeIndex] =
                                                    popupMessages[removeIndex].copy(
                                                        isExiting = true
                                                    )

                                                coroutineScope.launch {

                                                    delay(300)

                                                    popupMessages.removeAll {
                                                        it.id == popup.id
                                                    }
                                                }
                                            }
                                        },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = Color(0xFFB00020),
                                            contentColor = Color.White
                                        )
                                    ) {
                                        Text(
                                            text = "はい",
                                            style = MaterialTheme.typography.labelMedium
                                        )
                                    }
                                }
                            }
                        } else {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = popup.message,
                                    color = Color.White,
                                    style = MaterialTheme.typography.bodyLarge,
                                    modifier = Modifier.weight(1f)
                                )

                                Text(
                                    text = "×",
                                    color = Color.White,
                                    style = MaterialTheme.typography.bodyLarge,
                                    modifier = Modifier
                                        .clickable {
                                            val removeIndex =
                                                popupMessages.indexOfFirst {
                                                    it.id == popup.id
                                                }

                                            if (removeIndex != -1) {
                                                popupMessages[removeIndex] =
                                                    popupMessages[removeIndex].copy(
                                                        isExiting = true
                                                    )

                                                coroutineScope.launch {
                                                    delay(300)

                                                    popupMessages.removeAll {
                                                        it.id == popup.id
                                                    }
                                                }
                                            }
                                        }
                                        .padding(start = 12.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AlcoholManageList(
    modifier: Modifier = Modifier,
    title: String,
    items: List<AlcoholItem>,
    memoMap: Map<Int, AlcoholMemo>,
    onSaveMemo: (Int, Int, List<String>, String) -> Unit,
    emptyMessage: String,
    buttonText: String,
    onActionClick: (AlcoholItem) -> Unit,
    onPromoteClick: ((AlcoholItem) -> Unit)? = null,
    removeButtonOnColorSelector: (AlcoholColorSet) -> Color,
    isInteractionLocked: Boolean,
    confirmTargetItemId: Int?
) {
    var sortType by remember { mutableStateOf(SortType.NAME) }
    var isAscending by remember { mutableStateOf(true) }
    var expandedItemId by remember { mutableStateOf<Int?>(null) }
    var selectedTypeFilter by remember { mutableStateOf("すべて") }
    var searchText by remember { mutableStateOf("") }
    var isTypeMenuExpanded by remember { mutableStateOf(false) }
    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()
    val jaCollator = remember {
        Collator.getInstance(Locale.JAPANESE)
    }

    fun kanaKey(item: AlcoholItem): String {
        return item.kana.ifBlank { item.name }
    }

    val typeList = listOf("すべて", "ビール", "日本酒", "ウイスキー", "ワイン", "焼酎", "その他")

    val filteredItems = items.filter { item ->
        val matchesType =
            selectedTypeFilter == "すべて" || item.type.label == selectedTypeFilter

        val matchesName =
            item.name.contains(searchText, ignoreCase = true) ||
                    item.kana.contains(searchText, ignoreCase = true)

        matchesType && matchesName
    }

    val sortedList = when (sortType) {
        SortType.NAME -> {
            if (isAscending) {
                filteredItems.sortedWith { a, b ->
                    jaCollator.compare(kanaKey(a), kanaKey(b))
                }
            } else {
                filteredItems.sortedWith { a, b ->
                    jaCollator.compare(kanaKey(b), kanaKey(a))
                }
            }
        }

        SortType.TYPE -> {
            if (isAscending) {
                filteredItems.sortedWith(compareBy<AlcoholItem> { it.type.id })
            } else {
                filteredItems.sortedWith(compareByDescending<AlcoholItem> { it.type.id })
            }
        }
    }
    val displayList = if (confirmTargetItemId == null) {
        sortedList
    } else {

        val targetItem = sortedList.find {
            it.id == confirmTargetItemId
        }

        val otherItems = sortedList.filter {
            it.id != confirmTargetItemId
        }

        if (targetItem != null) {
            listOf(targetItem) + otherItems
        } else {
            sortedList
        }
    }

    Column(
        modifier = modifier
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = { sortType = SortType.NAME },
                shape = RoundedCornerShape(3.dp),
                border = BorderStroke(
                    width = 1.dp,
                    color = if (sortType == SortType.NAME) Color(0xFFAAAAAA) else Color(0xFFCCCCCC) // 枠色（選択／非選択）
                ),
                contentPadding = PaddingValues(horizontal = 15.dp, vertical = 4.dp),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = if (sortType == SortType.NAME)
                        Color(0xFF777777) // 枠内色（選択時）
                    else
                        Color(0xFFEEEEEE), // 枠内色（非選択時）
//                    contentColor = if (sortType == SortType.NAME)
//                        Color(0xFFCCCCCC)
//                    else
//                        Color(0xFFCCCCCC)
                )
            ) {
                Text(
                    text = "名前順",
                    style = MaterialTheme.typography.labelMedium,
                    color = if (sortType == SortType.TYPE) Color(0xFFAAAAAA) else Color(0xFFEEEEEE) // 文字色（非選択／選択）
                )
            }

            OutlinedButton(
                onClick = { sortType = SortType.TYPE },
                shape = RoundedCornerShape(3.dp),
                border = BorderStroke(
                    width = 1.dp,
                    color = if (sortType == SortType.TYPE) Color(0xFFAAAAAA) else Color(0xFFCCCCCC) // 枠色（選択／非選択）
                ),
                contentPadding = PaddingValues(horizontal = 15.dp, vertical = 4.dp),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = if (sortType == SortType.TYPE)
                        Color(0xFF777777) // 枠内色（選択時）
                    else
                        Color(0xFFEEEEEE), // 枠内色（非選択時）
//                    contentColor = if (sortType == SortType.TYPE)
//                        Color(0xFFCCCCCC)
//                    else
//                        Color(0xFFCCCCCC)
                )
            ) {
                Text(
                    text = "種類順",
                    style = MaterialTheme.typography.labelMedium,
                    color = if (sortType == SortType.TYPE) Color(0xFFEEEEEE) else Color(0xFFAAAAAA) // 文字色（選択／非選択）
                )
            }

            OutlinedButton(
                modifier = Modifier.padding(start = 18.dp),
                onClick = { isAscending = !isAscending },
                shape = RoundedCornerShape(3.dp),
                border = BorderStroke(
                    width = 1.dp,
                    color = Color(0xFF87BFD8)
                ),
                contentPadding = PaddingValues(horizontal = 15.dp, vertical = 4.dp),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = Color(0xFFEAF6FB),
                    contentColor = Color(0xFF2F6F8A)
                )
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isAscending) "▲" else "▼",
                        modifier = Modifier.padding(end = 4.dp)
                    )
                    Text(
                        text = if (isAscending) "昇順中" else "降順中",
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ExposedDropdownMenuBox(
                expanded = isTypeMenuExpanded,
                onExpandedChange = {
                    if (!isInteractionLocked) {
                        isTypeMenuExpanded = !isTypeMenuExpanded
                    }
                },
                modifier = Modifier
                    .weight(0.42f)
                    .height(48.dp)
            ) {
                OutlinedTextField(
                    value = selectedTypeFilter,
                    onValueChange = {},
                    readOnly = true,
                    singleLine = true,
                    enabled = !isInteractionLocked,
                    textStyle = MaterialTheme.typography.labelSmall,
                    trailingIcon = {
                        ExposedDropdownMenuDefaults.TrailingIcon(
                            expanded = isTypeMenuExpanded
                        )
                    },
                    modifier = Modifier
                        .menuAnchor()
                        .fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFFCCCCCC),
                        unfocusedBorderColor = Color(0xFFCCCCCC),
                        focusedContainerColor = Color(0xFFFFFFFF),
                        unfocusedContainerColor = Color(0xFFFFFFFF),
                        focusedTextColor = Color(0xFF222222),
                        unfocusedTextColor = Color(0xFF222222)
                    )
                )

                ExposedDropdownMenu(
                    expanded = isTypeMenuExpanded,
                    onDismissRequest = {
                        isTypeMenuExpanded = false
                    }
                ) {
                    typeList.forEach { type ->
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = type,
                                    style = MaterialTheme.typography.labelSmall
                                )
                            },
                            onClick = {
                                selectedTypeFilter = type
                                isTypeMenuExpanded = false
                                expandedItemId = null
                            }
                        )
                    }
                }
            }

            OutlinedTextField(
                value = searchText,
                onValueChange = {
                    searchText = it
                    expandedItemId = null
                },
                modifier = Modifier
                    .weight(0.58f)
                    .height(48.dp),
                placeholder = {
                    Text(
                        text = "銘柄で探す",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFFAAAAAA)
                    )
                },
                singleLine = true,
                enabled = !isInteractionLocked,
                textStyle = MaterialTheme.typography.labelSmall,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color(0xFFCCCCCC),
                    unfocusedBorderColor = Color(0xFFCCCCCC),
                    focusedContainerColor = Color(0xFFFFFFFF),
                    unfocusedContainerColor = Color(0xFFFFFFFF),
                    cursorColor = Color(0xFF844D26),
                    focusedTextColor = Color(0xFF222222),
                    unfocusedTextColor = Color(0xFF222222)
                )
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(Color(0xFFCCCCCC))
        )

        Spacer(modifier = Modifier.height(12.dp))

        LazyColumn(
            state = listState,
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(bottom = 56.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            userScrollEnabled = !isInteractionLocked
        ) {
            item {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    color = Color(0xFF000000)
                )
            }

            if (sortedList.isEmpty()) {
                item {
                    Text(
                        text = emptyMessage,
                        color = Color(0xFF000000)
                    )
                }
            } else {
                itemsIndexed(displayList, key = { _, item -> item.id }) { index, item ->
                    ManageAlcoholCard(
                        item = item,
                        buttonText = buttonText,
                        memoData = memoMap[item.id] ?: AlcoholMemo(),
                        onSaveMemo = { rating, tags, memo ->
                            onSaveMemo(item.id, rating, tags, memo)
                        },

                        isExpanded =
                            if (confirmTargetItemId != null) {
                                item.id == confirmTargetItemId
                            } else {
                                expandedItemId == item.id
                            },

                        onCardClick = {
                            val nextExpandedItemId =
                                if (expandedItemId == item.id) null else item.id

                            expandedItemId = nextExpandedItemId

                            if (nextExpandedItemId == item.id) {
                                coroutineScope.launch {
                                    listState.scrollToItem(index)
                                }
                            }
                        },

                        onClick = { onActionClick(item) },
                        onPromoteClick = onPromoteClick?.let { { it(item) } },
                        removeButtonOnColorSelector = removeButtonOnColorSelector,
                        isInteractionLocked = isInteractionLocked
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ManageAlcoholCard(
    item: AlcoholItem,
    buttonText: String,
    memoData: AlcoholMemo,
    onSaveMemo: (Int, List<String>, String) -> Unit,
    isExpanded: Boolean,
    onCardClick: () -> Unit,

    onClick: () -> Unit,
    onPromoteClick: (() -> Unit)? = null,
    removeButtonOnColorSelector: (AlcoholColorSet) -> Color,
    isInteractionLocked: Boolean
) {
    val colorSet = getAlcoholColorSet(item.type.label)

    var showMemoDialog by remember { mutableStateOf(false) }

    var editingMemoText by remember(memoData.memo) {
        mutableStateOf(memoData.memo)
    }

    var rating by remember(memoData.rating) {
        mutableStateOf(memoData.rating)
    }

    var checkedTags by remember(memoData.tags) {
        mutableStateOf(memoData.tags.toSet())
    }

    val memoTags = listOf(
        "また飲みたい",
        "食事に合う",
        "みんなで飲みたい",
        "ゆっくり飲みたい",
        "飲みやすい",
        "クセ強め",
        "飲み口重め",
        "飲み口軽め",
        "特別感あり",
        "プレゼント向き"
    )

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(3.dp),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 3.dp
        ),
        onClick = {
            if (!isInteractionLocked) {
                onCardClick()
            }
        },
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        colorStops = arrayOf(
                            0.0f to colorSet.accentColor.copy(alpha = 0.60f),
                            0.60f to Color.White,
                            1.0f to Color.White
                        )
                    )
                )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min)
            ) {

                Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 12.dp, vertical = 7.dp)
            ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            painter = painterResource(getAlcoholIcon(item.type)),
                            contentDescription = item.type.label,
                            modifier = Modifier.size(24.dp),
                            tint = Color.Black
                        )

                        Spacer(modifier = Modifier.width(12.dp))

                        Text(
                            text = item.name,
                            style = MaterialTheme.typography.bodyLarge,
                            color = colorSet.textColor
                        )

                        Spacer(modifier = Modifier.weight(1f))

                        Text(
                            text = if (isExpanded) "▲" else "▼",
                            color = colorSet.textColor
                        )
                    }

                    if (isExpanded) {
                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = item.type.label,
                            style = MaterialTheme.typography.bodyMedium,
                            color = colorSet.textColor
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = item.maker,
                            style = MaterialTheme.typography.bodySmall,
                            color = colorSet.textColor
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = item.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = colorSet.textColor
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (onPromoteClick != null) {
                                Button(
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(6.dp),
                                    contentPadding = PaddingValues(
                                        horizontal = 16.dp,
                                        vertical = 6.dp
                                    ),
                                    onClick = {
                                        if (!isInteractionLocked) {
                                            onPromoteClick?.invoke()
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = colorSet.promoteButtonOnColor,
                                        contentColor = Color.White
                                    )
                                ) {
                                    Text(
                                        text = "飲んだ",
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                }
                            }

                            Button(
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(6.dp),
                                contentPadding = PaddingValues(
                                    horizontal = 16.dp,
                                    vertical = 6.dp
                                ),
                                onClick = {
                                    if (!isInteractionLocked) {
                                        onClick()
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = removeButtonOnColorSelector(colorSet),
                                    contentColor = Color.White
                                )
                            ) {
                                Text(
                                    text = "解除",
                                    style = MaterialTheme.typography.labelMedium
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .width(44.dp)
                                    .fillMaxHeight()
                                    .clickable {
                                        showMemoDialog = true
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    painter = painterResource(R.drawable.note_pencil),
                                    contentDescription = "メモ",
                                    tint = Color.Black,
                                    modifier = Modifier.size(30.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
    if (showMemoDialog) {
        Dialog(
            onDismissRequest = {
                rating = memoData.rating
                checkedTags = memoData.tags.toSet()
                editingMemoText = memoData.memo
                showMemoDialog = false
            },
            properties = DialogProperties(
                usePlatformDefaultWidth = false,
                decorFitsSystemWindows = false,
                dismissOnClickOutside = true
            )
        ) {
            val isKeyboardVisible = WindowInsets.isImeVisible

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clickable(
                        indication = null,
                        interactionSource = remember { MutableInteractionSource() }
                    ) {
                        rating = memoData.rating
                        checkedTags = memoData.tags.toSet()
                        editingMemoText = memoData.memo
                        showMemoDialog = false
                    },
                contentAlignment =
                    if (isKeyboardVisible)
                        Alignment.TopCenter
                    else
                        Alignment.Center
            ) {
                Surface(
                    modifier = Modifier
                        .padding(
                            top = if (isKeyboardVisible) 24.dp else 0.dp
                        )
                        .clickable(
                            indication = null,
                            interactionSource = remember { MutableInteractionSource() }
                        ) {}
                        .fillMaxWidth(0.92f)
                        .fillMaxHeight(0.60f)
                        .navigationBarsPadding(),
                    shape = RoundedCornerShape(3.dp),
                    color = Color.White
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize()
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    Brush.horizontalGradient(
                                        colorStops = arrayOf(
                                            0.0f to colorSet.accentColor.copy(alpha = 0.45f),
                                            0.65f to Color.White,
                                            1.0f to Color.White
                                        )
                                    )
                                )
                                .padding(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.Top
                            ) {
                                Column(
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(
                                        text = item.name,
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = Color.Black
                                    )

                                    Spacer(modifier = Modifier.height(4.dp))

                                    Text(
                                        text = item.maker,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = Color(0xFF777777)
                                    )
                                }

                                Text(
                                    text = "保存",
                                    color = Color.White,
                                    style = MaterialTheme.typography.bodyMedium,
                                    modifier = Modifier
                                        .clickable {
                                            onSaveMemo(
                                                rating,
                                                checkedTags.toList(),
                                                editingMemoText
                                            )
                                            showMemoDialog = false
                                        }
                                        .background(
                                            colorSet.accentColor,
                                            RoundedCornerShape(3.dp)
                                        )
                                        .padding(horizontal = 12.dp, vertical = 10.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(3.dp))

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .padding(
                                    start = 10.dp,
                                    end = 10.dp,
                                    bottom = 5.dp
                                )
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .verticalScroll(rememberScrollState())
                            ) {
                                Text(
                                    text = "評価",
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = Color(0xFF333333)
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    for (i in 1..5) {
                                        Text(
                                            text = if (i <= rating) "★" else "☆",
                                            color =
                                                if (i <= rating)
                                                    colorSet.accentColor
                                                else
                                                    Color(0xFFCCCCCC),
                                            style = MaterialTheme.typography.headlineSmall,
                                            modifier = Modifier.clickable {
                                                rating = i
                                            }
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(18.dp))

                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(1.dp)
                                        .background(Color(0xFFD8C7B8))
                                )

                                Spacer(modifier = Modifier.height(8.dp))

                                Text(
                                    text = "タグ",
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = Color(0xFF333333)
                                )

                                memoTags.chunked(2).forEach { rowTags ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        rowTags.forEach { tag ->
                                            Row(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .clickable {
                                                        checkedTags =
                                                            if (tag in checkedTags) {
                                                                checkedTags - tag
                                                            } else {
                                                                checkedTags + tag
                                                            }
                                                    },
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Checkbox(
                                                    checked = tag in checkedTags,
                                                    onCheckedChange = { checked ->
                                                        checkedTags =
                                                            if (checked) {
                                                                checkedTags + tag
                                                            } else {
                                                                checkedTags - tag
                                                            }
                                                    },
                                                    colors = androidx.compose.material3.CheckboxDefaults.colors(
                                                        checkedColor = colorSet.accentColor,
                                                        uncheckedColor = Color(0xFFBBBBBB),
                                                        checkmarkColor = Color.White
                                                    )
                                                )

                                                Text(
                                                    text = tag,
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    color = Color(0xFF333333)
                                                )
                                            }
                                        }

                                        if (rowTags.size == 1) {
                                            Spacer(modifier = Modifier.weight(1f))
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(1.dp)
                                        .background(Color(0xFFD8C7B8))
                                )

                                Spacer(modifier = Modifier.height(14.dp))

                                Text(
                                    text = "メモ",
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = Color(0xFF333333)
                                )

                                Spacer(modifier = Modifier.height(3.dp))

                                OutlinedTextField(
                                    value = editingMemoText,
                                    onValueChange = {
                                        editingMemoText = it
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(100.dp),
                                    placeholder = {
                                        Text(
                                            text = "自由に記載してください\n・〇〇で飲んだ\n・純米大吟醸を飲んだ\n・〇〇酒造へ行った",
                                            color = Color(0xFFBBBBBB)
                                        )
                                    },
                                    minLines = 6,
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedTextColor = Color.Black,
                                        unfocusedTextColor = Color.Black,
                                        focusedBorderColor = colorSet.accentColor.copy(alpha = 0.6f),
                                        unfocusedBorderColor = colorSet.accentColor.copy(alpha = 0.6f),
                                        focusedContainerColor = Color.White,
                                        unfocusedContainerColor = Color.White,
                                        cursorColor = colorSet.accentColor
                                    )
                                )

                                Spacer(modifier = Modifier.height(18.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}