package com.example.data.remote

import com.example.data.model.CharacterAlignment
import com.example.data.model.MarvelCharacter
import com.example.data.model.MarvelCostume
import com.example.data.model.StatModifiers
import kotlin.math.abs

data class WikiCostumeSourceSpec(
    val wikiPageTitle: String,
    val costumeCategories: List<String> = emptyList(),
    val suitSearchQueries: List<String> = emptyList(),
    val extraImageCategories: List<String> = emptyList()
)

data class ResolvedWikiImage(
    val fileTitle: String,
    val imageUrl: String,
    val caption: String? = null
)

object MarvelCostumeWikiMapper {

    private val galleryBlockRegex = Regex("""<gallery[^>]*>(.*?)</gallery>""", setOf(RegexOption.DOT_MATCHES_ALL, RegexOption.IGNORE_CASE))
    private val wikiLinkWithAliasRegex = Regex("""\[\[[^|\]]+\|([^\]]+)\]\]""")
    private val wikiLinkSimpleRegex = Regex("""\[\[([^\]]+)\]\]""")
    private val htmlTagRegex = Regex("""<[^>]+>""")
    private val whitespaceRegex = Regex("""\s+""")

    private val curatedSpecs: Map<String, WikiCostumeSourceSpec> = mapOf(
        "iron-man" to WikiCostumeSourceSpec(
            wikiPageTitle = "Anthony Stark (Earth-616)",
            costumeCategories = listOf("Category:Iron Man Armor"),
            suitSearchQueries = listOf("Iron Man Armor Model", "Iron Man Armor Mark")
        ),
        "spider-man" to WikiCostumeSourceSpec(
            wikiPageTitle = "Peter Parker (Earth-616)",
            costumeCategories = listOf("Category:Spider-Man Suits"),
            suitSearchQueries = listOf("Spider-Man's Suit", "Spider-Armor", "Iron Spider Armor")
        ),
        "captain-america" to WikiCostumeSourceSpec(
            wikiPageTitle = "Steven Rogers (Earth-616)",
            suitSearchQueries = listOf("Captain America's Uniform", "Captain America Suit")
        ),
        "thor" to WikiCostumeSourceSpec(
            wikiPageTitle = "Thor Odinson (Earth-616)",
            suitSearchQueries = listOf("Thor's Armor", "Thor Destroyer Armor", "Rune King Thor")
        ),
        "hulk" to WikiCostumeSourceSpec(
            wikiPageTitle = "Bruce Banner (Earth-616)",
            suitSearchQueries = listOf("Hulk Armor", "Green Scar", "Joe Fixit", "Maestro")
        ),
        "black-panther" to WikiCostumeSourceSpec(
            wikiPageTitle = "T'Challa (Earth-616)",
            costumeCategories = listOf("Category:Panther Habit"),
            suitSearchQueries = listOf("Panther Habit", "Black Panther Armor")
        ),
        "doctor-strange" to WikiCostumeSourceSpec(
            wikiPageTitle = "Stephen Strange (Earth-616)",
            suitSearchQueries = listOf("Cloak of Levitation", "Doctor Strange Costume")
        ),
        "scarlet-witch" to WikiCostumeSourceSpec(
            wikiPageTitle = "Wanda Maximoff (Earth-616)",
            suitSearchQueries = listOf("Scarlet Witch Costume")
        ),
        "black-widow" to WikiCostumeSourceSpec(
            wikiPageTitle = "Natalia Romanova (Earth-616)",
            suitSearchQueries = listOf("Black Widow Suit")
        ),
        "captain-marvel" to WikiCostumeSourceSpec(
            wikiPageTitle = "Carol Danvers (Earth-616)",
            suitSearchQueries = listOf("Captain Marvel Suit", "Ms. Marvel Costume", "Binary Carol Danvers")
        ),
        "ant-man" to WikiCostumeSourceSpec(
            wikiPageTitle = "Scott Lang (Earth-616)",
            costumeCategories = listOf("Category:Ant-Man's Suit"),
            suitSearchQueries = listOf("Ant-Man's Suit", "Giant-Man Suit"),
            extraImageCategories = listOf("Category:Henry Pym (Earth-616)/Images")
        ),
        "hawkeye" to WikiCostumeSourceSpec(
            wikiPageTitle = "Clinton Barton (Earth-616)",
            suitSearchQueries = listOf("Hawkeye Costume", "Ronin Suit")
        ),
        "vision" to WikiCostumeSourceSpec(
            wikiPageTitle = "Vision (Earth-616)",
            suitSearchQueries = listOf("Vision Earth-616")
        ),
        "wolverine" to WikiCostumeSourceSpec(
            wikiPageTitle = "James Howlett (Earth-616)",
            suitSearchQueries = listOf("Wolverine's Suit", "Wolverine X-Force", "Weapon X")
        ),
        "deadpool" to WikiCostumeSourceSpec(
            wikiPageTitle = "Wade Wilson (Earth-616)",
            suitSearchQueries = listOf("Deadpool's Suit", "Deadpool X-Force")
        ),
        "thanos" to WikiCostumeSourceSpec(
            wikiPageTitle = "Thanos (Earth-616)",
            suitSearchQueries = listOf("Thanos Armor", "King Thanos")
        ),
        "venom" to WikiCostumeSourceSpec(
            wikiPageTitle = "Edward Brock (Earth-616)",
            suitSearchQueries = listOf("Venom Symbiote", "Anti-Venom", "Agent Venom"),
            extraImageCategories = listOf("Category:Venom (Symbiote) (Earth-616)/Images")
        ),
        "loki" to WikiCostumeSourceSpec(
            wikiPageTitle = "Loki Laufeyson (Earth-616)",
            suitSearchQueries = listOf("Loki Costume", "God of Stories Loki")
        ),
        "doctor-doom" to WikiCostumeSourceSpec(
            wikiPageTitle = "Victor von Doom (Earth-616)",
            costumeCategories = listOf("Category:Doctor Doom's Armor"),
            suitSearchQueries = listOf("Doctor Doom's Armor", "God Emperor Doom", "Infamous Iron Man")
        ),
        "magneto" to WikiCostumeSourceSpec(
            wikiPageTitle = "Max Eisenhardt (Earth-616)",
            suitSearchQueries = listOf("Magneto's Helmet", "Magneto Costume")
        ),
        "storm" to WikiCostumeSourceSpec(
            wikiPageTitle = "Ororo Munroe (Earth-616)",
            suitSearchQueries = listOf("Storm Costume", "Storm X-Men")
        ),
        "cyclops" to WikiCostumeSourceSpec(
            wikiPageTitle = "Scott Summers (Earth-616)",
            suitSearchQueries = listOf("Cyclops Visor", "Cyclops Costume")
        ),
        "daredevil" to WikiCostumeSourceSpec(
            wikiPageTitle = "Matthew Murdock (Earth-616)",
            suitSearchQueries = listOf("Daredevil's Suit", "Daredevil Armor")
        ),
        "moon-knight" to WikiCostumeSourceSpec(
            wikiPageTitle = "Marc Spector (Earth-616)",
            suitSearchQueries = listOf("Moon Knight Costume", "Mr. Knight")
        ),
        "silver-surfer" to WikiCostumeSourceSpec(
            wikiPageTitle = "Norrin Radd (Earth-616)",
            suitSearchQueries = listOf("Silver Surfer Black")
        ),
        "star-lord" to WikiCostumeSourceSpec(
            wikiPageTitle = "Peter Quill (Earth-616)",
            suitSearchQueries = listOf("Star-Lord's Element Gun", "Star-Lord Helmet", "Star-Lord Uniform")
        ),
        "ghost-rider" to WikiCostumeSourceSpec(
            wikiPageTitle = "Johnathon Blaze (Earth-616)",
            suitSearchQueries = listOf("Ghost Rider", "Cosmic Ghost Rider")
        ),
        "punisher" to WikiCostumeSourceSpec(
            wikiPageTitle = "Frank Castle (Earth-616)",
            suitSearchQueries = listOf("Punisher War Machine Armor", "Punisher Costume")
        ),
        "carnage" to WikiCostumeSourceSpec(
            wikiPageTitle = "Cletus Kasady (Earth-616)",
            suitSearchQueries = listOf("Carnage Symbiote", "Dark Carnage", "Absolute Carnage")
        ),
        "ultron" to WikiCostumeSourceSpec(
            wikiPageTitle = "Ultron (Earth-616)",
            suitSearchQueries = listOf("Ultron Armor", "Ultron-15", "All-Father Ultron")
        )
    )

