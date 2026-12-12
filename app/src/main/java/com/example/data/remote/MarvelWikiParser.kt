package com.example.data.remote

import com.example.data.model.AbilityStats
import com.example.data.model.CharacterAlignment
import com.example.data.model.MarvelCharacter
import com.example.data.model.MarvelCostume
import com.example.data.model.MarvelTeam
import com.example.data.model.StatModifiers
import kotlin.math.abs

object MarvelWikiParser {

    private val realitySuffixRegex = Regex("""\s*\((Earth-[^)]+|Multiverse|TRN\d+)\)\s*$""", RegexOption.IGNORE_CASE)
    private val wikiLinkWithAliasRegex = Regex("""\[\[[^|\]]+\|([^\]]+)\]\]""")
    private val wikiLinkSimpleRegex = Regex("""\[\[([^\]]+)\]\]""")
    private val refTagRegex = Regex("""<ref[^>]*>.*?</ref>|<ref[^>]*/>""", setOf(RegexOption.DOT_MATCHES_ALL, RegexOption.IGNORE_CASE))
    private val htmlTagRegex = Regex("""<[^>]+>""")
    private val templateInlineRegex = Regex("""\{\{[^{}]*\}\}""")
    private val boldItalicRegex = Regex("""'{2,}""")
    private val whitespaceRegex = Regex("""\s+""")

    fun isCharacterPageTitle(title: String?): Boolean {
        if (title.isNullOrBlank()) return false
        if (title.contains(":") && !title.startsWith("A:")) return false
        val lower = title.lowercase()
        if (lower.startsWith("list of") || lower.startsWith("glossary") || lower.endsWith("/gallery")) return false
        return true
    }

    fun toPreviewCharacter(page: WikiPageDto): MarvelCharacter? {
        val rawTitle = page.title?.takeIf { isCharacterPageTitle(it) } ?: return null
        val pageId = page.pageid ?: abs(rawTitle.hashCode())
        val universeMatch = realitySuffixRegex.find(rawTitle)?.groupValues?.getOrNull(1) ?: "Earth-616"
        val displayName = rawTitle.replace(realitySuffixRegex, "").trim().ifBlank { rawTitle }
        val imageUrl = cleanFandomImageUrl(page.thumbnail?.source.orEmpty())
        val extract = page.extract?.trim().orEmpty()

        val alignment = inferAlignmentFromText(extract)
        val teams = inferTeamsFromText("$displayName $extract", alignment)
        val estimatedStats = estimateBaselineStats(displayName, extract, pageId)

        val defaultSummary = extract.ifBlank {
            "$displayName ($universeMatch) is cataloged in the live Marvel Database archive. Open this dossier to load their full biography, official Marvel Power Grid, and alternate costume gallery."
        }

        val costumes = buildWikiCostumes(
            idPrefix = "wiki-$pageId",
            characterName = displayName,
            universe = universeMatch,
            primaryImageUrl = imageUrl,
            extraImages = emptyList(),
            alignment = alignment,
            equipmentList = emptyList()
        )

        return MarvelCharacter(
            id = "wiki-$pageId",
            wikiPageTitle = rawTitle,
            isWikiDetailLoaded = false,
            universe = universeMatch,
            name = displayName,
            realName = displayName,
            title = "$universeMatch • Marvel Database",
            quote = buildQuote(displayName, alignment),
            alignment = alignment,
            teams = teams,
            imageUrl = imageUrl,
            baseStats = estimatedStats,
            biographySummary = defaultSummary,
            originStory = "Loading complete Marvel Database origin record for $displayName ($universeMatch)…",
            firstAppearance = "Marvel Comics ($universeMatch)",
            placeOfBirth = universeMatch,
            alterEgos = "Tap to load full aliases",
            aliases = emptyList(),
            race = "Marvel Universe",
            height = "—",
            weight = "—",
            occupation = "Marvel Universe Character",
            baseOfOperations = universeMatch,
            groupAffiliation = teams.joinToString(", ") { it.label },
            relatives = "Marvel Database Record",
            signaturePowers = listOf("Marvel Database Indexed", "Earth-616 / Multiverse Continuity"),
            costumes = costumes,
            isFeatured = false
        )
    }

