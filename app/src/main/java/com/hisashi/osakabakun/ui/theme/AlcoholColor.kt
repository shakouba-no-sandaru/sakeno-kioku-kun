package com.hisashi.osakabakun.ui.theme

import androidx.compose.ui.graphics.Color

data class AlcoholColorSet(
    // ① カード左バー + アイコン
    val accentColor: Color,

    // 文字色
    val textColor: Color,
    val cardColor: Color,

    // ② 気になるボタン
    val interestedButtonOnColor: Color,
    val interestedButtonOffColor: Color,

    // ③ 飲んだボタン
    val drunkButtonOnColor: Color,
    val drunkButtonOffColor: Color,

    // ④ 昇格ボタン
    val promoteButtonOnColor: Color,
    val promoteButtonOffColor: Color,

    // ⑤ 解除ボタン（気になる画面）
    val favoriteRemoveButtonOnColor: Color,
    val favoriteRemoveButtonOffColor: Color,

    // ⑥ 解除ボタン（飲んだ画面）
    val drunkRemoveButtonOnColor: Color,
    val drunkRemoveButtonOffColor: Color
)

fun getAlcoholColorSet(type: String): AlcoholColorSet {
    return when (type) {

        "ビール" -> createAlcoholColorSet(
            accentColor = Color(0xFFF59E0B)
        )

        "日本酒" -> createAlcoholColorSet(
            accentColor = Color(0xFF3B82F6)
        )

        "ウイスキー" -> createAlcoholColorSet(
            accentColor = Color(0xFF92400E)
        )

        "ワイン" -> createAlcoholColorSet(
            accentColor = Color(0xFFB91C1C)
        )

        "焼酎" -> createAlcoholColorSet(
            accentColor = Color(0xFF15803D)
        )

        "その他" -> createAlcoholColorSet(
            accentColor = Color(0xFF6B7280)
        )

        else -> createAlcoholColorSet(
            accentColor = Color(0xFF6B7280)
        )
    }
}

private fun createAlcoholColorSet(
    accentColor: Color
): AlcoholColorSet {
    val offGray = Color(0xFFBDBDBD)

    return AlcoholColorSet(
        accentColor = accentColor,

        cardColor = Color.White,
        textColor = Color(0xFF111111),

        interestedButtonOnColor = accentColor,
        interestedButtonOffColor = offGray,

        drunkButtonOnColor = accentColor,
        drunkButtonOffColor = offGray,

        promoteButtonOnColor = accentColor,
        promoteButtonOffColor = offGray,

        favoriteRemoveButtonOnColor = accentColor,
        favoriteRemoveButtonOffColor = offGray,

        drunkRemoveButtonOnColor = accentColor,
        drunkRemoveButtonOffColor = offGray
    )
}