    fun getSpecForCharacter(character: MarvelCharacter): WikiCostumeSourceSpec? {
        curatedSpecs[character.id]?.let { return it }

        // Check by lowercased hero name for API characters that match a famous hero or armor family
        val nameLower = character.name.lowercase()
        return when {
            nameLower == "war machine" -> WikiCostumeSourceSpec(
                wikiPageTitle = "James Rhodes (Earth-616)",
                costumeCategories = listOf("Category:War Machine Armor"),
                suitSearchQueries = listOf("War Machine Armor Model")
            )
            nameLower == "wasp" -> WikiCostumeSourceSpec(
                wikiPageTitle = "Janet van Dyne (Earth-616)",
                suitSearchQueries = listOf("Wasp's Suit", "Wasp Costume")
            )
            nameLower == "jean grey" || nameLower == "phoenix" -> WikiCostumeSourceSpec(
                wikiPageTitle = "Jean Grey (Earth-616)",
                suitSearchQueries = listOf("Phoenix Costume", "Marvel Girl Costume")
            )
            nameLower == "spider-woman" -> WikiCostumeSourceSpec(
                wikiPageTitle = "Jessica Drew (Earth-616)",
                suitSearchQueries = listOf("Spider-Woman Costume")
            )
            nameLower == "miles morales" || nameLower == "spider-man (miles morales)" -> WikiCostumeSourceSpec(
                wikiPageTitle = "Miles Morales (Earth-1610)",
                costumeCategories = listOf("Category:Spider-Man Suits"),
                suitSearchQueries = listOf("Miles Morales Suit")
            )
            nameLower == "ghost-spider" || nameLower == "spider-gwen" -> WikiCostumeSourceSpec(
                wikiPageTitle = "Gwendolyn Stacy (Earth-65)",
                suitSearchQueries = listOf("Spider-Gwen Suit")
            )
            nameLower == "green goblin" -> WikiCostumeSourceSpec(
                wikiPageTitle = "Norman Osborn (Earth-616)",
                suitSearchQueries = listOf("Goblin Armor", "Iron Patriot Armor")
            )
            nameLower == "falcon" -> WikiCostumeSourceSpec(
                wikiPageTitle = "Samuel Wilson (Earth-616)",
                suitSearchQueries = listOf("Falcon's Exo-7", "Captain America Suit Sam Wilson")
            )
            nameLower == "winter soldier" -> WikiCostumeSourceSpec(
                wikiPageTitle = "James Barnes (Earth-616)",
                suitSearchQueries = listOf("Winter Soldier Uniform")
            )
            nameLower == "rescue" || nameLower == "pepper potts" -> WikiCostumeSourceSpec(
                wikiPageTitle = "Virginia Potts (Earth-616)",
                suitSearchQueries = listOf("Rescue Armor")
            )
            character.wikiPageTitle != null -> WikiCostumeSourceSpec(
                wikiPageTitle = character.wikiPageTitle,
                suitSearchQueries = listOf("${character.name} Costume", "${character.name} Suit", "${character.name} Armor")
            )
            else -> null
        }
    }

