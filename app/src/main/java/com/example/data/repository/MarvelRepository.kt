package com.example.data.repository

import com.example.data.catalog.CuratedMarvelCatalogPart1
import com.example.data.catalog.CuratedMarvelCatalogPart2
import com.example.data.catalog.OfficialMarvelCostumesExpansion
import com.example.data.model.AbilityStats
import com.example.data.model.CharacterAlignment
import com.example.data.model.MarvelCharacter
import com.example.data.model.MarvelCostume
import com.example.data.model.MarvelTeam
import com.example.data.model.StatModifiers
import com.example.data.remote.MarvelCostumeWikiMapper
import com.example.data.remote.MarvelWikiApiService
import com.example.data.remote.MarvelWikiParser
import com.example.data.remote.ResolvedWikiImage
import com.example.data.remote.SuperheroApiService
import com.example.data.remote.SuperheroDto
import com.example.data.remote.WikiCostumeSourceSpec
import com.example.data.remote.WikiPageDto
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import java.util.concurrent.ConcurrentHashMap

data class WikiDirectoryBatch(
    val characters: List<MarvelCharacter>,
    val nextContinueToken: String?
)

data class OfficialRosterCursor(
    val categoryIndex: Int = 0,
    val continueToken: String? = null
)

data class OfficialRosterBatch(
    val characters: List<MarvelCharacter>,
    val nextCursor: OfficialRosterCursor?
)

data class MarvelArchiveCounts(
    val earth616Count: Int,
    val allMultiverseCount: Int
)

private data class OfficialCategorySource(
    val categoryTitle: String,
    val teamHint: MarvelTeam,
    val alignmentHint: CharacterAlignment? = null
)

