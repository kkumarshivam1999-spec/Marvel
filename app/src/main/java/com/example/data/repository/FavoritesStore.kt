package com.example.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.marvelCodexDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "marvel_codex_prefs"
)

data class StoredCodexPrefs(
    val favoriteIds: Set<String> = emptySet(),
    val squadIds: List<String> = emptyList(),
    val squadName: String = "My Marvel Dream Team",
    val bestHigherLowerStreak: Int = 0,
    val bestTriviaScore: Int = 0,
    val readComicIds: Set<String> = emptySet()
)

class FavoritesStore(private val context: Context) {
    private val favoriteIdsKey = stringSetPreferencesKey("favorite_character_ids")
    private val squadIdsKey = stringPreferencesKey("dream_team_squad_ids")
    private val squadNameKey = stringPreferencesKey("dream_team_squad_name")
    private val bestHigherLowerKey = intPreferencesKey("best_higher_lower_streak")
    private val bestTriviaKey = intPreferencesKey("best_trivia_score")
    private val readComicIdsKey = stringSetPreferencesKey("read_comic_storyline_ids")

    val prefsFlow: Flow<StoredCodexPrefs> = context.marvelCodexDataStore.data.map { prefs ->
        val rawSquad = prefs[squadIdsKey].orEmpty()
        val parsedSquad = if (rawSquad.isBlank()) {
            emptyList()
        } else {
            rawSquad.split("|").filter { it.isNotBlank() }.take(6)
        }
        StoredCodexPrefs(
            favoriteIds = prefs[favoriteIdsKey] ?: emptySet(),
            squadIds = parsedSquad,
            squadName = prefs[squadNameKey]?.takeIf { it.isNotBlank() } ?: "My Marvel Dream Team",
            bestHigherLowerStreak = prefs[bestHigherLowerKey] ?: 0,
            bestTriviaScore = prefs[bestTriviaKey] ?: 0,
            readComicIds = prefs[readComicIdsKey] ?: emptySet()
        )
    }

    suspend fun toggleFavorite(characterId: String) {
        context.marvelCodexDataStore.edit { prefs ->
            val current = prefs[favoriteIdsKey] ?: emptySet()
            prefs[favoriteIdsKey] = if (characterId in current) current - characterId else current + characterId
        }
    }

    suspend fun saveSquadIds(squadIds: List<String>) {
        context.marvelCodexDataStore.edit { prefs ->
            prefs[squadIdsKey] = squadIds.take(6).joinToString("|")
        }
    }

    suspend fun saveSquadName(name: String) {
        context.marvelCodexDataStore.edit { prefs ->
            prefs[squadNameKey] = name.trim().ifBlank { "My Marvel Dream Team" }
        }
    }

    suspend fun updateBestHigherLowerStreak(streak: Int) {
        context.marvelCodexDataStore.edit { prefs ->
            val current = prefs[bestHigherLowerKey] ?: 0
            if (streak > current) prefs[bestHigherLowerKey] = streak
        }
    }

    suspend fun updateBestTriviaScore(score: Int) {
        context.marvelCodexDataStore.edit { prefs ->
            val current = prefs[bestTriviaKey] ?: 0
            if (score > current) prefs[bestTriviaKey] = score
        }
    }

    suspend fun toggleReadComic(comicId: String) {
        context.marvelCodexDataStore.edit { prefs ->
            val current = prefs[readComicIdsKey] ?: emptySet()
            prefs[readComicIdsKey] = if (comicId in current) current - comicId else current + comicId
        }
    }
}