    /**
     * Parses `<gallery>...</gallery>` blocks from a Marvel Database wikitext page
     * returning `File:... -> Clean Caption` pairs.
     */
    fun parseGalleryCaptions(wikitext: String): Map<String, String> {
        if (wikitext.isBlank()) return emptyMap()
        val result = LinkedHashMap<String, String>()
        galleryBlockRegex.findAll(wikitext).forEach { match ->
            val block = match.groupValues.getOrNull(1).orEmpty()
            block.lines().forEach { rawLine ->
                val line = rawLine.trim()
                if (line.isBlank() || line.startsWith("<!--")) return@forEach
                val pipeIdx = line.indexOf('|')
                val filePart = (if (pipeIdx > 0) line.substring(0, pipeIdx) else line).trim()
                if (!isUsableImageFilename(filePart)) return@forEach

                val normalizedFile = if (filePart.startsWith("File:", ignoreCase = true)) {
                    "File:" + filePart.substring(5).trim()
                } else {
                    "File:$filePart"
                }

                val caption = if (pipeIdx > 0) {
                    cleanCaption(line.substring(pipeIdx + 1))
                } else {
                    ""
                }
                if (caption.isNotBlank()) {
                    result[normalizedFile] = caption
                    result[normalizedFile.replace("_", " ")] = caption
                } else if (!result.containsKey(normalizedFile)) {
                    result[normalizedFile] = ""
                }
            }
        }
        return result
    }

