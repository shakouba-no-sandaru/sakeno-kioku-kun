package com.hisashi.osakabakun.data

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.hisashi.osakabakun.model.AlcoholItem
import com.hisashi.osakabakun.model.AlcoholType

data class AlcoholJsonItem(
    val id: Int,
    val name: String,
    val kana: String,
    val type: String,
    val maker: String,
    val description: String
)

object AlcoholJsonLoader {

    fun loadAlcoholList(context: Context, fileName: String = "alcohols.json"): List<AlcoholItem> {
        val json = context.assets.open(fileName)
            .bufferedReader()
            .use { it.readText() }

        val listType = object : TypeToken<List<AlcoholJsonItem>>() {}.type
        val jsonItems: List<AlcoholJsonItem> = Gson().fromJson(json, listType)

        return jsonItems.map { item ->
            AlcoholItem(
                id = item.id,
                name = item.name,
                kana = item.kana,
                type = AlcoholType.valueOf(item.type),
                maker = item.maker,
                description = item.description
            )
        }
    }
}