    fun enrichWithFullWikiPage(
        base: MarvelCharacter,
        page: WikiPageDto,
        galleryUrls: List<Pair<String, String>>
    ): MarvelCharacter {
        val wikitext = page.revisions?.firstOrNull()?.slots?.main?.content.orEmpty()
        if (wikitext.isBlank()) {
            return base.copy(isWikiDetailLoaded = true)
        }

        val fields = extractTemplateFields(wikitext)
        val currentAlias = cleanWikiText(fields["CurrentAlias"])
        val rawRealName = cleanWikiText(fields["RealName"])
        val displayName = currentAlias.ifBlank { base.name }
        val realName = rawRealName.ifBlank { base.realName }
        val universe = cleanWikiText(fields["Universe"]).ifBlank { base.universe }

        val alignmentRaw = cleanWikiText(fields["Alignment"]).lowercase()
        val alignment = when {
            alignmentRaw.contains("bad") || alignmentRaw.contains("villain") -> CharacterAlignment.VILLAIN
            alignmentRaw.contains("neutral") -> CharacterAlignment.ANTI_HERO
            alignmentRaw.contains("good") || alignmentRaw.contains("hero") -> CharacterAlignment.HERO
            else -> base.alignment
        }

        val affiliation = cleanWikiText(fields["Affiliation"]).ifBlank { base.groupAffiliation }
        val relatives = cleanWikiText(fields["Relatives"]).ifBlank { "None recorded" }
        val baseOfOps = cleanWikiText(fields["BaseOfOperations"]).ifBlank { universe }
        val placeOfBirth = cleanWikiText(fields["PlaceOfBirth"]).ifBlank { universe }
        val firstAppearance = cleanWikiText(fields["First"]).ifBlank { base.firstAppearance }
        val occupation = cleanWikiText(fields["Occupation"]).ifBlank { "Marvel Universe Operative" }
        val race = cleanWikiText(fields["Origin"]).ifBlank {
            cleanWikiText(fields["Species"]).ifBlank { "Human / Marvel Universe" }
        }
        val height = cleanWikiText(fields["Height"]).ifBlank { "Classified" }
        val weight = cleanWikiText(fields["Weight"]).ifBlank { "Classified" }
        val aliasesText = cleanWikiText(fields["Aliases"])
        val aliases = aliasesText
            .split(",", ";", "\n")
            .map { it.trim() }
            .filter { it.isNotBlank() && it.length <= 42 }
            .distinct()
            .take(8)
        val alterEgos = aliases.take(3).joinToString(", ").ifBlank { "None recorded" }

        val quote = cleanWikiText(fields["Quotation"]).takeIf { it.length in 6..180 }
            ?: base.quote

        // Extract rich biography sections from template fields or body
        val overview = cleanWikiText(fields["Overview"])
        val history = extractWikiSection(wikitext, "History")
            .ifBlank { cleanWikiText(fields["History"]) }
        val bioSummary = when {
            overview.length > 40 -> overview.take(750)
            history.length > 40 -> history.take(750)
            else -> base.biographySummary
        }
        val originStory = when {
            history.length > 80 && history != bioSummary -> history.take(900)
            else -> "Cataloged in $universe continuity, $displayName ($realName) debuted in $firstAppearance. Operating from $baseOfOps, they are associated with $affiliation."
        }

        // Official Marvel 1-7 Power Grid!
        val powerGrid = parsePowerGrid(fields, base.baseStats)

        // Powers & Abilities list
        val powersRaw = cleanWikiText(fields["Powers"]).ifBlank {
            extractWikiSection(wikitext, "Powers")
        }
        val abilitiesRaw = cleanWikiText(fields["Abilities"]).ifBlank {
            extractWikiSection(wikitext, "Abilities")
        }
        val parsedPowers = extractBulletItems("$powersRaw\n$abilitiesRaw")
            .ifEmpty { buildFallbackPowers(powerGrid, race) }

        // Equipment / Suits / Costumes
        val equipmentRaw = cleanWikiText(fields["Equipment"]) + "\n" +
            cleanWikiText(fields["Weapons"]) + "\n" +
            extractWikiSection(wikitext, "Equipment")
        val equipmentItems = extractBulletItems(equipmentRaw).take(4)

        val mainImage = cleanFandomImageUrl(page.thumbnail?.source.orEmpty()).ifBlank { base.imageUrl }
        val costumes = buildWikiCostumes(
            idPrefix = base.id,
            characterName = displayName,
            universe = universe,
            primaryImageUrl = mainImage,
            extraImages = galleryUrls,
            alignment = alignment,
            equipmentList = equipmentItems
        )

        val teams = inferTeamsFromText("$displayName $affiliation $race $bioSummary", alignment)

        return base.copy(
            isWikiDetailLoaded = true,
            name = displayName,
            realName = realName,
            universe = universe,
            title = "$universe • ${alignment.label}",
            quote = quote,
            alignment = alignment,
            teams = teams,
            imageUrl = mainImage,
            baseStats = powerGrid,
            biographySummary = bioSummary,
            originStory = originStory,
            firstAppearance = firstAppearance,
            placeOfBirth = placeOfBirth,
            alterEgos = alterEgos,
            aliases = aliases,
            race = race,
            height = height,
            weight = weight,
            occupation = occupation,
            baseOfOperations = baseOfOps,
            groupAffiliation = affiliation,
            relatives = relatives,
            signaturePowers = parsedPowers,
            costumes = costumes
        )
    }