class MarvelRepository(
    private val apiService: SuperheroApiService = SuperheroApiService.create(),
    private val wikiApiService: MarvelWikiApiService = MarvelWikiApiService.create()
) {
    companion object {
        const val FULL_MARVEL_ARCHIVE_FALLBACK_COUNT = 107_000
    }

    private val curatedRoster: List<MarvelCharacter> =
        OfficialMarvelCostumesExpansion.enrichCuratedRoster(
            CuratedMarvelCatalogPart1.characters + CuratedMarvelCatalogPart2.characters
        )

    private val enrichedWikiCache = ConcurrentHashMap<String, MarvelCharacter>()
    private val completeCostumesCache = ConcurrentHashMap<String, MarvelCharacter>()

    /**
     * Ordered list of official Marvel Database team & faction categories first (so iconic
     * Avengers, X-Men, Fantastic Four, Guardians, Villains, and Mutants appear first),
     * followed by the complete `Category:Characters` archive covering all 107,000+ Marvel characters.
     */
    private val officialArchiveCategories = listOf(
        OfficialCategorySource("Category:Avengers (Earth-616)/Members", MarvelTeam.AVENGERS, CharacterAlignment.HERO),
        OfficialCategorySource("Category:X-Men (Earth-616)/Members", MarvelTeam.X_MEN, CharacterAlignment.HERO),
        OfficialCategorySource("Category:Fantastic Four (Earth-616)/Members", MarvelTeam.AVENGERS, CharacterAlignment.HERO),
        OfficialCategorySource("Category:Guardians of the Galaxy (Earth-616)/Members", MarvelTeam.COSMIC, CharacterAlignment.HERO),
        OfficialCategorySource("Category:Defenders (Earth-616)/Members", MarvelTeam.DEFENDERS, CharacterAlignment.HERO),
        OfficialCategorySource("Category:Sinister Six (Earth-616)/Members", MarvelTeam.VILLAINS, CharacterAlignment.VILLAIN),
        OfficialCategorySource("Category:Thunderbolts (Earth-616)/Members", MarvelTeam.AVENGERS, CharacterAlignment.ANTI_HERO),
        OfficialCategorySource("Category:X-Force (Earth-616)/Members", MarvelTeam.X_MEN, CharacterAlignment.ANTI_HERO),
        OfficialCategorySource("Category:New Mutants (Earth-616)/Members", MarvelTeam.X_MEN, CharacterAlignment.HERO),
        OfficialCategorySource("Category:Masters of Evil (Earth-616)/Members", MarvelTeam.VILLAINS, CharacterAlignment.VILLAIN),
        OfficialCategorySource("Category:Brotherhood of Evil Mutants (Earth-616)/Members", MarvelTeam.VILLAINS, CharacterAlignment.VILLAIN),
        OfficialCategorySource("Category:S.H.I.E.L.D. (Earth-616)/Members", MarvelTeam.AVENGERS, CharacterAlignment.HERO),
        OfficialCategorySource("Category:Hydra (Earth-616)/Members", MarvelTeam.VILLAINS, CharacterAlignment.VILLAIN),
        OfficialCategorySource("Category:Asgardians", MarvelTeam.COSMIC, null),
        OfficialCategorySource("Category:Mutants", MarvelTeam.X_MEN, null),
        OfficialCategorySource("Category:Heroes", MarvelTeam.AVENGERS, CharacterAlignment.HERO),
        OfficialCategorySource("Category:Villains", MarvelTeam.VILLAINS, CharacterAlignment.VILLAIN),
        OfficialCategorySource("Category:Earth-616/Characters", MarvelTeam.AVENGERS, null),
        OfficialCategorySource("Category:Characters", MarvelTeam.ALL, null)
    )

    private val randomPrefixes = listOf(
        "A", "Al", "An", "Ar", "B", "Ba", "Be", "Bl", "Br", "C", "Ca", "Ch", "Cl", "Co", "Cr",
        "D", "Da", "De", "Do", "Dr", "E", "El", "En", "F", "Fa", "Fi", "Fr", "G", "Ga", "Ge",
        "Gl", "Gr", "H", "Ha", "He", "Ho", "Hu", "I", "Ir", "J", "Ja", "Je", "Jo", "K", "Ka",
        "Ke", "Ki", "Kr", "L", "La", "Le", "Li", "Lo", "Lu", "M", "Ma", "Me", "Mi", "Mo", "Mu",
        "N", "Na", "Ne", "Ni", "No", "O", "Or", "P", "Pa", "Pe", "Ph", "Pr", "Q", "R", "Ra",
        "Re", "Ri", "Ro", "Ru", "S", "Sa", "Sc", "Se", "Sh", "Si", "Sk", "Sp", "St", "Su",
        "T", "Ta", "Te", "Th", "Ti", "To", "Tr", "U", "V", "Va", "Ve", "Vi", "W", "Wa", "We",
        "Wh", "Wi", "Wo", "X", "Y", "Z"
    )

    fun getInitialCuratedCharacters(): List<MarvelCharacter> = curatedRoster

    suspend fun fetchCompleteMarvelArchive(): Result<List<MarvelCharacter>> = withContext(Dispatchers.IO) {
        runCatching {
            val allDtos = apiService.getAllSuperheroes()
            val marvelDtos = allDtos.filter { dto -> isMarvelPublisher(dto.biography?.publisher) }

            val curatedByApiId = curatedRoster.mapNotNull { ch -> ch.apiId?.let { it to ch } }.toMap()
            val curatedNamesLower = curatedRoster.map { it.name.lowercase() }.toSet()

            val extraMarvelCharacters = marvelDtos
                .filter { dto ->
                    dto.id !in curatedByApiId && dto.name.lowercase() !in curatedNamesLower
                }
                .map { dto -> mapDtoToMarvelCharacter(dto) }
                .sortedByDescending { it.baseStats.overallRating }

            curatedRoster + extraMarvelCharacters
        }
    }

    /**
     * Fetches the next batch of Marvel characters progressing across iconic official team &
     * faction categories first (with portrait verification) and then continuing seamlessly
     * through the full 107,000+ `Category:Characters` Marvel Database archive with no cap.
     */
    suspend fun fetchNextOfficialRosterBatch(
        startCursor: OfficialRosterCursor,
        existingNamesLower: Set<String>,
        existingIds: Set<String>,
        targetBatchSize: Int = 60
    ): Result<OfficialRosterBatch> = withContext(Dispatchers.IO) {
        runCatching {
            if (startCursor.categoryIndex >= officialArchiveCategories.size) {
                return@runCatching OfficialRosterBatch(emptyList(), null)
            }

            val collected = mutableListOf<MarvelCharacter>()
            val seenNames = existingNamesLower.toMutableSet()
            val seenIds = existingIds.toMutableSet()

            var catIdx = startCursor.categoryIndex
            var token = startCursor.continueToken
            var requestsMade = 0

            while (catIdx < officialArchiveCategories.size && collected.size < targetBatchSize && requestsMade < 6) {
                val source = officialArchiveCategories[catIdx]
                val isFullOpenArchive = source.categoryTitle == "Category:Characters"
                requestsMade++

                val response = runCatching {
                    wikiApiService.getCategoryCharacters(
                        categoryTitle = source.categoryTitle,
                        limit = 50,
                        startPrefix = null,
                        continueToken = token
                    )
                }.getOrNull()

                if (response == null) {
                    catIdx++
                    token = null
                    continue
                }

                val pages = response.query?.pages.orEmpty()
                for (page in pages) {
                    if (collected.size >= targetBatchSize) break
                    val rawTitle = page.title.orEmpty()
                    if (!isFullOpenArchive) {
                        // Keep initial iconic team waves high-signal with real comic portraits
                        if (rawTitle.contains("TRN", ignoreCase = true)) continue
                        if (page.thumbnail?.source.isNullOrBlank()) continue
                    }

                    val parsed = MarvelWikiParser.toPreviewCharacter(page) ?: continue
                    val nameKey = parsed.name.lowercase().trim()
                    if (nameKey.length < 2 || parsed.id in seenIds) continue
                    // Deduplicate by name in curated team waves, by unique page ID in full 107k+ archive
                    if (!isFullOpenArchive && nameKey in seenNames) continue

                    val mergedTeams = if (source.teamHint == MarvelTeam.ALL) {
                        parsed.teams
                    } else {
                        (listOf(source.teamHint) + parsed.teams).distinct()
                    }
                    val mergedAlignment = source.alignmentHint ?: parsed.alignment
                    val polished = parsed.copy(
                        teams = mergedTeams,
                        alignment = mergedAlignment,
                        title = if (source.teamHint == MarvelTeam.ALL) {
                            parsed.universe
                        } else {
                            "${parsed.universe} • ${source.teamHint.label}"
                        }
                    )

                    seenNames.add(nameKey)
                    seenIds.add(polished.id)
                    collected.add(polished)
                }

                val nextToken = response.continueData?.gcmcontinue
                if (nextToken != null) {
                    token = nextToken
                } else {
                    catIdx++
                    token = null
                }
            }

            val nextCursor = if (catIdx < officialArchiveCategories.size) {
                OfficialRosterCursor(categoryIndex = catIdx, continueToken = token)
            } else {
                null
            }

            OfficialRosterBatch(
                characters = collected,
                nextCursor = nextCursor
            )
        }
    }

    suspend fun fetchLiveDatabaseCounts(): Result<MarvelArchiveCounts> = withContext(Dispatchers.IO) {
        runCatching {
            val response = wikiApiService.getCategoryInfo()
            val pages = response.query?.pages.orEmpty()
            val earth616 = pages.firstOrNull { it.title?.contains("Earth-616", ignoreCase = true) == true }
                ?.categoryinfo?.pages ?: 38_000
            val allMultiverse = pages.firstOrNull { it.title?.equals("Category:Characters", ignoreCase = true) == true }
                ?.categoryinfo?.pages ?: FULL_MARVEL_ARCHIVE_FALLBACK_COUNT
            MarvelArchiveCounts(
                earth616Count = earth616.coerceAtLeast(38_000),
                allMultiverseCount = allMultiverse.coerceAtLeast(FULL_MARVEL_ARCHIVE_FALLBACK_COUNT)
            )
        }
    }

    suspend fun fetchWikiDirectoryPage(
        categoryTitle: String,
        letterPrefix: String? = null,
        continueToken: String? = null
    ): Result<WikiDirectoryBatch> = withContext(Dispatchers.IO) {
        runCatching {
            val response = wikiApiService.getCategoryCharacters(
                categoryTitle = categoryTitle,
                limit = 36,
                startPrefix = if (continueToken == null) letterPrefix else null,
                continueToken = continueToken
            )
            val characters = response.query?.pages.orEmpty()
                .mapNotNull { MarvelWikiParser.toPreviewCharacter(it) }
                .sortedBy { it.name.lowercase() }

            WikiDirectoryBatch(
                characters = characters,
                nextContinueToken = response.continueData?.gcmcontinue
            )
        }
    }

    suspend fun searchFullMarvelDatabase(query: String): Result<List<MarvelCharacter>> = withContext(Dispatchers.IO) {
        runCatching {
            val cleanQuery = query.trim()
            if (cleanQuery.length < 2) return@runCatching emptyList()

            val broadResp = wikiApiService.searchMarvelCharacters(
                searchQuery = cleanQuery,
                limit = 32
            )
            val broadResults = broadResp.query?.pages.orEmpty()
                .mapNotNull { MarvelWikiParser.toPreviewCharacter(it) }

            val combined = if (broadResults.size < 12) {
                val earthResp = wikiApiService.searchMarvelCharacters(
                    searchQuery = "$cleanQuery Earth-616",
                    limit = 20
                )
                val earthResults = earthResp.query?.pages.orEmpty()
                    .mapNotNull { MarvelWikiParser.toPreviewCharacter(it) }
                (broadResults + earthResults).distinctBy { it.id }
            } else {
                broadResults
            }

            // Rank characters with images and direct name matches higher
            combined.sortedWith(
                compareByDescending<MarvelCharacter> { it.name.equals(cleanQuery, ignoreCase = true) }
                    .thenByDescending { it.name.startsWith(cleanQuery, ignoreCase = true) }
                    .thenByDescending { it.imageUrl.isNotBlank() }
                    .thenBy { it.name.lowercase() }
            )
        }
    }

    suspend fun fetchFullWikiCharacterDossier(character: MarvelCharacter): Result<MarvelCharacter> =
        withContext(Dispatchers.IO) {
            runCatching {
                enrichedWikiCache[character.id]?.let { return@runCatching it }
                val wikiTitle = character.wikiPageTitle ?: return@runCatching character

                val fullResp = wikiApiService.getFullCharacterPage(title = wikiTitle)
                val page = fullResp.query?.pages?.firstOrNull()
                    ?: return@runCatching character.copy(isWikiDetailLoaded = true)

                val imageFileTitles = MarvelWikiParser.filterCharacterImageTitles(page.images)
                val galleryPairs: List<Pair<String, String>> = resolveFileTitlesInBatches(imageFileTitles)
                    .map { it.fileTitle to it.imageUrl }

                val enriched = MarvelWikiParser.enrichWithFullWikiPage(
                    base = character,
                    page = page,
                    galleryUrls = galleryPairs
                )
                // Immediately expand with complete real-picture costume gallery & categories
                val withFullCostumes = fetchCompleteCostumesForCharacter(enriched).getOrDefault(enriched)
                enrichedWikiCache[character.id] = withFullCostumes
                withFullCostumes
            }
        }

    /**
     * Fetches EVERY available real-picture Marvel costume, armor model, and comic appearance
     * for ANY character (curated flagship, 380+ API hero, or 100,000+ Wiki character)
     * directly from Marvel Database categories, character image categories, `/Gallery` subpages,
     * and suit articles.
     */
    suspend fun fetchCompleteCostumesForCharacter(character: MarvelCharacter): Result<MarvelCharacter> =
        withContext(Dispatchers.IO) {
            runCatching {
                completeCostumesCache[character.id]?.let { return@runCatching it }

                val spec = resolveCostumeSourceSpec(character)
                    ?: return@runCatching character.copy(areFullCostumesLoaded = true)

                val wikiTitle = spec.wikiPageTitle

                coroutineScope {
                    // 1. Dedicated suit/armor categories (e.g. Category:Iron Man Armor, Category:Spider-Man Suits)
                    val categoryCostumeDeferred = spec.costumeCategories.map { cat ->
                        async {
                            runCatching {
                                cat to wikiApiService.getCategoryCostumePages(
                                    categoryTitle = cat,
                                    limit = 50
                                )
                            }.getOrNull()
                        }
                    }

                    // 2. Character's official Marvel Database Image Category (returns up to 50 real photos directly!)
                    val primaryImageCategory = "Category:$wikiTitle/Images"
                    val imageCatTargets = (listOf(primaryImageCategory) + spec.extraImageCategories).distinct()
                    val imageCategoryDeferred = imageCatTargets.map { imgCat ->
                        async {
                            runCatching {
                                imgCat to wikiApiService.getCategoryImages(
                                    categoryTitle = imgCat,
                                    limit = 50
                                )
                            }.getOrNull()
                        }
                    }

                    // 3. Character's /Gallery subpage (gives human-curated costume captions + extra files)
                    val gallerySubpageDeferred = async {
                        runCatching {
                            wikiApiService.getCharacterGalleryPage(title = "$wikiTitle/Gallery")
                        }.getOrNull()
                    }

                    // 4. Main character page images (fallback if image category is sparse)
                    val mainPageDeferred = async {
                        runCatching {
                            wikiApiService.getFullCharacterPage(title = wikiTitle)
                        }.getOrNull()
                    }

                    // 5. Targeted suit / armor / costume article searches
                    val searchQueries = spec.suitSearchQueries.take(3)
                    val searchDeferred = searchQueries.map { q ->
                        async {
                            runCatching {
                                wikiApiService.searchMarvelCharacters(searchQuery = q, limit = 25)
                            }.getOrNull()
                        }
                    }

                    val catResponses = categoryCostumeDeferred.awaitAll().filterNotNull()
                    val imgCatResponses = imageCategoryDeferred.awaitAll().filterNotNull()
                    val galleryPage = gallerySubpageDeferred.await()?.query?.pages?.firstOrNull()
                    val mainPage = mainPageDeferred.await()?.query?.pages?.firstOrNull()
                    val searchResponses = searchDeferred.awaitAll().filterNotNull()

                    // Track pagination token so the user can load 100% of costumes even beyond 50!
                    var continueToken: String? = null
                    var continueCategory: String? = null

                    val articlePages = mutableListOf<WikiPageDto>()
                    catResponses.forEach { (catTitle, resp) ->
                        val pages = resp.query?.pages.orEmpty()
                        articlePages.addAll(pages)
                        if (continueToken == null && resp.continueData?.gcmcontinue != null) {
                            continueToken = resp.continueData.gcmcontinue
                            continueCategory = "cat:$catTitle"
                        }
                    }

                    // Add suit/armor search results that look like real costumes/armors/suits
                    val costumeKeywords = listOf("armor", "suit", "costume", "uniform", "habit", "symbiote", "buster", "model", "mark", "iron", "stealth", "noir", "2099", "x-force", "phoenix", "weapon", "god", "king", "maestro", "ronin", "knight")
                    searchResponses.forEach { resp ->
                        resp.query?.pages.orEmpty().forEach { page ->
                            val titleLower = page.title?.lowercase().orEmpty()
                            if (page.thumbnail?.source != null && costumeKeywords.any { titleLower.contains(it) }) {
                                articlePages.add(page)
                            }
                        }
                    }

                    // Parse human captions from /Gallery and main page wikitext
                    val galleryCaptions = mutableMapOf<String, String>()
                    val galleryWikitext = galleryPage?.revisions?.firstOrNull()?.slots?.main?.content.orEmpty()
                    val mainWikitext = mainPage?.revisions?.firstOrNull()?.slots?.main?.content.orEmpty()
                    galleryCaptions.putAll(MarvelCostumeWikiMapper.parseGalleryCaptions(mainWikitext))
                    galleryCaptions.putAll(MarvelCostumeWikiMapper.parseGalleryCaptions(galleryWikitext))

                    // Collect resolved real images from Category:<Title>/Images
                    val resolvedImages = mutableListOf<ResolvedWikiImage>()
                    val seenFileKeys = mutableSetOf<String>()

                    imgCatResponses.forEach { (imgCatTitle, resp) ->
                        if (continueToken == null && resp.continueData?.gcmcontinue != null) {
                            continueToken = resp.continueData.gcmcontinue
                            continueCategory = "imgcat:$imgCatTitle"
                        }
                        resp.query?.pages.orEmpty().forEach { imgPage ->
                            val title = imgPage.title ?: return@forEach
                            if (!MarvelCostumeWikiMapper.isUsableImageFilename(title)) return@forEach
                            val rawUrl = imgPage.imageinfo?.firstOrNull()?.thumburl
                                ?: imgPage.imageinfo?.firstOrNull()?.url
                                ?: return@forEach
                            val cleanUrl = MarvelWikiParser.cleanFandomImageUrl(rawUrl)
                            val key = title.lowercase().replace("_", " ")
                            if (cleanUrl.isNotBlank() && seenFileKeys.add(key)) {
                                val caption = galleryCaptions[title]
                                    ?: galleryCaptions[title.replace("_", " ")]
                                resolvedImages.add(
                                    ResolvedWikiImage(
                                        fileTitle = title,
                                        imageUrl = cleanUrl,
                                        caption = caption?.takeIf { it.isNotBlank() }
                                    )
                                )
                            }
                        }
                    }

                    // Resolve extra files mentioned in /Gallery or main page that weren't in the image category batch
                    val extraFileTitles = buildList {
                        addAll(galleryCaptions.keys.filter { it.startsWith("File:") })
                        addAll(MarvelWikiParser.filterCharacterImageTitles(galleryPage?.images))
                        addAll(MarvelWikiParser.filterCharacterImageTitles(mainPage?.images))
                    }
                        .filter { MarvelCostumeWikiMapper.isUsableImageFilename(it) }
                        .distinctBy { it.lowercase().replace("_", " ") }
                        .filter { it.lowercase().replace("_", " ") !in seenFileKeys }
                        .take(36)

                    if (extraFileTitles.isNotEmpty()) {
                        resolveFileTitlesInBatches(extraFileTitles).forEach { resolved ->
                            val key = resolved.fileTitle.lowercase().replace("_", " ")
                            if (seenFileKeys.add(key)) {
                                val caption = galleryCaptions[resolved.fileTitle]
                                    ?: galleryCaptions[resolved.fileTitle.replace("_", " ")]
                                resolvedImages.add(
                                    resolved.copy(caption = caption?.takeIf { it.isNotBlank() })
                                )
                            }
                        }
                    }

                    val articleCostumes = MarvelCostumeWikiMapper.buildCostumesFromArticlePages(
                        characterId = character.id,
                        characterName = character.name,
                        alignment = character.alignment,
                        pages = articlePages.distinctBy { it.pageid ?: it.title }
                    )

                    val galleryCostumes = MarvelCostumeWikiMapper.buildCostumesFromWikiImages(
                        characterId = character.id,
                        characterName = character.name,
                        universe = character.universe,
                        alignment = character.alignment,
                        images = resolvedImages
                    )

                    val mergedCostumes = MarvelCostumeWikiMapper.mergeCostumesWithRealPhotos(
                        character = character,
                        articleCostumes = articleCostumes,
                        galleryCostumes = galleryCostumes
                    )

                    val updated = character.copy(
                        wikiPageTitle = wikiTitle,
                        costumes = mergedCostumes,
                        areFullCostumesLoaded = true,
                        costumesContinueToken = continueToken,
                        costumesContinueCategory = continueCategory
                    )
                    completeCostumesCache[character.id] = updated
                    updated
                }
            }
        }

    /**
     * Loads the next batch of up to 50 real-picture costumes from Marvel Database
     * for characters who have extensive costume/armor archives (like Iron Man, Spider-Man, Wolverine, Storm).
     */
    suspend fun fetchMoreCostumesForCharacter(character: MarvelCharacter): Result<MarvelCharacter> =
        withContext(Dispatchers.IO) {
            runCatching {
                val token = character.costumesContinueToken ?: return@runCatching character
                val source = character.costumesContinueCategory ?: return@runCatching character

                val (newCostumes, nextToken) = when {
                    source.startsWith("cat:") -> {
                        val catTitle = source.removePrefix("cat:")
                        val resp = wikiApiService.getCategoryCostumePages(
                            categoryTitle = catTitle,
                            limit = 50,
                            continueToken = token
                        )
                        val costumes = MarvelCostumeWikiMapper.buildCostumesFromArticlePages(
                            characterId = character.id,
                            characterName = character.name,
                            alignment = character.alignment,
                            pages = resp.query?.pages.orEmpty()
                        )
                        costumes to resp.continueData?.gcmcontinue
                    }
                    source.startsWith("imgcat:") -> {
                        val imgCatTitle = source.removePrefix("imgcat:")
                        val resp = wikiApiService.getCategoryImages(
                            categoryTitle = imgCatTitle,
                            limit = 50,
                            continueToken = token
                        )
                        val images = resp.query?.pages.orEmpty().mapNotNull { imgPage ->
                            val title = imgPage.title ?: return@mapNotNull null
                            if (!MarvelCostumeWikiMapper.isUsableImageFilename(title)) return@mapNotNull null
                            val rawUrl = imgPage.imageinfo?.firstOrNull()?.thumburl
                                ?: imgPage.imageinfo?.firstOrNull()?.url
                                ?: return@mapNotNull null
                            ResolvedWikiImage(
                                fileTitle = title,
                                imageUrl = MarvelWikiParser.cleanFandomImageUrl(rawUrl)
                            )
                        }
                        val costumes = MarvelCostumeWikiMapper.buildCostumesFromWikiImages(
                            characterId = character.id,
                            characterName = character.name,
                            universe = character.universe,
                            alignment = character.alignment,
                            images = images
                        )
                        costumes to resp.continueData?.gcmcontinue
                    }
                    else -> emptyList<MarvelCostume>() to null
                }

                val merged = MarvelCostumeWikiMapper.mergeCostumesWithRealPhotos(
                    character = character,
                    articleCostumes = newCostumes,
                    galleryCostumes = emptyList()
                )

                val updated = character.copy(
                    costumes = merged,
                    areFullCostumesLoaded = true,
                    costumesContinueToken = nextToken,
                    costumesContinueCategory = if (nextToken != null) source else null
                )
                completeCostumesCache[character.id] = updated
                if (enrichedWikiCache.containsKey(character.id)) {
                    enrichedWikiCache[character.id] = updated
                }
                updated
            }
        }

    private suspend fun resolveCostumeSourceSpec(character: MarvelCharacter): WikiCostumeSourceSpec? {
        MarvelCostumeWikiMapper.getSpecForCharacter(character)?.let { return it }

        // Dynamically locate the Earth-616 / Multiverse Marvel Database page for any API character!
        val queryCandidates = buildList {
            if (character.realName.isNotBlank() && !character.realName.equals(character.name, ignoreCase = true)) {
                add("${character.realName} Earth-616")
            }
            add("${character.name} Earth-616")
            add(character.name)
        }

        for (query in queryCandidates) {
            val pages = runCatching {
                wikiApiService.searchMarvelCharacters(searchQuery = query, limit = 8).query?.pages.orEmpty()
            }.getOrDefault(emptyList())

            val bestTitle = pages
                .mapNotNull { it.title }
                .filter { MarvelWikiParser.isCharacterPageTitle(it) }
                .firstOrNull { it.contains("(Earth-616)", ignoreCase = true) }
                ?: pages.mapNotNull { it.title }.firstOrNull { MarvelWikiParser.isCharacterPageTitle(it) }

            if (!bestTitle.isNullOrBlank()) {
                return WikiCostumeSourceSpec(
                    wikiPageTitle = bestTitle,
                    suitSearchQueries = listOf(
                        "${character.name} Costume",
                        "${character.name} Suit",
                        "${character.name} Armor"
                    )
                )
            }
        }
        return null
    }

    private suspend fun resolveFileTitlesInBatches(fileTitles: List<String>): List<ResolvedWikiImage> {
        if (fileTitles.isEmpty()) return emptyList()
        return coroutineScope {
            fileTitles.chunked(24).map { chunk ->
                async {
                    runCatching {
                        val imgResp = wikiApiService.getImageUrls(fileTitles = chunk.joinToString("|"))
                        imgResp.query?.pages.orEmpty().mapNotNull { imgPage ->
                            val title = imgPage.title ?: return@mapNotNull null
                            val rawUrl = imgPage.imageinfo?.firstOrNull()?.thumburl
                                ?: imgPage.imageinfo?.firstOrNull()?.url
                                ?: return@mapNotNull null
                            ResolvedWikiImage(
                                fileTitle = title,
                                imageUrl = MarvelWikiParser.cleanFandomImageUrl(rawUrl)
                            )
                        }
                    }.getOrDefault(emptyList())
                }
            }.awaitAll().flatten()
        }
    }

    suspend fun fetchRandomFrom20kDatabase(
        categoryTitle: String = "Category:Characters"
    ): Result<MarvelCharacter> =
        withContext(Dispatchers.IO) {
            runCatching {
                val prefix = randomPrefixes.random()
                val response = wikiApiService.getCategoryCharacters(
                    categoryTitle = categoryTitle,
                    limit = 50,
                    startPrefix = prefix,
                    continueToken = null
                )
                val candidates = response.query?.pages.orEmpty()
                    .mapNotNull { MarvelWikiParser.toPreviewCharacter(it) }

                val withImages = candidates.filter { it.imageUrl.isNotBlank() }
                (withImages.ifEmpty { candidates }).randomOrNull()
                    ?: error("No Marvel character returned from random slice")
            }
        }

    private fun isMarvelPublisher(publisher: String?): Boolean {
        if (publisher.isNullOrBlank()) return false
        val p = publisher.lowercase()
        return p.contains("marvel") ||
            p.contains("tempest") ||
            p.contains("giant-man") ||
            p.contains("angel") ||
            p.contains("goliath") ||
            p.contains("archangel") ||
            p.contains("ant-man") ||
            p.contains("binary") ||
            p.contains("phoenix") ||
            p.contains("rune king") ||
            p.contains("spider-man") ||
            p.contains("thor") ||
            p.contains("anti-venom") ||
            p.contains("jean grey") ||
            p.contains("she-thing") ||
            p.contains("power man") ||
            p.contains("deadpool") ||
            p.contains("venom") ||
            p.contains("vision") ||
            p.contains("toxin")
    }

    private fun mapDtoToMarvelCharacter(dto: SuperheroDto): MarvelCharacter {
        val stats = AbilityStats(
            intelligence = (dto.powerstats?.intelligence ?: 55).coerceIn(10, 100),
            strength = (dto.powerstats?.strength ?: 50).coerceIn(10, 100),
            speed = (dto.powerstats?.speed ?: 50).coerceIn(10, 100),
            durability = (dto.powerstats?.durability ?: 55).coerceIn(10, 100),
            power = (dto.powerstats?.power ?: 55).coerceIn(10, 100),
            combat = (dto.powerstats?.combat ?: 60).coerceIn(10, 100)
        )

        val rawAlignment = dto.biography?.alignment?.lowercase().orEmpty()
        val groupText = dto.connections?.groupAffiliation.orEmpty()
        val combinedMeta = "${dto.name} $groupText ${dto.appearance?.race.orEmpty()}".lowercase()

        val alignment = when {
            rawAlignment == "bad" -> CharacterAlignment.VILLAIN
            rawAlignment == "neutral" -> CharacterAlignment.ANTI_HERO
            combinedMeta.contains("cosmic") || combinedMeta.contains("eternal") || combinedMeta.contains("celestial") -> CharacterAlignment.COSMIC
            else -> CharacterAlignment.HERO
        }

        val teams = buildList {
            if (combinedMeta.contains("avenger") || combinedMeta.contains("s.h.i.e.l.d")) add(MarvelTeam.AVENGERS)
            if (combinedMeta.contains("x-men") || combinedMeta.contains("x-force") || combinedMeta.contains("mutant") || combinedMeta.contains("brotherhood")) add(MarvelTeam.X_MEN)
            if (combinedMeta.contains("spider") || combinedMeta.contains("symbiote") || combinedMeta.contains("sinister six")) add(MarvelTeam.SPIDER_VERSE)
            if (combinedMeta.contains("guardian") || combinedMeta.contains("cosmic") || combinedMeta.contains("galactus") || combinedMeta.contains("kree") || combinedMeta.contains("asgard") || combinedMeta.contains("nova")) add(MarvelTeam.COSMIC)
            if (combinedMeta.contains("defender") || combinedMeta.contains("midnight") || combinedMeta.contains("heroes for hire") || combinedMeta.contains("marvel knights")) add(MarvelTeam.DEFENDERS)
            if (alignment == CharacterAlignment.VILLAIN) add(MarvelTeam.VILLAINS)
        }.ifEmpty {
            listOf(if (alignment == CharacterAlignment.VILLAIN) MarvelTeam.VILLAINS else MarvelTeam.AVENGERS)
        }

        val fullName = dto.biography?.fullName?.takeIf { it.isNotBlank() && it != "-" } ?: dto.name
        val firstApp = dto.biography?.firstAppearance?.takeIf { it.isNotBlank() && it != "-" } ?: "Marvel Comics Archive"
        val birthplace = dto.biography?.placeOfBirth?.takeIf { it.isNotBlank() && it != "-" } ?: "Earth-616 (Classified)"
        val alterEgos = dto.biography?.alterEgos?.takeIf { it.isNotBlank() && it != "No alter egos found." } ?: "None recorded"
        val aliases = dto.biography?.aliases?.filter { it.isNotBlank() && it != "-" } ?: emptyList()
        val race = dto.appearance?.race?.takeIf { it.isNotBlank() && it != "null" && it != "-" } ?: "Enhanced / Marvel Universe"
        val height = dto.appearance?.height?.firstOrNull { it.isNotBlank() && !it.startsWith("-") && it != "0'0" } ?: "Classified"
        val weight = dto.appearance?.weight?.firstOrNull { it.isNotBlank() && !it.startsWith("-") && !it.startsWith("0 ") } ?: "Classified"
        val occupation = dto.work?.occupation?.takeIf { it.isNotBlank() && it != "-" } ?: "Field Operative / Marvel Universe"
        val base = dto.work?.base?.takeIf { it.isNotBlank() && it != "-" } ?: "Earth-616 Mobile"
        val affiliation = groupText.takeIf { it.isNotBlank() && it != "-" } ?: "Independent Marvel Operative"
        val relatives = dto.connections?.relatives?.takeIf { it.isNotBlank() && it != "-" } ?: "Classified"
        val imageUrl = dto.images?.lg ?: dto.images?.md ?: dto.images?.sm.orEmpty()

        val summary = buildString {
            append(dto.name)
            if (fullName != dto.name) append(" ($fullName)")
            append(" is a ")
            append(alignment.label.lowercase())
            append(" of the Marvel Universe")
            if (race != "Enhanced / Marvel Universe") append(" ($race)")
            append(", first debuting in $firstApp. ")
            if (occupation != "Field Operative / Marvel Universe") {
                append("Known professionally as $occupation. ")
            }
            if (affiliation != "Independent Marvel Operative") {
                append("Connected with $affiliation.")
            } else {
                append("Cataloged in the S.H.I.E.L.D. Multiverse Index with an overall combat power rating of ${stats.overallRating}.")
            }
        }

        val origin = buildString {
            append("Originating from $birthplace, ${dto.name} rose to prominence within Earth-616 ")
            if (aliases.isNotEmpty()) {
                append("under aliases including ${aliases.take(3).joinToString(", ")}. ")
            } else {
                append("through high-stakes encounters across the Marvel cosmos. ")
            }
            append("Operating out of $base, their signature combat profile peaks in ${topStatName(stats)}.")
        }

        val powers = buildPowersList(stats, race, alignment)
        val costumes = synthesizeCostumes(dto, imageUrl, firstApp, alignment, alterEgos)

        return MarvelCharacter(
            id = "api-${dto.id}-${dto.slug}",
            apiId = dto.id,
            name = dto.name,
            realName = fullName,
            title = "${alignment.label} • Earth-616 Dossier",
            quote = buildCharacterTagline(dto.name, alignment),
            alignment = alignment,
            teams = teams,
            imageUrl = imageUrl,
            baseStats = stats,
            biographySummary = summary,
            originStory = origin,
            firstAppearance = firstApp,
            placeOfBirth = birthplace,
            alterEgos = alterEgos,
            aliases = aliases,
            race = race,
            height = height,
            weight = weight,
            occupation = occupation,
            baseOfOperations = base,
            groupAffiliation = affiliation,
            relatives = relatives,
            signaturePowers = powers,
            costumes = costumes,
            isFeatured = false
        )
    }

    private fun topStatName(stats: AbilityStats): String {
        val pairs = listOf(
            "tactical intelligence" to stats.intelligence,
            "raw physical strength" to stats.strength,
            "superhuman velocity" to stats.speed,
            "extreme durability" to stats.durability,
            "energy projection" to stats.power,
            "close-quarters combat" to stats.combat
        )
        return pairs.maxByOrNull { it.second }?.first ?: "versatile combat"
    }

    private fun buildPowersList(stats: AbilityStats, race: String, alignment: CharacterAlignment): List<String> {
        val list = mutableListOf<String>()
        if (stats.intelligence >= 75) list.add("Genius Tactical Intellect")
        if (stats.strength >= 75) list.add("Superhuman Strength")
        if (stats.speed >= 70) list.add("Enhanced Reflexes & Speed")
        if (stats.durability >= 75) list.add("High Impact Resilience")
        if (stats.power >= 75) list.add("Energy & Power Manipulation")
        if (stats.combat >= 75) list.add("Master Martial Combatant")
        if (race.contains("Mutant", ignoreCase = true)) list.add("X-Gene Mutant Physiology")
        if (list.size < 3) {
            list.add(if (alignment == CharacterAlignment.VILLAIN) "Ruthless Combat Discipline" else "Heroic Field Readiness")
            list.add("Specialized Costume Arsenal")
        }
        return list.distinct().take(5)
    }

    private fun buildCharacterTagline(name: String, alignment: CharacterAlignment): String = when (alignment) {
        CharacterAlignment.VILLAIN -> "Underestimate $name at your own peril."
        CharacterAlignment.ANTI_HERO -> "$name plays by nobody's rules—only results."
        CharacterAlignment.COSMIC -> "Beyond mortal worlds, $name answers to the cosmos."
        CharacterAlignment.HERO -> "When Earth-616 calls, $name stands on the front line."
    }

    private fun synthesizeCostumes(
        dto: SuperheroDto,
        imageUrl: String,
        firstApp: String,
        alignment: CharacterAlignment,
        alterEgos: String
    ): List<MarvelCostume> {
        val seed = dto.id
        val primaryAccent = when (alignment) {
            CharacterAlignment.VILLAIN -> 0xFFB91C1C
            CharacterAlignment.COSMIC -> 0xFF7C3AED
            CharacterAlignment.ANTI_HERO -> 0xFFD97706
            CharacterAlignment.HERO -> if (seed % 2 == 0) 0xFF1D4ED8 else 0xFFDC2626
        }

        val list = mutableListOf(
            MarvelCostume(
                id = "${dto.slug}-classic",
                name = "Classic Earth-616 Debut Suit",
                era = firstApp,
                classification = "Original Comic Continuity",
                description = "The signature Marvel Comics appearance worn by ${dto.name} during their defining Earth-616 storylines and iconic cover battles.",
                specialFeatures = listOf("Classic Iconic Silhouette", "Unstable-Molecule Weave", "Signature Field Gear"),
                primaryColorHex = primaryAccent,
                secondaryColorHex = 0xFFF5B82E,
                accentColorHex = 0xFF38BDF8,
                imageUrl = imageUrl,
                applySuitColorGrade = false
            ),
            MarvelCostume(
                id = "${dto.slug}-tactical",
                name = "Modern Tactical Armored Edition",
                era = "Modern Era Continuity",
                classification = "Reinforced Ballistic Upgrade",
                description = "Upgraded contemporary combat attire outfitted with reinforced carbon-kevlar plating, encrypted comms, and enhanced mobility for modern crossover events.",
                specialFeatures = listOf("Ballistic Carbon Plating", "Tactical HUD & Comms", "Reinforced Joint Guards"),
                primaryColorHex = 0xFF1E293B,
                secondaryColorHex = 0xFF38BDF8,
                accentColorHex = 0xFFF5B82E,
                imageUrl = imageUrl,
                applySuitColorGrade = true,
                statModifiers = StatModifiers(durability = 8, combat = 5)
            ),
            MarvelCostume(
                id = "${dto.slug}-stealth",
                name = "Shadow Ops / Stealth Variant",
                era = "Secret Wars & Covert Ops",
                classification = "Midnight Infiltration Suit",
                description = "Subdued matte-obsidian covert operations outfit engineered to dampen thermal signatures and enhance strike velocity during nocturnal missions.",
                specialFeatures = listOf("Thermal-Dampening Weave", "Zero-Glare Midnight Trim", "Silent-Step Mobility"),
                primaryColorHex = 0xFF090D16,
                secondaryColorHex = 0xFF475569,
                accentColorHex = 0xFF34D399,
                imageUrl = imageUrl,
                applySuitColorGrade = true,
                statModifiers = StatModifiers(speed = 8, intelligence = 4)
            )
        )

        if (alterEgos != "None recorded") {
            val firstAlter = alterEgos.split(",", ";").firstOrNull()?.trim().orEmpty()
            if (firstAlter.isNotBlank()) {
                list.add(
                    MarvelCostume(
                        id = "${dto.slug}-alter",
                        name = "$firstAlter Variant",
                        era = "Alternate Identity Arc",
                        classification = "Canonical Persona Regalia",
                        description = "Distinctive alternate mantle assumed by ${dto.name} as $firstAlter, adapting their combat profile and costume styling to a pivotal saga.",
                        specialFeatures = listOf("Alternate Identity Mantle", "Adapted Power Profile", "Collector Continuity Suit"),
                        primaryColorHex = 0xFF6B21A8,
                        secondaryColorHex = 0xFFF5B82E,
                        accentColorHex = 0xFFFB7185,
                        imageUrl = imageUrl,
                        applySuitColorGrade = true,
                        statModifiers = StatModifiers(power = 10, strength = 6)
                    )
                )
            }
        } else {
            list.add(
                MarvelCostume(
                    id = "${dto.slug}-cosmic",
                    name = "Multiverse Cosmic Edition",
                    era = "Battleworld / What If...?",
                    classification = "Star-Forged Multiversal Suit",
                    description = "An elevated alternate-universe incarnation of ${dto.name} infused with heightened cosmic energy reserves and metallic starlight accents.",
                    specialFeatures = listOf("Star-Forged Energy Conduits", "Multiverse Rift Resilience", "Amplified Power Output"),
                    primaryColorHex = 0xFF312E81,
                    secondaryColorHex = 0xFFA855F7,
                    accentColorHex = 0xFFFDE047,
                    imageUrl = imageUrl,
                    applySuitColorGrade = true,
                    statModifiers = StatModifiers(power = 12, speed = 8, durability = 6)
                )
            )
        }
        return list
    }
}