    fun isUsableImageFilename(fileTitle: String?): Boolean {
        if (fileTitle.isNullOrBlank()) return false
        val lower = fileTitle.lowercase()
        val hasImageExt = lower.endsWith(".jpg") || lower.endsWith(".jpeg") ||
            lower.endsWith(".png") || lower.endsWith(".webp")
        if (!hasImageExt) return false

        val blockedTokens = listOf(
            "logo", "icon", "stub", "wiki", "banner", "flag", "symbol",
            "disambig", "marvel_database", "marvel database", "site-logo",
            "placeholder", "noimage", "no_image", "map_", "map ", "emblem",
            "signature", "autograph", "textless_logo", "title_card", "masthead"
        )
        return blockedTokens.none { lower.contains(it) }
    }

    fun buildCostumesFromArticlePages(
        characterId: String,
        characterName: String,
        alignment: CharacterAlignment,
        pages: List<WikiPageDto>
    ): List<MarvelCostume> {
        val palettes = suitPalettesFor(alignment)
        return pages.mapIndexedNotNull { idx, page ->
            val rawTitle = page.title?.trim().orEmpty()
            val rawThumb = page.thumbnail?.source.orEmpty()
            if (rawTitle.isBlank() || rawThumb.isBlank()) return@mapIndexedNotNull null
            if (rawTitle.contains(":")) return@mapIndexedNotNull null
            val lowerTitle = rawTitle.lowercase()
            if (lowerTitle.startsWith("list of") || lowerTitle.startsWith("glossary")) return@mapIndexedNotNull null

            val imageUrl = MarvelWikiParser.cleanFandomImageUrl(rawThumb)
            if (imageUrl.isBlank()) return@mapIndexedNotNull null

            val cleanTitle = rawTitle
                .replace(Regex("""\s*\(Earth-[^)]+\)\s*$""", RegexOption.IGNORE_CASE), "")
                .trim()
                .ifBlank { rawTitle }

            val extract = page.extract?.trim().orEmpty()
            val description = extract.ifBlank {
                "Official Marvel Database suit & armor dossier for $cleanTitle worn by $characterName."
            }
            val palette = palettes[abs(cleanTitle.hashCode()) % palettes.size]
            val era = inferEraFromText("$rawTitle $extract")
            val classification = inferClassificationFromTitle(cleanTitle)
            val modifiers = inferStatModifiersFromTitle(cleanTitle, idx)

            MarvelCostume(
                id = "$characterId-suit-${page.pageid ?: abs(cleanTitle.hashCode())}",
                name = cleanTitle,
                era = era,
                classification = classification,
                description = description,
                specialFeatures = inferFeaturesFromTitle(cleanTitle, characterName),
                primaryColorHex = palette.first,
                secondaryColorHex = palette.second,
                accentColorHex = palette.third,
                imageUrl = imageUrl,
                applySuitColorGrade = false,
                statModifiers = modifiers
            )
        }
    }

    fun buildCostumesFromWikiImages(
        characterId: String,
        characterName: String,
        universe: String,
        alignment: CharacterAlignment,
        images: List<ResolvedWikiImage>
    ): List<MarvelCostume> {
        val palettes = suitPalettesFor(alignment)
        return images.mapIndexedNotNull { idx, img ->
            if (img.imageUrl.isBlank() || !isUsableImageFilename(img.fileTitle)) return@mapIndexedNotNull null

            val label = img.caption?.takeIf { it.length in 3..58 }
                ?: prettifySuitFilename(img.fileTitle, characterName, idx + 1)

            val palette = palettes[abs(label.hashCode()) % palettes.size]
            val era = inferEraFromText("${img.fileTitle} ${img.caption.orEmpty()}").ifBlank { "$universe Archive" }
            val classification = inferClassificationFromTitle(label)
            val modifiers = inferStatModifiersFromTitle(label, idx)

            MarvelCostume(
                id = "$characterId-img-${abs(img.fileTitle.hashCode())}",
                name = label,
                era = era,
                classification = classification,
                description = "Authentic Marvel Comics costume & appearance artwork of $characterName ($label) archived in the Marvel Database.",
                specialFeatures = inferFeaturesFromTitle(label, characterName),
                primaryColorHex = palette.first,
                secondaryColorHex = palette.second,
                accentColorHex = palette.third,
                imageUrl = img.imageUrl,
                applySuitColorGrade = false,
                statModifiers = modifiers
            )
        }
    }

