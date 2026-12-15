package com.example.ui.screens

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.Checkroom
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.AbilityStats
import com.example.data.model.MarvelCharacter
import com.example.data.model.MarvelCostume
import com.example.ui.components.CharacterPickerModal
import com.example.ui.components.MarvelCharacterPortrait
import com.example.ui.components.TournamentBracketSection
import com.example.ui.theme.ArcReactorCyan
import com.example.ui.theme.CollectorGold
import com.example.ui.theme.MarvelCrimson
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

private enum class VersusArenaMode { DUEL, TOURNAMENT }

@Composable
fun VersusBattleScreen(
    allCharacters: List<MarvelCharacter>,
    fighterA: MarvelCharacter,
    costumeA: MarvelCostume,
    fighterB: MarvelCharacter,
    costumeB: MarvelCostume,
    tournamentsWon: Int,
    onSelectFighterA: (MarvelCharacter) -> Unit,
    onSelectCostumeA: (String) -> Unit,
    onSelectFighterB: (MarvelCharacter) -> Unit,
    onSelectCostumeB: (String) -> Unit,
    onSwapFighters: () -> Unit,
    onRandomMatchup: () -> Unit,
    onTournamentCompleted: () -> Unit,
    onInspectCharacter: (MarvelCharacter) -> Unit,
    modifier: Modifier = Modifier
) {
    var arenaMode by remember { mutableStateOf(VersusArenaMode.DUEL) }
    var pickingForSlot by remember { mutableStateOf<Int?>(null) }

    val statsA = fighterA.baseStats.withModifiers(costumeA.statModifiers)
    val statsB = fighterB.baseStats.withModifiers(costumeB.statModifiers)

    val statPairs = listOf(
        Triple("INTELLIGENCE", statsA.intelligence, statsB.intelligence),
        Triple("STRENGTH", statsA.strength, statsB.strength),
        Triple("SPEED", statsA.speed, statsB.speed),
        Triple("DURABILITY", statsA.durability, statsB.durability),
        Triple("ENERGY / POWER", statsA.power, statsB.power),
        Triple("COMBAT SKILL", statsA.combat, statsB.combat)
    )
    val winsA = statPairs.count { it.second > it.third }
    val winsB = statPairs.count { it.third > it.second }
    val totalA = statsA.intelligence + statsA.strength + statsA.speed + statsA.durability + statsA.power + statsA.combat
    val totalB = statsB.intelligence + statsB.strength + statsB.speed + statsB.durability + statsB.power + statsB.combat
    val probA = (totalA.toFloat() / (totalA + totalB).coerceAtLeast(1)).coerceIn(0.15f, 0.85f)
    val animatedProbA by animateFloatAsState(
        targetValue = probA,
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "win_prob_a"
    )

    val winnerLabel = when {
        totalA > totalB -> "${fighterA.name.uppercase()} WINS!"
        totalB > totalA -> "${fighterB.name.uppercase()} WINS!"
        else -> "DEADLOCK — EVEN MATCH!"
    }
    val winnerColor = when {
        totalA > totalB -> MarvelCrimson
        totalB > totalA -> ArcReactorCyan
        else -> CollectorGold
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
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (arenaMode == VersusArenaMode.DUEL) "1v1 VERSUS ARENA" else "KNOCKOUT TOURNAMENT",
                        style = MaterialTheme.typography.displaySmall,
                        color = Color.White
                    )
                    Text(
                        text = if (arenaMode == VersusArenaMode.DUEL) {
                            "Compare any two heroes & equipped costumes"
                        } else {
                            "8-hero bracket • Pick winners or simulate rounds"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                if (arenaMode == VersusArenaMode.DUEL) {
                    Button(
                        onClick = onRandomMatchup,
                        colors = ButtonDefaults.buttonColors(containerColor = MarvelCrimson),
                        shape = RoundedCornerShape(14.dp),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                        modifier = Modifier.testTag("versus_random_matchup_button")
                    ) {
                        Icon(Icons.Filled.Casino, contentDescription = null, tint = CollectorGold, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("RANDOM", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }

            // 2-Mode Switcher: 1v1 DUEL | 8-HERO TOURNAMENT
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
                    onClick = { arenaMode = VersusArenaMode.DUEL },
                    shape = RoundedCornerShape(10.dp),
                    color = if (arenaMode == VersusArenaMode.DUEL) MarvelCrimson else Color.Transparent,
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                        .testTag("versus_mode_duel")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Bolt,
                            contentDescription = null,
                            tint = if (arenaMode == VersusArenaMode.DUEL) CollectorGold else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "1v1 DUEL",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (arenaMode == VersusArenaMode.DUEL) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Surface(
                    onClick = { arenaMode = VersusArenaMode.TOURNAMENT },
                    shape = RoundedCornerShape(10.dp),
                    color = if (arenaMode == VersusArenaMode.TOURNAMENT) MarvelCrimson else Color.Transparent,
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                        .testTag("versus_mode_tournament")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.EmojiEvents,
                            contentDescription = null,
                            tint = if (arenaMode == VersusArenaMode.TOURNAMENT) CollectorGold else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "8-HERO CUP",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (arenaMode == VersusArenaMode.TOURNAMENT) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            if (arenaMode == VersusArenaMode.TOURNAMENT) {
                TournamentBracketSection(
                    allCharacters = allCharacters,
                    tournamentsWon = tournamentsWon,
                    onTournamentCompleted = onTournamentCompleted,
                    onInspectCharacter = onInspectCharacter
                )
            } else {
            // Fighter Cards Row with Center VS / Swap Button
            Box(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    FighterArenaCard(
                        character = fighterA,
                        costume = costumeA,
                        rating = statsA.overallRating,
                        cornerColor = MarvelCrimson,
                        tag = "FIGHTER A",
                        onClick = { pickingForSlot = 1 },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("versus_fighter_a_card")
                    )
                    FighterArenaCard(
                        character = fighterB,
                        costume = costumeB,
                        rating = statsB.overallRating,
                        cornerColor = ArcReactorCyan,
                        tag = "FIGHTER B",
                        onClick = { pickingForSlot = 2 },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("versus_fighter_b_card")
                    )
                }

                IconButton(
                    onClick = onSwapFighters,
                    modifier = Modifier
                        .align(Alignment.Center)
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(CollectorGold)
                        .border(2.dp, MaterialTheme.colorScheme.background, CircleShape)
                        .testTag("versus_swap_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.SwapHoriz,
                        contentDescription = "Swap fighters",
                        tint = Color(0xFF1A1200)
                    )
                }
            }

            // Inline Costume Switchers for Both Fighters
            CostumeQuickRow(
                heroName = fighterA.name,
                costumes = fighterA.costumes,
                selectedCostumeId = costumeA.id,
                accentColor = MarvelCrimson,
                onSelect = onSelectCostumeA
            )
            CostumeQuickRow(
                heroName = fighterB.name,
                costumes = fighterB.costumes,
                selectedCostumeId = costumeB.id,
                accentColor = ArcReactorCyan,
                onSelect = onSelectCostumeB
            )

            // Winner Verdict & Probability Banner
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .border(1.5.dp, winnerColor.copy(alpha = 0.6f), RoundedCornerShape(20.dp))
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.EmojiEvents,
                            contentDescription = null,
                            tint = CollectorGold,
                            modifier = Modifier.size(22.dp)
                        )
                        Text(
                            text = winnerLabel,
                            style = MaterialTheme.typography.headlineLarge,
                            color = winnerColor
                        )
                    }

                    val pctA = (animatedProbA * 100).roundToInt()
                    val pctB = 100 - pctA

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "${fighterA.name} ($pctA% • $winsA stats)",
                            style = MaterialTheme.typography.labelMedium,
                            color = MarvelCrimson
                        )
                        Text(
                            text = "($winsB stats • $pctB%) ${fighterB.name}",
                            style = MaterialTheme.typography.labelMedium,
                            color = ArcReactorCyan
                        )
                    }

                    // Tug-of-war win probability bar
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(12.dp)
                            .clip(RoundedCornerShape(50))
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(animatedProbA)
                                .fillMaxSize()
                                .background(MarvelCrimson)
                        )
                        Spacer(modifier = Modifier.width(2.dp))
                        Box(
                            modifier = Modifier
                                .weight(1f - animatedProbA)
                                .fillMaxSize()
                                .background(ArcReactorCyan)
                        )
                    }

                    val verdictNote = when {
                        totalA > totalB -> "${fighterA.name} (${costumeA.name}) edges out ${fighterB.name} with $totalA total power grid points vs $totalB."
                        totalB > totalA -> "${fighterB.name} (${costumeB.name}) overwhelms ${fighterA.name} with $totalB total power grid points vs $totalA."
                        else -> "Both combatants tie at $totalA total power grid points—this battle comes down to pure strategy!"
                    }
                    Text(
                        text = verdictNote,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Dual Overlay Radar Chart
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(20.dp))
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "POWER RADAR OVERLAY",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    DualOverlayRadarChart(
                        statsA = statsA,
                        statsB = statsB,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(210.dp)
                    )
                }
            }

            // Head-to-Head 6 Stat Bars
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(20.dp))
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = "HEAD-TO-HEAD STAT BREAKDOWN",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    statPairs.forEach { (label, valA, valB) ->
                        VersusStatRow(label = label, valueA = valA, valueB = valB)
                    }
                }
            }
            }
        }
    }

    pickingForSlot?.let { slot ->
        CharacterPickerModal(
            title = if (slot == 1) "Select Fighter A" else "Select Fighter B",
            characters = allCharacters,
            onSelect = { picked ->
                if (slot == 1) onSelectFighterA(picked) else onSelectFighterB(picked)
                pickingForSlot = null
            },
            onDismiss = { pickingForSlot = null }
        )
    }
}