    fun filterCharacterImageTitles(images: List<WikiImageRefDto>?): List<String> {
        if (images.isNullOrEmpty()) return emptyList()
        return images.mapNotNull { it.title }
            .filter { title ->
                val lower = title.lowercase()
                (lower.endsWith(".jpg") || lower.endsWith(".jpeg") || lower.endsWith(".png") || lower.endsWith(".webp")) &&
                    !lower.contains("logo") &&
                    !lower.contains("icon") &&
                    !lower.contains("stub") &&
                    !lower.contains("wiki") &&
                    !lower.contains("banner") &&
                    !lower.contains("flag") &&
                    !lower.contains("symbol") &&
                    !lower.contains("disambig") &&
                    !lower.contains("marvel_database")
            }
            .distinct()
            .take(8)
    }

    fun cleanFandomImageUrl(url: String): String {
        if (url.isBlank()) return ""
        return url.substringBefore("/revision/latest").let { base ->
            if (url.contains("/revision/latest")) "$base/revision/latest/scale-to-width-down/600" else url
        }
    }

    private fun extractTemplateFields(wikitext: String): Map<String, String> {
        val result = mutableMapOf<String, String>()
        val lines = wikitext.lines()
        var currentKey: String? = null
        val currentValue = StringBuilder()

        for (line in lines) {
            val trimmed = line.trim()
            if (trimmed.startsWith("|") && trimmed.contains("=")) {
                if (currentKey != null) {
                    result[currentKey] = currentValue.toString().trim()
                }
                val eqIndex = trimmed.indexOf('=')
                val key = trimmed.substring(1, eqIndex).trim()
                val value = trimmed.substring(eqIndex + 1).trim()
                if (key.isNotBlank() && key.all { it.isLetterOrDigit() || it == '_' || it == ' ' }) {
                    currentKey = key
                    currentValue.clear()
                    currentValue.append(value)
                } else {
                    currentKey = null
                    currentValue.clear()
                }
            } else if (trimmed.startsWith("==") && currentKey != null) {
                result[currentKey] = currentValue.toString().trim()
                currentKey = null
                currentValue.clear()
            } else if (currentKey != null && currentValue.length < 1800) {
                currentValue.append("\n").append(trimmed)
            }
        }
        if (currentKey != null) {
            result[currentKey] = currentValue.toString().trim()
        }
        return result
    }

