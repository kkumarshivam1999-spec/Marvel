package com.example.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.marvelCodexDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "marvel_codex_prefs"
)

class FavoritesStore(private val context: Context) {
    private val favoriteIdsKey = stringSetPreferencesKey("favorite_character_ids")

    val favoriteIds: Flow<Set<String>> = context.marvelCodexDataStore.data.map { prefs ->
        prefs[favoriteIdsKey] ?: emptySet()
    }

    suspend fun toggleFavorite(characterId: String) {
        context.marvelCodexDataStore.edit { prefs ->
            val current = prefs[favoriteIdsKey] ?: emptySet()
            prefs[favoriteIdsKey] = if (characterId in current) {
                current - characterId
            } else {
                current + characterId
            }
        }
    }
}