@Composable
private fun FighterArenaCard(
    character: MarvelCharacter,
    costume: MarvelCostume,
    rating: Int,
    cornerColor: Color,
    tag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .aspectRatio(0.76f)
            .clip(RoundedCornerShape(18.dp))
            .border(2.dp, cornerColor, RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
    ) {
        MarvelCharacterPortrait(
            name = character.name,
            imageUrl = costume.imageUrl.ifBlank { character.imageUrl },
            costume = costume,
            modifier = Modifier.fillMaxSize()
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to Color(0x880A0C12),
                        0.45f to Color.Transparent,
                        1.0f to Color(0xFA0A0C12)
                    )
                )
        )

        Row(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(8.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(cornerColor)
                .padding(horizontal = 7.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = tag,
                style = MaterialTheme.typography.labelSmall,
                color = if (cornerColor == ArcReactorCyan) Color(0xFF001F2A) else Color.White
            )
        }

        Row(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(8.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(Color(0xCC0A0C12))
                .padding(horizontal = 7.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Filled.Bolt, contentDescription = null, tint = CollectorGold, modifier = Modifier.size(13.dp))
            Text(text = rating.toString(), style = MaterialTheme.typography.labelSmall, color = CollectorGold)
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .padding(10.dp)
        ) {
            Text(
                text = character.name.uppercase(),
                style = MaterialTheme.typography.headlineMedium,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = costume.name,
                style = MaterialTheme.typography.labelSmall,
                color = CollectorGold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "Tap to change",
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.65f)
            )
        }
    }
}