    /**
     * Merges freshly loaded real-picture costumes from Marvel Database into a character:
     * 1. Upgrades existing curated costumes by matching each curated suit to its real suit photo.
     * 2. Strips out generic synthetic color-tinted placeholders when real photos are available.
     * 3. Appends all additional real costumes with unique pictures & names.
     */
    fun mergeCostumesWithRealPhotos(
        character: MarvelCharacter,
        articleCostumes: List<MarvelCostume>,
        galleryCostumes: List<MarvelCostume>
    ): List<MarvelCostume> {
        val allFetchedReal = (articleCostumes + galleryCostumes)
            .filter { it.imageUrl.isNotBlank() }
            .distinctBy { normalizeImageKey(it.imageUrl) }

        if (allFetchedReal.isEmpty()) return character.costumes

        val usedImageKeys = mutableSetOf<String>()
        val usedNameKeys = mutableSetOf<String>()
        val merged = mutableListOf<MarvelCostume>()

        // 1. Keep curated (featured) costumes OR the primary non-tinted debut costume,
        //    and upgrade any tinted/duplicate curated suit with its matching real photo!
        val baseToKeep = if (character.isFeatured) {
            character.costumes
        } else {
            character.costumes.filter { !it.applySuitColorGrade }
                .ifEmpty { character.costumes.take(1) }
        }

        baseToKeep.forEachIndexed { index, existing ->
            val needsRealUpgrade = existing.applySuitColorGrade ||
                (index > 0 && normalizeImageKey(existing.imageUrl) == normalizeImageKey(character.imageUrl))

            val upgraded = if (needsRealUpgrade) {
                val matched = findBestMatchingRealCostume(
                    targetName = existing.name,
                    targetEra = existing.era,
                    candidates = allFetchedReal,
                    usedImageKeys = usedImageKeys
                )
                if (matched != null) {
                    existing.copy(
                        imageUrl = matched.imageUrl,
                        applySuitColorGrade = false
                    )
                } else {
                    existing
                }
            } else {
                existing
            }

            merged.add(upgraded)
            usedImageKeys.add(normalizeImageKey(upgraded.imageUrl))
            usedNameKeys.add(normalizeNameKey(upgraded.name))
        }

        // 2. Append every additional real-photo Marvel Database costume not already shown!
        allFetchedReal.forEach { realSuit ->
            val imgKey = normalizeImageKey(realSuit.imageUrl)
            val nameKey = normalizeNameKey(realSuit.name)
            if (imgKey !in usedImageKeys && nameKey !in usedNameKeys) {
                merged.add(realSuit)
                usedImageKeys.add(imgKey)
                usedNameKeys.add(nameKey)
            }
        }

        return merged
    }

    private fun findBestMatchingRealCostume(
        targetName: String,
        targetEra: String,
        candidates: List<MarvelCostume>,
        usedImageKeys: Set<String>
    ): MarvelCostume? {
        val keywords = extractMatchKeywords("$targetName $targetEra")
        if (keywords.isEmpty()) return null

        var bestSuit: MarvelCostume? = null
        var bestScore = 0

        for (candidate in candidates) {
            val imgKey = normalizeImageKey(candidate.imageUrl)
            if (imgKey in usedImageKeys) continue
            val hay = "${candidate.name} ${candidate.era} ${candidate.description}".lowercase()
            var score = 0
            for (kw in keywords) {
                if (hay.contains(kw)) {
                    score += if (kw.length >= 6) 3 else 2
                }
            }
            if (score > bestScore) {
                bestScore = score
                bestSuit = candidate
            }
        }
        return if (bestScore >= 2) bestSuit else null
    }

