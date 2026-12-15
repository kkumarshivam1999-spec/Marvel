package com.example.data.model

import androidx.compose.runtime.Immutable

@Immutable
data class AbilityStats(
    val intelligence: Int,
    val strength: Int,
    val speed: Int,
    val durability: Int,
    val power: Int,
    val combat: Int
) {
    val overallRating: Int
        get() = ((intelligence + strength + speed + durability + power + combat) / 6.0).toInt().coerceIn(1, 100)

    fun withModifiers(modifiers: StatModifiers): AbilityStats = AbilityStats(
        intelligence = (intelligence + modifiers.intelligence).coerceIn(5, 100),
        strength = (strength + modifiers.strength).coerceIn(5, 100),
        speed = (speed + modifiers.speed).coerceIn(5, 100),
        durability = (durability + modifiers.durability).coerceIn(5, 100),
        power = (power + modifiers.power).coerceIn(5, 100),
        combat = (combat + modifiers.combat).coerceIn(5, 100)
    )
}

@Immutable
data class StatModifiers(
    val intelligence: Int = 0,
    val strength: Int = 0,
    val speed: Int = 0,
    val durability: Int = 0,
    val power: Int = 0,
    val combat: Int = 0
) {
    val hasChanges: Boolean
        get() = intelligence != 0 || strength != 0 || speed != 0 ||
            durability != 0 || power != 0 || combat != 0
}

enum class CharacterAlignment(val label: String) {
    HERO("Hero"),
    VILLAIN("Villain"),
    ANTI_HERO("Anti-Hero"),
    COSMIC("Cosmic")
}

enum class MarvelTeam(val label: String) {
    ALL("All"),
    AVENGERS("Avengers"),
    X_MEN("X-Men"),
    SPIDER_VERSE("Spider-Verse"),
    COSMIC("Cosmic"),
    DEFENDERS("Street & Mystic"),
    VILLAINS("Villains"),
    FAVORITES("Favorites")
}

enum class SortOption(val label: String) {
    FEATURED("Featured"),
    POWER_HIGH("Power Level"),
    NAME_AZ("A – Z"),
    MOST_COSTUMES("Most Suits")
}

enum class ArchiveBrowseMode(val label: String) {
    FULL_MULTIVERSE("20K+ Official"),
    CURATED_ROSTER("Top 400+"),
    OFFICIAL_COSTUMES("200+ Suits")
}

enum class WikiUniverseScope(val label: String, val categoryTitle: String) {
    EARTH_616("Official Earth-616 (20K+)", "Category:Earth-616/Characters"),
    ALL_MULTIVERSE("All Multiverse (100K+)", "Category:Characters")
}

@Immutable
data class MarvelCostume(
    val id: String,
    val name: String,
    val era: String,
    val classification: String,
    val description: String,
    val specialFeatures: List<String>,
    val primaryColorHex: Long,
    val secondaryColorHex: Long,
    val accentColorHex: Long,
    val imageUrl: String,
    val applySuitColorGrade: Boolean = false,
    val statModifiers: StatModifiers = StatModifiers()
) {
    val hasRealSuitPhoto: Boolean
        get() = imageUrl.isNotBlank() && !applySuitColorGrade
}

@Immutable
data class MarvelCharacter(
    val id: String,
    val apiId: Int? = null,
    val wikiPageTitle: String? = null,
    val isWikiDetailLoaded: Boolean = true,
    val areFullCostumesLoaded: Boolean = false,
    val costumesContinueToken: String? = null,
    val costumesContinueCategory: String? = null,
    val universe: String = "Earth-616",
    val name: String,
    val realName: String,
    val title: String,
    val quote: String,
    val alignment: CharacterAlignment,
    val teams: List<MarvelTeam>,
    val imageUrl: String,
    val baseStats: AbilityStats,
    val biographySummary: String,
    val originStory: String,
    val firstAppearance: String,
    val placeOfBirth: String,
    val alterEgos: String,
    val aliases: List<String>,
    val race: String,
    val height: String,
    val weight: String,
    val occupation: String,
    val baseOfOperations: String,
    val groupAffiliation: String,
    val relatives: String,
    val signaturePowers: List<String>,
    val costumes: List<MarvelCostume>,
    val isFeatured: Boolean = false
) {
    val defaultCostume: MarvelCostume
        get() = costumes.first()
}