@Composable
private fun CostumeQuickRow(
    heroName: String,
    costumes: List<MarvelCostume>,
    selectedCostumeId: String,
    accentColor: Color,
    onSelect: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(Icons.Filled.Checkroom, contentDescription = null, tint = accentColor, modifier = Modifier.size(15.dp))
            Text(
                text = "${heroName.uppercase()} COSTUMES (${costumes.size})",
                style = MaterialTheme.typography.labelMedium,
                color = accentColor
            )
        }
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(costumes, key = { it.id }) { suit ->
                val selected = suit.id == selectedCostumeId
                FilterChip(
                    selected = selected,
                    onClick = { onSelect(suit.id) },
                    label = {
                        Text(
                            text = suit.name,
                            style = MaterialTheme.typography.labelSmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = accentColor,
                        selectedLabelColor = if (accentColor == ArcReactorCyan) Color(0xFF001F2A) else Color.White,
                        containerColor = MaterialTheme.colorScheme.surface,
                        labelColor = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                )
            }
        }
    }
}

@Composable
private fun DualOverlayRadarChart(
    statsA: AbilityStats,
    statsB: AbilityStats,
    modifier: Modifier = Modifier
) {
    val animSpec = spring<Float>(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow)
    val valsA = listOf(
        animateFloatAsState(statsA.intelligence / 100f, animSpec, label = "a0").value,
        animateFloatAsState(statsA.strength / 100f, animSpec, label = "a1").value,
        animateFloatAsState(statsA.speed / 100f, animSpec, label = "a2").value,
        animateFloatAsState(statsA.durability / 100f, animSpec, label = "a3").value,
        animateFloatAsState(statsA.power / 100f, animSpec, label = "a4").value,
        animateFloatAsState(statsA.combat / 100f, animSpec, label = "a5").value
    )
    val valsB = listOf(
        animateFloatAsState(statsB.intelligence / 100f, animSpec, label = "b0").value,
        animateFloatAsState(statsB.strength / 100f, animSpec, label = "b1").value,
        animateFloatAsState(statsB.speed / 100f, animSpec, label = "b2").value,
        animateFloatAsState(statsB.durability / 100f, animSpec, label = "b3").value,
        animateFloatAsState(statsB.power / 100f, animSpec, label = "b4").value,
        animateFloatAsState(statsB.combat / 100f, animSpec, label = "b5").value
    )
    val outlineColor = MaterialTheme.colorScheme.outline

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.size(182.dp)) {
            val center = Offset(size.width / 2f, size.height / 2f)
            val maxR = size.minDimension * 0.44f
            val stepAngle = (2.0 * PI) / 6.0

            for (ring in 1..4) {
                val r = maxR * (ring / 4f)
                val grid = Path()
                for (i in 0 until 6) {
                    val a = stepAngle * i - PI / 2.0
                    val x = center.x + (r * cos(a)).toFloat()
                    val y = center.y + (r * sin(a)).toFloat()
                    if (i == 0) grid.moveTo(x, y) else grid.lineTo(x, y)
                }
                grid.close()
                drawPath(grid, outlineColor.copy(alpha = 0.5f), style = Stroke(1.dp.toPx()))
            }

            fun drawPoly(values: List<Float>, color: Color) {
                val poly = Path()
                for (i in 0 until 6) {
                    val a = stepAngle * i - PI / 2.0
                    val r = maxR * values[i].coerceIn(0.08f, 1f)
                    val x = center.x + (r * cos(a)).toFloat()
                    val y = center.y + (r * sin(a)).toFloat()
                    if (i == 0) poly.moveTo(x, y) else poly.lineTo(x, y)
                }
                poly.close()
                drawPath(poly, color.copy(alpha = 0.24f))
                drawPath(poly, color, style = Stroke(2.4.dp.toPx(), cap = StrokeCap.Round))
            }

            drawPoly(valsA, MarvelCrimson)
            drawPoly(valsB, ArcReactorCyan)
        }

        Text("INT", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.align(Alignment.TopCenter))
        Text("STR", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.align(Alignment.TopEnd).padding(top = 42.dp, end = 34.dp))
        Text("SPD", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.align(Alignment.BottomEnd).padding(bottom = 42.dp, end = 34.dp))
        Text("DUR", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.align(Alignment.BottomCenter))
        Text("PWR", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.align(Alignment.BottomStart).padding(bottom = 42.dp, start = 34.dp))
        Text("CMB", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.align(Alignment.TopStart).padding(top = 42.dp, start = 34.dp))
    }
}

@Composable
private fun VersusStatRow(
    label: String,
    valueA: Int,
    valueB: Int
) {
    val fracA by animateFloatAsState(valueA / 100f, spring(stiffness = Spring.StiffnessLow), label = "vs_a_$label")
    val fracB by animateFloatAsState(valueB / 100f, spring(stiffness = Spring.StiffnessLow), label = "vs_b_$label")

    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = valueA.toString(),
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = if (valueA >= valueB) MarvelCrimson else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.width(34.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = valueB.toString(),
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = if (valueB >= valueA) ArcReactorCyan else MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.End,
                modifier = Modifier.width(34.dp)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            // Left bar fills right-to-left towards center
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(8.dp)
                    .clip(RoundedCornerShape(50))
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.CenterEnd
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(fracA)
                        .height(8.dp)
                        .clip(RoundedCornerShape(50))
                        .background(MarvelCrimson)
                )
            }
            // Right bar fills left-to-right from center
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(8.dp)
                    .clip(RoundedCornerShape(50))
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.CenterStart
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(fracB)
                        .height(8.dp)
                        .clip(RoundedCornerShape(50))
                        .background(ArcReactorCyan)
                )
            }
        }
    }
}
