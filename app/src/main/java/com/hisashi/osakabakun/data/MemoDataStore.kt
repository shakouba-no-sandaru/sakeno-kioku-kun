package com.hisashi.osakabakun.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

private val Context.memoDataStore by preferencesDataStore(
    name = "memo_data_store"
)

data class AlcoholMemo(
    val rating: Int = 0,
    val tags: List<String> = emptyList(),
    val memo: String = ""
)

class MemoDataStore(
    private val context: Context
) {
    private val memoMapKey = stringPreferencesKey("memo_map")

    val memoMapFlow: Flow<Map<Int, AlcoholMemo>> =
        context.memoDataStore.data.map { preferences ->
            val jsonText = preferences[memoMapKey] ?: "{}"

            val json = try {
                JSONObject(jsonText)
            } catch (e: Exception) {
                JSONObject()
            }

            val map = mutableMapOf<Int, AlcoholMemo>()

            json.keys().forEach { key ->
                val itemId = key.toIntOrNull() ?: return@forEach
                val value = json.opt(key) ?: return@forEach

                if (value is JSONObject) {
                    val itemJson = value

                    val tagsArray = itemJson.optJSONArray("tags") ?: JSONArray()
                    val tags = mutableListOf<String>()

                    for (i in 0 until tagsArray.length()) {
                        tags.add(tagsArray.optString(i))
                    }

                    map[itemId] = AlcoholMemo(
                        rating = itemJson.optInt("rating", 0),
                        tags = tags,
                        memo = itemJson.optString("memo", "")
                    )
                } else {
                    map[itemId] = AlcoholMemo(
                        rating = 0,
                        tags = emptyList(),
                        memo = value.toString()
                    )
                }
            }

            map
        }

    suspend fun saveMemo(
        itemId: Int,
        rating: Int,
        tags: List<String>,
        memo: String
    ) {
        context.memoDataStore.edit { preferences ->
            val currentJsonText = preferences[memoMapKey] ?: "{}"
            val json = JSONObject(currentJsonText)

            if (rating == 0 && tags.isEmpty() && memo.isBlank()) {
                json.remove(itemId.toString())
            } else {
                val itemJson = JSONObject()
                itemJson.put("rating", rating)
                itemJson.put("tags", JSONArray(tags))
                itemJson.put("memo", memo)

                json.put(itemId.toString(), itemJson)
            }

            preferences[memoMapKey] = json.toString()
        }
    }
}