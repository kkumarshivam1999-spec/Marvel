package com.example.data.catalog

import androidx.compose.runtime.Immutable
import com.example.data.model.MarvelCharacter

@Immutable
data class ComicStoryline(
    val id: String,
    val title: String,
    val issues: String,
    val year: String,
    val summary: String,
    val tag: String
)

@Immutable
data class MultiverseVariant(
    val universeCode: String,
    val variantName: String,
    val roleLabel: String,
    val differenceNote: String,
    val accentColorHex: Long
)

object CharacterLoreExtras {

    fun getMustReadComics(character: MarvelCharacter): List<ComicStoryline> {
        curatedComics[character.id]?.let { return it }
        return listOf(
            ComicStoryline(
                id = "${character.id}-debut",
                title = "Origin & First Appearance",
                issues = character.firstAppearance,
                year = extractYear(character.firstAppearance),
                summary = "The landmark issue introducing ${character.name} (${character.realName}) to the Marvel Universe.",
                tag = "DEBUT"
            ),
            ComicStoryline(
                id = "${character.id}-spotlight",
                title = "${character.name}: Essential Spotlight",
                issues = "${character.universe} Continuity Archives",
                year = "Classic Era",
                summary = "Explores ${character.name}'s defining battles alongside ${character.groupAffiliation.take(60)}.",
                tag = "ESSENTIAL"
            ),
            ComicStoryline(
                id = "${character.id}-modern",
                title = "Secret Wars & Multiverse Saga",
                issues = "Battleworld Crossover Tie-Ins",
                year = "Modern Era",
                summary = "High-stakes multiversal conflict testing ${character.name}'s full ability power grid.",
                tag = "CROSSOVER"
            )
        )
    }

    fun getMultiverseVariants(character: MarvelCharacter): List<MultiverseVariant> {
        curatedVariants[character.id]?.let { return it }
        return listOf(
            MultiverseVariant(
                universeCode = character.universe,
                variantName = "${character.name} (Prime)",
                roleLabel = "Main Continuity",
                differenceNote = "Primary version documented in ${character.universe} with baseline rating ${character.baseStats.overallRating}.",
                accentColorHex = 0xFFE62429
            ),
            MultiverseVariant(
                universeCode = "Earth-199999",
                variantName = "MCU Cinematic Variant",
                roleLabel = "Live-Action Reality",
                differenceNote = "Grounded modern adaptation interwoven with the Infinity Saga and Multiverse Saga timelines.",
                accentColorHex = 0xFF38BDF8
            ),
            MultiverseVariant(
                universeCode = "Earth-1610",
                variantName = "Ultimate Universe",
                roleLabel = "Modern Reimagining",
                differenceNote = "Grittier 21st-century reimagining with streamlined origins and militarized S.H.I.E.L.D. ties.",
                accentColorHex = 0xFFF5B82E
            ),
            MultiverseVariant(
                universeCode = "Earth-2149",
                variantName = "Marvel Zombies Reality",
                roleLabel = "Apocalyptic Variant",
                differenceNote = "Dark alternate reality overrun by the Hunger Gospel cosmic contagion.",
                accentColorHex = 0xFF22C55E
            )
        )
    }

    private fun extractYear(text: String): String {
        return Regex("""(19|20)\d{2}""").find(text)?.value ?: "Classic"
    }

