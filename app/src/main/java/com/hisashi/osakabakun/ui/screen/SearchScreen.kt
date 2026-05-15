// SearchScreen.kt
// 検索画面

package com.hisashi.osakabakun.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.hisashi.osakabakun.data.AlcoholJsonLoader
import com.hisashi.osakabakun.data.DrunkDataStore
import com.hisashi.osakabakun.data.FavoriteDataStore
import com.hisashi.osakabakun.model.AlcoholItem
import com.hisashi.osakabakun.ui.common.getAlcoholIcon
import kotlinx.coroutines.launch
import androidx.compose.material3.ButtonDefaults
import com.hisashi.osakabakun.ui.common.AdBanner
import androidx.compose.ui.graphics.Color
import androidx.compose.material3.CardDefaults
import com.hisashi.osakabakun.ui.theme.getAlcoholColorSet
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.BorderStroke
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.ui.draw.scale
import androidx.compose.ui.text.style.TextAlign
import kotlinx.coroutines.delay
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.ui.res.painterResource
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.key
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.foundation.layout.offset
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.animation.core.tween
import androidx.compose.ui.graphics.Brush
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.TextButton
import com.hisashi.osakabakun.data.MemoDataStore
import androidx.compose.ui.window.Dialog
import androidx.compose.material3.Surface
import androidx.compose.material3.Checkbox
import androidx.compose.foundation.verticalScroll
import com.hisashi.osakabakun.data.AlcoholMemo
import androidx.compose.ui.window.DialogProperties
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import com.hisashi.osakabakun.R

// 本番
//private const val TEST_BANNER_AD_UNIT_ID = "ca-app-pub-6635018536050983/4831342232"

// テスト
private const val TEST_BANNER_AD_UNIT_ID = "ca-app-pub-3940256099942544/9214589741"

private data class PopupMessageItem(
    val id: Long,
    val message: String,
    val color: Color,
    val isExiting: Boolean = false
)

