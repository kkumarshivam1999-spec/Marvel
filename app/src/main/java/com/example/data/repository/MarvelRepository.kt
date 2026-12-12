package com.example.data.repository

import com.example.data.catalog.CuratedMarvelCatalogPart1
import com.example.data.catalog.CuratedMarvelCatalogPart2
import com.example.data.model.AbilityStats
import com.example.data.model.CharacterAlignment
import com.example.data.model.MarvelCharacter
import com.example.data.model.MarvelCostume
import com.example.data.model.MarvelTeam
import com.example.data.model.StatModifiers
import com.example.data.remote.MarvelWikiApiService
import com.example.data.remote.MarvelWikiParser
import com.example.data.remote.SuperheroApiService
import com.example.data.remote.SuperheroDto
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.concurrent.ConcurrentHashMap

data class WikiDirectoryBatch(
    val characters: List<MarvelCharacter>,
    val nextContinueToken: String?
)

data class MarvelArchiveCounts(
    val earth616Count: Int,
    val allMultiverseCount: Int
)

class MarvelRepository(
    private val apiService: SuperheroApiService = SuperheroApiService.create(),
    private val wikiApiService: MarvelWikiApiService = MarvelWikiApiService.create()
) {
    private val curatedRoster: List<MarvelCharacter> =
        CuratedMarvelCatalogPart1.characters + CuratedMarvelCatalogPart2.characters

    private val enrichedWikiCache = ConcurrentHashMap<String, MarvelCharacter>()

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

    suspend fun fetchLiveDatabaseCounts(): Result<MarvelArchiveCounts> = withContext(Dispatchers.IO) {
        runCatching {
            val response = wikiApiService.getCategoryInfo()
            val pages = response.query?.pages.orEmpty()
            val earth616 = pages.firstOrNull { it.title?.contains("Earth-616", ignoreCase = true) == true }
                ?.categoryinfo?.pages ?: 30_000
            val allMultiverse = pages.firstOrNull { it.title?.equals("Category:Characters", ignoreCase = true) == true }
                ?.categoryinfo?.pages ?: 100_000
            MarvelArchiveCounts(
                earth616Count = earth616.coerceAtLeast(30_000),
                allMultiverseCount = allMultiverse.coerceAtLeast(100_000)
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
                val galleryPairs: List<Pair<String, String>> = if (imageFileTitles.isNotEmpty()) {
                    runCatching {
                        val imgResp = wikiApiService.getImageUrls(
                            fileTitles = imageFileTitles.joinToString("|")
                        )
                        imgResp.query?.pages.orEmpty().mapNotNull { imgPage ->
                            val title = imgPage.title ?: return@mapNotNull null
                            val rawUrl = imgPage.imageinfo?.firstOrNull()?.thumburl
                                ?: imgPage.imageinfo?.firstOrNull()?.url
                                ?: return@mapNotNull null
                            title to MarvelWikiParser.cleanFandomImageUrl(rawUrl)
                        }
                    }.getOrDefault(emptyList())
                } else {
                    emptyList()
                }

                val enriched = MarvelWikiParser.enrichWithFullWikiPage(
                    base = character,
                    page = page,
                    galleryUrls = galleryPairs
                )
                enrichedWikiCache[character.id] = enriched
                enriched
            }
        }

    suspend fun fetchRandomFrom20kDatabase(categoryTitle: String): Result<MarvelCharacter> =
        withContext(Dispatchers.IO) {
            runCatching {
                val prefix = randomPrefixes.random()
                val response = wikiApiService.getCategoryCharacters(
                    categoryTitle = categoryTitle,
                    limit = 32,
                    startPrefix = prefix,
                    continueToken = null
                )
                val candidates = response.query?.pages.orEmpty()
                    .mapNotNull { MarvelWikiParser.toPreviewCharacter(it) }

                val withImages = candidates.filter { it.imageUrl.isNotBlank() }
                val picked = (withImages.ifEmpty { candidates }).randomOrNull()
                    ?: error("No Marvel character returned from random slice")

                // Enrich immediately with full wiki Power Grid, biography & costume gallery
                fetchFullWikiCharacterDossier(picked).getOrDefault(picked)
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
