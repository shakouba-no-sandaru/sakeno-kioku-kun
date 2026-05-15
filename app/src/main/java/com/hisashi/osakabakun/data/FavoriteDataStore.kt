package com.hisashi.osakabakun.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.favoriteDataStore by preferencesDataStore(name = "favorite_status")

class FavoriteDataStore(private val context: Context) {

    companion object {
        private val FAVORITE_IDS_KEY = stringSetPreferencesKey("favorite_ids")
    }

    val favoriteIdsFlow: Flow<Set<Int>> = context.favoriteDataStore.data.map { preferences ->
        preferences[FAVORITE_IDS_KEY]
            ?.mapNotNull { it.toIntOrNull() }
            ?.toSet()
            ?: emptySet()
    }

    suspend fun toggleFavorite(id: Int) {
        context.favoriteDataStore.edit { preferences ->
            val currentIds = preferences[FAVORITE_IDS_KEY]
                ?.mapNotNull { it.toIntOrNull() }
                ?.toMutableSet()
                ?: mutableSetOf()

            if (currentIds.contains(id)) {
                currentIds.remove(id)
            } else {
                currentIds.add(id)
            }

            preferences[FAVORITE_IDS_KEY] = currentIds.map { it.toString() }.toSet()
        }
    }

    suspend fun remove(id: Int) {
        context.favoriteDataStore.edit { preferences ->
            val currentIds = preferences[FAVORITE_IDS_KEY]
                ?.mapNotNull { it.toIntOrNull() }
                ?.toMutableSet()
                ?: mutableSetOf()

            currentIds.remove(id)

            preferences[FAVORITE_IDS_KEY] = currentIds.map { it.toString() }.toSet()
        }
    }
}