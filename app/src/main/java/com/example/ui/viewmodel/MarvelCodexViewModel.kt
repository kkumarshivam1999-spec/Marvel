package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.ArchiveBrowseMode
import com.example.data.model.MarvelCharacter
import com.example.data.model.MarvelCostume
import com.example.data.model.MarvelTeam
import com.example.data.model.SortOption
import com.example.data.model.WikiUniverseScope
import com.example.data.repository.FavoritesStore
import com.example.data.repository.MarvelRepository
import com.example.data.repository.OfficialRosterCursor
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class CodexTab(val label: String) {
    VAULT("Vault"),
    VERSUS("Versus"),
    SQUAD("Squad"),
    QUIZ("Quiz")
}

enum class OfficialSuitCategory(val label: String) {
    ALL("All 200+ Suits"),
    IRON_MAN("Iron Man Armors"),
    SPIDER_MAN("Spider-Man Suits"),
    AVENGERS("Avengers"),
    X_MEN("X-Men"),
    SYMBIOTES("Symbiotes"),
    VILLAINS_COSMIC("Villains & Cosmic")
}

data class OfficialCostumeItem(
    val character: MarvelCharacter,
    val costume: MarvelCostume
)

data class RandomSpotlightState(
    val character: MarvelCharacter,
    val costume: MarvelCostume,
    val isRolling: Boolean = false,
    val fromFull20kPool: Boolean = true
)

