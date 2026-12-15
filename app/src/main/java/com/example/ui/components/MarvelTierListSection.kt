package com.example.ui.components

import android.content.Intent
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.platform.LocalContext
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

private data class TierRowSpec(
    val code: String,
    val subtitle: String,
    val color: Color
)

private val MARVEL_TIERS = listOf(
    TierRowSpec("S", "OMEGA", MarvelCrimson),
    TierRowSpec("A", "ELITE", Color(0xFFFF8F00)),
    TierRowSpec("B", "STRONG", ArcReactorCyan),
    TierRowSpec("C", "STREET", HeroBadgeGreen),
    TierRowSpec("D", "UNDERDOG", Color(0xFF8E99A8))
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MarvelTierListSection(
    allCharacters: List<MarvelCharacter>,
    tierAssignments: Map<String, String>,
    onAssignToTier: (characterId: String, tier: String) -> Unit,
    onRemoveFromTier: (characterId: String) -> Unit,
    onAutoRank: () -> Unit,
    onClearAll: () -> Unit,
    onInspectCharacter: (MarvelCharacter) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val charById = remember(allCharacters) { allCharacters.associateBy { it.id } }

    var addingForTier by remember { mutableStateOf<String?>(null) }
    var managingCharacter by remember { mutableStateOf<MarvelCharacter?>(null) }

    val totalRankedCount = remember(tierAssignments, charById) {
        tierAssignments.keys.count { it in charById }
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Controls Header Card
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
                            text = "CUSTOM RANKING BOARD",
                            style = MaterialTheme.typography.labelMedium,
                            color = CollectorGold
                        )
                        Text(
                            text = "MARVEL POWER TIER LIST",
                            style = MaterialTheme.typography.headlineMedium,
                            color = Color.White
                        )
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(MarvelCrimson.copy(alpha = 0.22f))
                            .border(1.dp, MarvelCrimson.copy(alpha = 0.6f), RoundedCornerShape(10.dp))
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Text(
                            text = "$totalRankedCount RANKED",
                            style = MaterialTheme.typography.labelMedium,
                            color = CollectorGold
                        )
                    }
                }

                Text(
                    text = "Rank your favorite Marvel heroes & villains from S-Tier to D-Tier. Tap any hero tile to move tiers or inspect their dossier.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onAutoRank,
                        colors = ButtonDefaults.buttonColors(containerColor = MarvelCrimson),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1.3f)
                            .height(48.dp)
                            .testTag("tier_auto_rank_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AutoAwesome,
                            contentDescription = null,
                            tint = CollectorGold,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "AUTO-RANK",
                            style = MaterialTheme.typography.labelLarge,
                            maxLines = 1
                        )
                    }

                    OutlinedButton(
                        onClick = {
                            val summary = buildShareableTierText(charById, tierAssignments)
                            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_SUBJECT, "My Marvel Codex Power Tier List")
                                putExtra(Intent.EXTRA_TEXT, summary)
                            }
                            context.startActivity(Intent.createChooser(sendIntent, "Share Marvel Tier List"))
                        },
                        enabled = totalRankedCount > 0,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, CollectorGold.copy(alpha = 0.65f)),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("tier_share_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Share,
                            contentDescription = "Share tier list",
                            tint = CollectorGold,
                            modifier = Modifier.size(17.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = "SHARE",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White,
                            maxLines = 1
                        )
                    }

                    OutlinedButton(
                        onClick = onClearAll,
                        enabled = totalRankedCount > 0,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("tier_clear_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.DeleteSweep,
                            contentDescription = "Clear tier list",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }

        // S / A / B / C / D Tier Rows
        MARVEL_TIERS.forEach { tierSpec ->
            val members = tierAssignments
                .filterValues { it == tierSpec.code }
                .keys
                .mapNotNull { charById[it] }
                .sortedByDescending { it.baseStats.overallRating }

            TierRowCard(
                spec = tierSpec,
                members = members,
                onAddClick = { addingForTier = tierSpec.code },
                onHeroClick = { managingCharacter = it }
            )
        }
    }

    // Character Picker for adding to a specific tier
    addingForTier?.let { targetTier ->
        CharacterPickerModal(
            title = "Add to $targetTier-Tier",
            characters = allCharacters,
            excludedIds = tierAssignments.filterValues { it == targetTier }.keys,
            onSelect = { chosen ->
                onAssignToTier(chosen.id, targetTier)
                addingForTier = null
            },
            onDismiss = { addingForTier = null }
        )
    }

    // Quick Action Dialog when tapping a ranked character tile
    managingCharacter?.let { hero ->
        val currentTier = tierAssignments[hero.id] ?: "S"
        AlertDialog(
            onDismissRequest = { managingCharacter = null },
            containerColor = MaterialTheme.colorScheme.surface,
            title = {
                Column {
                    Text(
                        text = hero.name.uppercase(),
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color.White
                    )
                    Text(
                        text = "Currently $currentTier-Tier • Power ${hero.baseStats.overallRating}",
                        style = MaterialTheme.typography.bodySmall,
                        color = CollectorGold
                    )
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "MOVE TO TIER",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        MARVEL_TIERS.forEach { tier ->
                            val isSelected = tier.code == currentTier
                            Surface(
                                onClick = {
                                    onAssignToTier(hero.id, tier.code)
                                    managingCharacter = null
                                },
                                shape = RoundedCornerShape(10.dp),
                                color = if (isSelected) tier.color else MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .border(
                                        1.dp,
                                        if (isSelected) Color.White else tier.color.copy(alpha = 0.6f),
                                        RoundedCornerShape(10.dp)
                                    )
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = tier.code,
                                        style = MaterialTheme.typography.titleLarge,
                                        color = Color.White
                                    )
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                onRemoveFromTier(hero.id)
                                managingCharacter = null
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.DeleteOutline,
                                contentDescription = null,
                                tint = MarvelCrimson,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("REMOVE", style = MaterialTheme.typography.labelMedium)
                        }

                        Button(
                            onClick = {
                                managingCharacter = null
                                onInspectCharacter(hero)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = MarvelCrimson),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.OpenInNew,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("DOSSIER", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { managingCharacter = null }) {
                    Text("CLOSE", color = CollectorGold)
                }
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TierRowCard(
    spec: TierRowSpec,
    members: List<MarvelCharacter>,
    onAddClick: () -> Unit,
    onHeroClick: (MarvelCharacter) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, spec.color.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
            .testTag("tier_row_${spec.code.lowercase()}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.Top
        ) {
            // Left Tier Grade Badge
            Column(
                modifier = Modifier
                    .width(64.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        Brush.verticalGradient(
                            listOf(spec.color, spec.color.copy(alpha = 0.72f))
                        )
                    )
                    .padding(vertical = 12.dp, horizontal = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = spec.code,
                    style = MaterialTheme.typography.displaySmall,
                    color = Color.White
                )
                Text(
                    text = spec.subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.9f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // Right Placed Hero Tiles + Add Button
            FlowRow(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                members.forEach { hero ->
                    TierHeroTile(
                        hero = hero,
                        accentColor = spec.color,
                        onClick = { onHeroClick(hero) }
                    )
                }

                // "+ ADD" tile
                Box(
                    modifier = Modifier
                        .size(width = 64.dp, height = 74.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f))
                        .border(1.dp, spec.color.copy(alpha = 0.55f), RoundedCornerShape(12.dp))
                        .clickable(onClick = onAddClick)
                        .testTag("tier_add_${spec.code.lowercase()}"),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Filled.Add,
                            contentDescription = "Add hero to ${spec.code}-Tier",
                            tint = CollectorGold,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "ADD",
                            style = MaterialTheme.typography.labelSmall,
                            color = CollectorGold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TierHeroTile(
    hero: MarvelCharacter,
    accentColor: Color,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(width = 64.dp, height = 74.dp)
            .clip(RoundedCornerShape(12.dp))
            .border(1.dp, accentColor.copy(alpha = 0.7f), RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .testTag("tier_hero_tile_${hero.id}")
    ) {
        MarvelCharacterPortrait(
            name = hero.name,
            imageUrl = hero.imageUrl,
            costume = hero.defaultCostume,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to Color.Transparent,
                        0.5f to Color.Transparent,
                        1.0f to Color(0xEC0A0C12)
                    )
                )
        )
        Text(
            text = hero.name,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = Color.White,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(horizontal = 3.dp, vertical = 3.dp)
        )
    }
}

private fun buildShareableTierText(
    charById: Map<String, MarvelCharacter>,
    tierAssignments: Map<String, String>
): String = buildString {
    appendLine("MY MARVEL CODEX POWER TIER LIST")
    appendLine("===============================")
    MARVEL_TIERS.forEach { spec ->
        val names = tierAssignments
            .filterValues { it == spec.code }
            .keys
            .mapNotNull { charById[it]?.name }
        val line = if (names.isEmpty()) "(Empty)" else names.joinToString(", ")
        appendLine("${spec.code}-TIER (${spec.subtitle}): $line")
    }
}
