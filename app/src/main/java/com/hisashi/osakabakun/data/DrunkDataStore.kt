package com.hisashi.osakabakun.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "drink_status")

class DrunkDataStore(private val context: Context) {

    companion object {
        private val DRUNK_IDS_KEY = stringSetPreferencesKey("drunk_ids")
    }

    val drunkIdsFlow: Flow<Set<Int>> = context.dataStore.data.map { preferences ->
        preferences[DRUNK_IDS_KEY]
            ?.mapNotNull { it.toIntOrNull() }
            ?.toSet()
            ?: emptySet()
    }

    suspend fun toggleDrunk(id: Int) {
        context.dataStore.edit { preferences ->
            val currentIds = preferences[DRUNK_IDS_KEY]
                ?.mapNotNull { it.toIntOrNull() }
                ?.toMutableSet()
                ?: mutableSetOf()

            if (currentIds.contains(id)) {
                currentIds.remove(id)
            } else {
                currentIds.add(id)
            }

            preferences[DRUNK_IDS_KEY] = currentIds.map { it.toString() }.toSet()
        }
    }
}