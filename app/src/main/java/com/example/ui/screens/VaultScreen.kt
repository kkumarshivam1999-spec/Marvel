package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.Checkroom
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Sort
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.ArchiveBrowseMode
import com.example.data.model.CharacterAlignment
import com.example.data.model.MarvelCharacter
import com.example.data.model.MarvelTeam
import com.example.data.model.SortOption
import com.example.data.model.WikiUniverseScope
import com.example.ui.components.MarvelCharacterPortrait
import com.example.ui.theme.AntiHeroBadgeAmber
import com.example.ui.theme.ArcReactorCyan
import com.example.ui.theme.CollectorGold
import com.example.ui.theme.HeroBadgeGreen
import com.example.ui.theme.MarvelCrimson
import com.example.ui.theme.VillainBadgeRed
import com.example.ui.viewmodel.MarvelCodexUiState
import com.example.ui.viewmodel.OfficialCostumeItem
import com.example.ui.viewmodel.OfficialSuitCategory
import java.text.NumberFormat
import java.util.Locale

private val ALPHABET_LETTERS = ('A'..'Z').map { it.toString() }

@Composable
fun VaultScreen(
    uiState: MarvelCodexUiState,
    onSearchQueryChange: (String) -> Unit,
    onSelectBrowseMode: (ArchiveBrowseMode) -> Unit,
    onSelectWikiScope: (WikiUniverseScope) -> Unit,
    onSelectLetter: (String) -> Unit,
    onLoadMoreWiki: () -> Unit,
    onSelectTeam: (MarvelTeam) -> Unit,
    onSelectSort: (SortOption) -> Unit,
    onSelectSuitCategory: (OfficialSuitCategory) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onCharacterClick: (MarvelCharacter) -> Unit,
    onOfficialCostumeClick: (MarvelCharacter, String) -> Unit,
    onRandomHeroClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var sortMenuExpanded by remember { mutableStateOf(false) }
    val displayed = uiState.displayedCharacters
    val displayedSuits = uiState.displayedOfficialCostumes
    val isSuitsVaultMode = uiState.browseMode == ArchiveBrowseMode.OFFICIAL_COSTUMES
    val isSearching = uiState.searchQuery.trim().length >= 2 && !isSuitsVaultMode

    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onRandomHeroClick,
                containerColor = MarvelCrimson,
                contentColor = Color.White,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.testTag("random_hero_fab"),
                icon = {
                    Icon(
                        imageVector = Icons.Filled.Casino,
                        contentDescription = null,
                        tint = CollectorGold
                    )
                },
                text = {
                    Text(
                        text = stringResource(R.string.action_random_hero).uppercase(),
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            )
        }
    ) { innerPadding ->
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 160.dp),
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .testTag("character_grid"),
            contentPadding = PaddingValues(bottom = 104.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Hero Archive Banner with Live 20,000+ Official / 100,000+ Multiverse / 200+ Official Suits Counts
            item(span = { GridItemSpan(maxLineSpan) }) {
                VaultHeroBanner(
                    earth616Count = uiState.earth616TotalCount,
                    allMultiverseCount = uiState.allMultiverseTotalCount,
                    officialSuitsCount = uiState.curatedOfficialCostumeCount,
                    isSyncing = uiState.isSyncingArchive || uiState.isLoadingWikiDirectory || uiState.isSearchingWiki || uiState.isHydratingOfficialSuits,
                    onRandomHeroClick = onRandomHeroClick
                )
            }

            // Global Search Bar (Searches ALL 20,000+ Official Marvel Characters or 200+ Official Suits Live!)
            item(span = { GridItemSpan(maxLineSpan) }) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = uiState.searchQuery,
                        onValueChange = onSearchQueryChange,
                        placeholder = {
                            Text(
                                text = if (isSuitsVaultMode) {
                                    "Search 200+ official Marvel costumes & armors…"
                                } else {
                                    "Search 20,000+ official Marvel characters & suits…"
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Filled.Search,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        },
                        trailingIcon = {
                            if (uiState.isSearchingWiki) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    strokeWidth = 2.dp,
                                    color = CollectorGold
                                )
                            } else if (uiState.searchQuery.isNotEmpty()) {
                                IconButton(
                                    onClick = { onSearchQueryChange("") },
                                    modifier = Modifier.testTag("clear_search_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Close,
                                        contentDescription = stringResource(R.string.action_clear_search)
                                    )
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = MaterialTheme.colorScheme.surface,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                            focusedBorderColor = MarvelCrimson,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("search_input")
                    )

                    if (uiState.browseMode == ArchiveBrowseMode.CURATED_ROSTER && !isSearching) {
                        Box {
                            Surface(
                                onClick = { sortMenuExpanded = true },
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surface,
                                modifier = Modifier
                                    .size(54.dp)
                                    .border(
                                        1.dp,
                                        MaterialTheme.colorScheme.outline,
                                        RoundedCornerShape(16.dp)
                                    )
                                    .testTag("sort_button")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Filled.Sort,
                                        contentDescription = "Sort characters",
                                        tint = CollectorGold
                                    )
                                }
                            }

                            DropdownMenu(
                                expanded = sortMenuExpanded,
                                onDismissRequest = { sortMenuExpanded = false }
                            ) {
                                SortOption.entries.forEach { option ->
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                text = option.label,
                                                fontWeight = if (option == uiState.sortOption) FontWeight.Bold else FontWeight.Normal,
                                                color = if (option == uiState.sortOption) MarvelCrimson else MaterialTheme.colorScheme.onSurface
                                            )
                                        },
                                        onClick = {
                                            onSelectSort(option)
                                            sortMenuExpanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Browse Mode 3-Way Segmented Toggle (20K+ Official Archive / Top 400+ / 200+ Official Suits)
            if (!isSearching) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(MaterialTheme.colorScheme.surface)
                            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(14.dp))
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        BrowseModeTab(
                            label = "20K+ OFFICIAL",
                            icon = Icons.Filled.Public,
                            selected = uiState.browseMode == ArchiveBrowseMode.FULL_MULTIVERSE,
                            onClick = { onSelectBrowseMode(ArchiveBrowseMode.FULL_MULTIVERSE) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("mode_full_multiverse")
                        )
                        BrowseModeTab(
                            label = "TOP 400+",
                            icon = Icons.Filled.Star,
                            selected = uiState.browseMode == ArchiveBrowseMode.CURATED_ROSTER,
                            onClick = { onSelectBrowseMode(ArchiveBrowseMode.CURATED_ROSTER) },
                            modifier = Modifier
                                .weight(0.88f)
                                .testTag("mode_curated_roster")
                        )
                        BrowseModeTab(
                            label = "200+ SUITS",
                            icon = Icons.Filled.Checkroom,
                            selected = uiState.browseMode == ArchiveBrowseMode.OFFICIAL_COSTUMES,
                            onClick = { onSelectBrowseMode(ArchiveBrowseMode.OFFICIAL_COSTUMES) },
                            modifier = Modifier
                                .weight(0.95f)
                                .testTag("mode_official_costumes")
                        )
                    }
                }
            }

            // Controls for ALL 20,000+ Mode: Scope Toggle + A-Z Alphabet Directory Strip
            if (!isSearching && uiState.browseMode == ArchiveBrowseMode.FULL_MULTIVERSE) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        // Universe Scope Chips (Earth-616 20K+ vs All Multiverse 70K+)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            WikiUniverseScope.entries.forEach { scope ->
                                val selected = uiState.wikiScope == scope
                                FilterChip(
                                    selected = selected,
                                    onClick = { onSelectWikiScope(scope) },
                                    label = {
                                        Text(
                                            text = scope.label.uppercase(),
                                            style = MaterialTheme.typography.labelMedium
                                        )
                                    },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = CollectorGold,
                                        selectedLabelColor = Color(0xFF1A1200),
                                        containerColor = MaterialTheme.colorScheme.surface,
                                        labelColor = MaterialTheme.colorScheme.onSurfaceVariant
                                    ),
                                    modifier = Modifier.testTag("scope_${scope.name.lowercase()}")
                                )
                            }
                        }

                        // A-Z Alphabet Jump Strip across all 20,000+ characters
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.testTag("alphabet_jump_bar")
                        ) {
                            items(ALPHABET_LETTERS, key = { it }) { letter ->
                                val isSelected = uiState.selectedLetter == letter
                                Surface(
                                    onClick = { onSelectLetter(letter) },
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (isSelected) MarvelCrimson else MaterialTheme.colorScheme.surface,
                                    modifier = Modifier
                                        .size(width = 44.dp, height = 44.dp)
                                        .border(
                                            width = 1.dp,
                                            color = if (isSelected) MarvelCrimson else MaterialTheme.colorScheme.outlineVariant,
                                            shape = RoundedCornerShape(12.dp)
                                        )
                                        .testTag("letter_btn_$letter")
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = letter,
                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                            color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Team Filter Chips (for Top 400+ Mode)
            if (!isSearching && uiState.browseMode == ArchiveBrowseMode.CURATED_ROSTER) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(MarvelTeam.entries, key = { it.name }) { team ->
                            val selected = uiState.selectedTeam == team
                            val label = if (team == MarvelTeam.FAVORITES && uiState.favoriteIds.isNotEmpty()) {
                                "${team.label} (${uiState.favoriteIds.size})"
                            } else {
                                team.label
                            }
                            FilterChip(
                                selected = selected,
                                onClick = { onSelectTeam(team) },
                                label = {
                                    Text(
                                        text = label.uppercase(),
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MarvelCrimson,
                                    selectedLabelColor = Color.White,
                                    containerColor = MaterialTheme.colorScheme.surface,
                                    labelColor = MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = selected,
                                    borderColor = MaterialTheme.colorScheme.outline,
                                    selectedBorderColor = MarvelCrimson
                                ),
                                modifier = Modifier.testTag("filter_chip_${team.name.lowercase()}")
                            )
                        }
                    }
                }
            }

            // Category Chips for 200+ OFFICIAL SUITS Vault Mode
            if (isSuitsVaultMode) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.testTag("official_suits_category_bar")
                    ) {
                        items(OfficialSuitCategory.entries, key = { it.name }) { category ->
                            val selected = uiState.selectedSuitCategory == category
                            FilterChip(
                                selected = selected,
                                onClick = { onSelectSuitCategory(category) },
                                label = {
                                    Text(
                                        text = category.label.uppercase(),
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = CollectorGold,
                                    selectedLabelColor = Color(0xFF1A1200),
                                    containerColor = MaterialTheme.colorScheme.surface,
                                    labelColor = MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                modifier = Modifier.testTag("suit_cat_${category.name.lowercase()}")
                            )
                        }
                    }
                }
            }

            // Results Status Header
            item(span = { GridItemSpan(maxLineSpan) }) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val statusText = when {
                        isSuitsVaultMode -> "${displayedSuits.size} OFFICIAL MARVEL COSTUMES"
                        isSearching -> "${displayed.size} MATCHES ACROSS FULL ARCHIVE"
                        uiState.browseMode == ArchiveBrowseMode.FULL_MULTIVERSE ->
                            "DIRECTORY '${uiState.selectedLetter}' • ${displayed.size} LOADED"
                        else -> "${displayed.size} CURATED CHARACTERS"
                    }
                    Text(
                        text = statusText,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = when {
                            isSuitsVaultMode -> if (uiState.isHydratingOfficialSuits) "SYNCING PHOTOS…" else "OFFICIAL SUIT VAULT"
                            uiState.browseMode == ArchiveBrowseMode.FULL_MULTIVERSE && !isSearching ->
                                uiState.wikiScope.label.uppercase()
                            else -> "LIVE MARVEL DB"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = CollectorGold
                    )
                }
            }

            if (isSuitsVaultMode) {
                if (displayedSuits.isEmpty()) {
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        EmptyVaultState(onRandomHeroClick = onRandomHeroClick)
                    }
                } else {
                    items(
                        items = displayedSuits,
                        key = { "${it.character.id}_${it.costume.id}" }
                    ) { entry ->
                        Box(modifier = Modifier.padding(horizontal = 6.dp)) {
                            OfficialCostumeVaultCard(
                                entry = entry,
                                onClick = { onOfficialCostumeClick(entry.character, entry.costume.id) }
                            )
                        }
                    }
                }
            } else if (uiState.isLoadingWikiDirectory && displayed.isEmpty()) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 48.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CircularProgressIndicator(color = MarvelCrimson)
                        Text(
                            text = "Loading Official Marvel Database (${uiState.selectedLetter})…",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else if (displayed.isEmpty()) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    EmptyVaultState(onRandomHeroClick = onRandomHeroClick)
                }
            } else {
                // Character Cards Grid
                items(
                    items = displayed,
                    key = { it.id }
                ) { character ->
                    Box(
                        modifier = Modifier.padding(horizontal = 6.dp)
                    ) {
                        CharacterCollectorCard(
                            character = character,
                            isFavorite = character.id in uiState.favoriteIds,
                            onToggleFavorite = { onToggleFavorite(character.id) },
                            onClick = { onCharacterClick(character) }
                        )
                    }
                }

                // Infinite "Load More" Pagination Button for 20,000+ Official Mode
                if (!isSearching &&
                    uiState.browseMode == ArchiveBrowseMode.FULL_MULTIVERSE &&
                    uiState.wikiContinueToken != null
                ) {
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            OutlinedButton(
                                onClick = onLoadMoreWiki,
                                enabled = !uiState.isLoadingWikiDirectory,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .testTag("load_more_wiki_button")
                            ) {
                                if (uiState.isLoadingWikiDirectory) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(18.dp),
                                        strokeWidth = 2.dp,
                                        color = CollectorGold
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("LOADING MORE OFFICIAL CHARACTERS…")
                                } else {
                                    Icon(Icons.Filled.ExpandMore, contentDescription = null, tint = CollectorGold)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "LOAD MORE OFFICIAL MARVEL CHARACTERS",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = CollectorGold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BrowseModeTab(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        color = if (selected) MarvelCrimson else Color.Transparent,
        modifier = modifier.height(44.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 8.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) CollectorGold else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun VaultHeroBanner(
    earth616Count: Int,
    allMultiverseCount: Int,
    officialSuitsCount: Int,
    isSyncing: Boolean,
    onRandomHeroClick: () -> Unit
) {
    val formatter = remember { NumberFormat.getNumberInstance(Locale.US) }
    val earth616Text = "${formatter.format(earth616Count)}+ OFFICIAL"
    val multiverseText = "${formatter.format(allMultiverseCount)}+ MULTIVERSE"
    val suitsText = "${officialSuitsCount.coerceAtLeast(200)}+ SUITS"

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(220.dp)
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_vault_hero_banner_1797093662875),
            contentDescription = "Marvel Codex cosmic archive backdrop",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to Color(0x990A0C12),
                        0.6f to Color(0xBB0A0C12),
                        1.0f to MaterialTheme.colorScheme.background
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(MarvelCrimson)
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = "LIVE MARVEL DB",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White
                        )
                    }

                    AnimatedVisibility(visible = isSyncing) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(Color(0x99131722))
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(12.dp),
                                strokeWidth = 1.8.dp,
                                color = CollectorGold
                            )
                            Text(
                                text = "Syncing…",
                                style = MaterialTheme.typography.labelSmall,
                                color = CollectorGold
                            )
                        }
                    }
                }

                // Quick inline Random button in header
                Surface(
                    onClick = onRandomHeroClick,
                    shape = RoundedCornerShape(50),
                    color = Color(0xCC1C2232),
                    modifier = Modifier
                        .border(1.dp, CollectorGold.copy(alpha = 0.7f), RoundedCornerShape(50))
                        .testTag("header_random_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Casino,
                            contentDescription = null,
                            tint = CollectorGold,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "RANDOM 20K+",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White
                        )
                    }
                }
            }

            Column {
                Text(
                    text = stringResource(R.string.app_name).uppercase(),
                    style = MaterialTheme.typography.displayLarge,
                    color = Color.White
                )
                Text(
                    text = stringResource(R.string.vault_subtitle),
                    style = MaterialTheme.typography.labelMedium,
                    color = Color.White.copy(alpha = 0.78f)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    BannerMetricPill(text = earth616Text)
                    BannerMetricPill(text = suitsText)
                    BannerMetricPill(text = multiverseText)
                }
            }
        }
    }
}