    private fun extractMatchKeywords(text: String): List<String> {
        val stopWords = setOf(
            "the", "and", "suit", "armor", "costume", "edition", "variant", "classic",
            "modern", "marvel", "comic", "earth", "616", "mode", "regalia", "attire", "look"
        )
        val rawTokens = text.lowercase()
            .replace(Regex("""[^a-z0-9\s-]"""), " ")
            .split(whitespaceRegex)
            .filter { it.length >= 3 && it !in stopWords }
            .distinct()

        // Add helpful synonyms for iconic Marvel suits
        val extra = mutableListOf<String>()
        val lower = text.lowercase()
        if (lower.contains("mark lxxxv") || lower.contains("mark 85")) extra.addAll(listOf("85", "lxxxv", "endgame"))
        if (lower.contains("mark i ") || lower.endsWith("mark i") || lower.contains("prototype")) extra.addAll(listOf("model 1", "mark 1", "grey"))
        if (lower.contains("hulkbuster")) extra.addAll(listOf("hulkbuster", "model 13", "model 44", "model 52"))
        if (lower.contains("bleeding edge")) extra.addAll(listOf("bleeding edge", "model 37"))
        if (lower.contains("silver centurion")) extra.addAll(listOf("silver centurion", "model 8"))
        if (lower.contains("endo-sym") || lower.contains("superior")) extra.addAll(listOf("endo-sym", "model 50", "superior"))
        if (lower.contains("symbiote") || lower.contains("black suit")) extra.addAll(listOf("symbiote", "black costume", "black suit"))
        if (lower.contains("iron spider")) extra.addAll(listOf("iron spider", "civil war"))
        if (lower.contains("future foundation")) extra.addAll(listOf("future foundation", "white"))
        if (lower.contains("big time") || lower.contains("stealth")) extra.addAll(listOf("stealth", "big time"))
        if (lower.contains("gladiator") || lower.contains("green scar")) extra.addAll(listOf("gladiator", "sakaar", "world war", "green scar"))
        if (lower.contains("joe fixit")) extra.addAll(listOf("fixit", "grey", "gray"))
        if (lower.contains("weapon x")) extra.addAll(listOf("weapon x"))
        if (lower.contains("x-force")) extra.addAll(listOf("x-force"))
        if (lower.contains("god emperor")) extra.addAll(listOf("god emperor", "secret wars"))
        if (lower.contains("mr. knight")) extra.addAll(listOf("mr. knight", "mister knight"))

        return (rawTokens + extra).distinct()
    }

    private fun prettifySuitFilename(fileTitle: String, characterName: String, fallbackIndex: Int): String {
        var cleaned = fileTitle
            .removePrefix("File:")
            .removePrefix("file:")
            .substringBeforeLast(".")
            .replace("_", " ")
            .replace(Regex("""\(Earth-\d+\)""", RegexOption.IGNORE_CASE), "")
            .replace(Regex("""from\s+.*$""", RegexOption.IGNORE_CASE), "")
            .replace(Regex("""\bVol\s+\d+.*$""", RegexOption.IGNORE_CASE), "")
            .replace(Regex("""\b0{1,3}\d{1,3}\b"""), "")
            .replace(whitespaceRegex, " ")
            .trim()

        // Strip trailing punctuation
        cleaned = cleaned.trim('-', ' ', '(', ')', ',')

        return when {
            cleaned.length in 4..48 && !cleaned.equals(characterName, ignoreCase = true) -> cleaned
            else -> "$characterName Archive Look #$fallbackIndex"
        }
    }

    private fun cleanCaption(raw: String): String {
        var text = htmlTagRegex.replace(raw, " ")
        text = wikiLinkWithAliasRegex.replace(text, "$1")
        text = wikiLinkSimpleRegex.replace(text, "$1")
        text = text.replace("'''", "").replace("''", "")
        text = whitespaceRegex.replace(text, " ").trim()
        return text.take(58)
    }

    private fun inferEraFromText(text: String): String {
        val yearMatch = Regex("""\b(19[4-9]\d|20[0-2]\d)\b""").find(text)
        val earthMatch = Regex("""Earth-\d+""", RegexOption.IGNORE_CASE).find(text)
        return when {
            earthMatch != null && yearMatch != null -> "${earthMatch.value} • ${yearMatch.value}"
            earthMatch != null -> "${earthMatch.value} Continuity"
            yearMatch != null -> "Marvel Comics • ${yearMatch.value}"
            text.contains("MCU", ignoreCase = true) || text.contains("Earth-199999", ignoreCase = true) -> "MCU Continuity"
            else -> "Marvel Comics Archive"
        }
    }

    private fun inferClassificationFromTitle(title: String): String {
        val lower = title.lowercase()
        return when {
            lower.contains("buster") -> "Heavy Siege Armor"
            lower.contains("armor") || lower.contains("model") || lower.contains("mark ") -> "Powered Battle Armor"
            lower.contains("symbiote") || lower.contains("venom") || lower.contains("carnage") -> "Symbiote Bio-Suit"
            lower.contains("stealth") || lower.contains("x-force") || lower.contains("noir") -> "Covert Stealth Suit"
            lower.contains("cosmic") || lower.contains("phoenix") || lower.contains("god") -> "Cosmic / Celestial Regalia"
            lower.contains("habit") || lower.contains("vibranium") -> "Vibranium Weave Habit"
            lower.contains("uniform") -> "Official Team Uniform"
            lower.contains("suit") || lower.contains("costume") -> "Official Marvel Costume"
            else -> "Verified Comic Costume"
        }
    }