    private val curatedComics: Map<String, List<ComicStoryline>> = mapOf(
        "iron-man" to listOf(
            ComicStoryline("im-c1", "Demon in a Bottle", "Iron Man #120–128", "1979", "Tony Stark faces his greatest adversary yet—not a supervillain, but personal crisis and Justin Hammer's sabotage.", "MASTERPIECE"),
            ComicStoryline("im-c2", "Armor Wars", "Iron Man #225–232", "1987", "Discovering Stark tech was stolen to build villain armors, Iron Man launches a ruthless global crusade to reclaim it.", "ESSENTIAL"),
            ComicStoryline("im-c3", "Extremis", "Iron Man Vol. 4 #1–6", "2005", "Warren Ellis reinvents Tony Stark for the modern era as nanotech Extremis permanently merges man and machine.", "MODERN CLASSIC")
        ),
        "spider-man" to listOf(
            ComicStoryline("sm-c1", "If This Be My Destiny…!", "Amazing Spider-Man #31–33", "1965", "Trapped beneath tons of steel while Aunt May's life hangs in the balance, Peter discovers his unbreakable willpower.", "LEGENDARY"),
            ComicStoryline("sm-c2", "Kraven's Last Hunt", "Web of Spider-Man #31–32 & ASM #293–294", "1987", "Kraven buries Spider-Man alive and dons the black suit to prove himself superior in Spidey's darkest thriller.", "MASTERPIECE"),
            ComicStoryline("sm-c3", "Spider-Verse", "Amazing Spider-Man Vol. 3 #9–15", "2014", "Every Spider-Totem across the infinite multiverse unites against Morlun and the Inheritors.", "MULTIVERSE")
        ),
        "captain-america" to listOf(
            ComicStoryline("cap-c1", "The Winter Soldier", "Captain America Vol. 5 #1–14", "2005", "Steve Rogers uncovers a shadowy Soviet assassin whose face shatters everything he believed about World War II.", "MASTERPIECE"),
            ComicStoryline("cap-c2", "Civil War", "Civil War #1–7", "2006", "Captain America leads the Secret Avengers against Iron Man's Superhuman Registration Act.", "EVENT"),
            ComicStoryline("cap-c3", "Man Out of Time", "Captain America: Man Out of Time #1–5", "2010", "A poignant retelling of Steve's awakening in the modern world after decades frozen in Arctic ice.", "ESSENTIAL")
        ),
        "thor" to listOf(
            ComicStoryline("th-c1", "The God Butcher & Godbomb", "Thor: God of Thunder #1–11", "2012", "Three Thors across past, present, and far future unite to stop Gorr the God Butcher from erasing divinity.", "MASTERPIECE"),
            ComicStoryline("th-c2", "The Surtur Saga", "Thor #337–353", "1983", "Walt Simonson's mythic epic introducing Beta Ray Bill and Asgard's apocalyptic defense against Surtur.", "CLASSIC"),
            ComicStoryline("th-c3", "Thor: Ragnarok (Disassembled)", "Thor Vol. 2 #80–85", "2004", "Thor sacrifices everything to break the endless cycle of Ragnarok and ascend as Rune King Thor.", "COSMIC")
        ),
        "hulk" to listOf(
            ComicStoryline("hk-c1", "Planet Hulk", "Incredible Hulk #92–105", "2006", "Exiled to Sakaar by the Illuminati, Hulk rises from gladiator slave to planetary king.", "MASTERPIECE"),
            ComicStoryline("hk-c2", "World War Hulk", "World War Hulk #1–5", "2007", "The Green Scar returns to Earth with the Warbound, tearing through the Avengers, X-Men, and Sentry.", "EVENT"),
            ComicStoryline("hk-c3", "The Immortal Hulk", "Immortal Hulk #1–50", "2018", "Al Ewing reimagines Hulk as cosmic body-horror tied to the Green Door and the One Below All.", "MODERN CLASSIC")
        ),
        "wolverine" to listOf(
            ComicStoryline("wv-c1", "Wolverine (Japan Miniseries)", "Wolverine #1–4", "1982", "Chris Claremont and Frank Miller send Logan to Tokyo to fight for honor and Mariko Yashida.", "MASTERPIECE"),
            ComicStoryline("wv-c2", "Weapon X", "Marvel Comics Presents #72–84", "1991", "The haunting, visceral origin of how adamantium was bonded to Logan's skeleton.", "ORIGIN"),
            ComicStoryline("wv-c3", "Old Man Logan", "Wolverine Vol. 3 #66–72", "2008", "Fifty years after villains conquered America, an aged pacifist Logan crosses the Wastelands one last time.", "CLASSIC")
        ),
        "thanos" to listOf(
            ComicStoryline("tn-c1", "Thanos Quest & Infinity Gauntlet", "Infinity Gauntlet #1–6", "1991", "Thanos assembles all six Infinity Gems and snaps away half of all life in the universe.", "LEGENDARY"),
            ComicStoryline("tn-c2", "Thanos Wins", "Thanos Vol. 2 #13–18", "2017", "Thanos travels millions of years ahead to meet King Thanos—the future self who killed every hero and god.", "MODERN CLASSIC"),
            ComicStoryline("tn-c3", "Infinity", "Infinity #1–6", "2013", "While the Avengers battle Builders in deep space, Thanos and the Black Order invade Earth.", "EVENT")
        ),
        "doctor-doom" to listOf(
            ComicStoryline("ddm-c1", "Books of Doom", "Books of Doom #1–6", "2005", "The definitive biography of Victor von Doom's rise from persecuted orphan to Latverian monarch.", "ORIGIN"),
            ComicStoryline("ddm-c2", "Triumph and Torment", "Doctor Strange & Doctor Doom Graphic Novel", "1989", "Doom allies with Doctor Strange to descend into Mephisto's realm and free his mother's soul.", "MASTERPIECE"),
            ComicStoryline("ddm-c3", "Secret Wars (2015)", "Secret Wars #1–9", "2015", "As the multiverse dies, Victor saves reality by reforging Battleworld as God Emperor Doom.", "MULTIVERSE")
        ),
        "spider-man-2099" to emptyList(),
        "venom" to listOf(
            ComicStoryline("vn-c1", "Lethal Protector", "Venom: Lethal Protector #1–6", "1993", "Eddie Brock moves to San Francisco and transforms from Spider-Man's nemesis into a ferocious anti-hero.", "CLASSIC"),
            ComicStoryline("vn-c2", "King in Black", "King in Black #1–5", "2020", "Knull, ancient god of the symbiotes, engulfs Earth in darkness until Eddie rises as the God of Light.", "EVENT"),
            ComicStoryline("vn-c3", "Maximum Carnage", "Spider-Man Unlimited #1 & Crossover", "1993", "Venom and Spider-Man forge an uneasy truce to stop Carnage's rampage across Manhattan.", "CROSSOVER")
        ),
        "deadpool" to listOf(
            ComicStoryline("dp-c1", "The Good, the Bad and the Ugly", "Deadpool Vol. 3 #15–19", "2013", "Deadpool teams with Wolverine and Captain America in a surprisingly heartbreaking North Korean conspiracy.", "MASTERPIECE"),
            ComicStoryline("dp-c2", "Deadpool Kills the Marvel Universe", "Deadpool Kills the Marvel Universe #1–4", "2012", "An unhinged alternate-reality Wade breaks the fourth wall and systematically hunts every hero.", "ALT REALITY"),
            ComicStoryline("dp-c3", "Uncanny X-Force: The Dark Angel Saga", "Uncanny X-Force #1–18", "2010", "Wade shows his hidden heroic heart alongside Wolverine's covert X-Force strike team.", "ESSENTIAL")
        ),
        "daredevil" to listOf(
            ComicStoryline("dd-c1", "Born Again", "Daredevil #227–233", "1986", "Kingpin learns Matt Murdock's secret identity and systematically destroys his life—only for Daredevil to rise anew.", "MASTERPIECE"),
            ComicStoryline("dd-c2", "The Man Without Fear", "Daredevil: Man Without Fear #1–5", "1993", "Frank Miller and John Romita Jr.'s definitive gritty retelling of Matt's origin and black vigilante suit.", "ORIGIN"),
            ComicStoryline("dd-c3", "Know Fear / Devil's Reign", "Daredevil Vol. 6 #1–36", "2019", "Chip Zdarsky's critically acclaimed saga of guilt, redemption, and Kingpin's war on New York vigilantes.", "MODERN CLASSIC")
        )
    )