    private fun extractWikiSection(wikitext: String, sectionName: String): String {
        val headerRegex = Regex("""={2,3}\s*${Regex.escape(sectionName)}[^=]*={2,3}""", RegexOption.IGNORE_CASE)
        val match = headerRegex.find(wikitext) ?: return ""
        val after = wikitext.substring(match.range.last + 1)
        val nextHeader = Regex("""\n={2,3}[^=]+={2,3}""").find(after)
        val sectionBody = if (nextHeader != null) after.substring(0, nextHeader.range.first) else after.take(1500)
        return cleanWikiText(sectionBody)
    }

    private fun cleanWikiText(raw: String?): String {
        if (raw.isNullOrBlank()) return ""
        var text: String = raw
        text = refTagRegex.replace(text, "")
        text = htmlTagRegex.replace(text, " ")
        // Strip nested simple templates twice
        repeat(2) {
            text = templateInlineRegex.replace(text, "")
        }
        text = wikiLinkWithAliasRegex.replace(text, "$1")
        text = wikiLinkSimpleRegex.replace(text, "$1")
        text = boldItalicRegex.replace(text, "")
        text = text.replace("{{", "").replace("}}", "")
        text = whitespaceRegex.replace(text, " ").trim()
        return text
    }

    private fun extractBulletItems(text: String): List<String> {
        if (text.isBlank()) return emptyList()
        return text.split("*", "•", ";", "\n")
            .map { it.trim().trimStart('-', ':').trim() }
            .map { item ->
                // Take concise title before long colon explanation if very long
                if (item.length > 52 && item.contains(":")) {
                    item.substringBefore(":").trim()
                } else {
                    item
                }
            }
            .filter { it.length in 3..58 }
            .distinct()
            .take(6)
    }

    private fun parsePowerGrid(fields: Map<String, String>, fallback: AbilityStats): AbilityStats {
        fun gridTo100(raw: String?, defaultVal: Int): Int {
            val digit = raw?.trim()?.firstOrNull { it.isDigit() }?.digitToIntOrNull() ?: return defaultVal
            return when (digit.coerceIn(1, 7)) {
                1 -> 18
                2 -> 34
                3 -> 52
                4 -> 68
                5 -> 82
                6 -> 92
                else -> 100
            }
        }
        return AbilityStats(
            intelligence = gridTo100(fields["Intelligence"], fallback.intelligence),
            strength = gridTo100(fields["Strength"], fallback.strength),
            speed = gridTo100(fields["Speed"], fallback.speed),
            durability = gridTo100(fields["Durability"], fallback.durability),
            power = gridTo100(fields["Energy"] ?: fields["EnergyProjection"], fallback.power),
            combat = gridTo100(fields["Fighting"] ?: fields["FightingSkills"], fallback.combat)
        )
    }

    private fun estimateBaselineStats(name: String, text: String, seed: Int): AbilityStats {
        val h = abs(seed * 31 + name.hashCode())
        val lower = text.lowercase()
        val powerBoost = if (lower.contains("cosmic") || lower.contains("god") || lower.contains("omega") || lower.contains("eternal")) 24 else 0
        val mutantBoost = if (lower.contains("mutant") || lower.contains("superhuman")) 10 else 0
        return AbilityStats(
            intelligence = (48 + (h % 38)).coerceIn(25, 98),
            strength = (40 + ((h / 3) % 42) + powerBoost + mutantBoost).coerceIn(20, 100),
            speed = (40 + ((h / 7) % 38) + powerBoost / 2).coerceIn(20, 100),
            durability = (42 + ((h / 11) % 40) + powerBoost + mutantBoost).coerceIn(20, 100),
            power = (44 + ((h / 13) % 42) + powerBoost + mutantBoost).coerceIn(20, 100),
            combat = (48 + ((h / 17) % 42)).coerceIn(25, 98)
        )
    }

