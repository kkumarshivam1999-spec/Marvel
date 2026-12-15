package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import com.example.data.model.MarvelCharacter
import com.example.ui.theme.ArcReactorCyan
import com.example.ui.theme.CollectorGold
import com.example.ui.theme.HeroBadgeGreen
import com.example.ui.theme.MarvelCrimson
import kotlin.random.Random

private data class TournamentState(
    val seeds: List<MarvelCharacter> = emptyList(), // 8 fighters
    val qfWinners: List<MarvelCharacter?> = List(4) { null },
    val sfWinners: List<MarvelCharacter?> = List(2) { null },
    val champion: MarvelCharacter? = null,
    val lastCommentary: String = "Tap any fighter to advance them, or hit SIMULATE ROUND!"
)

@Composable
fun TournamentBracketSection(
    allCharacters: List<MarvelCharacter>,
    tournamentsWon: Int,
    onTournamentCompleted: () -> Unit,
    onInspectCharacter: (MarvelCharacter) -> Unit,
    modifier: Modifier = Modifier
) {
    val eligiblePool = remember(allCharacters) {
        allCharacters.filter { it.imageUrl.isNotBlank() }.ifEmpty { allCharacters }
    }

    var bracket by remember {
        mutableStateOf(seedNewTournament(eligiblePool))
    }
    var editingSeedIndex by remember { mutableStateOf<Int?>(null) }
    var trophyRecordedForCurrentRun by remember { mutableStateOf(false) }

    // Re-seed if initial pool was smaller than 8 and later synced
    LaunchedEffect(eligiblePool.size) {
        if (bracket.seeds.size < 8 && eligiblePool.size >= 8) {
            bracket = seedNewTournament(eligiblePool)
            trophyRecordedForCurrentRun = false
        }
    }

    // Record completion trophy once per bracket run
    LaunchedEffect(bracket.champion?.id) {
        if (bracket.champion != null && !trophyRecordedForCurrentRun) {
            trophyRecordedForCurrentRun = true
            onTournamentCompleted()
        }
    }

    val activeRoundLabel = when {
        bracket.champion != null -> "CHAMPION CROWNED"
        bracket.qfWinners.any { it == null } -> "ROUND 1 • QUARTERFINALS"
        bracket.sfWinners.any { it == null } -> "ROUND 2 • SEMIFINALS"
        else -> "GRAND FINAL"
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Tournament Control Header Card
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, CollectorGold.copy(alpha = 0.45f), RoundedCornerShape(20.dp))
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = activeRoundLabel,
                            style = MaterialTheme.typography.labelMedium,
                            color = CollectorGold
                        )
                        Text(
                            text = "8-HERO KNOCKOUT CUP",
                            style = MaterialTheme.typography.headlineMedium,
                            color = Color.White
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(CollectorGold.copy(alpha = 0.16f))
                            .border(1.dp, CollectorGold.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.EmojiEvents,
                            contentDescription = "Tournaments completed",
                            tint = CollectorGold,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "$tournamentsWon CUPS",
                            style = MaterialTheme.typography.labelMedium,
                            color = CollectorGold
                        )
                    }
                }

                // Live Play-by-Play Commentary Strip
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .padding(horizontal = 12.dp, vertical = 9.dp)
                ) {
                    Text(
                        text = bracket.lastCommentary,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.9f),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // Action Buttons Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            bracket = seedNewTournament(eligiblePool)
                            trophyRecordedForCurrentRun = false
                        },
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("tournament_shuffle_button")
                    ) {
                        Icon(
                            imageVector = if (bracket.champion != null) Icons.Filled.Refresh else Icons.Filled.Casino,
                            contentDescription = null,
                            tint = CollectorGold,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (bracket.champion != null) "NEW CUP" else "SHUFFLE 8",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White,
                            maxLines = 1
                        )
                    }

                    Button(
                        onClick = { bracket = simulateNextRound(bracket) },
                        enabled = bracket.champion == null && bracket.seeds.size == 8,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MarvelCrimson,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1.25f)
                            .height(48.dp)
                            .testTag("tournament_simulate_round_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.PlayArrow,
                            contentDescription = null,
                            tint = CollectorGold,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = when {
                                bracket.champion != null -> "FINISHED"
                                bracket.qfWinners.any { it == null } -> "SIMULATE QF"
                                bracket.sfWinners.any { it == null } -> "SIMULATE SF"
                                else -> "SIMULATE FINAL"
                            },
                            style = MaterialTheme.typography.labelLarge,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        // Grand Champion Podium Card
        AnimatedVisibility(visible = bracket.champion != null) {
            bracket.champion?.let { champ ->
                ChampionPodiumCard(
                    champion = champ,
                    onInspect = { onInspectCharacter(champ) }
                )
            }
        }

        if (bracket.seeds.size == 8) {
            // ROUND 1: QUARTERFINALS
            BracketRoundHeader(
                title = "QUARTERFINALS",
                subtitle = "Tap a fighter to crown winner • Tap pencil to swap seed"
            )
            repeat(4) { matchIdx ->
                val fighterA = bracket.seeds[matchIdx * 2]
                val fighterB = bracket.seeds[matchIdx * 2 + 1]
                val winner = bracket.qfWinners[matchIdx]
                val canEditSeeds = bracket.qfWinners.all { it == null }

                BracketMatchCard(
                    matchLabel = "QF ${matchIdx + 1}",
                    fighterA = fighterA,
                    fighterB = fighterB,
                    winnerId = winner?.id,
                    canEditSeeds = canEditSeeds,
                    onEditA = { editingSeedIndex = matchIdx * 2 },
                    onEditB = { editingSeedIndex = matchIdx * 2 + 1 },
                    onPickWinner = { picked ->
                        val opponent = if (picked.id == fighterA.id) fighterB else fighterA
                        val updatedQf = bracket.qfWinners.toMutableList().apply { this[matchIdx] = picked }
                        // Clear downstream rounds affected by this branch
                        val sfSlot = matchIdx / 2
                        val updatedSf = bracket.sfWinners.toMutableList().apply { this[sfSlot] = null }
                        bracket = bracket.copy(
                            qfWinners = updatedQf,
                            sfWinners = updatedSf,
                            champion = null,
                            lastCommentary = buildBattleCommentary(picked, opponent, "Quarterfinal ${matchIdx + 1}")
                        )
                    }
                )
            }

            // ROUND 2: SEMIFINALS
            BracketRoundHeader(
                title = "SEMIFINALS",
                subtitle = "Winners of Quarterfinals clash for the Grand Final"
            )
            repeat(2) { sfIdx ->
                val fighterA = bracket.qfWinners[sfIdx * 2]
                val fighterB = bracket.qfWinners[sfIdx * 2 + 1]
                val winner = bracket.sfWinners[sfIdx]

                BracketMatchCard(
                    matchLabel = "SEMI ${sfIdx + 1}",
                    fighterA = fighterA,
                    fighterB = fighterB,
                    winnerId = winner?.id,
                    canEditSeeds = false,
                    onEditA = {},
                    onEditB = {},
                    onPickWinner = { picked ->
                        if (fighterA != null && fighterB != null) {
                            val opponent = if (picked.id == fighterA.id) fighterB else fighterA
                            val updatedSf = bracket.sfWinners.toMutableList().apply { this[sfIdx] = picked }
                            bracket = bracket.copy(
                                sfWinners = updatedSf,
                                champion = null,
                                lastCommentary = buildBattleCommentary(picked, opponent, "Semifinal ${sfIdx + 1}")
                            )
                        }
                    }
                )
            }

            // ROUND 3: GRAND FINAL
            BracketRoundHeader(
                title = "GRAND FINAL",
                subtitle = "One Champion claims the Marvel Codex Cup"
            )
            val finalistA = bracket.sfWinners[0]
            val finalistB = bracket.sfWinners[1]
            BracketMatchCard(
                matchLabel = "FINAL",
                fighterA = finalistA,
                fighterB = finalistB,
                winnerId = bracket.champion?.id,
                isFinal = true,
                canEditSeeds = false,
                onEditA = {},
                onEditB = {},
                onPickWinner = { picked ->
                    if (finalistA != null && finalistB != null) {
                        val opponent = if (picked.id == finalistA.id) finalistB else finalistA
                        bracket = bracket.copy(
                            champion = picked,
                            lastCommentary = buildBattleCommentary(picked, opponent, "GRAND FINAL")
                        )
                    }
                }
            )
        }
    }

    editingSeedIndex?.let { slotIdx ->
        val existingIds = bracket.seeds.map { it.id }.toSet()
        CharacterPickerModal(
            title = "Pick Seed #${slotIdx + 1}",
            characters = allCharacters,
            excludedIds = existingIds - (bracket.seeds.getOrNull(slotIdx)?.id ?: ""),
            onSelect = { chosen ->
                val updatedSeeds = bracket.seeds.toMutableList().apply { this[slotIdx] = chosen }
                bracket = TournamentState(
                    seeds = updatedSeeds,
                    lastCommentary = "${chosen.name} entered Seed #${slotIdx + 1}! Ready to battle."
                )
                trophyRecordedForCurrentRun = false
                editingSeedIndex = null
            },
            onDismiss = { editingSeedIndex = null }
        )
    }
}