// 全体背景・機能
@Composable
fun SearchScreen() {
    var searchText by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("すべて") }
    var expandedItemId by remember { mutableStateOf<Int?>(null) }
    val popupMessages = remember { mutableStateListOf<PopupMessageItem>() }

    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    val drunkDataStore = remember { DrunkDataStore(context) }
    val drunkIds by drunkDataStore.drunkIdsFlow.collectAsState(initial = emptySet())

    val favoriteDataStore = remember { FavoriteDataStore(context) }
    val interestedIds by favoriteDataStore.favoriteIdsFlow.collectAsState(initial = emptySet())
    val memoDataStore = remember { MemoDataStore(context) }
    val memoMap by memoDataStore.memoMapFlow.collectAsState(initial = emptyMap())

    val categoryList =
        listOf("すべて", "ビール", "日本酒", "ウイスキー", "ワイン", "焼酎", "その他")

    val alcoholList = remember {
        AlcoholJsonLoader.loadAlcoholList(context)
    }

    val filteredList = alcoholList.filter { item ->
        val matchesText =
            item.name.contains(searchText, ignoreCase = true) ||
                    item.type.label.contains(searchText, ignoreCase = true) ||
                    item.description.contains(searchText, ignoreCase = true)

        val matchesCategory =
            selectedCategory == "すべて" || item.type.label == selectedCategory

        matchesText && matchesCategory
    }

    val listState = rememberLazyListState()

    fun showPopupMessage(
        message: String,
        color: Color
    ) {
        val popup = PopupMessageItem(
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
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFFFFFFF))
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
                text = "酒を探す",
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

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(3.dp),
                elevation = CardDefaults.cardElevation(
                    defaultElevation = 4.dp
                ),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFF888888)
                ),
                border = BorderStroke(
                    width = 1.dp,
                    color = Color(0xFFDDDDDD)
                )
            ) {
                OutlinedTextField(
                    value = searchText,
                    onValueChange = { searchText = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = {
                        Text(
                            text = "フリーワード検索",
                            color = Color(0xFFAAAAAA),
                            style = MaterialTheme.typography.labelMedium
                        )
                    },
                    singleLine = true,
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "検索",
                            tint = Color(0xFF555555)
                        )
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color.Transparent,
                        unfocusedBorderColor = Color.Transparent,
                        disabledBorderColor = Color.Transparent,
                        focusedContainerColor = Color(0xFFFFFFFF),
                        unfocusedContainerColor = Color(0xFFFFFFFF),
                        cursorColor = Color(0xFF844D26),
                        focusedTextColor = Color(0xFF222222),
                        unfocusedTextColor = Color(0xFF222222)
                    )
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

//        Text(
//            text = "カテゴリ検索",
//            style = MaterialTheme.typography.titleLarge,
//            color = Color(0xFF844D26)
//        )

            Spacer(modifier = Modifier.height(8.dp))

            val scrollState = rememberScrollState()

            val showLeftArrow = scrollState.value > 0
            val showRightArrow = scrollState.value < scrollState.maxValue

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier.width(28.dp),
                    contentAlignment = Alignment.Center
                ) {
                    if (showLeftArrow) {
                        Text(
                            text = "◀",
                            color = Color(0xFF000000),
                            style = MaterialTheme.typography.headlineSmall,
                            modifier = Modifier.clickable(
                                indication = null,
                                interactionSource = remember { MutableInteractionSource() }
                            ) {
                                coroutineScope.launch {
                                    scrollState.animateScrollTo(
                                        (scrollState.value - 180).coerceAtLeast(0)
                                    )
                                }
                            }
                        )
                    }
                }

                Row(
                    modifier = Modifier
                        .weight(1f)
                        .horizontalScroll(scrollState),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    categoryList.forEach { category ->

                        val isSelected = selectedCategory == category

                        val textScale by animateFloatAsState(
                            targetValue = if (isSelected) 1.06f else 1.0f,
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
                                    indication = null,
                                    interactionSource = remember { MutableInteractionSource() }
                                ) {
                                    selectedCategory = category
                                    expandedItemId = null

                                    coroutineScope.launch {
                                        listState.scrollToItem(0)
                                    }
                                }
                                .padding(horizontal = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Column(
                                modifier = Modifier.width(IntrinsicSize.Max),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = category,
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

                Box(
                    modifier = Modifier.width(28.dp),
                    contentAlignment = Alignment.Center
                ) {
                    if (showRightArrow) {
                        Text(
                            text = "▶",
                            color = Color(0xFF000000),
                            style = MaterialTheme.typography.headlineSmall,
                            modifier = Modifier.clickable(
                                indication = null,
                                interactionSource = remember { MutableInteractionSource() }
                            ) {
                                coroutineScope.launch {
                                    scrollState.animateScrollTo(
                                        (scrollState.value + 180).coerceAtMost(scrollState.maxValue)
                                    )
                                }
                            }
                        )
                    }
                }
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
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                itemsIndexed(filteredList) { index, item ->
                    AlcoholItemCard(
                        item = item,
                        isDrunk = item.id in drunkIds,
                        isInterested = item.id in interestedIds,
                        memoData = memoMap[item.id] ?: AlcoholMemo(),
                        isExpanded = expandedItemId == item.id,
                        onSaveMemo = { rating, tags, memo ->
                            coroutineScope.launch {
                                memoDataStore.saveMemo(
                                    itemId = item.id,
                                    rating = rating,
                                    tags = tags,
                                    memo = memo
                                )
                            }
                        },
                        onCardClick = {
                            val nextExpandedItemId =
                                if (expandedItemId == item.id) null else item.id

                            expandedItemId = nextExpandedItemId

                            if (nextExpandedItemId == item.id) {
                                coroutineScope.launch {
                                    listState.scrollToItem(
                                        (index - 1).coerceAtLeast(0)
                                    )
                                }
                            }
                        },
                        onInterestedClick = {
                            coroutineScope.launch {
                                if (item.id !in drunkIds) {

                                    val isAlready = item.id in interestedIds

                                    favoriteDataStore.toggleFavorite(item.id)

                                    if (isAlready) {
                                        showPopupMessage(
                                            message = "【${item.name}】を気になるから解除しました",
                                            color = Color(0xFFB00020)
                                        )
                                    } else {
                                        showPopupMessage(
                                            message = "【${item.name}】を気になるへ登録しました",
                                            color = Color(0xFF2E7D32)
                                        )
                                    }

                                } else {
                                    showPopupMessage(
                                        message = "気になるに戻すには「飲んだ」を解除してください",
                                        color = Color(0xFF8D6E63)
                                    )
                                }
                            }
                        },

                        onDrunkClick = {
                            coroutineScope.launch {
                                val isAlready = item.id in drunkIds

                                drunkDataStore.toggleDrunk(item.id)
                                favoriteDataStore.remove(item.id)

                                if (isAlready) {
                                    showPopupMessage(
                                        message = "【${item.name}】を飲んだから解除しました",
                                        color = Color(0xFFB00020)
                                    )
                                } else {
                                    showPopupMessage(
                                        message = "【${item.name}】を飲んだへ登録しました",
                                        color = Color(0xFF2E7D32)
                                    )
                                }
                            }
                        }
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

                    val startOffset =
                        if (fromBottomIndex == 0 && !popup.isExiting) {
                            -popupHeight
                        } else {
                            Dp.Unspecified
                        }

                    val targetOffset: Dp =
                        popupStep * fromBottomIndex

                    var currentOffset by remember(popup.id) {
                        mutableStateOf(
                            if (fromBottomIndex == 0)
                                targetOffset - popupHeight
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
                        targetValue = if (popup.isExiting) popupHeight else 0.dp,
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
                            .height(popupHeight)
                            .offset {
                                IntOffset(
                                    x = 0,
                                    y = (-animatedOffset + exitOffset).roundToPx()
                                )
                            }
                            .alpha(alpha)
                    ) {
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

// お酒詳細（カード）
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AlcoholItemCard(
    item: AlcoholItem,
    isDrunk: Boolean,
    isInterested: Boolean,
    memoData: AlcoholMemo,
    isExpanded: Boolean,
    onCardClick: () -> Unit,
    onInterestedClick: () -> Unit,
    onDrunkClick: () -> Unit,
    onSaveMemo: (Int, List<String>, String) -> Unit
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
            onCardClick()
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
                            0.0f to colorSet.accentColor.copy(alpha =0.60f),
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
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            painter = painterResource(getAlcoholIcon(item.type)),
                            contentDescription = item.type.label,
                            modifier = Modifier.size(28.dp),
                            tint = Color.Black
                        )

                        Spacer(modifier = Modifier.width(12.dp))

                        Column(
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = item.name,
                                style = MaterialTheme.typography.bodyLarge,
                                color = Color(0xFF000000)
                            )

                            Spacer(modifier = Modifier.height(4.dp))

                            Text(
                                text = item.type.label,
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color(0xFF777777)
                            )
                        }

                        Text(
                            text = if (isExpanded) "▲" else "▼",
                            color = colorSet.textColor,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }

                    if (isExpanded) {
                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = item.maker,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF333333)
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = item.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF333333)
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Button(
                                modifier = Modifier.weight(1f),
                                onClick = onInterestedClick,
                                shape = RoundedCornerShape(3.dp),
                                border =
                                    if (isInterested && !isDrunk)
                                        BorderStroke(
                                            2.dp,
                                            colorSet.interestedButtonOnColor
                                        )
                                    else null,
                                contentPadding = PaddingValues(
                                    horizontal = 4.dp,
                                    vertical = 6.dp
                                ),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor =
                                        if (isInterested && !isDrunk)
                                            Color.White
                                        else
                                            colorSet.interestedButtonOnColor,
                                    contentColor =
                                        if (isInterested && !isDrunk)
                                            colorSet.interestedButtonOnColor
                                        else
                                            Color.White
                                )
                            ) {
                                Text(
                                    text = if (isInterested && !isDrunk) "★ 気になる　" else "気になる",
                                    style = MaterialTheme.typography.labelMedium,
                                    maxLines = 1
                                )
                            }

                            Button(
                                modifier = Modifier.weight(1f),
                                onClick = onDrunkClick,
                                shape = RoundedCornerShape(3.dp),
                                border =
                                    if (isDrunk)
                                        BorderStroke(
                                            2.dp,
                                            colorSet.drunkButtonOnColor
                                        )
                                    else null,
                                contentPadding = PaddingValues(
                                    horizontal = 4.dp,
                                    vertical = 6.dp
                                ),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor =
                                        if (isDrunk)
                                            Color.White
                                        else
                                            colorSet.drunkButtonOnColor,
                                    contentColor =
                                        if (isDrunk)
                                            colorSet.drunkButtonOnColor
                                        else
                                            Color.White
                                )
                            ) {
                                Text(
                                    text = if (isDrunk) "✔ 飲んだ　" else "飲んだ",
                                    style = MaterialTheme.typography.labelMedium,
                                    maxLines = 1
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .width(44.dp)
                                    .height(36.dp)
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
                        ){}
                        .fillMaxWidth(0.92f)
                        .fillMaxHeight(0.60f)
                        .navigationBarsPadding(),
                    shape = RoundedCornerShape(3.dp),
                    color = Color(0xFFFFFFFF)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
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
                                        color = Color(0xFF000000)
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

                                Spacer(modifier = Modifier.height(18.dp))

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
                                                    }
                                                    .padding(vertical = 0.dp),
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

                                        // 奇数対策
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
                                        focusedTextColor = Color(0xFF000000),
                                        unfocusedTextColor = Color(0xFF000000),

                                        focusedBorderColor = colorSet.accentColor.copy(alpha = 0.6f),
                                        unfocusedBorderColor = colorSet.accentColor.copy(alpha = 0.6f),

                                        focusedContainerColor = Color.White,
                                        unfocusedContainerColor = Color.White,

                                        cursorColor = colorSet.accentColor
                                    ),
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

