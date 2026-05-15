// AlcoholItem.kt
// アルコールデータの型

package com.hisashi.osakabakun.model

data class AlcoholItem(
    val id: Int,
    val name: String,
    val kana: String,
    val type: AlcoholType,
    val maker: String,
    val description: String
)