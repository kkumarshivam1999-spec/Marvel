package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Leaderboard
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.CharacterAlignment
import com.example.data.model.MarvelCharacter
import com.example.data.model.MarvelTeam
import com.example.ui.components.CharacterPickerModal
import com.example.ui.components.MarvelCharacterPortrait
import com.example.ui.components.MarvelTierListSection
import com.example.ui.theme.ArcReactorCyan
import com.example.ui.theme.CollectorGold
import com.example.ui.theme.HeroBadgeGreen
import com.example.ui.theme.MarvelCrimson
import com.example.ui.theme.StatCombatColor
import com.example.ui.theme.StatDurabilityColor
import com.example.ui.theme.StatIntelligenceColor
import com.example.ui.theme.StatPowerColor
import com.example.ui.theme.StatSpeedColor
import com.example.ui.theme.StatStrengthColor

private enum class SquadHubMode { DREAM_TEAM, TIER_LIST }

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DreamTeamScreen(
    allCharacters: List<MarvelCharacter>,
    squadMembers: List<MarvelCharacter>,
    squadName: String,
    tierAssignments: Map<String, String>,
    onUpdateSquadName: (String) -> Unit,
    onAssignSlot: (slotIndex: Int, character: MarvelCharacter) -> Unit,
    onRemoveFromSquad: (String) -> Unit,
    onAutoBuildRandomSquad: () -> Unit,
    onClearSquad: () -> Unit,
    onAssignToTier: (characterId: String, tier: String) -> Unit,
    onRemoveFromTier: (characterId: String) -> Unit,
    onAutoRankTierList: () -> Unit,
    onClearTierList: () -> Unit,
    onInspectCharacter: (MarvelCharacter) -> Unit,
    modifier: Modifier = Modifier
) {
    var hubMode by remember { mutableStateOf(SquadHubMode.DREAM_TEAM) }
    var pickingSlotIndex by remember { mutableStateOf<Int?>(null) }

    val totalPower = squadMembers.sumOf { it.baseStats.overallRating }
    val avgIntel = if (squadMembers.isEmpty()) 0 else squadMembers.map { it.baseStats.intelligence }.average().toInt()
    val avgStr = if (squadMembers.isEmpty()) 0 else squadMembers.map { it.baseStats.strength }.average().toInt()
    val avgSpd = if (squadMembers.isEmpty()) 0 else squadMembers.map { it.baseStats.speed }.average().toInt()
    val avgDur = if (squadMembers.isEmpty()) 0 else squadMembers.map { it.baseStats.durability }.average().toInt()
    val avgPwr = if (squadMembers.isEmpty()) 0 else squadMembers.map { it.baseStats.power }.average().toInt()
    val avgCmb = if (squadMembers.isEmpty()) 0 else squadMembers.map { it.baseStats.combat }.average().toInt()

    val squadTier = when {
        squadMembers.isEmpty() -> "RECRUITING"
        totalPower >= 520 -> "S+ OMEGA MULTIVERSE"
        totalPower >= 440 -> "S-TIER AVENGERS"
        totalPower >= 320 -> "A-TIER STRIKE FORCE"
        else -> "TACTICAL SQUAD"
    }

    val synergies = remember(squadMembers) { computeSquadSynergies(squadMembers) }
    val weakestStat = remember(squadMembers, avgIntel, avgStr, avgSpd, avgDur, avgPwr, avgCmb) {
        if (squadMembers.isEmpty()) null else listOf(
            "Intelligence" to avgIntel,
            "Strength" to avgStr,
            "Speed" to avgSpd,
            "Durability" to avgDur,
            "Energy / Power" to avgPwr,
            "Combat Skill" to avgCmb
        ).minByOrNull { it.second }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 760.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 14.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = if (hubMode == SquadHubMode.DREAM_TEAM) "DREAM TEAM BUILDER" else "MARVEL TIER LIST",
                    style = MaterialTheme.typography.displaySmall,
                    color = Color.White
                )
                Text(
                    text = if (hubMode == SquadHubMode.DREAM_TEAM) {
                        "Assemble your 6-hero Marvel squad & unlock team synergies"
                    } else {
                        "Rank any Marvel hero or villain from S-Tier to D-Tier & share"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // 2-Mode Switcher: 6-HERO SQUAD | TIER LIST (S–D)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(14.dp))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Surface(
                    onClick = { hubMode = SquadHubMode.DREAM_TEAM },
                    shape = RoundedCornerShape(10.dp),
                    color = if (hubMode == SquadHubMode.DREAM_TEAM) MarvelCrimson else Color.Transparent,
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                        .testTag("squad_mode_dream_team")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Groups,
                            contentDescription = null,
                            tint = if (hubMode == SquadHubMode.DREAM_TEAM) CollectorGold else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "6-HERO SQUAD",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (hubMode == SquadHubMode.DREAM_TEAM) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Surface(
                    onClick = { hubMode = SquadHubMode.TIER_LIST },
                    shape = RoundedCornerShape(10.dp),
                    color = if (hubMode == SquadHubMode.TIER_LIST) MarvelCrimson else Color.Transparent,
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                        .testTag("squad_mode_tier_list")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Leaderboard,
                            contentDescription = null,
                            tint = if (hubMode == SquadHubMode.TIER_LIST) CollectorGold else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "TIER LIST (S–D)",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (hubMode == SquadHubMode.TIER_LIST) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            if (hubMode == SquadHubMode.TIER_LIST) {
                MarvelTierListSection(
                    allCharacters = allCharacters,
                    tierAssignments = tierAssignments,
                    onAssignToTier = onAssignToTier,
                    onRemoveFromTier = onRemoveFromTier,
                    onAutoRank = onAutoRankTierList,
                    onClearAll = onClearTierList,
                    onInspectCharacter = onInspectCharacter
                )
            } else {
            // Squad Name + Actions
            OutlinedTextField(
                value = squadName,
                onValueChange = onUpdateSquadName,
                label = { Text("Squad Name") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = CollectorGold,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("squad_name_input")
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onAutoBuildRandomSquad,
                    colors = ButtonDefaults.buttonColors(containerColor = MarvelCrimson),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("squad_auto_random_button")
                ) {
                    Icon(Icons.Filled.Casino, contentDescription = null, tint = CollectorGold, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("RANDOM SQUAD", style = MaterialTheme.typography.labelLarge)
                }

                OutlinedButton(
                    onClick = onClearSquad,
                    enabled = squadMembers.isNotEmpty(),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("squad_clear_button")
                ) {
                    Icon(Icons.Filled.DeleteSweep, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("CLEAR", style = MaterialTheme.typography.labelLarge)
                }
            }

            // 6-Hero Roster Grid (3 rows x 2 columns)
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                for (rowIdx in 0 until 3) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        for (colIdx in 0 until 2) {
                            val slotIdx = rowIdx * 2 + colIdx
                            val member = squadMembers.getOrNull(slotIdx)
                            SquadSlotCard(
                                slotNumber = slotIdx + 1,
                                member = member,
                                onAddOrReplace = { pickingSlotIndex = slotIdx },
                                onRemove = { member?.let { onRemoveFromSquad(it.id) } },
                                onInspect = { member?.let(onInspectCharacter) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("squad_slot_$slotIdx")
                            )
                        }
                    }
                }
            }

            // Combined Power & Synergy Dashboard
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .border(1.dp, CollectorGold.copy(alpha = 0.45f), RoundedCornerShape(20.dp))
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "COMBINED SQUAD POWER",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = squadTier,
                                style = MaterialTheme.typography.headlineMedium,
                                color = CollectorGold
                            )
                        }

                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .background(MarvelCrimson.copy(alpha = 0.2f))
                                .border(1.dp, MarvelCrimson, RoundedCornerShape(14.dp))
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Filled.Bolt, contentDescription = null, tint = CollectorGold, modifier = Modifier.size(18.dp))
                            Text(
                                text = "$totalPower",
                                style = MaterialTheme.typography.headlineLarge,
                                color = Color.White
                            )
                            Text(
                                text = "/600",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    // Active Synergies
                    if (synergies.isNotEmpty()) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = HeroBadgeGreen, modifier = Modifier.size(16.dp))
                                Text(
                                    text = "UNLOCKED TEAM SYNERGIES",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = HeroBadgeGreen
                                )
                            }
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                synergies.forEach { badge ->
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(HeroBadgeGreen.copy(alpha = 0.16f))
                                            .border(1.dp, HeroBadgeGreen.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
                                            .padding(horizontal = 10.dp, vertical = 5.dp)
                                    ) {
                                        Text(
                                            text = badge,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = HeroBadgeGreen
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // 6-Stat Squad Balance Bars
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = "SQUAD BALANCE AVERAGES",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        SquadBalanceBar("Intelligence", avgIntel, StatIntelligenceColor)
                        SquadBalanceBar("Strength", avgStr, StatStrengthColor)
                        SquadBalanceBar("Speed", avgSpd, StatSpeedColor)
                        SquadBalanceBar("Durability", avgDur, StatDurabilityColor)
                        SquadBalanceBar("Energy / Power", avgPwr, StatPowerColor)
                        SquadBalanceBar("Combat Skill", avgCmb, StatCombatColor)
                    }

                    weakestStat?.let { (statName, statVal) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                                .padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Filled.WarningAmber, contentDescription = null, tint = CollectorGold, modifier = Modifier.size(18.dp))
                            Text(
                                text = "Tactical Tip: Lowest squad stat is $statName ($statVal/100). Recruit a specialist to cover this gap!",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
            }
        }
    }

    pickingSlotIndex?.let { slotIdx ->
        val existingIds = squadMembers.mapIndexedNotNull { idx, ch ->
            if (idx == slotIdx) null else ch.id
        }.toSet()
        CharacterPickerModal(
            title = "Recruit Slot #${slotIdx + 1}",
            characters = allCharacters,
            excludedIds = existingIds,
            onSelect = { picked ->
                onAssignSlot(slotIdx, picked)
                pickingSlotIndex = null
            },
            onDismiss = { pickingSlotIndex = null }
        )
    }
}