@Composable
private fun BracketRoundHeader(title: String, subtitle: String) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = CollectorGold
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun BracketMatchCard(
    matchLabel: String,
    fighterA: MarvelCharacter?,
    fighterB: MarvelCharacter?,
    winnerId: String?,
    isFinal: Boolean = false,
    canEditSeeds: Boolean,
    onEditA: () -> Unit,
    onEditB: () -> Unit,
    onPickWinner: (MarvelCharacter) -> Unit
) {
    val borderColor = when {
        isFinal -> CollectorGold.copy(alpha = 0.8f)
        winnerId != null -> HeroBadgeGreen.copy(alpha = 0.55f)
        else -> MaterialTheme.colorScheme.outlineVariant
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier
            .fillMaxWidth()
            .border(if (isFinal) 1.5.dp else 1.dp, borderColor, RoundedCornerShape(18.dp))
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = matchLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isFinal) CollectorGold else ArcReactorCyan
                )
                if (winnerId != null) {
                    val winnerName = if (winnerId == fighterA?.id) fighterA.name else fighterB?.name.orEmpty()
                    Text(
                        text = "WINNER: ${winnerName.uppercase()}",
                        style = MaterialTheme.typography.labelSmall,
                        color = HeroBadgeGreen,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                } else if (fighterA != null && fighterB != null) {
                    Text(
                        text = "TAP TO PICK WINNER",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    Text(
                        text = "AWAITING QUALIFIERS",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TournamentFighterSlot(
                    fighter = fighterA,
                    isWinner = fighterA != null && winnerId == fighterA.id,
                    isEliminated = fighterA != null && winnerId != null && winnerId != fighterA.id,
                    canPick = fighterA != null && fighterB != null,
                    canEdit = canEditSeeds && fighterA != null,
                    onEdit = onEditA,
                    onClick = { if (fighterA != null && fighterB != null) onPickWinner(fighterA) },
                    modifier = Modifier.weight(1f)
                )

                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(MarvelCrimson.copy(alpha = 0.22f))
                        .border(1.dp, MarvelCrimson.copy(alpha = 0.6f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "VS",
                        style = MaterialTheme.typography.labelSmall,
                        color = CollectorGold
                    )
                }

                TournamentFighterSlot(
                    fighter = fighterB,
                    isWinner = fighterB != null && winnerId == fighterB.id,
                    isEliminated = fighterB != null && winnerId != null && winnerId != fighterB.id,
                    canPick = fighterA != null && fighterB != null,
                    canEdit = canEditSeeds && fighterB != null,
                    onEdit = onEditB,
                    onClick = { if (fighterA != null && fighterB != null) onPickWinner(fighterB) },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun TournamentFighterSlot(
    fighter: MarvelCharacter?,
    isWinner: Boolean,
    isEliminated: Boolean,
    canPick: Boolean,
    canEdit: Boolean,
    onEdit: () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (fighter == null) {
        Box(
            modifier = modifier
                .height(82.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(14.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "TBD",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        return
    }

    val slotBorder = when {
        isWinner -> CollectorGold
        isEliminated -> MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
        else -> MaterialTheme.colorScheme.outline
    }

    Row(
        modifier = modifier
            .height(82.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(
                if (isWinner) CollectorGold.copy(alpha = 0.14f)
                else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = if (isEliminated) 0.4f else 0.85f)
            )
            .border(if (isWinner) 1.5.dp else 1.dp, slotBorder, RoundedCornerShape(14.dp))
            .clickable(enabled = canPick, onClick = onClick)
            .padding(8.dp)
            .testTag("tournament_fighter_${fighter.id}"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(52.dp)
                .clip(RoundedCornerShape(10.dp))
        ) {
            MarvelCharacterPortrait(
                name = fighter.name,
                imageUrl = fighter.imageUrl,
                costume = fighter.defaultCostume,
                modifier = Modifier.fillMaxSize()
            )
            if (isWinner) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(2.dp)
                        .size(18.dp)
                        .clip(CircleShape)
                        .background(Color(0xDD0A0C12)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = "Match winner",
                        tint = CollectorGold,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = fighter.name,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = if (isEliminated) Color.White.copy(alpha = 0.45f) else Color.White,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Bolt,
                    contentDescription = null,
                    tint = CollectorGold,
                    modifier = Modifier.size(12.dp)
                )
                Text(
                    text = "${fighter.baseStats.overallRating}",
                    style = MaterialTheme.typography.labelSmall,
                    color = CollectorGold
                )
            }
        }

        if (canEdit) {
            IconButton(
                onClick = onEdit,
                modifier = Modifier.size(32.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Edit,
                    contentDescription = "Swap fighter",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

@Composable
private fun ChampionPodiumCard(
    champion: MarvelCharacter,
    onInspect: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = 2.dp,
                brush = Brush.linearGradient(listOf(CollectorGold, MarvelCrimson, CollectorGold)),
                shape = RoundedCornerShape(22.dp)
            )
            .testTag("tournament_champion_card")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            CollectorGold.copy(alpha = 0.16f),
                            MarvelCrimson.copy(alpha = 0.12f),
                            Color.Transparent
                        )
                    )
                )
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .width(86.dp)
                    .aspectRatio(0.8f)
                    .clip(RoundedCornerShape(14.dp))
                    .border(1.5.dp, CollectorGold, RoundedCornerShape(14.dp))
            ) {
                MarvelCharacterPortrait(
                    name = champion.name,
                    imageUrl = champion.imageUrl,
                    costume = champion.defaultCostume,
                    modifier = Modifier.fillMaxSize()
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.EmojiEvents,
                        contentDescription = null,
                        tint = CollectorGold,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "TOURNAMENT CHAMPION",
                        style = MaterialTheme.typography.labelMedium,
                        color = CollectorGold
                    )
                }
                Text(
                    text = champion.name.uppercase(),
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "Power Rating ${champion.baseStats.overallRating} • ${champion.realName}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Button(
                    onClick = onInspect,
                    colors = ButtonDefaults.buttonColors(containerColor = MarvelCrimson),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .height(40.dp)
                        .testTag("tournament_inspect_champion_button")
                ) {
                    Text(
                        text = "OPEN DOSSIER",
                        style = MaterialTheme.typography.labelMedium
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

private fun seedNewTournament(pool: List<MarvelCharacter>): TournamentState {
    if (pool.size < 8) return TournamentState(seeds = pool)
    val featured = pool.filter { it.isFeatured }.shuffled()
    val others = pool.filterNot { it.isFeatured }.shuffled()
    val picked = (featured.take(6) + others.take(4)).distinctBy { it.id }.shuffled().take(8)
    return TournamentState(
        seeds = picked,
        lastCommentary = "8 Marvel legends locked in! Tap winners or hit SIMULATE QF."
    )
}

private fun simulateMatch(a: MarvelCharacter, b: MarvelCharacter): MarvelCharacter {
    val scoreA = a.baseStats.overallRating + Random.nextInt(-10, 11)
    val scoreB = b.baseStats.overallRating + Random.nextInt(-10, 11)
    return if (scoreA >= scoreB) a else b
}

private fun simulateNextRound(state: TournamentState): TournamentState {
    if (state.seeds.size < 8) return state
    if (state.qfWinners.any { it == null }) {
        val winners = (0 until 4).map { idx ->
            state.qfWinners[idx] ?: simulateMatch(state.seeds[idx * 2], state.seeds[idx * 2 + 1])
        }
        return state.copy(
            qfWinners = winners,
            lastCommentary = "Quarterfinals complete! ${winners.joinToString(", ") { it.name }} advance to the Semifinals."
        )
    }
    if (state.sfWinners.any { it == null }) {
        val sf0A = state.qfWinners[0] ?: return state
        val sf0B = state.qfWinners[1] ?: return state
        val sf1A = state.qfWinners[2] ?: return state
        val sf1B = state.qfWinners[3] ?: return state
        val w0 = state.sfWinners[0] ?: simulateMatch(sf0A, sf0B)
        val w1 = state.sfWinners[1] ?: simulateMatch(sf1A, sf1B)
        return state.copy(
            sfWinners = listOf(w0, w1),
            lastCommentary = "Semifinals decided! ${w0.name} faces ${w1.name} in the Grand Final!"
        )
    }
    val fA = state.sfWinners[0] ?: return state
    val fB = state.sfWinners[1] ?: return state
    val champ = simulateMatch(fA, fB)
    val runnerUp = if (champ.id == fA.id) fB else fA
    return state.copy(
        champion = champ,
        lastCommentary = buildBattleCommentary(champ, runnerUp, "GRAND FINAL")
    )
}

private fun buildBattleCommentary(
    winner: MarvelCharacter,
    loser: MarvelCharacter,
    stage: String
): String {
    val stats = winner.baseStats
    val topAttr = listOf(
        "tactical genius" to stats.intelligence,
        "overwhelming strength" to stats.strength,
        "blistering speed" to stats.speed,
        "unbreakable durability" to stats.durability,
        "raw cosmic power" to stats.power,
        "master combat skill" to stats.combat
    ).maxByOrNull { it.second }?.first ?: "combat mastery"

    return "$stage: ${winner.name} defeats ${loser.name} with $topAttr (PWR ${stats.overallRating} vs ${loser.baseStats.overallRating})!"
}
