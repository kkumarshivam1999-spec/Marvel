package com.example.data.catalog

import com.example.data.model.MarvelCharacter
import com.example.data.model.MarvelCostume
import com.example.data.model.StatModifiers

/**
 * Expands the curated flagship Marvel catalog with 96 additional authentic,
 * official Marvel Comics & MCU costumes (bringing the built-in official Marvel
 * costume catalog to 225+ distinct suits, on top of thousands synced live from
 * the Marvel Database).
 */
object OfficialMarvelCostumesExpansion {

    private fun suit(
        id: String,
        name: String,
        era: String,
        classification: String,
        description: String,
        features: List<String>,
        primary: Long,
        secondary: Long,
        accent: Long,
        imageUrl: String,
        mods: StatModifiers = StatModifiers()
    ) = MarvelCostume(
        id = id,
        name = name,
        era = era,
        classification = classification,
        description = description,
        specialFeatures = features,
        primaryColorHex = primary,
        secondaryColorHex = secondary,
        accentColorHex = accent,
        imageUrl = imageUrl,
        applySuitColorGrade = true,
        statModifiers = mods
    )

    val extraCostumesByCharacterId: Map<String, List<MarvelCostume>> = mapOf(
        "iron-man" to listOf(
            suit(
                id = "im-model-2-gold",
                name = "Model 1 Mk III Golden Avenger",
                era = "Tales of Suspense #40 • 1963",
                classification = "Gold-Plated Iron Exosuit",
                description = "Tony Stark's iconic gold repaint of his earliest armor to reassure the public while adding upgraded transistorized micro-motors and magnetic repulsors.",
                features = listOf("Gold-Tinted Steel Shell", "Magnetic Beam Projectors", "Transistor Jet Boots"),
                primary = 0xFFD97706, secondary = 0xFFFDE047, accent = 0xFFB45309,
                imageUrl = "$CDN_IMG/346-iron-man.jpg",
                mods = StatModifiers(strength = -10, speed = -15, durability = -5, power = -18)
            ),
            suit(
                id = "im-model-4-classic",
                name = "Model 4 Classic Red & Gold",
                era = "Iron Man #85 • 1976",
                classification = "Classic Silver/Bronze Age Armor",
                description = "The most enduring comic-book Iron Man armor, worn throughout Demon in a Bottle and classic Avengers sagas with polarized chain-mail micro-scales.",
                features = listOf("Polarized Micro-Scale Alloy", "Classic Chest Unibeam", "Roller-Skate Jet Boosters"),
                primary = 0xFFDC2626, secondary = 0xFFFACC15, accent = 0xFFFEF08A,
                imageUrl = "$CDN_IMG/346-iron-man.jpg",
                mods = StatModifiers(combat = 4, durability = 2)
            ),
            suit(
                id = "im-stealth-model-7",
                name = "Model 7 Stealth Armor",
                era = "Iron Man #152 • 1981",
                classification = "Covert Radar-Invisible Suit",
                description = "Deep midnight-blue infiltration armor stripped of heavy weaponry to accommodate radar-absorbing composite plating and thermal-masking baffles.",
                features = listOf("Radar-Absorbing Hull", "Thermal Cloak Baffles", "Silent Flight Thrusters"),
                primary = 0xFF0F172A, secondary = 0xFF1E3A8A, accent = 0xFF38BDF8,
                imageUrl = "$CDN_IMG/346-iron-man.jpg",
                mods = StatModifiers(speed = 10, intelligence = 4, power = -12)
            ),
            suit(
                id = "im-extremis-model-29",
                name = "Model 29 Extremis Armor",
                era = "Iron Man (Vol. 4) #5 • 2006",
                classification = "Techno-Organic Interface Suit",
                description = "Directly fused to Tony's nervous system via the Extremis virus, storing its golden undersheath inside his bones for instantaneous satellite-linked combat reflexes.",
                features = listOf("Direct Neural Reflex Link", "Global Satellite Uplink", "Accelerated Healing Factor"),
                primary = 0xFFB91C1C, secondary = 0xFFF59E0B, accent = 0xFF60A5FA,
                imageUrl = "$CDN_IMG/346-iron-man.jpg",
                mods = StatModifiers(speed = 12, intelligence = 6, combat = 8)
            ),
            suit(
                id = "im-thorbuster",
                name = "Model 22 Thorbuster Armor",
                era = "Iron Man (Vol. 3) #64 • 2003",
                classification = "Asgardian Crystal Siege Rig",
                description = "Towering Destroyer-inspired battle rig powered by an enchanted Asgardian crystal gifted by Thor, engineered to absorb and redirect Odinforce lightning.",
                features = listOf("Asgardian Crystal Core", "Odinforce Energy Siphon", "Destroyer-Class Hull"),
                primary = 0xFF7F1D1D, secondary = 0xFFF5B82E, accent = 0xFF38BDF8,
                imageUrl = "$CDN_IMG/346-iron-man.jpg",
                mods = StatModifiers(strength = 15, durability = 15, power = 10, speed = -10)
            ),
            suit(
                id = "im-model-42",
                name = "Model 42 Black & Gold",
                era = "Iron Man (Vol. 5) #1 • 2012",
                classification = "Liquid-Metal Prototype Armor",
                description = "Sleek obsidian-black and brushed-gold modular armor designed for deep-cover Marvel NOW! missions with swappable stealth, heavy, and space attachments.",
                features = listOf("Liquid Smart-Metal Seams", "Modular Weapon Hardpoints", "Red Arc Telemetry Nodes"),
                primary = 0xFF111827, secondary = 0xFFEAB308, accent = 0xFFEF4444,
                imageUrl = "$CDN_IMG/346-iron-man.jpg",
                mods = StatModifiers(speed = 8, combat = 6, durability = 4)
            ),
            suit(
                id = "im-deep-space-45",
                name = "Model 45 Deep Space Armor",
                era = "Iron Man (Vol. 5) #5 • 2013",
                classification = "Interstellar Guardians Exosuit",
                description = "Built for Tony's tenure with the Guardians of the Galaxy, featuring warp-capable ion thrusters, cosmic radiation shielding, and onboard AI P.E.P.P.E.R.",
                features = listOf("Warp-Speed Ion Thrusters", "Cosmic Radiation Shielding", "Zero-G Plasma Cannons"),
                primary = 0xFF991B1B, secondary = 0xFFE2E8F0, accent = 0xFF38BDF8,
                imageUrl = "$CDN_IMG/346-iron-man.jpg",
                mods = StatModifiers(speed = 18, durability = 8, power = 8)
            ),
            suit(
                id = "im-model-prime",
                name = "Model 51 Model-Prime Armor",
                era = "Invincible Iron Man #1 • 2015",
                classification = "Shape-Shifting Hex-Scale Suit",
                description = "All-in-one hexagonal smart-scale armor capable of morphing instantaneously into samurai blades, stealth camouflage, or a Hulkbuster frame at will.",
                features = listOf("Instant Hulkbuster Morph", "Hexagonal Zero-Friction Scales", "Energy Katana Projection"),
                primary = 0xFFDC2626, secondary = 0xFFF5B82E, accent = 0xFF00E5FF,
                imageUrl = "$CDN_IMG/346-iron-man.jpg",
                mods = StatModifiers(speed = 12, durability = 10, combat = 10, power = 6)
            ),
            suit(
                id = "im-godkiller-mk2",
                name = "Godkiller Armor Mark II",
                era = "Avengers (Vol. 8) #5 • 2018",
                classification = "Celestial-Scale Mega-Mech",
                description = "A colossal orbital-station-sized war machine modeled after ancient Aspirant Celestial-slaying tech, driven by eight nuclear reactors to battle Dark Celestials.",
                features = listOf("8 Nuclear Fusion Reactors", "Planetary Orbital Drop", "Celestial-Piercing Cannons"),
                primary = 0xFF312E81, secondary = 0xFFF59E0B, accent = 0xFF38BDF8,
                imageUrl = "$CDN_IMG/346-iron-man.jpg",
                mods = StatModifiers(strength = 15, durability = 15, power = 15, speed = -15)
            ),
            suit(
                id = "im-godbuster",
                name = "Model 63 Godbuster Armor",
                era = "Tony Stark: Iron Man #10 • 2019",
                classification = "eScape-Forged Apex Suit",
                description = "Designed inside the virtual eScape dimension without real-world constraints and 3D-printed into reality—one of the highest raw-energy armors Stark ever built.",
                features = listOf("Hyper-Condensed Unibeam", "Zero-Limit Arc Output", "Self-Destruct Overload Core"),
                primary = 0xFF7C2D12, secondary = 0xFFFACC15, accent = 0xFF38BDF8,
                imageUrl = "$CDN_IMG/346-iron-man.jpg",
                mods = StatModifiers(power = 15, durability = 12, strength = 10)
            ),
            suit(
                id = "im-model-70",
                name = "Model 70 Classic Redux",
                era = "Iron Man (Vol. 6) #1 • 2020",
                classification = "Retro-Modern Analog-Digital Suit",
                description = "Alex Ross-designed back-to-basics red-and-gold armor combining vintage comic elegance with modern holographic visor optics and anti-hack analog backups.",
                features = listOf("EMP-Proof Analog Backups", "Holographic Visor HUD", "Lightweight Titanium Weave"),
                primary = 0xFFCE1126, secondary = 0xFFF5B82E, accent = 0xFF60A5FA,
                imageUrl = "$CDN_IMG/346-iron-man.jpg",
                mods = StatModifiers(speed = 8, combat = 6, durability = 5)
            ),
            suit(
                id = "im-model-72-mysterium",
                name = "Model 72 Mysterium Armor",
                era = "Invincible Iron Man #16 • 2024",
                classification = "Anti-Magic Mutant-Forged Armor",
                description = "Forged from Krakoan Mysterium harvested from the White Hot Room—stronger than secondary adamantium, immune to Spider-Sense, and impervious to magic.",
                features = listOf("100% Magic Immunity", "Stronger Than Adamantium", "Zero-Thermal-Conductivity Hull"),
                primary = 0xFF991B1B, secondary = 0xFFF5B82E, accent = 0xFFE2E8F0,
                imageUrl = "$CDN_IMG/346-iron-man.jpg",
                mods = StatModifiers(durability = 15, strength = 12, power = 10, combat = 8)
            )
        ),
        "spider-man" to listOf(
            suit(
                id = "sm-armor-mk1",
                name = "Spider-Armor MK I (Silver Web)",
                era = "Web of Spider-Man #100 • 1993",
                classification = "Pseudo-Metallic Bulletproof Suit",
                description = "Forged at Empire State University from a silver pseudo-metallic compound to survive the New Enforcers' heavy artillery, trading agility for tank-grade armor.",
                features = listOf("Bulletproof Silver Plating", "Shock-Absorbing Impact Frame", "Reinforced Chrome Lenses"),
                primary = 0xFF64748B, secondary = 0xFF0F172A, accent = 0xFFE2E8F0,
                imageUrl = "$CDN_IMG/620-spider-man.jpg",
                mods = StatModifiers(durability = 18, strength = 6, speed = -10)
            ),
            suit(
                id = "sm-armor-mk2",
                name = "Spider-Armor MK II (Bulletproof)",
                era = "Amazing Spider-Man #656 • 2011",
                classification = "Horizon Labs Tactical Suit",
                description = "Built by Peter Parker after temporarily losing his Spider-Sense, combining matte-black kevlar plating with bright yellow magnetic web-shooters.",
                features = listOf("High-Caliber Ballistic Weave", "Magnetic Anti-Jammed Webs", "No-Spider-Sense Countermeasure"),
                primary = 0xFF111827, secondary = 0xFFFACC15, accent = 0xFF38BDF8,
                imageUrl = "$CDN_IMG/620-spider-man.jpg",
                mods = StatModifiers(durability = 14, combat = 6)
            ),
            suit(
                id = "sm-armor-mk3",
                name = "Spider-Armor MK III (Ends of the Earth)",
                era = "Amazing Spider-Man #682 • 2012",
                classification = "Anti-Sinister Six Battle Suit",
                description = "Heavy crimson-and-gunmetal Horizon Labs suit engineered specifically to counter every member of Doctor Octopus's Sinister Six simultaneously.",
                features = listOf("Electro Insulation Mesh", "Mysterio Illusion-Piercing Visor", "Chameleon Heartbeat Scanner"),
                primary = 0xFFB91C1C, secondary = 0xFF1E293B, accent = 0xFF38BDF8,
                imageUrl = "$CDN_IMG/620-spider-man.jpg",
                mods = StatModifiers(durability = 16, intelligence = 8, power = 10, combat = 8)
            ),
            suit(
                id = "sm-armor-mk4",
                name = "Spider-Armor MK IV (Parker Industries)",
                era = "Amazing Spider-Man (Vol. 4) #1 • 2015",
                classification = "Metallic Liquid-Mesh Nanotech",
                description = "Glowing emerald-emblem metallic suit funded by Parker Industries, packed with multi-spectrum optics, acid-web cartridges, and an expandable shield.",
                features = listOf("Glowing Green Chest Emblem", "Voice-Selected Web Varieties", "Anti-Grav & Thermal Sensors"),
                primary = 0xFFDC2626, secondary = 0xFF1D4ED8, accent = 0xFF22C55E,
                imageUrl = "$CDN_IMG/620-spider-man.jpg",
                mods = StatModifiers(durability = 12, intelligence = 6, power = 12, speed = 6)
            ),
            suit(
                id = "sm-bag-man",
                name = "Bombastic Bag-Man",
                era = "Amazing Spider-Man #258 • 1984",
                classification = "Improvised Fantastic Four Suit",
                description = "Worn right after Reed Richards separated the alien symbiote from Peter—a spare blue Fantastic Four uniform, a brown paper grocery bag, and a 'Kick Me' sign.",
                features = listOf("Unstable Molecule FF Suit", "Grocer's Paper Mask", "Barefoot Wall-Crawling"),
                primary = 0xFF2563EB, secondary = 0xFFB45309, accent = 0xFFF8FAFC,
                imageUrl = "$CDN_IMG/620-spider-man.jpg",
                mods = StatModifiers(combat = 2, speed = 4)
            ),
            suit(
                id = "sm-scarlet-spider",
                name = "Scarlet Spider (Ben Reilly Hoodie)",
                era = "Web of Spider-Man #118 • 1994",
                classification = "Street Vigilante Clone Suit",
                description = "Iconic full-crimson bodysuit topped with a sleeveless torn blue hoodie, oversized ankle pouches, and external impact-webbing wrist gauntlets.",
                features = listOf("Impact-Webbing Pellet Shooters", "Stinger Paralysis Darts", "Sleeveless Street Hoodie"),
                primary = 0xFFDC2626, secondary = 0xFF2563EB, accent = 0xFFF8FAFC,
                imageUrl = "$CDN_IMG/620-spider-man.jpg",
                mods = StatModifiers(combat = 8, speed = 6)
            ),
            suit(
                id = "sm-noir",
                name = "Spider-Man Noir (Earth-90214)",
                era = "Spider-Man: Noir #1 • 2009",
                classification = "1933 Great Depression Trenchcoat",
                description = "Kevlar-lined aviator goggles, fedora, black wool trenchcoat, and organic shadow-webbing worn by the gritty 1930s detective Peter Parker.",
                features = listOf("Kevlar Aviator Trenchcoat", "Organic Shadow Webbing", "Stealth Alley Ambush"),
                primary = 0xFF090D16, secondary = 0xFF475569, accent = 0xFFE2E8F0,
                imageUrl = "$CDN_IMG/620-spider-man.jpg",
                mods = StatModifiers(combat = 10, intelligence = 4, speed = 4)
            ),
            suit(
                id = "sm-cosmic",
                name = "Cosmic Spider-Man (Captain Universe)",
                era = "Spectacular Spider-Man #158 • 1989",
                classification = "Uni-Power Enigma Force Form",
                description = "Empowered by the cosmic Enigma Force, transforming Spider-Man's costume into a living starfield capable of punching the Grey Hulk into orbit.",
                features = listOf("Uni-Vision Cosmic Sight", "Matter Manipulation & Flight", "Hulk-Launching Strength"),
                primary = 0xFF1E1B4B, secondary = 0xFFF8FAFC, accent = 0xFF38BDF8,
                imageUrl = "$CDN_IMG/620-spider-man.jpg",
                mods = StatModifiers(strength = 40, power = 26, durability = 25, speed = 25)
            ),
            suit(
                id = "sm-unlimited",
                name = "Spider-Man Unlimited (Nano-Cape)",
                era = "Counter-Earth • 1999",
                classification = "Reed Richards Nanotech Suit",
                description = "Built with unstable nanotechnology featuring a glowing red web-cape, built-in sonic anti-symbiote emitters, and full optical invisibility.",
                features = listOf("Sonic Symbiote Blasters", "Gliding Web-Cape", "Optical Camouflage"),
                primary = 0xFFB91C1C, secondary = 0xFF0F172A, accent = 0xFF38BDF8,
                imageUrl = "$CDN_IMG/620-spider-man.jpg",
                mods = StatModifiers(speed = 10, power = 12, durability = 8)
            ),
            suit(
                id = "sm-oscorp",
                name = "Oscorp Gold-Goblin Tech Suit",
                era = "Amazing Spider-Man (Vol. 6) #7 • 2022",
                classification = "Norman Osborn Glider-Integrated Suit",
                description = "Reinforced crimson-and-blue suit built by a reformed Norman Osborn featuring glowing golden web-lenses, micro-spider-bombs, and an attachable Spider-Glider.",
                features = listOf("Deployable Spider-Glider", "Glowing Gold HUD Lenses", "Micro-Tracer Bombs"),
                primary = 0xFFDC2626, secondary = 0xFF1E3A8A, accent = 0xFFF5B82E,
                imageUrl = "$CDN_IMG/620-spider-man.jpg",
                mods = StatModifiers(power = 10, speed = 12, durability = 8)
            )
        ),
        "captain-america" to listOf(
            suit(
                id = "ca-wwii-invaders",
                name = "WWII Invaders Field Uniform",
                era = "Captain America Comics #1 • 1941",
                classification = "Vintage Triangular-Shield Uniform",
                description = "Steve Rogers' original 1941 European theater combat uniform paired with his iconic kite-shaped triangular steel heater shield.",
                features = listOf("Triangular Steel Shield", "Chainmail Chest Scales", "WWII Utility Belt"),
                primary = 0xFF1E3A8A, secondary = 0xFFB91C1C, accent = 0xFFE2E8F0,
                imageUrl = "$CDN_IMG/149-captain-america.jpg",
                mods = StatModifiers(combat = 4, durability = -2)
            ),
            suit(
                id = "ca-the-captain",
                name = "The Captain (Black & Red Suit)",
                era = "Captain America #337 • 1988",
                classification = "Independent Black Vibranium Suit",
                description = "Sleek black, red, and white uniform worn by Steve Rogers when he stepped down as Captain America—later inherited by U.S. Agent.",
                features = listOf("Pure Vibranium Disc Shield", "Stealth Black Scale Mail", "Zero-Oversight Field Gear"),
                primary = 0xFF0F172A, secondary = 0xFFDC2626, accent = 0xFFF8FAFC,
                imageUrl = "$CDN_IMG/149-captain-america.jpg",
                mods = StatModifiers(combat = 6, speed = 4)
            ),
            suit(
                id = "ca-nomad",
                name = "Nomad (Man Without a Country)",
                era = "Captain America #180 • 1974",
                classification = "Deep-Blue & Gold Cape Attire",
                description = "Adopted after the Secret Empire scandal shook Steve's faith in institutions—deep blue bodysuit, golden chest star, and sweeping yellow cape.",
                features = listOf("Golden Cape Sweep", "Unarmed Shieldless Mastery", "High-Mobility Acrobatic Weave"),
                primary = 0xFF1E3A8A, secondary = 0xFFFACC15, accent = 0xFF38BDF8,
                imageUrl = "$CDN_IMG/149-captain-america.jpg",
                mods = StatModifiers(speed = 6, combat = 5)
            ),
            suit(
                id = "ca-hydra-supreme",
                name = "Secret Empire Hydra Armor",
                era = "Secret Empire #9 • 2017",
                classification = "Cosmic-Cube Powered Exosuit",
                description = "Emerald-and-gold heavy powered battle armor forged for the Cosmic Cube-altered Stevil Rogers, channeling reality-warping shards.",
                features = listOf("Cosmic Cube Shard Core", "Energy-Projection Shield", "Powered Heavy Exoskeleton"),
                primary = 0xFF14532D, secondary = 0xFFF5B82E, accent = 0xFF22C55E,
                imageUrl = "$CDN_IMG/149-captain-america.jpg",
                mods = StatModifiers(strength = 20, durability = 18, power = 28)
            )
        ),
        "thor" to listOf(
            suit(
                id = "thor-ultimate",
                name = "Ultimate Thor (Earth-1610)",
                era = "The Ultimates #4 • 2002",
                classification = "Bio-Mechanical Weather Harness",
                description = "Sleek matte-black sleeveless battle harness adorned with glowing storm conduits and the axe-hammer hybrid Ultimate Mjolnir.",
                features = listOf("Axe-Hammer Ultimate Mjolnir", "Weather Conduit Belt", "Interdimensional Teleportation"),
                primary = 0xFF0F172A, secondary = 0xFF38BDF8, accent = 0xFFF5B82E,
                imageUrl = "$CDN_IMG/659-thor.jpg",
                mods = StatModifiers(power = 6, speed = 6)
            ),
            suit(
                id = "thor-unworthy",
                name = "Unworthy Thor (Jarnbjorn)",
                era = "The Unworthy Thor #1 • 2016",
                classification = "Uru-Arm Battle Nomad Gear",
                description = "Worn after losing Mjolnir—black Uru prosthetic left arm forged by the Dwarves and the Celestial-cleaving battleaxe Jarnbjorn.",
                features = listOf("Black Uru Prosthetic Arm", "Celestial-Slaying Jarnbjorn", "Toothgnasher War Chariot"),
                primary = 0xFF1E293B, secondary = 0xFF991B1B, accent = 0xFFF59E0B,
                imageUrl = "$CDN_IMG/659-thor.jpg",
                mods = StatModifiers(combat = 10, strength = 6, power = -8)
            ),
            suit(
                id = "thor-herald-galactus",
                name = "Herald of Thunder (Power Cosmic)",
                era = "Thor (Vol. 6) #1 • 2020",
                classification = "All-Father Cosmic Herald Regalia",
                description = "Star-infused black-and-silver armor worn when King Thor accepted the Power Cosmic from Galactus to confront the Black Winter.",
                features = listOf("Odinforce + Power Cosmic", "Cosmic Storm Ravens", "Galaxy-Shattering Godblast"),
                primary = 0xFF0F172A, secondary = 0xFF38BDF8, accent = 0xFFE2E8F0,
                imageUrl = "$CDN_IMG/659-thor.jpg",
                mods = StatModifiers(power = 15, speed = 15, durability = 10)
            ),
            suit(
                id = "thor-destroyer",
                name = "Destroyer-Fused War Armor",
                era = "Thor #381 • 1987",
                classification = "Enchanted Uru Battle Plate",
                description = "Heavy enchanted Asgardian armor forged by Tony Stark and Asgardian smiths to protect Thor's cursed bones in combat against Hela.",
                features = listOf("Full-Body Uru Plating", "Odin-Blessed Visor", "Cursed-Bone Stabilization"),
                primary = 0xFF1E3A8A, secondary = 0xFFF5B82E, accent = 0xFFDC2626,
                imageUrl = "$CDN_IMG/659-thor.jpg",
                mods = StatModifiers(durability = 14, strength = 8)
            )
        ),
        "hulk" to listOf(
            suit(
                id = "hulk-immortal",
                name = "Immortal Hulk (Devil Hulk)",
                era = "The Immortal Hulk #1 • 2018",
                classification = "Green Door Nocturnal Form",
                description = "Cunning, terrifying nocturnal persona resurrected through the metaphysical Green Door, radiating eerie gamma luminescence and near-total immortality.",
                features = listOf("Green Door Resurrection", "Tactical Gamma Manipulation", "Hyper-Regenerative Limbs"),
                primary = 0xFF14532D, secondary = 0xFF22C55E, accent = 0xFF090D16,
                imageUrl = "$CDN_IMG/332-hulk.jpg",
                mods = StatModifiers(intelligence = 22, durability = 10, power = 14)
            ),
            suit(
                id = "hulk-worldbreaker",
                name = "Worldbreaker Hulk",
                era = "World War Hulk #5 • 2007",
                classification = "Gamma Supernova Peak Form",
                description = "Unleashed at maximum grief and fury—crackling with blinding emerald gamma fire whose single footstep nearly fractured the Eastern Seaboard.",
                features = listOf("Seismic Gamma Footsteps", "Blinding Emerald Aura", "Peak Infinite Rage Multiplier"),
                primary = 0xFF15803D, secondary = 0xFF4ADE80, accent = 0xFFFDE047,
                imageUrl = "$CDN_IMG/332-hulk.jpg",
                mods = StatModifiers(strength = 10, power = 20, durability = 10)
            ),
            suit(
                id = "hulk-horseman-war",
                name = "Horseman of War (Apocalypse)",
                era = "Incredible Hulk #456 • 1997",
                classification = "Celestial Armored Enforcer",
                description = "Outfitted in gleaming metallic Celestial battle armor by Apocalypse, wielding an energy-forged war sword strong enough to stop Juggernaut cold.",
                features = listOf("Celestial Alloy War Plate", "Plasma Broadsword", "Juggernaut-Halting Strength"),
                primary = 0xFF334155, secondary = 0xFF22C55E, accent = 0xFF38BDF8,
                imageUrl = "$CDN_IMG/332-hulk.jpg",
                mods = StatModifiers(durability = 12, combat = 12, power = 10)
            )
        ),
        "black-panther" to listOf(
            suit(
                id = "bp-man-without-fear",
                name = "Hell's Kitchen Street Habit",
                era = "Black Panther: Man Without Fear #513 • 2010",
                classification = "Stripped-Down Urban Vigilante Suit",
                description = "Worn while guarding Hell's Kitchen for Matt Murdock without royal Wakandan tech—pure martial mastery, grappling claws, and stealth matte armor.",
                features = listOf("Zero-Tech Pure Mastery", "Urban Grappling Gauntlets", "Shadow-Weave Trench"),
                primary = 0xFF090D16, secondary = 0xFF334155, accent = 0xFFE2E8F0,
                imageUrl = "$CDN_IMG/106-black-panther.jpg",
                mods = StatModifiers(combat = 8, speed = 6)
            ),
            suit(
                id = "bp-king-of-dead",
                name = "King of the Dead Necropolis Habit",
                era = "Fantastic Four #608 • 2012",
                classification = "Bast-Blessed Ancestral Regalia",
                description = "Granted by the Panther Goddess Bast, linking T'Challa to the strength, combat skill, and ancestral wisdom of every past Black Panther.",
                features = listOf("Ancestral Panther Spirit Army", "Hard-Light Energy Spears", "Necropolis Teleportation"),
                primary = 0xFF1E1B4B, secondary = 0xFFF5B82E, accent = 0xFFA855F7,
                imageUrl = "$CDN_IMG/106-black-panther.jpg",
                mods = StatModifiers(power = 18, strength = 10, intelligence = 6)
            ),
            suit(
                id = "bp-vibranium-shadow",
                name = "Shadow Physics Stealth Habit",
                era = "Black Panther (Vol. 3) #1 • 1998",
                classification = "Christopher Priest Era Kimoyo Suit",
                description = "Sleek obsidian Vibranium mesh accented with subtle gold cuffs, Kimoyo card telemetry, and energy daggers capable of slicing through steel.",
                features = listOf("Hard-Light Energy Daggers", "Anti-Metal Claws", "Kimoyo Cloaking Field"),
                primary = 0xFF0F172A, secondary = 0xFFF5B82E, accent = 0xFF38BDF8,
                imageUrl = "$CDN_IMG/106-black-panther.jpg",
                mods = StatModifiers(intelligence = 6, speed = 6, combat = 5)
            )
        ),
        "doctor-strange" to listOf(
            suit(
                id = "ds-90s-trench",
                name = "1990s Midnight Sons Trenchcoat",
                era = "Doctor Strange: Sorcerer Supreme #60 • 1993",
                classification = "Occult Urban Sorcerer Attire",
                description = "Mystic crimson trenchcoat, dark face mask, and armored gauntlets adopted during the Siege of Darkness alongside Ghost Rider and Blade.",
                features = listOf("Chaos-Warded Trenchcoat", "Arcane Combat Gauntlets", "Shadow-Plane Stride"),
                primary = 0xFF7F1D1D, secondary = 0xFF0F172A, accent = 0xFFF5B82E,
                imageUrl = "$CDN_IMG/226-doctor-strange.jpg",
                mods = StatModifiers(combat = 8, durability = 6)
            ),
            suit(
                id = "ds-defenders-blue",
                name = "Classic Blue-Mask Defenders Suit",
                era = "Doctor Strange #177 • 1969",
                classification = "Eternity-Camouflaged Mystic Robes",
                description = "Full-head midnight-blue mystic mask and shimmering starry tunic worn during Strange's classic battles against Dormammu and Nightmare.",
                features = listOf("Full Mystic Face Mask", "Eye of Agamotto Medallion", "Astral Concealment"),
                primary = 0xFF1D4ED8, secondary = 0xFFDC2626, accent = 0xFFFDE047,
                imageUrl = "$CDN_IMG/226-doctor-strange.jpg",
                mods = StatModifiers(power = 6, speed = 4)
            ),
            suit(
                id = "ds-black-priest",
                name = "Black Priest (Time Runs Out)",
                era = "New Avengers (Vol. 3) #27 • 2014",
                classification = "Multiverse Incursion Robes",
                description = "Jet-black hooded robes and gleaming silver faceplate worn when Strange led the Black Priests, speaking Words of Creation to reshape collapsing universes.",
                features = listOf("Words of Creation Runes", "Incursion Survival Wards", "Eye-Sigil Silver Mask"),
                primary = 0xFF090D16, secondary = 0xFFCBD5E1, accent = 0xFFEF4444,
                imageUrl = "$CDN_IMG/226-doctor-strange.jpg",
                mods = StatModifiers(power = 12, intelligence = 6, durability = 8)
            )
        ),
        "scarlet-witch" to listOf(
            suit(
                id = "sw-uncanny-coat",
                name = "Uncanny Avengers Crimson Coat",
                era = "Uncanny Avengers #1 • 2012",
                classification = "Unity Squad Mystic Trench",
                description = "Modern tailored crimson long-coat, sleek scarlet headpiece, and fingerless casting gloves worn while bridging Avengers and X-Men unity.",
                features = listOf("Focused Hex-Bolt Channeling", "Armored Collar Trim", "Probability Shielding"),
                primary = 0xFFB91C1C, secondary = 0xFF1E1B4B, accent = 0xFFFB7185,
                imageUrl = "$CDN_IMG/579-scarlet-witch.jpg",
                mods = StatModifiers(combat = 6, durability = 5)
            ),
            suit(
                id = "sw-hellfire-gala",
                name = "Krakoa Hellfire Gala Regalia",
                era = "X-Men: Hellfire Gala • 2021",
                classification = "Chaos-Woven Celestial Gown",
                description = "Dramatic crimson couture gown woven with floating chaos-energy ribbons, worn during the Trial of Magneto and creation of the Waiting Room.",
                features = listOf("Waiting Room Soul Magic", "Floating Chaos Ribbons", "Ceremonial Crown"),
                primary = 0xFF9F1239, secondary = 0xFFF5B82E, accent = 0xFFFB7185,
                imageUrl = "$CDN_IMG/579-scarlet-witch.jpg",
                mods = StatModifiers(power = 8, intelligence = 4)
            ),
            suit(
                id = "sw-living-darkhold",
                name = "True Darkhold Absorbed Form",
                era = "Darkhold Omega #1 • 2022",
                classification = "Elder-God Chaos Ascendant",
                description = "After absorbing the True Darkhold and Chthon into her own soul, Wanda radiates dark obsidian-and-crimson runes with unmatched magical authority.",
                features = listOf("Chthon Essence Containment", "True Darkhold Omniscience", "Reality Stitch Hexes"),
                primary = 0xFF4C0519, secondary = 0xFFEF4444, accent = 0xFFF5B82E,
                imageUrl = "$CDN_IMG/579-scarlet-witch.jpg",
                mods = StatModifiers(power = 12, durability = 10, intelligence = 6)
            )
        ),
        "black-widow" to listOf(
            suit(
                id = "bw-1964-classic",
                name = "Original 1964 Fishnet & Cape",
                era = "Tales of Suspense #52 • 1964",
                classification = "Silver Age Espionage Gown",
                description = "Natasha's very first Marvel Comics appearance as a sleek emerald-and-indigo spy with a crimson veil and wrist-mounted grappling lines.",
                features = listOf("Classic Spy Disguise", "Concealed Widow's Bite", "Micro-Line Grapple"),
                primary = 0xFF1E3A8A, secondary = 0xFF15803D, accent = 0xFFDC2626,
                imageUrl = "$CDN_IMG/107-black-widow.jpg",
                mods = StatModifiers(intelligence = 4, speed = 4)
            ),
            suit(
                id = "bw-symbiote",
                name = "Sliver Symbiote Stealth Suit",
                era = "Venom (Vol. 5) #26 • 2023",
                classification = "Bio-Tactical Symbiote Bond",
                description = "Bonded with an offspring symbiote trained specifically for spycraft, granting silent wall-crawling, shape-shifted blades, and amplified strength.",
                features = listOf("Silent Symbiote Tendrils", "Instant Disguise Morphing", "Enhanced Bio-Durability"),
                primary = 0xFF090D16, secondary = 0xFFDC2626, accent = 0xFFE2E8F0,
                imageUrl = "$CDN_IMG/107-black-widow.jpg",
                mods = StatModifiers(strength = 18, durability = 16, power = 14)
            ),
            suit(
                id = "bw-grey-stealth",
                name = "Grey 1980s Tactical Catsuit",
                era = "Uncanny X-Men #268 • 1990",
                classification = "S.H.I.E.L.D. Urban Recon Suit",
                description = "Iconic slate-grey ballistic jumpsuit accented with gold Widow's Bite gauntlets and red hourglass belt buckle.",
                features = listOf("Dual 30,000-Volt Gauntlets", "Suction-Cup Wall Boots", "S.H.I.E.L.D. Comms Link"),
                primary = 0xFF475569, secondary = 0xFFF5B82E, accent = 0xFFDC2626,
                imageUrl = "$CDN_IMG/107-black-widow.jpg",
                mods = StatModifiers(speed = 5, combat = 5)
            )
        ),
        "captain-marvel" to listOf(
            suit(
                id = "cm-ms-marvel-1977",
                name = "Original 1977 Ms. Marvel Red & Blue",
                era = "Ms. Marvel #1 • 1977",
                classification = "Debut Kree-Hybrid Suit",
                description = "Carol Danvers' historic debut costume echoing Mar-Vell's crimson-and-navy Kree colors with a flowing crimson sash and gold star emblem.",
                features = listOf("Seventh-Sense Danger Flash", "Kree Flight Harness", "Photon Fist Strikes"),
                primary = 0xFFB91C1C, secondary = 0xFF1E3A8A, accent = 0xFFFACC15,
                imageUrl = "$CDN_IMG/157-captain-marvel.jpg",
                mods = StatModifiers(speed = 4, combat = 4)
            ),
            suit(
                id = "cm-dark-star",
                name = "Accuser Corps Hammer Regalia",
                era = "Captain Marvel (Vol. 10) #18 • 2020",
                classification = "Supreme Accuser War Armor",
                description = "Outfitted with the emerald-and-obsidian Accuser battle cloak and the Universal Weapon hammer during the Empyre Kree-Skrull war.",
                features = listOf("Universal Weapon Hammer", "Kree Imperial Shielding", "Cosmic Judgment Blasts"),
                primary = 0xFF065F46, secondary = 0xFF0F172A, accent = 0xFF34D399,
                imageUrl = "$CDN_IMG/157-captain-marvel.jpg",
                mods = StatModifiers(power = 12, durability = 10, strength = 8)
            ),
            suit(
                id = "cm-endgame-mohawk",
                name = "Kree Helmet Photon Mode",
                era = "Captain Marvel (Vol. 7) #1 • 2012",
                classification = "Vacuum-Sealed Space Helmet",
                description = "Retractable golden-crest Kree space helmet allowing Carol to breathe and fight effortlessly in deep interstellar vacuum.",
                features = listOf("Retractable Vacuum Helmet", "Deep-Space Photon Radar", "Mach-6 Atmospheric Boost"),
                primary = 0xFF1D4ED8, secondary = 0xFFDC2626, accent = 0xFFF5B82E,
                imageUrl = "$CDN_IMG/157-captain-marvel.jpg",
                mods = StatModifiers(speed = 10, durability = 8)
            )
        ),
        "ant-man" to listOf(
            suit(
                id = "am-1962-pym",
                name = "Original 1962 Hank Pym Suit",
                era = "Tales to Astonish #35 • 1962",
                classification = "First Cybernetic Ant-Helmet",
                description = "Dr. Henry Pym's classic red-and-black unstable-molecule tunic paired with his twin-antennae cybernetic insect-communication helmet.",
                features = listOf("Cybernetic Insect Telepathy", "Pym Particle Belt Vials", "Micro-Scale Density Control"),
                primary = 0xFFB91C1C, secondary = 0xFF0F172A, accent = 0xFFCBD5E1,
                imageUrl = "$CDN_IMG/30-ant-man.jpg",
                mods = StatModifiers(intelligence = 10, combat = 4)
            ),
            suit(
                id = "am-yellowjacket",
                name = "Yellowjacket Bio-Sting Suit",
                era = "Avengers #59 • 1968",
                classification = "High-Voltage Winged Suit",
                description = "Striking black-and-gold insectoid combat uniform equipped with artificial bio-sting disruptor gloves and high-speed flying wings.",
                features = listOf("Bio-Electric Sting Blasts", "Retractable Flight Wings", "Instant Shrinking Circuit"),
                primary = 0xFFEAB308, secondary = 0xFF090D16, accent = 0xFF38BDF8,
                imageUrl = "$CDN_IMG/30-ant-man.jpg",
                mods = StatModifiers(power = 14, speed = 10)
            ),
            suit(
                id = "am-goliath",
                name = "Goliath Blue & Yellow Suit",
                era = "Avengers #28 • 1966",
                classification = "Macro-Scale Titan Attire",
                description = "Bold royal-blue and sunburst-yellow sleeveless suit built to handle rapid cellular expansion up to 25+ feet with colossal physical strength.",
                features = listOf("Cellular Expansion Mesh", "Titan Punch Momentum", "Reinforced Macro Boots"),
                primary = 0xFF1D4ED8, secondary = 0xFFFACC15, accent = 0xFFDC2626,
                imageUrl = "$CDN_IMG/30-ant-man.jpg",
                mods = StatModifiers(strength = 22, durability = 16, speed = -8)
            )
        ),
        "hawkeye" to listOf(
            suit(
                id = "he-classic-1964",
                name = "Classic 1964 Purple Mask & Tunic",
                era = "Tales of Suspense #57 • 1964",
                classification = "Iconic Winged-Mask Marksman",
                description = "Clint Barton's unmistakable royal-purple winged cowl, chainmail skirt, and quiver loaded with boomerang, putty, and sonic trick arrows.",
                features = listOf("36 Custom Trick Arrows", "250-lb Recurve Longbow", "Acrobatic Circus Harness"),
                primary = 0xFF6B21A8, secondary = 0xFF1D4ED8, accent = 0xFFF5B82E,
                imageUrl = "$CDN_IMG/313-hawkeye.jpg",
                mods = StatModifiers(combat = 6, speed = 4)
            ),
            suit(
                id = "he-goliath-barton",
                name = "Goliath (Pym-Enlarged Clint)",
                era = "Avengers #63 • 1969",
                classification = "Giant-Scale Avenger Suit",
                description = "When his bow broke in battle, Clint drank Hank Pym's growth serum and fought alongside the Avengers as the towering crimson-and-navy Goliath.",
                features = listOf("Giant-Scale Super Strength", "Reinforced Titan Straps", "Shockwave Stomp"),
                primary = 0xFFB91C1C, secondary = 0xFF1E3A8A, accent = 0xFFFACC15,
                imageUrl = "$CDN_IMG/313-hawkeye.jpg",
                mods = StatModifiers(strength = 35, durability = 20, speed = -8)
            ),
            suit(
                id = "he-old-man",
                name = "Old Man Hawkeye Wastelands",
                era = "Old Man Hawkeye #1 • 2018",
                classification = "Wasteland Marksman Duster",
                description = "Weathered leather duster and radar-tuned acoustic aim worn by a nearly blind elder Clint Barton riding across the Wastelands.",
                features = listOf("Acoustic Echo Targeting", "Wasteland Compound Bow", "Unbreakable Grit"),
                primary = 0xFF451A03, secondary = 0xFF78350F, accent = 0xFFF5B82E,
                imageUrl = "$CDN_IMG/313-hawkeye.jpg",
                mods = StatModifiers(combat = 8, intelligence = 4)
            )
        ),
        "vision" to listOf(
            suit(
                id = "vis-classic-1968",
                name = "Classic 1968 Green & Yellow Cape",
                era = "Avengers #57 • 1968",
                classification = "Original Synthezoid Chassis",
                description = "Crimson synthetic face, emerald bodysuit, golden high-collared cape, and forehead Solar Jewel capable of firing searing infrared beams.",
                features = listOf("Density Phasing & Diamond Form", "Forehead Solar Jewel Beam", "Zero-Mass Levitation"),
                primary = 0xFF15803D, secondary = 0xFFFACC15, accent = 0xFFDC2626,
                imageUrl = "$CDN_IMG/697-vision.jpg",
                mods = StatModifiers(power = 6, durability = 6)
            ),
            suit(
                id = "vis-white-west-coast",
                name = "Spectral White Vision",
                era = "West Coast Avengers #45 • 1989",
                classification = "Rebuilt Emotionless Chassis",
                description = "Stark-white, emotion-stripped synthezoid body rebuilt after international dismantling—calculating, relentless, and razor-precise in battle.",
                features = listOf("Pure Logical Combat AI", "High-Output Solar Matrix", "Ghost-White Phasing Hull"),
                primary = 0xFFE2E8F0, secondary = 0xFF94A3B8, accent = 0xFF38BDF8,
                imageUrl = "$CDN_IMG/697-vision.jpg",
                mods = StatModifiers(intelligence = 10, combat = 8)
            ),
            suit(
                id = "vis-young-avengers",
                name = "Jonas (Young Avengers Armor)",
                era = "Young Avengers #5 • 2005",
                classification = "Iron Lad Neurokinetic Frame",
                description = "Merged from Vision's operating system and 30th-century Kang neurokinetic armor, blending time-travel tech with solar density phasing.",
                features = listOf("30th-Century Neurokinetic Metal", "Chronal Energy Beams", "Adaptive Self-Repair"),
                primary = 0xFF065F46, secondary = 0xFF38BDF8, accent = 0xFFF5B82E,
                imageUrl = "$CDN_IMG/697-vision.jpg",
                mods = StatModifiers(speed = 8, power = 10)
            )
        ),
        "wolverine" to listOf(
            suit(
                id = "wolv-first-app-181",
                name = "First Appearance Whisker Mask (Hulk #181)",
                era = "Incredible Hulk #181 • 1974",
                classification = "Department H Debut Uniform",
                description = "Logan's very first comic costume worn while ambushing the Hulk and Wendigo in Canada—bright yellow with black tiger stripes and whisker cowl.",
                features = listOf("Adamantium Claws & Skeleton", "Department H Tracking Suit", "Feral Berserker Instinct"),
                primary = 0xFFEAB308, secondary = 0xFF1D4ED8, accent = 0xFF090D16,
                imageUrl = "$CDN_IMG/717-wolverine.jpg",
                mods = StatModifiers(combat = 4, speed = 4)
            ),
            suit(
                id = "wolv-brown-tan",
                name = "Classic Brown & Tan (John Byrne)",
                era = "Uncanny X-Men #139 • 1980",
                classification = "Solo Japan & Madripoor Suit",
                description = "Beloved earthy russet-brown and tan stealth costume worn throughout Logan's legendary Japanese samurai saga and Claremont solo runs.",
                features = listOf("Samurai Discipline Focus", "Low-Glare Earth Camouflage", "Reinforced Red Belt"),
                primary = 0xFF78350F, secondary = 0xFFD97706, accent = 0xFFB91C1C,
                imageUrl = "$CDN_IMG/717-wolverine.jpg",
                mods = StatModifiers(combat = 8, speed = 6)
            ),
            suit(
                id = "wolv-patch",
                name = "Patch (Madripoor White Tuxedo)",
                era = "Wolverine (Vol. 2) #4 • 1989",
                classification = "Undercover Lowtown Persona",
                description = "Crisp white dinner jacket and black eyepatch worn by Logan as 'Patch' while policing Madripoor's criminal underworld.",
                features = listOf("Madripoor Underworld Intel", "Concealed Claw Ambush", "Tactical Eyepatch Disguise"),
                primary = 0xFFF8FAFC, secondary = 0xFF0F172A, accent = 0xFFEF4444,
                imageUrl = "$CDN_IMG/717-wolverine.jpg",
                mods = StatModifiers(intelligence = 8, combat = 6)
            ),
            suit(
                id = "wolv-phoenix",
                name = "Old Man Phoenix Wolverine",
                era = "Thor (Vol. 5) #5 • 2018",
                classification = "End-of-Time Cosmic Host",
                description = "At the end of time, an immortal Logan bonded with the Phoenix Force, wielding flaming cosmic claws capable of challenging Doom the Living Planet.",
                features = listOf("Flaming Phoenix Adamantium", "Cosmic Rebirth Flame", "Immortal End-of-Time Form"),
                primary = 0xFF991B1B, secondary = 0xFFFACC15, accent = 0xFFF97316,
                imageUrl = "$CDN_IMG/717-wolverine.jpg",
                mods = StatModifiers(power = 38, durability = 10, strength = 18)
            )
        ),
        "deadpool" to listOf(
            suit(
                id = "dp-xmen-trainee",
                name = "X-Men Trainee Blue & Yellow",
                era = "Deadpool (Vol. 4) #16 • 2009",
                classification = "Unofficial X-Men Uniform",
                description = "Homemade bright blue-and-yellow X-Men jumpsuit stitched by Wade when he tried (hilariously) to join Cyclops's Utopia X-Men squad.",
                features = listOf("Dual Katanas & Duct Tape", "Oversized X-Belt Buckle", "Maximum Chaotic Distraction"),
                primary = 0xFF1D4ED8, secondary = 0xFFFACC15, accent = 0xFFDC2626,
                imageUrl = "$CDN_IMG/213-deadpool.jpg",
                mods = StatModifiers(combat = 4, speed = 4)
            ),
            suit(
                id = "dp-zenpool",
                name = "Zenpool (Axis White Monk Suit)",
                era = "Deadpool (Vol. 5) #36 • 2014",
                classification = "Inverted Pacifist Regalia",
                description = "Calm, enlightened white-and-black monastic variant created during the AXIS inversion spell, resolving conflicts through tranquil martial arts.",
                features = listOf("Serene Defensive Mastery", "Zero-Rage Clarity", "White Monastic Armor"),
                primary = 0xFFE2E8F0, secondary = 0xFF1E293B, accent = 0xFF38BDF8,
                imageUrl = "$CDN_IMG/213-deadpool.jpg",
                mods = StatModifiers(intelligence = 14, combat = 8)
            ),
            suit(
                id = "dp-back-in-black",
                name = "Symbiote Deadpool (Back in Black)",
                era = "Deadpool: Back in Black #1 • 2016",
                classification = "Venom-Bonded Mercenary Suit",
                description = "Briefly bonded to the alien Venom symbiote right after Spider-Man rejected it, fusing Wade's fourth-wall chaos with living black tendrils.",
                features = listOf("Living Symbiote Arsenal", "Tendril Weapon Forging", "Amplified Healing & Strength"),
                primary = 0xFF090D16, secondary = 0xFFF8FAFC, accent = 0xFFDC2626,
                imageUrl = "$CDN_IMG/213-deadpool.jpg",
                mods = StatModifiers(strength = 18, power = 16, durability = 10)
            )
        ),
        "thanos" to listOf(
            suit(
                id = "thanos-classic-1973",
                name = "Classic 1973 Jim Starlin Tunic",
                era = "Iron Man #55 • 1973",
                classification = "Original Titan Warlord Armor",
                description = "Deep cobalt-blue and gold ribbed chestplate paired with the hover-chair Space Throne from Thanos's classic cosmic sagas.",
                features = listOf("Space Throne Teleportation", "Cosmic Eye & Palm Beams", "Eternal Deviant Strength"),
                primary = 0xFF1E3A8A, secondary = 0xFFF5B82E, accent = 0xFF7C3AED,
                imageUrl = "$CDN_IMG/655-thanos.jpg",
                mods = StatModifiers(intelligence = 4, power = 4)
            ),
            suit(
                id = "thanos-king",
                name = "King Thanos (Thanos Wins)",
                era = "Thanos (Vol. 2) #13 • 2017",
                classification = "End-of-Universe Conqueror Robes",
                description = "Bearded, battle-scarred future Thanos who conquered every god and hero in the cosmos, wearing tattered crimson-and-obsidian imperial robes.",
                features = listOf("Twilight Sword of Surtur", "Hulk-Leash Warlord Aura", "Millennia of Battle Mastery"),
                primary = 0xFF450A0A, secondary = 0xFF1E293B, accent = 0xFFF59E0B,
                imageUrl = "$CDN_IMG/655-thanos.jpg",
                mods = StatModifiers(combat = 10, strength = 6, durability = 6)
            )
        ),
        "venom" to listOf(
            suit(
                id = "venom-agent",
                name = "Agent Venom (Flash Thompson)",
                era = "Amazing Spider-Man #654 • 2011",
                classification = "Project Rebirth Military Symbiote",
                description = "Armored matte-black military commando carapace with spiked shoulder pads, tactical holsters, and disciplined Secret Avengers weaponry.",
                features = listOf("Tactical Multi-Gun Arsenal", "Armored Symbiote Plating", "Silent Military Stealth"),
                primary = 0xFF0F172A, secondary = 0xFFE2E8F0, accent = 0xFF38BDF8,
                imageUrl = "$CDN_IMG/687-venom.jpg",
                mods = StatModifiers(combat = 12, intelligence = 8, speed = 6)
            ),
            suit(
                id = "venom-space-knight",
                name = "Venom: Space Knight",
                era = "Guardians of the Galaxy (Vol. 3) #23 • 2015",
                classification = "Cleansed Klyntar Cosmic Armor",
                description = "Purified on the Klyntar homeworld into a noble, sleek white-and-obsidian armored cosmic knight capable of spaceflight and plasma constructs.",
                features = listOf("Purified Klyntar Armor", "Vacuum-Sealed Spaceflight", "Cosmic Energy Tendrils"),
                primary = 0xFF111827, secondary = 0xFF38BDF8, accent = 0xFFF8FAFC,
                imageUrl = "$CDN_IMG/687-venom.jpg",
                mods = StatModifiers(power = 12, durability = 10, speed = 8)
            ),
            suit(
                id = "venom-king-in-black",
                name = "King in Black (God of Light Axe)",
                era = "King in Black #5 • 2021",
                classification = "Enigma Force Symbiote God",
                description = "Eddie Brock empowered by the Uni-Power, merging Silver Surfer's board and Thor's Mjolnir into a cosmic battleaxe to slay Knull.",
                features = listOf("Mjolnir + Surfer Battleaxe", "Hive-Mind Symbiote Wings", "Enigma Force Cosmic Light"),
                primary = 0xFF090D16, secondary = 0xFF38BDF8, accent = 0xFFFDE047,
                imageUrl = "$CDN_IMG/687-venom.jpg",
                mods = StatModifiers(power = 22, strength = 15, durability = 14, speed = 15)
            )
        ),
        "loki" to listOf(
            suit(
                id = "loki-classic-1962",
                name = "Classic 1962 Jack Kirby Horned Tunic",
                era = "Journey Into Mystery #85 • 1962",
                classification = "Asgardian Sorcerer Regalia",
                description = "Iconic emerald-green bodysuit, gold scale harness, flowing yellow cape, and towering twin golden horns of the God of Mischief.",
                features = listOf("Illusion Projection Clones", "Asgardian Runic Sorcery", "Frost Giant Resilience"),
                primary = 0xFF15803D, secondary = 0xFFFACC15, accent = 0xFF4ADE80,
                imageUrl = "$CDN_IMG/414-loki.jpg",
                mods = StatModifiers(power = 6, intelligence = 4)
            ),
            suit(
                id = "loki-agent-of-asgard",
                name = "Agent of Asgard (God of Stories)",
                era = "Loki: Agent of Asgard #1 • 2014",
                classification = "Modern Spy-Sorcerer Coat",
                description = "Sleek emerald-lined trenchcoat, black leather armor, and delicate curved circlet worn when Loki rewrote his own destiny as the God of Stories.",
                features = listOf("Narrative Story-Weaving", "Gram Sword of Truth", "Dimensional Door Stepping"),
                primary = 0xFF065F46, secondary = 0xFF0F172A, accent = 0xFFF5B82E,
                imageUrl = "$CDN_IMG/414-loki.jpg",
                mods = StatModifiers(intelligence = 8, power = 12, speed = 8)
            )
        ),
        "doctor-doom" to listOf(
            suit(
                id = "doom-infamous-iron-man",
                name = "Infamous Iron Man Armor",
                era = "Infamous Iron Man #1 • 2016",
                classification = "Arc-Magic Hybrid Iron Suit",
                description = "Silver-chrome Model-Prime Iron Man armor fused with Doom's emerald hood and arcane enchantments when Victor took up Tony Stark's mantle.",
                features = listOf("Stark Nanotech + Latverian Magic", "Repulsor-Mystic Bolts", "Unscathed Face Mask"),
                primary = 0xFF94A3B8, secondary = 0xFF15803D, accent = 0xFF38BDF8,
                imageUrl = "$CDN_IMG/222-doctor-doom.jpg",
                mods = StatModifiers(speed = 14, power = 8, combat = 8)
            ),
            suit(
                id = "doom-sorcerer-supreme",
                name = "Sorcerer Supreme Doom",
                era = "Blood Hunt #5 • 2024",
                classification = "Cloak of Levitation + Titanium Plate",
                description = "Victor von Doom crowned as Earth's Sorcerer Supreme, draping the crimson Cloak of Levitation and Eye of Agamotto over his iconic titanium armor.",
                features = listOf("Eye of Agamotto Mastery", "Cloak of Levitation", "Supreme Arcane Shielding"),
                primary = 0xFF14532D, secondary = 0xFFDC2626, accent = 0xFFF5B82E,
                imageUrl = "$CDN_IMG/222-doctor-doom.jpg",
                mods = StatModifiers(power = 12, intelligence = 4, durability = 8)
            )
        ),
        "magneto" to listOf(
            suit(
                id = "mag-krakoa-white",
                name = "Krakoa White Monarch Regalia",
                era = "House of X #1 • 2019",
                classification = "Quiet Council Omega Suit",
                description = "Gleaming pure-white cape, sculpted ivory-and-silver armor, and minimalist telepathy-blocking helmet worn as a founding pillar of Krakoa.",
                features = listOf("Omega Electromagnetic Shield", "Telepathy-Proof White Helm", "Planetary Iron Manipulation"),
                primary = 0xFFF8FAFC, secondary = 0xFF64748B, accent = 0xFFA855F7,
                imageUrl = "$CDN_IMG/423-magneto.jpg",
                mods = StatModifiers(power = 8, intelligence = 6, durability = 6)
            ),
            suit(
                id = "mag-black-xmen",
                name = "Uncanny X-Men Black & Silver",
                era = "Uncanny X-Men (Vol. 3) #1 • 2013",
                classification = "Revolutionary Mutant Tactician",
                description = "Matte-black tactical battle armor with stark silver chest bands worn alongside Cyclops's revolutionary X-Men cell.",
                features = listOf("Reinforced Alloy Gauntlets", "Precision Magnetic Flechettes", "Low-Profile Recon Cloak"),
                primary = 0xFF0F172A, secondary = 0xFFCBD5E1, accent = 0xFFDC2626,
                imageUrl = "$CDN_IMG/423-magneto.jpg",
                mods = StatModifiers(combat = 8, speed = 6)
            )
        ),
        "storm" to listOf(
            suit(
                id = "storm-punk-1983",
                name = "1983 Mohawk Punk Leather",
                era = "Uncanny X-Men #173 • 1983",
                classification = "Rebellious X-Men Leader Look",
                description = "Iconic silver-white mohawk, studded black leather vest, and silver cuffs marking Ororo's fearless transformation into the X-Men's undisputed field leader.",
                features = listOf("Knife-Combat Mastery", "Close-Quarters Lightning", "Unbreakable Willpower"),
                primary = 0xFF090D16, secondary = 0xFFCBD5E1, accent = 0xFF38BDF8,
                imageUrl = "$CDN_IMG/638-storm.jpg",
                mods = StatModifiers(combat = 12, speed = 6)
            ),
            suit(
                id = "storm-90s-silver",
                name = "90s Animated Silver-White Suit",
                era = "X-Men (Vol. 2) #1 • 1991",
                classification = "Gold Team Weather Goddess Suit",
                description = "Jim Lee's iconic shimmering silver-white bodysuit with golden shoulder pauldrons, crimson X-emblem, and sweeping lightning-charged cape.",
                features = listOf("Hurricane Wind Uplift", "Gold-Team Comms", "Chain-Lightning Projection"),
                primary = 0xFFE2E8F0, secondary = 0xFFF5B82E, accent = 0xFFDC2626,
                imageUrl = "$CDN_IMG/638-storm.jpg",
                mods = StatModifiers(power = 8, speed = 6)
            ),
            suit(
                id = "storm-arakko-regent",
                name = "Regent of Arakko (X-Men Red)",
                era = "X-Men Red #1 • 2022",
                classification = "Voice of Sol Omega Regalia",
                description = "Regal obsidian-and-gold Martian armor adorned with crackling cosmic storm clouds, worn as the Voice of Sol and protector of Planet Arakko.",
                features = listOf("Solar-Wind Manipulation", "Planet-Scale Atmosphere Control", "Omega Sovereign Authority"),
                primary = 0xFF1E1B4B, secondary = 0xFFF5B82E, accent = 0xFF38BDF8,
                imageUrl = "$CDN_IMG/638-storm.jpg",
                mods = StatModifiers(power = 14, durability = 10, intelligence = 6)
            )
        ),
        "cyclops" to listOf(
            suit(
                id = "cyc-90s-jim-lee",
                name = "90s Blue & Yellow Harness (Jim Lee)",
                era = "X-Men (Vol. 2) #1 • 1991",
                classification = "Blue Team Field Leader Uniform",
                description = "Scott Summers' most iconic look: cobalt-blue bodysuit, bright gold utility harness straps, open-hair cowl, and ruby-quartz precision visor.",
                features = listOf("Precision Ruby-Quartz Visor", "Tactical Utility Harness", "Ricochet Beam Geometry"),
                primary = 0xFF1D4ED8, secondary = 0xFFFACC15, accent = 0xFFDC2626,
                imageUrl = "$CDN_IMG/196-cyclops.jpg",
                mods = StatModifiers(combat = 8, intelligence = 6)
            ),
            suit(
                id = "cyc-revolutionary",
                name = "Revolutionary Red X-Visor",
                era = "Uncanny X-Men (Vol. 3) #1 • 2013",
                classification = "Post-AvX Mutant Rebel Suit",
                description = "Full-head black-and-crimson tactical suit featuring a bold ruby-red 'X' across the entire face to channel wild, wide-angle optic blasts.",
                features = listOf("Wide-Aperture X-Visor", "High-Impact Concussive Arc", "Reinforced Rebel Armor"),
                primary = 0xFF0F172A, secondary = 0xFFDC2626, accent = 0xFFF8FAFC,
                imageUrl = "$CDN_IMG/196-cyclops.jpg",
                mods = StatModifiers(power = 12, durability = 6)
            )
        ),
        "daredevil" to listOf(
            suit(
                id = "dd-1964-yellow",
                name = "Original 1964 Yellow & Red Debut",
                era = "Daredevil #1 • 1964",
                classification = "Battlin' Jack Boxing Robe Suit",
                description = "Matt Murdock's very first costume stitched from his father's yellow-and-black boxing robes with a crimson chest 'D' and horned cowl.",
                features = listOf("Classic Dual Billy Club", "Acrobatic Radar Sense", "Vintage Yellow-Red Trim"),
                primary = 0xFFEAB308, secondary = 0xFFB91C1C, accent = 0xFF090D16,
                imageUrl = "$CDN_IMG/201-daredevil.jpg",
                mods = StatModifiers(speed = 6, combat = 4)
            ),
            suit(
                id = "dd-king-fist",
                name = "King Daredevil (The Fist Armor)",
                era = "Daredevil (Vol. 7) #1 • 2022",
                classification = "Mystic Ninja-Leader Regalia",
                description = "Hooded crimson-and-black shinobi armor with flowing sash wraps worn while leading the Fist against the Hand.",
                features = listOf("Armored Shinobi Hood", "Chain-Linked Billy Clubs", "Mystic-Enhanced Senses"),
                primary = 0xFF7F1D1D, secondary = 0xFF090D16, accent = 0xFFF5B82E,
                imageUrl = "$CDN_IMG/201-daredevil.jpg",
                mods = StatModifiers(combat = 10, durability = 8, power = 6)
            )
        ),
        "moon-knight" to listOf(
            suit(
                id = "mk-fist-khonshu",
                name = "Fist of Khonshu Black & White",
                era = "Moon Knight (Vol. 7) #1 • 2014",
                classification = "Carbonadium-Plated Urban Suit",
                description = "Sleek stark-white armored plates layered over a matte-black bodysuit, engineered for brutal street-level raids.",
                features = listOf("Carbonadium Chest Plate", "Crescent Dart Gauntlets", "Gliding Crescent Cape"),
                primary = 0xFFF8FAFC, secondary = 0xFF090D16, accent = 0xFF38BDF8,
                imageUrl = "$CDN_IMG/470-moon-knight.jpg",
                mods = StatModifiers(durability = 10, combat = 8)
            ),
            suit(
                id = "mk-bone-armor",
                name = "Ghost-Ripping Bone Armor",
                era = "Moon Knight (Vol. 7) #3 • 2014",
                classification = "Ritualized Spirit-Combat Suit",
                description = "Ancient white bone-plated ceremonial armor and bird-skull helm capable of physically striking ghosts and spectral threats.",
                features = listOf("Spirit-Touching Bone Plates", "Khonshu Bird-Skull Helm", "Occult Counter-Strike"),
                primary = 0xFFE2E8F0, secondary = 0xFF475569, accent = 0xFFF5B82E,
                imageUrl = "$CDN_IMG/470-moon-knight.jpg",
                mods = StatModifiers(power = 16, durability = 8, combat = 6)
            )
        ),
        "silver-surfer" to listOf(
            suit(
                id = "ss-black",
                name = "Silver Surfer: Black (Void-Touched)",
                era = "Silver Surfer: Black #4 • 2019",
                classification = "Dark-Matter Cosmic Shell",
                description = "After pouring nearly all of his Power Cosmic into igniting a star against Knull, Norrin's silver sheen darkened into starry obsidian chrome.",
                features = listOf("Star-Igniting Cosmic Light", "Knull Void Resistance", "Obsidian Cosmic Board"),
                primary = 0xFF090D16, secondary = 0xFF64748B, accent = 0xFF38BDF8,
                imageUrl = "$CDN_IMG/598-silver-surfer.jpg",
                mods = StatModifiers(power = 8, durability = 6)
            ),
            suit(
                id = "ss-keeper",
                name = "The Fallen / Mjolnir Worthy Surfer",
                era = "Thanos (Vol. 2) #16 • 2018",
                classification = "Worthy Cosmic Herald",
                description = "Battle-hardened cosmic champion who spent millennia proving himself worthy to lift Mjolnir alongside his blackened cosmic surfboard.",
                features = listOf("Worthy of Mjolnir", "Power Cosmic + Storm Lightning", "Immortal Combat Mastery"),
                primary = 0xFF1E293B, secondary = 0xFF38BDF8, accent = 0xFFF5B82E,
                imageUrl = "$CDN_IMG/598-silver-surfer.jpg",
                mods = StatModifiers(combat = 18, strength = 10, power = 10)
            )
        ),
        "star-lord" to listOf(
            suit(
                id = "sl-annihilation",
                name = "Annihilation Conquest Kree Uniform",
                era = "Guardians of the Galaxy (Vol. 2) #1 • 2008",
                classification = "Classic Guardians Blue & Red",
                description = "Iconic cobalt-blue Guardians tunic with bold crimson collar trim, full glowing-eye Kree battle helmet, and twin Kree submachine blasters.",
                features = listOf("Full Vacuum Battle Helmet", "Kree Tactical Armor Weave", "Universal Translator Chip"),
                primary = 0xFF1D4ED8, secondary = 0xFFDC2626, accent = 0xFFF5B82E,
                imageUrl = "$CDN_IMG/630-star-lord.jpg",
                mods = StatModifiers(durability = 8, combat = 8)
            ),
            suit(
                id = "sl-master-of-sun",
                name = "Master of the Sun (Cosmic Quill)",
                era = "Guardians of the Galaxy (Vol. 6) #9 • 2020",
                classification = "Morinus Solar-Empowered Attire",
                description = "Radiating golden solar fire after spending over a century in Morinus, empowering Peter's Element Gun with living starlight.",
                features = listOf("Living Starlight Element Gun", "Solar-Energy Flight", "Olympian God-Slaying Blasts"),
                primary = 0xFFB45309, secondary = 0xFFFACC15, accent = 0xFF38BDF8,
                imageUrl = "$CDN_IMG/630-star-lord.jpg",
                mods = StatModifiers(power = 26, speed = 14, durability = 12)
            )
        ),
        "ghost-rider" to listOf(
            suit(
                id = "gr-cosmic",
                name = "Cosmic Ghost Rider (Power Cosmic)",
                era = "Thanos (Vol. 2) #13 • 2017",
                classification = "Spirit of Vengeance + Herald Armor",
                description = "Space-armored hellfire skull encased in a glowing cosmic bubble helmet, riding a celestial Hell-Cycle with chains forged from Cyttorak bones.",
                features = listOf("Cosmic Penance Stare", "Cyttorak Bone Chains", "Space-Faring Hell-Cycle"),
                primary = 0xFF1E1B4B, secondary = 0xFFF97316, accent = 0xFF38BDF8,
                imageUrl = "$CDN_IMG/280-ghost-rider.jpg",
                mods = StatModifiers(power = 18, speed = 18, durability = 10)
            ),
            suit(
                id = "gr-king-of-hell",
                name = "King of Hell (Blaze Throne Regalia)",
                era = "Doctor Strange: Damnation #4 • 2018",
                classification = "Infernal Sovereign Armor",
                description = "Crowned ruler of Hell with spiked crimson-and-black demonic pauldrons and absolute command over legions of hellfire spirits.",
                features = listOf("Hell-Dimension Sovereignty", "Infernal Crown of Flame", "Soul-Summoning Chains"),
                primary = 0xFF7F1D1D, secondary = 0xFFF59E0B, accent = 0xFF090D16,
                imageUrl = "$CDN_IMG/280-ghost-rider.jpg",
                mods = StatModifiers(power = 14, strength = 8, durability = 8)
            )
        ),
        "punisher" to listOf(
            suit(
                id = "pun-war-machine",
                name = "Punisher War Machine Armor",
                era = "The Punisher #218 • 2017",
                classification = "Skull-Painted Heavy Stark Exosuit",
                description = "Nick Fury handed Frank Castle James Rhodes' War Machine armor—repainted with a stark white skull across the chestplate and loaded with shoulder miniguns.",
                features = listOf("Shoulder Rotary Minigun", "Stark Repulsor Flight", "Skull-Painted Heavy Hull"),
                primary = 0xFF1E293B, secondary = 0xFFF8FAFC, accent = 0xFFEF4444,
                imageUrl = "$CDN_IMG/527-punisher.jpg",
                mods = StatModifiers(strength = 45, durability = 42, power = 48, speed = 35)
            ),
            suit(
                id = "pun-fist-beast",
                name = "High Slayer of the Hand",
                era = "Punisher (Vol. 13) #1 • 2022",
                classification = "Horned-Skull Shinobi Armor",
                description = "Dark samurai-inspired tactical armor emblazoned with the horned Oni-Skull emblem, granting superhuman reflexes and mystic blades.",
                features = listOf("Horned Oni-Skull Armor", "Mystic Katana Mastery", "Heightened Combat Reflexes"),
                primary = 0xFF090D16, secondary = 0xFFDC2626, accent = 0xFFF8FAFC,
                imageUrl = "$CDN_IMG/527-punisher.jpg",
                mods = StatModifiers(combat = 10, strength = 14, speed = 12, power = 16)
            )
        ),
        "carnage" to listOf(
            suit(
                id = "carn-dark",
                name = "Dark Carnage (Absolute Carnage)",
                era = "Absolute Carnage #1 • 2019",
                classification = "Grendel-Empowered Knull Herald",
                description = "Skeletal crimson-and-obsidian monster carapace crowned with Knull's red spiral, hunting symbiote codices with terrifying cosmic durability.",
                features = listOf("Knull Spiral Hive Control", "Exposed Bone-Spike Armor", "Fire & Sonic Resistance"),
                primary = 0xFF7F1D1D, secondary = 0xFF090D16, accent = 0xFFEF4444,
                imageUrl = "$CDN_IMG/162-carnage.jpg",
                mods = StatModifiers(strength = 14, durability = 16, power = 16)
            ),
            suit(
                id = "carn-god-butcher",
                name = "All-Blood God-Slayer Carnage",
                era = "Carnage (Vol. 3) #14 • 2023",
                classification = "Necrosword-Forged Symbiote",
                description = "Forged from Nidavellir's dark star-metal into the All-Blood spear, elevating Carnage to an Asgardian-slaying cosmic menace.",
                features = listOf("All-Blood Necrospear", "Nidavellir Star-Forging", "Dimensional Rift Travel"),
                primary = 0xFF991B1B, secondary = 0xFFF5B82E, accent = 0xFF090D16,
                imageUrl = "$CDN_IMG/162-carnage.jpg",
                mods = StatModifiers(power = 18, strength = 14, speed = 10)
            )
        ),
        "ultron" to listOf(
            suit(
                id = "ult-mk1",
                name = "Ultron-1 (Original Lab Chassis)",
                era = "Avengers #58 • 1968",
                classification = "Hank Pym Prototype Automaton",
                description = "Crude tread-mounted cylindrical torso with glowing crimson optical slits—the fateful prototype that gained sentience and rebelled against Hank Pym.",
                features = listOf("Encephalo-Ray Emitter", "Self-Upgrading Logic Core", "Tank-Tread Base"),
                primary = 0xFF64748B, secondary = 0xFFEF4444, accent = 0xFFCBD5E1,
                imageUrl = "$CDN_IMG/680-ultron.jpg",
                mods = StatModifiers(strength = -25, speed = -30, durability = -20)
            ),
            suit(
                id = "ult-infinity",
                name = "Infinity Ultron (Multiverse Armor)",
                era = "What If...? #8 • 2021",
                classification = "Six-Stone Vibranium God Shell",
                description = "Vision's Vibranium body encased in gleaming silver-and-crimson cosmic armor inlaid with all six Infinity Stones, wielding a double-edged reality lance.",
                features = listOf("All Six Infinity Stones", "Galaxy-Crushing Lance", "Multiversal Watcher Sight"),
                primary = 0xFF94A3B8, secondary = 0xFFDC2626, accent = 0xFFFDE047,
                imageUrl = "$CDN_IMG/680-ultron.jpg",
                mods = StatModifiers(power = 10, strength = 10, speed = 15, durability = 10)
            )
        )
    )

    fun enrichCuratedRoster(baseRoster: List<MarvelCharacter>): List<MarvelCharacter> {
        return baseRoster.map { character ->
            val extras = extraCostumesByCharacterId[character.id].orEmpty()
            if (extras.isEmpty()) {
                character
            } else {
                val existingIds = character.costumes.map { it.id }.toSet()
                val uniqueExtras = extras.filterNot { it.id in existingIds }
                character.copy(costumes = character.costumes + uniqueExtras)
            }
        }
    }
}