@Composable
private fun SquadSlotCard(
    slotNumber: Int,
    member: MarvelCharacter?,
    onAddOrReplace: () -> Unit,
    onRemove: () -> Unit,
    onInspect: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .aspectRatio(0.95f)
            .clip(RoundedCornerShape(18.dp))
            .background(MaterialTheme.colorScheme.surface)
            .border(
                width = 1.dp,
                color = if (member != null) CollectorGold.copy(alpha = 0.55f) else MaterialTheme.colorScheme.outline,
                shape = RoundedCornerShape(18.dp)
            )
            .clickable(onClick = onAddOrReplace)
    ) {
        if (member == null) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(12.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceVariant),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Filled.Add, contentDescription = "Add hero", tint = CollectorGold)
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "SLOT #$slotNumber",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "Tap to recruit",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                    textAlign = TextAlign.Center
                )
            }
        } else {
            MarvelCharacterPortrait(
                name = member.name,
                imageUrl = member.imageUrl,
                costume = member.defaultCostume,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0.0f to Color(0x660A0C12),
                            0.5f to Color.Transparent,
                            1.0f to Color(0xF20A0C12)
                        )
                    )
            )

            Row(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(8.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xCC0A0C12))
                    .padding(horizontal = 7.dp, vertical = 3.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Filled.Bolt, contentDescription = null, tint = CollectorGold, modifier = Modifier.size(12.dp))
                Text(text = member.baseStats.overallRating.toString(), style = MaterialTheme.typography.labelSmall, color = CollectorGold)
            }

            IconButton(
                onClick = onRemove,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(48.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(Color(0xCC0A0C12)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Filled.Close, contentDescription = "Remove from squad", tint = Color.White, modifier = Modifier.size(15.dp))
                }
            }

            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .padding(10.dp)
            ) {
                Text(
                    text = member.name.uppercase(),
                    style = MaterialTheme.typography.headlineSmall,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Tap to swap",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.65f)
                    )
                    Text(
                        text = "DOSSIER →",
                        style = MaterialTheme.typography.labelSmall,
                        color = ArcReactorCyan,
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .clickable(onClick = onInspect)
                            .padding(horizontal = 4.dp, vertical = 2.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun SquadBalanceBar(label: String, value: Int, color: Color) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = label.uppercase(), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface)
            Text(text = "$value/100", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = color)
        }
        LinearProgressIndicator(
            progress = { (value / 100f).coerceIn(0f, 1f) },
            color = color,
            trackColor = MaterialTheme.colorScheme.surfaceVariant,
            modifier = Modifier
                .fillMaxWidth()
                .height(7.dp)
                .clip(RoundedCornerShape(50))
        )
    }
}

private fun computeSquadSynergies(members: List<MarvelCharacter>): List<String> {
    if (members.size < 2) return emptyList()
    val badges = mutableListOf<String>()
    if (members.count { MarvelTeam.AVENGERS in it.teams } >= 3) badges.add("Avengers Assemble (+Teamwork)")
    if (members.count { MarvelTeam.X_MEN in it.teams } >= 2) badges.add("Mutant X-Force (+Synergy)")
    if (members.count { MarvelTeam.COSMIC in it.teams } >= 2) badges.add("Cosmic Overlords (+Power)")
    if (members.count { MarvelTeam.SPIDER_VERSE in it.teams } >= 2) badges.add("Web-Warriors (+Reflex)")
    if (members.count { it.alignment == CharacterAlignment.VILLAIN } >= 2) badges.add("Sinister Cabal (+Ruthless)")
    if (members.count { it.baseStats.intelligence >= 90 } >= 2) badges.add("Illuminati Minds (+Tactics)")
    if (members.count { it.baseStats.strength >= 90 } >= 2) badges.add("Heavy Hitters (+Brawn)")
    if (members.size == 6) badges.add("Full 6-Hero Roster")
    return badges
}