    private fun buildFallbackPowers(stats: AbilityStats, race: String): List<String> {
        val list = mutableListOf<String>()
        if (stats.intelligence >= 75) list.add("High Tactical Intellect")
        if (stats.strength >= 75) list.add("Superhuman Strength")
        if (stats.speed >= 70) list.add("Enhanced Speed & Reflexes")
        if (stats.durability >= 75) list.add("Superhuman Durability")
        if (stats.power >= 75) list.add("Energy Projection & Mastery")
        if (stats.combat >= 75) list.add("Skilled Combatant")
        if (race.contains("Mutant", ignoreCase = true)) list.add("Mutant X-Gene Abilities")
        if (list.isEmpty()) list.add("Marvel Universe Combatant")
        return list.take(5)
    }

    private fun buildWikiCostumes(
        idPrefix: String,
        characterName: String,
        universe: String,
        primaryImageUrl: String,
        extraImages: List<Pair<String, String>>,
        alignment: CharacterAlignment,
        equipmentList: List<String>
    ): List<MarvelCostume> {
        val primaryColor = when (alignment) {
            CharacterAlignment.VILLAIN -> 0xFFB91C1C
            CharacterAlignment.COSMIC -> 0xFF7C3AED
            CharacterAlignment.ANTI_HERO -> 0xFFD97706
            CharacterAlignment.HERO -> 0xFF1D4ED8
        }

        val suits = mutableListOf<MarvelCostume>()

        suits.add(
            MarvelCostume(
                id = "$idPrefix-classic",
                name = "Classic $universe Attire",
                era = "$universe Main Continuity",
                classification = "Primary Marvel Continuity",
                description = "Primary Marvel Database appearance of $characterName in $universe continuity.",
                specialFeatures = equipmentList.take(3).ifEmpty { listOf("$universe Signature Look", "Standard Field Gear") },
                primaryColorHex = primaryColor,
                secondaryColorHex = 0xFFF5B82E,
                accentColorHex = 0xFF38BDF8,
                imageUrl = primaryImageUrl,
                applySuitColorGrade = false
            )
        )

        // Add real gallery images from Marvel Database as distinct Costume / Era Variants!
        val distinctGallery = extraImages
            .filter { (_, url) -> url.isNotBlank() && url != primaryImageUrl }
            .take(4)

        val paletteCycle = listOf(
            Triple(0xFF0F172A, 0xFF38BDF8, 0xFFF5B82E),
            Triple(0xFF7F1D1D, 0xFFF59E0B, 0xFFF8FAFC),
            Triple(0xFF312E81, 0xFFA855F7, 0xFF38BDF8),
            Triple(0xFF065F46, 0xFF34D399, 0xFFF5B82E)
        )

        distinctGallery.forEachIndexed { index, (fileTitle, imgUrl) ->
            val suitLabel = prettifyFileTitle(fileTitle, characterName, index + 1)
            val palette = paletteCycle[index % paletteCycle.size]
            val mod = when (index % 3) {
                0 -> StatModifiers(durability = 6, combat = 5)
                1 -> StatModifiers(power = 8, speed = 6)
                else -> StatModifiers(strength = 6, intelligence = 4)
            }
            suits.add(
                MarvelCostume(
                    id = "$idPrefix-gallery-$index",
                    name = suitLabel,
                    era = "Marvel Archive Appearance",
                    classification = "Alternate Suit / Issue Variant",
                    description = "Alternate comic appearance of $characterName archived in the Marvel Database ($suitLabel).",
                    specialFeatures = listOf("Verified Marvel Database Art", "$universe Variant Look"),
                    primaryColorHex = palette.first,
                    secondaryColorHex = palette.second,
                    accentColorHex = palette.third,
                    imageUrl = imgUrl,
                    applySuitColorGrade = false,
                    statModifiers = mod
                )
            )
        }

        // Guarantee at least 3 interactive costumes even for obscure characters with only 1 wiki image
        if (suits.size < 3) {
            suits.add(
                MarvelCostume(
                    id = "$idPrefix-tactical",
                    name = "Modern Tactical Variant",
                    era = "Modern Crossover Era",
                    classification = "Reinforced Combat Suit",
                    description = "Reinforced tactical combat interpretation of $characterName built for high-threat $universe operations.",
                    specialFeatures = listOf("Reinforced Carbon Weave", "Enhanced Combat Protection"),
                    primaryColorHex = 0xFF1E293B,
                    secondaryColorHex = 0xFF38BDF8,
                    accentColorHex = 0xFFF5B82E,
                    imageUrl = primaryImageUrl,
                    applySuitColorGrade = true,
                    statModifiers = StatModifiers(durability = 8, combat = 5)
                )
            )
            suits.add(
                MarvelCostume(
                    id = "$idPrefix-stealth",
                    name = "Stealth / Multiverse Variant",
                    era = "Secret Wars / Alternate Reality",
                    classification = "Covert Multiversal Edition",
                    description = "Darkened stealth and alternate-reality costume variation of $characterName for covert multiverse missions.",
                    specialFeatures = listOf("Low-Visibility Stealth Coating", "Speed & Reflex Boost"),
                    primaryColorHex = 0xFF090D16,
                    secondaryColorHex = 0xFFA855F7,
                    accentColorHex = 0xFF34D399,
                    imageUrl = primaryImageUrl,
                    applySuitColorGrade = true,
                    statModifiers = StatModifiers(speed = 8, power = 6)
                )
            )
        }

        return suits
    }