    private fun inferFeaturesFromTitle(title: String, characterName: String): List<String> {
        val lower = title.lowercase()
        val features = mutableListOf("Official Marvel Database Photo")
        when {
            lower.contains("buster") -> features.addAll(listOf("Heavy Containment Plating", "Extreme Strength Output"))
            lower.contains("armor") || lower.contains("model") || lower.contains("mark") -> features.addAll(listOf("Reinforced Exosuit Hull", "Advanced Weapons Array"))
            lower.contains("stealth") -> features.addAll(listOf("Optical & Radar Cloaking", "Silent Combat Profile"))
            lower.contains("symbiote") -> features.addAll(listOf("Living Tendril Morphing", "Amplified Physical Stats"))
            lower.contains("cosmic") || lower.contains("god") -> features.addAll(listOf("Cosmic Energy Channeling", "Multiversal Durability"))
            else -> features.addAll(listOf("Canonical $characterName Attire", "Comic Issue Verified"))
        }
        return features.take(3)
    }

    private fun inferStatModifiersFromTitle(title: String, index: Int): StatModifiers {
        val lower = title.lowercase()
        return when {
            lower.contains("buster") -> StatModifiers(strength = 14, durability = 12, speed = -10)
            lower.contains("god") || lower.contains("cosmic") || lower.contains("phoenix") -> StatModifiers(power = 12, durability = 8, strength = 6)
            lower.contains("symbiote") -> StatModifiers(strength = 10, durability = 8, power = 8)
            lower.contains("stealth") || lower.contains("noir") -> StatModifiers(speed = 8, combat = 6, intelligence = 4)
            lower.contains("armor") || lower.contains("model") || lower.contains("mark") -> StatModifiers(durability = 8, power = 6, strength = 4)
            index % 3 == 0 -> StatModifiers(combat = 5, durability = 4)
            index % 3 == 1 -> StatModifiers(speed = 6, power = 5)
            else -> StatModifiers(strength = 5, intelligence = 4)
        }
    }

    private fun suitPalettesFor(alignment: CharacterAlignment): List<Triple<Long, Long, Long>> = when (alignment) {
        CharacterAlignment.VILLAIN -> listOf(
            Triple(0xFF991B1B, 0xFFF59E0B, 0xFFF8FAFC),
            Triple(0xFF4C1D95, 0xFFA855F7, 0xFFF5B82E),
            Triple(0xFF14532D, 0xFF34D399, 0xFFF5B82E),
            Triple(0xFF1E293B, 0xFFEF4444, 0xFFCBD5E1)
        )
        CharacterAlignment.COSMIC -> listOf(
            Triple(0xFF312E81, 0xFF38BDF8, 0xFFFDE047),
            Triple(0xFF581C87, 0xFFC084FC, 0xFF38BDF8),
            Triple(0xFF0F172A, 0xFFF5B82E, 0xFF38BDF8)
        )
        CharacterAlignment.ANTI_HERO -> listOf(
            Triple(0xFF1E293B, 0xFFF59E0B, 0xFFEF4444),
            Triple(0xFF7F1D1D, 0xFF94A3B8, 0xFFF5B82E),
            Triple(0xFF111827, 0xFFE2E8F0, 0xFFDC2626)
        )
        CharacterAlignment.HERO -> listOf(
            Triple(0xFFB71C1C, 0xFFF5B82E, 0xFF38BDF8),
            Triple(0xFF1D4ED8, 0xFFEF4444, 0xFFF8FAFC),
            Triple(0xFF0F172A, 0xFF38BDF8, 0xFFF5B82E),
            Triple(0xFF065F46, 0xFF34D399, 0xFFF5B82E)
        )
    }

    private fun normalizeImageKey(url: String): String {
        val base = url.substringBefore("/revision/latest").lowercase().trim()
        return base.substringAfterLast("/")
    }

    private fun normalizeNameKey(name: String): String =
        name.lowercase().replace(Regex("""[^a-z0-9]"""), "")
}