@Composable
private fun BannerMetricPill(text: String) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(Color(0xB3131722))
            .border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(8.dp))
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = CollectorGold
        )
    }
}

@Composable
private fun CharacterCollectorCard(
    character: MarvelCharacter,
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit,
    onClick: () -> Unit
) {
    val defaultSuit = character.defaultCostume
    val accentDotColor = when (character.alignment) {
        CharacterAlignment.HERO -> HeroBadgeGreen
        CharacterAlignment.VILLAIN -> VillainBadgeRed
        CharacterAlignment.ANTI_HERO -> AntiHeroBadgeAmber
        CharacterAlignment.COSMIC -> ArcReactorCyan
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(0.73f)
            .clip(RoundedCornerShape(18.dp))
            .background(MaterialTheme.colorScheme.surface)
            .border(
                width = 1.dp,
                color = if (character.isFeatured) {
                    Color(defaultSuit.primaryColorHex).copy(alpha = 0.5f)
                } else {
                    MaterialTheme.colorScheme.outlineVariant
                },
                shape = RoundedCornerShape(18.dp)
            )
            .clickable(onClick = onClick)
            .testTag("character_card_${character.id}")
    ) {
        MarvelCharacterPortrait(
            name = character.name,
            imageUrl = character.imageUrl,
            costume = defaultSuit,
            modifier = Modifier.fillMaxSize()
        )

        // Bottom Scrim
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to Color(0x440A0C12),
                        0.45f to Color.Transparent,
                        0.72f to Color(0xCC0A0C12),
                        1.0f to Color(0xFA0A0C12)
                    )
                )
        )

        // Top Left Power / Universe Pill
        Row(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(8.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(Color(0xCC0A0C12))
                .padding(horizontal = 7.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.Bolt,
                contentDescription = null,
                tint = CollectorGold,
                modifier = Modifier.size(13.dp)
            )
            Text(
                text = character.baseStats.overallRating.toString(),
                style = MaterialTheme.typography.labelSmall,
                color = Color.White
            )
        }

        // Top Right Favorite Toggle (48dp touch target)
        IconButton(
            onClick = onToggleFavorite,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .size(48.dp)
                .testTag("favorite_button_${character.id}")
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(Color(0x990A0C12)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                    contentDescription = stringResource(R.string.action_favorite),
                    tint = if (isFavorite) MarvelCrimson else Color.White,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        // Bottom Identity & Suit Count
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .padding(11.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(accentDotColor)
                )
                Text(
                    text = if (character.wikiPageTitle != null && !character.isWikiDetailLoaded) {
                        character.universe.uppercase()
                    } else {
                        "${character.costumes.size} SUITS"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = CollectorGold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Icon(
                    imageVector = Icons.Filled.Checkroom,
                    contentDescription = null,
                    tint = CollectorGold,
                    modifier = Modifier.size(12.dp)
                )
            }

            Spacer(modifier = Modifier.height(2.dp))

            Text(
                text = character.name.uppercase(),
                style = MaterialTheme.typography.headlineLarge,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                text = character.realName,
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.72f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun OfficialCostumeVaultCard(
    entry: OfficialCostumeItem,
    onClick: () -> Unit
) {
    val suit = entry.costume
    val hero = entry.character
    val accent = Color(suit.primaryColorHex)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(0.72f)
            .clip(RoundedCornerShape(18.dp))
            .background(MaterialTheme.colorScheme.surface)
            .border(
                width = 1.dp,
                color = accent.copy(alpha = 0.55f),
                shape = RoundedCornerShape(18.dp)
            )
            .clickable(onClick = onClick)
            .testTag("official_suit_card_${suit.id}")
    ) {
        MarvelCharacterPortrait(
            name = "${hero.name} - ${suit.name}",
            imageUrl = suit.imageUrl.ifBlank { hero.imageUrl },
            costume = suit,
            modifier = Modifier.fillMaxSize()
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to Color(0x440A0C12),
                        0.45f to Color.Transparent,
                        0.7f to Color(0xCC0A0C12),
                        1.0f to Color(0xFA0A0C12)
                    )
                )
        )

        // Hero Owner Pill at Top Left
        Box(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(8.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(Color(0xCC0A0C12))
                .border(1.dp, accent.copy(alpha = 0.6f), RoundedCornerShape(8.dp))
                .padding(horizontal = 8.dp, vertical = 3.dp)
        ) {
            Text(
                text = hero.name.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = CollectorGold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        // Bottom Costume Identity & Era
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .padding(11.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = suit.classification.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = CollectorGold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = suit.name,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = Color.White,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = suit.era,
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.72f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun EmptyVaultState(onRandomHeroClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 32.dp, vertical = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = Icons.Filled.Search,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(48.dp)
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = stringResource(R.string.empty_search_title),
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = stringResource(R.string.empty_search_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(18.dp))
        Button(
            onClick = onRandomHeroClick,
            colors = ButtonDefaults.buttonColors(containerColor = MarvelCrimson),
            shape = RoundedCornerShape(14.dp)
        ) {
            Icon(Icons.Filled.Casino, contentDescription = null, tint = CollectorGold)
            Spacer(modifier = Modifier.width(8.dp))
            Text(stringResource(R.string.action_random_hero).uppercase())
        }
    }
}