    private fun prettifyFileTitle(fileTitle: String, characterName: String, index: Int): String {
        val cleaned = fileTitle
            .removePrefix("File:")
            .substringBeforeLast(".")
            .replace("_", " ")
            .replace(Regex("""\(Earth-\d+\)""", RegexOption.IGNORE_CASE), "")
            .replace(Regex("""\b\d{4}\b"""), "")
            .replace(whitespaceRegex, " ")
            .trim()
        return if (cleaned.length in 4..40 && !cleaned.equals(characterName, ignoreCase = true)) {
            cleaned
        } else {
            "Archive Costume #$index"
        }
    }

    private fun inferAlignmentFromText(text: String): CharacterAlignment {
        val lower = text.lowercase()
        return when {
            lower.contains("villain") || lower.contains("criminal") || lower.contains("enemy of") || lower.contains("nemesis") -> CharacterAlignment.VILLAIN
            lower.contains("anti-hero") || lower.contains("mercenary") || lower.contains("vigilante") -> CharacterAlignment.ANTI_HERO
            lower.contains("cosmic") || lower.contains("celestial") || lower.contains("eternal") || lower.contains("galactus") -> CharacterAlignment.COSMIC
            else -> CharacterAlignment.HERO
        }
    }

    private fun inferTeamsFromText(text: String, alignment: CharacterAlignment): List<MarvelTeam> {
        val lower = text.lowercase()
        return buildList {
            if (lower.contains("avenger") || lower.contains("s.h.i.e.l.d")) add(MarvelTeam.AVENGERS)
            if (lower.contains("x-men") || lower.contains("mutant") || lower.contains("krakoa") || lower.contains("x-force")) add(MarvelTeam.X_MEN)
            if (lower.contains("spider") || lower.contains("symbiote")) add(MarvelTeam.SPIDER_VERSE)
            if (lower.contains("cosmic") || lower.contains("guardian") || lower.contains("asgard") || lower.contains("kree") || lower.contains("skrull") || lower.contains("shi'ar")) add(MarvelTeam.COSMIC)
            if (lower.contains("defender") || lower.contains("midnight") || lower.contains("hell's kitchen")) add(MarvelTeam.DEFENDERS)
            if (alignment == CharacterAlignment.VILLAIN) add(MarvelTeam.VILLAINS)
        }.ifEmpty {
            listOf(if (alignment == CharacterAlignment.VILLAIN) MarvelTeam.VILLAINS else MarvelTeam.AVENGERS)
        }
    }

    private fun buildQuote(name: String, alignment: CharacterAlignment): String = when (alignment) {
        CharacterAlignment.VILLAIN -> "Beware the wrath of $name."
        CharacterAlignment.ANTI_HERO -> "$name walks the line between justice and chaos."
        CharacterAlignment.COSMIC -> "$name commands forces far beyond Earth."
        CharacterAlignment.HERO -> "A documented hero of the Marvel Multiverse."
    }
}