data class MarvelCodexUiState(
    val activeTab: CodexTab = CodexTab.VAULT,
    val browseMode: ArchiveBrowseMode = ArchiveBrowseMode.CURATED_ROSTER,
    val wikiScope: WikiUniverseScope = WikiUniverseScope.EARTH_616,
    val selectedSuitCategory: OfficialSuitCategory = OfficialSuitCategory.ALL,
    val isHydratingOfficialSuits: Boolean = false,
    val selectedLetter: String = "A",
    val earth616TotalCount: Int = 30_000,
    val allMultiverseTotalCount: Int = 100_000,
    val allCharacters: List<MarvelCharacter> = emptyList(),
    val filteredCharacters: List<MarvelCharacter> = emptyList(),
    val wikiDirectoryCharacters: List<MarvelCharacter> = emptyList(),
    val wikiContinueToken: String? = null,
    val isLoadingWikiDirectory: Boolean = false,
    val wikiSearchResults: List<MarvelCharacter> = emptyList(),
    val isSearchingWiki: Boolean = false,
    val searchQuery: String = "",
    val selectedTeam: MarvelTeam = MarvelTeam.ALL,
    val sortOption: SortOption = SortOption.FEATURED,
    val favoriteIds: Set<String> = emptySet(),
    val squadIds: List<String> = emptyList(),
    val squadName: String = "My Marvel Dream Team",
    val bestHigherLowerStreak: Int = 0,
    val bestTriviaScore: Int = 0,
    val readComicIds: Set<String> = emptySet(),
    val tierAssignments: Map<String, String> = emptyMap(),
    val tournamentsWon: Int = 0,
    val versusFighterAId: String = "iron-man",
    val versusCostumeAId: String = "im-hulkbuster",
    val versusFighterBId: String = "hulk",
    val versusCostumeBId: String = "hulk-gladiator",
    val selectedCharacter: MarvelCharacter? = null,
    val selectedCostumeId: String? = null,
    val isHydratingDossier: Boolean = false,
    val isLoadingCostumes: Boolean = false,
    val isLoadingMoreCostumes: Boolean = false,
    val isSyncingArchive: Boolean = true,
    val officialRosterTarget: Int = MarvelRepository.FULL_MARVEL_ARCHIVE_FALLBACK_COUNT,
    val hasMoreOfficialRoster: Boolean = true,
    val isLoadingMoreOfficialRoster: Boolean = false,
    val totalCostumeCount: Int = 0,
    val randomSpotlight: RandomSpotlightState? = null
) {
    val activeCostume: MarvelCostume?
        get() {
            val hero = selectedCharacter ?: return null
            return hero.costumes.firstOrNull { it.id == selectedCostumeId } ?: hero.defaultCostume
        }

    val squadMembers: List<MarvelCharacter>
        get() = squadIds.mapNotNull { id -> allCharacters.firstOrNull { it.id == id } }

    val versusFighterA: MarvelCharacter?
        get() = allCharacters.firstOrNull { it.id == versusFighterAId } ?: allCharacters.firstOrNull()

    val versusCostumeA: MarvelCostume?
        get() = versusFighterA?.let { ch ->
            ch.costumes.firstOrNull { it.id == versusCostumeAId } ?: ch.defaultCostume
        }

    val versusFighterB: MarvelCharacter?
        get() = allCharacters.firstOrNull { it.id == versusFighterBId } ?: allCharacters.getOrNull(1) ?: allCharacters.firstOrNull()

    val versusCostumeB: MarvelCostume?
        get() = versusFighterB?.let { ch ->
            ch.costumes.firstOrNull { it.id == versusCostumeBId } ?: ch.defaultCostume
        }

    val curatedOfficialCostumeCount: Int
        get() = allCharacters.filter { it.isFeatured }.sumOf { it.costumes.size }

    val displayedOfficialCostumes: List<OfficialCostumeItem>
        get() {
            val query = searchQuery.trim().lowercase()
            val featuredChars = allCharacters.filter { it.isFeatured }
            val allOfficial = featuredChars.flatMap { hero ->
                hero.costumes.map { suit -> OfficialCostumeItem(hero, suit) }
            }
            return allOfficial.filter { (hero, suit) ->
                val catOk = when (selectedSuitCategory) {
                    OfficialSuitCategory.ALL -> true
                    OfficialSuitCategory.IRON_MAN -> hero.id == "iron-man" || suit.name.contains("iron", ignoreCase = true) || suit.name.contains("armor", ignoreCase = true)
                    OfficialSuitCategory.SPIDER_MAN -> hero.id == "spider-man" || MarvelTeam.SPIDER_VERSE in hero.teams
                    OfficialSuitCategory.AVENGERS -> MarvelTeam.AVENGERS in hero.teams
                    OfficialSuitCategory.X_MEN -> MarvelTeam.X_MEN in hero.teams
                    OfficialSuitCategory.SYMBIOTES -> hero.id in setOf("venom", "carnage") || suit.name.contains("symbiote", ignoreCase = true)
                    OfficialSuitCategory.VILLAINS_COSMIC -> MarvelTeam.VILLAINS in hero.teams || MarvelTeam.COSMIC in hero.teams
                }
                if (!catOk) return@filter false
                if (query.isEmpty()) return@filter true
                suit.name.lowercase().contains(query) ||
                    hero.name.lowercase().contains(query) ||
                    suit.era.lowercase().contains(query) ||
                    suit.classification.lowercase().contains(query)
            }
        }

    val displayedCharacters: List<MarvelCharacter>
        get() {
            val trimmed = searchQuery.trim()
            if (trimmed.length >= 2) {
                val localMatches = filteredCharacters
                if (wikiSearchResults.isEmpty()) return localMatches
                val seenIds = localMatches.map { it.id }.toHashSet()
                val seenTitles = localMatches.mapNotNull { it.wikiPageTitle?.lowercase() }.toHashSet()
                val extraLiveMatches = wikiSearchResults.filter { candidate ->
                    val titleKey = candidate.wikiPageTitle?.lowercase()
                    candidate.id !in seenIds && (titleKey == null || titleKey !in seenTitles)
                }
                return localMatches + extraLiveMatches
            }
            return filteredCharacters
        }
}

class MarvelCodexViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = MarvelRepository()
    private val favoritesStore = FavoritesStore(application.applicationContext)

    private val _uiState = MutableStateFlow(MarvelCodexUiState())
    val uiState: StateFlow<MarvelCodexUiState> = _uiState.asStateFlow()

    private var rollJob: Job? = null
    private var wikiSearchJob: Job? = null
    private var wikiDirectoryJob: Job? = null
    private var hydrateJob: Job? = null
    private var costumeHydrateJob: Job? = null
    private var moreCostumesJob: Job? = null
    private var officialRosterJob: Job? = null
    private var officialRosterCursor: OfficialRosterCursor? = OfficialRosterCursor()

    init {
        val initial = repository.getInitialCuratedCharacters()
        _uiState.update { state ->
            state.copy(
                allCharacters = initial,
                filteredCharacters = applyFilters(
                    characters = initial,
                    query = state.searchQuery,
                    team = state.selectedTeam,
                    sort = state.sortOption,
                    favorites = state.favoriteIds
                ),
                totalCostumeCount = initial.sumOf { it.costumes.size },
                isSyncingArchive = true
            )
        }

        observeStoredPrefs()
        fetchLiveDatabaseCounts()
        syncFullMarvelArchive()
    }

    private fun observeStoredPrefs() {
        viewModelScope.launch {
            favoritesStore.prefsFlow.collect { stored ->
                _uiState.update { state ->
                    state.copy(
                        favoriteIds = stored.favoriteIds,
                        squadIds = stored.squadIds,
                        squadName = stored.squadName,
                        bestHigherLowerStreak = stored.bestHigherLowerStreak,
                        bestTriviaScore = stored.bestTriviaScore,
                        readComicIds = stored.readComicIds,
                        tierAssignments = stored.tierAssignments,
                        tournamentsWon = stored.tournamentsWon,
                        filteredCharacters = applyFilters(
                            characters = state.allCharacters,
                            query = state.searchQuery,
                            team = state.selectedTeam,
                            sort = state.sortOption,
                            favorites = stored.favoriteIds
                        )
                    )
                }
            }
        }
    }

    private fun syncFullMarvelArchive() {
        viewModelScope.launch {
            val result = repository.fetchCompleteMarvelArchive()
            result.onSuccess { completeList ->
                _uiState.update { state ->
                    state.copy(
                        allCharacters = completeList,
                        filteredCharacters = applyFilters(
                            characters = completeList,
                            query = state.searchQuery,
                            team = state.selectedTeam,
                            sort = state.sortOption,
                            favorites = state.favoriteIds
                        ),
                        totalCostumeCount = completeList.sumOf { it.costumes.size },
                        isSyncingArchive = false,
                        hasMoreOfficialRoster = officialRosterCursor != null
                    )
                }
            }.onFailure {
                _uiState.update { it.copy(isSyncingArchive = false) }
            }
            // Stream initial waves of official Marvel team/faction characters right away
            loadMoreOfficialRoster(waves = 3)
        }
    }

    fun loadMoreOfficialRoster(waves: Int = 1) {
        val currentState = _uiState.value
        if (currentState.isLoadingMoreOfficialRoster) return
        if (officialRosterCursor == null) {
            _uiState.update { it.copy(hasMoreOfficialRoster = false) }
            return
        }

        officialRosterJob?.cancel()
        officialRosterJob = viewModelScope.launch {
            _uiState.update { it.copy(isLoadingMoreOfficialRoster = true) }
            try {
                repeat(waves.coerceAtLeast(1)) {
                    val cursor = officialRosterCursor ?: return@repeat
                    val existing = _uiState.value.allCharacters

                    val existingNamesLower = existing.map { it.name.lowercase().trim() }.toSet()
                    val existingIds = existing.map { it.id }.toSet()

                    val batchResult = repository.fetchNextOfficialRosterBatch(
                        startCursor = cursor,
                        existingNamesLower = existingNamesLower,
                        existingIds = existingIds,
                        targetBatchSize = 60
                    )

                    val batch = batchResult.getOrNull() ?: return@repeat
                    officialRosterCursor = batch.nextCursor

                    if (batch.characters.isNotEmpty()) {
                        _uiState.update { state ->
                            val existingIdSet = state.allCharacters.map { it.id }.toHashSet()
                            val uniqueAdditions = batch.characters.filter { existingIdSet.add(it.id) }
                            val merged = state.allCharacters + uniqueAdditions
                            state.copy(
                                allCharacters = merged,
                                filteredCharacters = applyFilters(
                                    characters = merged,
                                    query = state.searchQuery,
                                    team = state.selectedTeam,
                                    sort = state.sortOption,
                                    favorites = state.favoriteIds
                                ),
                                totalCostumeCount = merged.sumOf { it.costumes.size },
                                hasMoreOfficialRoster = batch.nextCursor != null
                            )
                        }
                    }

                    if (batch.nextCursor == null) {
                        return@repeat
                    }
                }
            } finally {
                _uiState.update { state ->
                    state.copy(
                        isLoadingMoreOfficialRoster = false,
                        hasMoreOfficialRoster = officialRosterCursor != null
                    )
                }
            }
        }
    }

    private fun fetchLiveDatabaseCounts() {
        viewModelScope.launch {
            repository.fetchLiveDatabaseCounts().onSuccess { counts ->
                _uiState.update {
                    it.copy(
                        earth616TotalCount = counts.earth616Count,
                        allMultiverseTotalCount = counts.allMultiverseCount,
                        officialRosterTarget = counts.allMultiverseCount
                    )
                }
            }
        }
    }

    fun onSelectTab(tab: CodexTab) {
        _uiState.update { it.copy(activeTab = tab) }
    }

    // --- Versus Battle Mode Actions ---
    fun selectVersusFighterA(character: MarvelCharacter) {
        _uiState.update {
            it.copy(
                versusFighterAId = character.id,
                versusCostumeAId = character.defaultCostume.id
            )
        }
        if (!character.areFullCostumesLoaded) {
            hydrateCostumesSilently(character)
        }
    }

    fun selectVersusCostumeA(costumeId: String) {
        _uiState.update { it.copy(versusCostumeAId = costumeId) }
    }

    fun selectVersusFighterB(character: MarvelCharacter) {
        _uiState.update {
            it.copy(
                versusFighterBId = character.id,
                versusCostumeBId = character.defaultCostume.id
            )
        }
        if (!character.areFullCostumesLoaded) {
            hydrateCostumesSilently(character)
        }
    }

    fun selectVersusCostumeB(costumeId: String) {
        _uiState.update { it.copy(versusCostumeBId = costumeId) }
    }

    fun swapVersusFighters() {
        _uiState.update {
            it.copy(
                versusFighterAId = it.versusFighterBId,
                versusCostumeAId = it.versusCostumeBId,
                versusFighterBId = it.versusFighterAId,
                versusCostumeBId = it.versusCostumeAId
            )
        }
    }

    fun randomizeVersusMatchup() {
        val pool = _uiState.value.allCharacters
        if (pool.size < 2) return
        val pair = pool.shuffled().take(2)
        val heroA = pair[0]
        val heroB = pair[1]
        _uiState.update {
            it.copy(
                versusFighterAId = heroA.id,
                versusCostumeAId = heroA.costumes.random().id,
                versusFighterBId = heroB.id,
                versusCostumeBId = heroB.costumes.random().id
            )
        }
    }

    // --- Dream Team Squad Actions ---
    fun assignSquadSlot(slotIndex: Int, character: MarvelCharacter) {
        val current = _uiState.value.squadIds.toMutableList()
        current.remove(character.id)
        if (slotIndex < current.size) {
            current[slotIndex] = character.id
        } else {
            current.add(character.id)
        }
        val finalIds = current.take(6)
        viewModelScope.launch {
            favoritesStore.saveSquadIds(finalIds)
        }
    }

    fun removeFromSquad(characterId: String) {
        val updated = _uiState.value.squadIds.filterNot { it == characterId }
        viewModelScope.launch {
            favoritesStore.saveSquadIds(updated)
        }
    }

    fun updateSquadName(name: String) {
        _uiState.update { it.copy(squadName = name) }
        viewModelScope.launch {
            favoritesStore.saveSquadName(name)
        }
    }

    fun autoBuildRandomSquad() {
        val pool = _uiState.value.allCharacters
        if (pool.isEmpty()) return
        val featured = pool.filter { it.isFeatured }.shuffled()
        val others = pool.filterNot { it.isFeatured }.shuffled()
        val picked = (featured.take(4) + others.take(2)).distinctBy { it.id }.take(6).map { it.id }
        viewModelScope.launch {
            favoritesStore.saveSquadIds(picked)
        }
    }

    fun clearSquad() {
        viewModelScope.launch {
            favoritesStore.saveSquadIds(emptyList())
        }
    }

    // --- Quiz & Reading Guide Actions ---
    fun recordHigherLowerStreak(streak: Int) {
        viewModelScope.launch {
            favoritesStore.updateBestHigherLowerStreak(streak)
        }
    }

    fun recordTriviaScore(score: Int) {
        viewModelScope.launch {
            favoritesStore.updateBestTriviaScore(score)
        }
    }

    fun toggleReadComic(comicId: String) {
        viewModelScope.launch {
            favoritesStore.toggleReadComic(comicId)
        }
    }

    // --- Custom S–D Tier List & Tournament Actions ---
    fun assignCharacterToTier(characterId: String, tier: String) {
        val updated = _uiState.value.tierAssignments.toMutableMap()
        updated[characterId] = tier
        viewModelScope.launch {
            favoritesStore.saveTierAssignments(updated)
        }
    }

    fun removeCharacterFromTier(characterId: String) {
        val updated = _uiState.value.tierAssignments.toMutableMap()
        updated.remove(characterId)
        viewModelScope.launch {
            favoritesStore.saveTierAssignments(updated)
        }
    }

    fun autoRankTierList() {
        val featured = _uiState.value.allCharacters
            .filter { it.isFeatured }
            .ifEmpty { _uiState.value.allCharacters.take(20) }
            .sortedByDescending { it.baseStats.overallRating }
            .take(18)
        if (featured.isEmpty()) return

        val ranked = buildMap {
            featured.forEachIndexed { idx, hero ->
                val rating = hero.baseStats.overallRating
                val tier = when {
                    rating >= 88 || idx < 3 -> "S"
                    rating >= 80 || idx < 7 -> "A"
                    rating >= 72 || idx < 11 -> "B"
                    rating >= 64 || idx < 15 -> "C"
                    else -> "D"
                }
                put(hero.id, tier)
            }
        }
        viewModelScope.launch {
            favoritesStore.saveTierAssignments(ranked)
        }
    }

    fun clearTierList() {
        viewModelScope.launch {
            favoritesStore.saveTierAssignments(emptyMap())
        }
    }

    fun recordTournamentCompleted() {
        viewModelScope.launch {
            favoritesStore.incrementTournamentsWon()
        }
    }

    private var officialSuitsVaultHydrated = false

    // --- Vault Browse & Search Actions ---
    fun onSelectBrowseMode(mode: ArchiveBrowseMode) {
        _uiState.update { it.copy(browseMode = mode) }
        if (mode == ArchiveBrowseMode.OFFICIAL_COSTUMES && !officialSuitsVaultHydrated) {
            hydrateTopOfficialSuitPhotos()
        }
    }

    fun onSelectSuitCategory(category: OfficialSuitCategory) {
        _uiState.update { it.copy(selectedSuitCategory = category) }
        if (!officialSuitsVaultHydrated) {
            hydrateTopOfficialSuitPhotos()
        }
    }

    private fun hydrateTopOfficialSuitPhotos() {
        officialSuitsVaultHydrated = true
        viewModelScope.launch {
            _uiState.update { it.copy(isHydratingOfficialSuits = true) }
            val priorityIds = listOf(
                "iron-man", "spider-man", "captain-america", "thor",
                "wolverine", "hulk", "black-panther", "venom", "doctor-doom", "deadpool"
            )
            val targets = _uiState.value.allCharacters.filter { it.id in priorityIds && !it.areFullCostumesLoaded }
            targets.forEach { hero ->
                repository.fetchCompleteCostumesForCharacter(hero).onSuccess { enriched ->
                    applyUpdatedCharacter(enriched, clearDossierLoading = false, clearCostumeLoading = false)
                }
            }
            _uiState.update { it.copy(isHydratingOfficialSuits = false) }
        }
    }

    fun onSelectWikiScope(scope: WikiUniverseScope) {
        if (_uiState.value.wikiScope == scope) return
        _uiState.update {
            it.copy(
                wikiScope = scope,
                wikiDirectoryCharacters = emptyList(),
                wikiContinueToken = null
            )
        }
        loadWikiDirectory(reset = true)
    }

    fun onSelectLetter(letter: String) {
        if (_uiState.value.selectedLetter == letter && _uiState.value.wikiDirectoryCharacters.isNotEmpty()) return
        _uiState.update {
            it.copy(
                selectedLetter = letter,
                wikiDirectoryCharacters = emptyList(),
                wikiContinueToken = null
            )
        }
        loadWikiDirectory(reset = true)
    }

    fun loadMoreWikiDirectory() {
        val state = _uiState.value
        if (state.isLoadingWikiDirectory || state.wikiContinueToken == null) return
        loadWikiDirectory(reset = false)
    }

    private fun loadWikiDirectory(reset: Boolean) {
        wikiDirectoryJob?.cancel()
        wikiDirectoryJob = viewModelScope.launch {
            val state = _uiState.value
            _uiState.update { it.copy(isLoadingWikiDirectory = true) }

            val result = repository.fetchWikiDirectoryPage(
                categoryTitle = state.wikiScope.categoryTitle,
                letterPrefix = if (reset) state.selectedLetter else null,
                continueToken = if (reset) null else state.wikiContinueToken
            )

            result.onSuccess { batch ->
                _uiState.update { current ->
                    val merged = if (reset) {
                        batch.characters
                    } else {
                        (current.wikiDirectoryCharacters + batch.characters).distinctBy { it.id }
                    }
                    current.copy(
                        wikiDirectoryCharacters = merged,
                        wikiContinueToken = batch.nextContinueToken,
                        isLoadingWikiDirectory = false
                    )
                }
            }.onFailure {
                _uiState.update { it.copy(isLoadingWikiDirectory = false) }
            }
        }
    }

    fun onSearchQueryChange(query: String) {
        _uiState.update { state ->
            state.copy(
                searchQuery = query,
                filteredCharacters = applyFilters(
                    characters = state.allCharacters,
                    query = query,
                    team = state.selectedTeam,
                    sort = state.sortOption,
                    favorites = state.favoriteIds
                ),
                wikiSearchResults = if (query.trim().length < 2) emptyList() else state.wikiSearchResults
            )
        }

        wikiSearchJob?.cancel()
        val trimmed = query.trim()
        if (trimmed.length >= 2) {
            wikiSearchJob = viewModelScope.launch {
                _uiState.update { it.copy(isSearchingWiki = true) }
                delay(320L)
                val result = repository.searchFullMarvelDatabase(trimmed)
                result.onSuccess { matches ->
                    _uiState.update { it.copy(wikiSearchResults = matches, isSearchingWiki = false) }
                }.onFailure {
                    _uiState.update { it.copy(isSearchingWiki = false) }
                }
            }
        } else {
            _uiState.update { it.copy(isSearchingWiki = false) }
        }
    }

    fun onSelectTeam(team: MarvelTeam) {
        _uiState.update { state ->
            state.copy(
                browseMode = ArchiveBrowseMode.CURATED_ROSTER,
                selectedTeam = team,
                filteredCharacters = applyFilters(
                    characters = state.allCharacters,
                    query = state.searchQuery,
                    team = team,
                    sort = state.sortOption,
                    favorites = state.favoriteIds
                )
            )
        }
    }

    fun onSelectSort(sort: SortOption) {
        _uiState.update { state ->
            state.copy(
                sortOption = sort,
                filteredCharacters = applyFilters(
                    characters = state.allCharacters,
                    query = state.searchQuery,
                    team = state.selectedTeam,
                    sort = sort,
                    favorites = state.favoriteIds
                )
            )
        }
    }

    fun onToggleFavorite(characterId: String) {
        viewModelScope.launch {
            favoritesStore.toggleFavorite(characterId)
        }
    }

    fun openCharacter(character: MarvelCharacter, costumeId: String? = null) {
        // Use latest cached version from allCharacters if it already has full costumes loaded
        val latest = _uiState.value.allCharacters.firstOrNull { it.id == character.id }
            ?.takeIf { it.areFullCostumesLoaded }
            ?: character

        _uiState.update {
            it.copy(
                selectedCharacter = latest,
                selectedCostumeId = costumeId ?: latest.defaultCostume.id,
                randomSpotlight = null,
                isHydratingDossier = !latest.isWikiDetailLoaded,
                isLoadingCostumes = !latest.areFullCostumesLoaded,
                isLoadingMoreCostumes = false
            )
        }

        if (!latest.isWikiDetailLoaded && latest.wikiPageTitle != null) {
            hydrateWikiCharacter(latest)
        } else if (!latest.areFullCostumesLoaded) {
            hydrateCompleteCostumes(latest)
        }
    }

    private fun hydrateWikiCharacter(character: MarvelCharacter) {
        hydrateJob?.cancel()
        costumeHydrateJob?.cancel()
        hydrateJob = viewModelScope.launch {
            _uiState.update { it.copy(isHydratingDossier = true, isLoadingCostumes = true) }
            repository.fetchFullWikiCharacterDossier(character).onSuccess { enriched ->
                applyUpdatedCharacter(enriched, clearDossierLoading = true, clearCostumeLoading = true)
            }.onFailure {
                _uiState.update { it.copy(isHydratingDossier = false, isLoadingCostumes = false) }
            }
        }
    }

    private fun hydrateCompleteCostumes(character: MarvelCharacter) {
        costumeHydrateJob?.cancel()
        costumeHydrateJob = viewModelScope.launch {
            _uiState.update { it.copy(isLoadingCostumes = true) }
            repository.fetchCompleteCostumesForCharacter(character).onSuccess { enriched ->
                applyUpdatedCharacter(enriched, clearDossierLoading = false, clearCostumeLoading = true)
            }.onFailure {
                _uiState.update { it.copy(isLoadingCostumes = false) }
            }
        }
    }

    private fun hydrateCostumesSilently(character: MarvelCharacter) {
        viewModelScope.launch {
            repository.fetchCompleteCostumesForCharacter(character).onSuccess { enriched ->
                applyUpdatedCharacter(enriched, clearDossierLoading = false, clearCostumeLoading = false)
            }
        }
    }

    fun loadMoreCostumesForCurrentCharacter() {
        val current = _uiState.value.selectedCharacter ?: return
        if (_uiState.value.isLoadingMoreCostumes || current.costumesContinueToken == null) return

        moreCostumesJob?.cancel()
        moreCostumesJob = viewModelScope.launch {
            _uiState.update { it.copy(isLoadingMoreCostumes = true) }
            repository.fetchMoreCostumesForCharacter(current).onSuccess { updated ->
                applyUpdatedCharacter(updated, clearDossierLoading = false, clearCostumeLoading = false)
                _uiState.update { it.copy(isLoadingMoreCostumes = false) }
            }.onFailure {
                _uiState.update { it.copy(isLoadingMoreCostumes = false) }
            }
        }
    }

    private fun applyUpdatedCharacter(
        enriched: MarvelCharacter,
        clearDossierLoading: Boolean,
        clearCostumeLoading: Boolean
    ) {
        _uiState.update { state ->
            val updatedSelected = if (state.selectedCharacter?.id == enriched.id) enriched else state.selectedCharacter
            val updatedCostumeId = if (state.selectedCharacter?.id == enriched.id) {
                enriched.costumes.firstOrNull { it.id == state.selectedCostumeId }?.id
                    ?: enriched.defaultCostume.id
            } else {
                state.selectedCostumeId
            }
            val updatedAll = state.allCharacters.map { if (it.id == enriched.id) enriched else it }
            state.copy(
                selectedCharacter = updatedSelected,
                selectedCostumeId = updatedCostumeId,
                isHydratingDossier = if (clearDossierLoading) false else state.isHydratingDossier,
                isLoadingCostumes = if (clearCostumeLoading) false else state.isLoadingCostumes,
                allCharacters = updatedAll,
                filteredCharacters = applyFilters(
                    characters = updatedAll,
                    query = state.searchQuery,
                    team = state.selectedTeam,
                    sort = state.sortOption,
                    favorites = state.favoriteIds
                ),
                totalCostumeCount = updatedAll.sumOf { it.costumes.size },
                wikiDirectoryCharacters = state.wikiDirectoryCharacters.map {
                    if (it.id == enriched.id) enriched else it
                },
                wikiSearchResults = state.wikiSearchResults.map {
                    if (it.id == enriched.id) enriched else it
                }
            )
        }
    }

    fun closeCharacter() {
        hydrateJob?.cancel()
        costumeHydrateJob?.cancel()
        moreCostumesJob?.cancel()
        _uiState.update {
            it.copy(
                selectedCharacter = null,
                selectedCostumeId = null,
                isHydratingDossier = false,
                isLoadingCostumes = false,
                isLoadingMoreCostumes = false
            )
        }
    }

    fun selectCostume(costumeId: String) {
        _uiState.update { it.copy(selectedCostumeId = costumeId) }
    }

    fun selectRandomCostumeForCurrentCharacter() {
        val hero = _uiState.value.selectedCharacter ?: return
        if (hero.costumes.size <= 1) return
        val currentId = _uiState.value.selectedCostumeId
        val candidates = hero.costumes.filter { it.id != currentId }
        val nextCostume = candidates.randomOrNull() ?: hero.defaultCostume
        _uiState.update { it.copy(selectedCostumeId = nextCostume.id) }
    }

    fun triggerRandomHeroSpotlight(fromFull20k: Boolean = true) {
        val localPool = _uiState.value.allCharacters
        if (localPool.isEmpty()) return

        rollJob?.cancel()
        rollJob = viewModelScope.launch {
            val livePickDeferred = async {
                repository.fetchRandomFrom20kDatabase("Category:Characters").getOrNull()
            }

            repeat(7) { step ->
                val previewHero = localPool.random()
                val previewSuit = previewHero.costumes.random()
                _uiState.update {
                    it.copy(
                        randomSpotlight = RandomSpotlightState(
                            character = previewHero,
                            costume = previewSuit,
                            isRolling = true,
                            fromFull20kPool = true
                        )
                    )
                }
                delay(70L + step * 20L)
            }

            val currentId = _uiState.value.randomSpotlight?.character?.id
            val liveHero = livePickDeferred.await()
            val finalHero = liveHero
                ?: localPool.filter { it.id != currentId }.ifEmpty { localPool }.random()
            val finalSuit = finalHero.costumes.random()
            _uiState.update {
                it.copy(
                    randomSpotlight = RandomSpotlightState(
                        character = finalHero,
                        costume = finalSuit,
                        isRolling = false,
                        fromFull20kPool = liveHero != null
                    )
                )
            }
        }
    }

    fun jumpToRandomCharacterDirectly() {
        val localPool = _uiState.value.allCharacters
        if (localPool.isEmpty()) return

        rollJob?.cancel()
        rollJob = viewModelScope.launch {
            val liveHero = repository.fetchRandomFrom20kDatabase("Category:Characters").getOrNull()
            val picked = liveHero
                ?: localPool.filter { it.id != _uiState.value.selectedCharacter?.id }
                    .ifEmpty { localPool }
                    .random()
            openCharacter(picked, picked.costumes.random().id)
        }
    }

    fun dismissRandomSpotlight() {
        rollJob?.cancel()
        _uiState.update { it.copy(randomSpotlight = null) }
    }

    fun openRandomSpotlightDossier() {
        val spotlight = _uiState.value.randomSpotlight ?: return
        rollJob?.cancel()
        openCharacter(spotlight.character, spotlight.costume.id)
    }

    private fun applyFilters(
        characters: List<MarvelCharacter>,
        query: String,
        team: MarvelTeam,
        sort: SortOption,
        favorites: Set<String>
    ): List<MarvelCharacter> {
        val trimmed = query.trim().lowercase()
        val filtered = characters.filter { hero ->
            val teamMatches = when (team) {
                MarvelTeam.ALL -> true
                MarvelTeam.FAVORITES -> hero.id in favorites
                else -> team in hero.teams
            }
            if (!teamMatches) return@filter false

            if (trimmed.isEmpty()) return@filter true

            hero.name.lowercase().contains(trimmed) ||
                hero.realName.lowercase().contains(trimmed) ||
                hero.groupAffiliation.lowercase().contains(trimmed) ||
                hero.aliases.any { it.lowercase().contains(trimmed) } ||
                hero.costumes.any { it.name.lowercase().contains(trimmed) || it.classification.lowercase().contains(trimmed) }
        }

        return when (sort) {
            SortOption.FEATURED -> filtered.sortedWith(
                compareByDescending<MarvelCharacter> { it.isFeatured }
                    .thenByDescending { it.costumes.size }
                    .thenByDescending { it.baseStats.overallRating }
            )
            SortOption.POWER_HIGH -> filtered.sortedByDescending { it.baseStats.overallRating }
            SortOption.NAME_AZ -> filtered.sortedBy { it.name.lowercase() }
            SortOption.MOST_COSTUMES -> filtered.sortedWith(
                compareByDescending<MarvelCharacter> { it.costumes.size }
                    .thenByDescending { it.baseStats.overallRating }
            )
        }
    }
}
