package com.hisashi.osakabakun.model

enum class AlcoholType(val id: Int, val label: String) {
    BEER(1, "ビール"),
    WINE(2, "ワイン"),
    SAKE(3, "日本酒"),
    SHOCHU(4, "焼酎"),
    WHISKY(5, "ウイスキー"),
    OTHER(6, "その他");

    companion object {
        fun fromId(id: Int): AlcoholType {
            return entries.find { it.id == id } ?: OTHER
        }
    }
}