    private val curatedVariants: Map<String, List<MultiverseVariant>> = mapOf(
        "iron-man" to listOf(
            MultiverseVariant("Earth-616", "Prime Tony Stark", "Main Comics", "Inventor of Bleeding Edge, Hulkbuster & Superior Endo-Sym armors.", 0xFFE62429),
            MultiverseVariant("Earth-199999", "MCU Tony Stark", "Cinematic", "Sacrificed himself in Mark LXXXV using all 6 Infinity Stones to defeat Thanos.", 0xFFF5B82E),
            MultiverseVariant("Earth-1610", "Ultimate Iron Man", "Ultimate", "Possessed neural tissue throughout his entire body and piloted the colossal Iron Tech suits.", 0xFF38BDF8),
            MultiverseVariant("Earth-6160", "Iron Lad (New Ultimate)", "Teen Prodigy", "Young Tony Stark leading the Ultimates to restore a world altered by The Maker.", 0xFFA855F7)
        ),
        "spider-man" to listOf(
            MultiverseVariant("Earth-616", "Peter Parker (Prime)", "Main Comics", "Original Wall-Crawler, scientist, and veteran of every Earth-616 crisis.", 0xFFE62429),
            MultiverseVariant("Earth-1610", "Miles Morales", "Ultimate / Spider-Verse", "Venom-Strike bio-electricity and optical camouflage invisibility.", 0xFF111827),
            MultiverseVariant("Earth-928", "Spider-Man 2099 (Miguel O'Hara)", "Future Nueva York", "Organic webbing, talons, venomous fangs, and gliding cyber-cape.", 0xFF1D4ED8),
            MultiverseVariant("Earth-65", "Spider-Gwen (Ghost-Spider)", "Alt Reality", "Gwen Stacy bitten by the radioactive spider; drummer and multiverse traveler.", 0xFFF472B6),
            MultiverseVariant("Earth-90214", "Spider-Man Noir", "1933 Great Depression", "Hardboiled trench-coat detective empowered by a mystical spider totem.", 0xFF64748B)
        ),
        "thor" to listOf(
            MultiverseVariant("Earth-616", "Thor Odinson (All-Father)", "Main Comics", "Wielder of Mjolnir, Odinforce, and Herald of Thunder.", 0xFF38BDF8),
            MultiverseVariant("Earth-199999", "MCU Thor", "Cinematic", "Forged Stormbreaker on Nidavellir and founded New Asgard in Norway.", 0xFFE62429),
            MultiverseVariant("Earth-1610", "Ultimate Thor", "Ultimate", "Wielded an axe-hammer Mjolnir hybrid and challenged the world's status quo.", 0xFFF5B82E),
            MultiverseVariant("Earth-14412", "Old King Thor", "Far Future", "Last god standing at the heat-death of the universe, wielding the Necrosword and Phoenix.", 0xFFA855F7)
        ),
        "wolverine" to listOf(
            MultiverseVariant("Earth-616", "Logan (Prime X-Man)", "Main Comics", "Indestructible adamantium skeleton, X-Men mentor, and Avengers veteran.", 0xFFEAB308),
            MultiverseVariant("Earth-807128", "Old Man Logan", "Wastelands", "Aged survivor from a villain-ruled wasteland who crossed over to Earth-616.", 0xFF92400E),
            MultiverseVariant("Earth-10005", "Fox / Deadpool & Wolverine", "Cinematic", "The 'Worst Wolverine' who found redemption wearing the iconic yellow-and-blue suit.", 0xFF1D4ED8),
            MultiverseVariant("Earth-295", "Weapon X (Age of Apocalypse)", "One-Handed Rebel", "Lost his left hand to Cyclops yet still unleashes claws directly from the stump.", 0xFFDC2626)
        ),
        "thanos" to listOf(
            MultiverseVariant("Earth-616", "Thanos of Titan", "Main Comics", "Nihilistic cosmic genius obsessed with Mistress Death and universal supremacy.", 0xFF6B21A8),
            MultiverseVariant("Earth-199999", "MCU Mad Titan", "Cinematic", "Believed wiping out half of all life would save the universe from resource collapse.", 0xFFF5B82E),
            MultiverseVariant("Earth-TRN666", "King Thanos", "Thanos Wins Future", "Slaughtered Galactus, Celestials, and every Avenger to rule the end of time.", 0xFFDC2626),
            MultiverseVariant("Earth-199999-WI", "Ravager Thanos (What If)", "Reformed", "Talked out of genocide by Star-Lord T'Challa and joined the Ravagers!", 0xFF22C55E)
        ),
        "doctor-doom" to listOf(
            MultiverseVariant("Earth-616", "Victor von Doom", "Main Comics", "Monarch of Latveria, scientific genius, and rival for Sorcerer Supreme.", 0xFF047857),
            MultiverseVariant("Earth-15513", "God Emperor Doom", "Battleworld", "Wielded the Beyonders' omnipotence as supreme ruler of the stitched multiverse.", 0xFFF8FAFC),
            MultiverseVariant("Earth-928", "Doom 2099", "Cyberpunk Future", "Liberated Latveria and conquered the corporate United States in 2099.", 0xFF38BDF8),
            MultiverseVariant("Earth-6160", "Ultimate Reed / Doom", "New Ultimate", "Alternate Reed Richards tortured by The Maker and forced into the iron mask.", 0xFFF5B82E)
        )
    )
}
