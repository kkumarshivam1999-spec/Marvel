package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Checkroom
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.HistoryEdu
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material.icons.outlined.Circle
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.catalog.CharacterLoreExtras
import com.example.data.model.MarvelCharacter
import com.example.data.model.MarvelCostume
import com.example.ui.components.AbilityStatsSection
import com.example.ui.components.AlignmentPill
import com.example.ui.components.CostumeArmoryGridDialog
import com.example.ui.components.FullScreenPortraitGallery
import com.example.ui.components.MarvelCharacterPortrait
import com.example.ui.theme.CollectorGold
import com.example.ui.theme.HeroBadgeGreen
import com.example.ui.theme.MarvelCrimson
import com.example.util.CollectorCardSharer
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CharacterDetailScreen(
    character: MarvelCharacter,
    activeCostume: MarvelCostume,
    isFavorite: Boolean,
    isHydratingDossier: Boolean = false,
    isLoadingCostumes: Boolean = false,
    isLoadingMoreCostumes: Boolean = false,
    readComicIds: Set<String> = emptySet(),
    onToggleReadComic: (String) -> Unit = {},
    onLoadMoreCostumes: () -> Unit = {},
    onBack: () -> Unit,
    onSelectCostume: (String) -> Unit,
    onRandomCostume: () -> Unit,
    onRandomCharacter: () -> Unit,
    onToggleFavorite: () -> Unit
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var showHdGallery by remember { mutableStateOf(false) }
    var showAllCostumesGrid by remember { mutableStateOf(false) }

    val effectiveStats = character.baseStats.withModifiers(activeCostume.statModifiers)
    val animatedSuitAccent by animateColorAsState(
        targetValue = Color(activeCostume.primaryColorHex),
        animationSpec = tween(320),
        label = "suit_accent"
    )
    val multiverseVariants = remember(character.id) { CharacterLoreExtras.getMultiverseVariants(character) }
    val mustReadComics = remember(character.id) { CharacterLoreExtras.getMustReadComics(character) }
    val scrollState = rememberScrollState()

    val triggerShareCard: () -> Unit = {
        scope.launch {
            CollectorCardSharer.shareCollectorCard(context, character, activeCostume)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 760.dp)
                .fillMaxSize()
                .verticalScroll(scrollState)
                .navigationBarsPadding()
                .padding(bottom = 32.dp)
        ) {
            // Cinematic Full-Bleed Portrait & Costume Header (Tap to open HD Zoom Gallery!)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(430.dp)
                    .clickable { showHdGallery = true }
            ) {
                Crossfade(
                    targetState = activeCostume,
                    animationSpec = tween(300),
                    label = "costume_portrait_crossfade"
                ) { suit ->
                    MarvelCharacterPortrait(
                        name = character.name,
                        imageUrl = suit.imageUrl.ifBlank { character.imageUrl },
                        costume = suit,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                // Atmospheric Scrim
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                0.0f to Color(0xAA0A0C12),
                                0.25f to Color.Transparent,
                                0.58f to Color(0x660A0C12),
                                1.0f to MaterialTheme.colorScheme.background
                            )
                        )
                )

                // Top Action Controls
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    DetailCircleIconButton(
                        icon = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.action_back),
                        onClick = onBack,
                        testTag = "detail_back_button"
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        DetailCircleIconButton(
                            icon = Icons.Filled.Casino,
                            contentDescription = "Random hero",
                            tint = CollectorGold,
                            onClick = onRandomCharacter,
                            testTag = "detail_random_hero_button"
                        )
                        DetailCircleIconButton(
                            icon = Icons.Filled.ZoomIn,
                            contentDescription = "Open HD zoomable gallery",
                            tint = Color.White,
                            onClick = { showHdGallery = true },
                            testTag = "detail_hd_zoom_button"
                        )
                        DetailCircleIconButton(
                            icon = Icons.Filled.Share,
                            contentDescription = "Share collector card",
                            tint = Color.White,
                            onClick = triggerShareCard,
                            testTag = "detail_share_button"
                        )
                        DetailCircleIconButton(
                            icon = if (isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = stringResource(R.string.action_favorite),
                            tint = if (isFavorite) MarvelCrimson else Color.White,
                            onClick = onToggleFavorite,
                            testTag = "detail_favorite_button"
                        )
                    }
                }

                // Bottom Identity Overlay
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AlignmentPill(alignment = character.alignment)
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(animatedSuitAccent.copy(alpha = 0.25f))
                                .border(1.dp, animatedSuitAccent.copy(alpha = 0.7f), RoundedCornerShape(50))
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = activeCostume.classification.uppercase(),
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = character.name.uppercase(),
                        style = MaterialTheme.typography.displayLarge,
                        color = Color.White
                    )

                    Text(
                        text = "${character.realName} • ${character.title}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.82f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            if (isHydratingDossier) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surface)
                        .border(1.dp, CollectorGold.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        strokeWidth = 2.dp,
                        color = CollectorGold
                    )
                    Text(
                        text = "Loading full Marvel Database biography, Power Grid & costume gallery…",
                        style = MaterialTheme.typography.bodySmall,
                        color = CollectorGold
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
            }

            // COSTUME ARMORY SECTION
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                SectionHeader(
                    icon = Icons.Filled.Checkroom,
                    title = "${stringResource(R.string.section_costume_armory)} (${character.costumes.size})"
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(
                        onClick = { showAllCostumesGrid = true },
                        shape = RoundedCornerShape(50),
                        color = MarvelCrimson.copy(alpha = 0.2f),
                        modifier = Modifier
                            .border(1.dp, MarvelCrimson.copy(alpha = 0.65f), RoundedCornerShape(50))
                            .testTag("open_all_suits_grid_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.GridView,
                                contentDescription = "View all costumes in grid",
                                tint = Color.White,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "ALL SUITS",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White
                            )
                        }
                    }

                    if (character.costumes.size > 1) {
                        Surface(
                            onClick = onRandomCostume,
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier
                                .border(1.dp, CollectorGold.copy(alpha = 0.5f), RoundedCornerShape(50))
                                .testTag("random_suit_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Shuffle,
                                    contentDescription = null,
                                    tint = CollectorGold,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = stringResource(R.string.action_random_suit).uppercase(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CollectorGold
                                )
                            }
                        }
                    }
                }
            }

            if (isLoadingCostumes && !isHydratingDossier) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(MaterialTheme.colorScheme.surface)
                        .border(1.dp, CollectorGold.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(15.dp),
                        strokeWidth = 2.dp,
                        color = CollectorGold
                    )
                    Text(
                        text = "Loading all Marvel Database costumes & real suit pictures for ${character.name}…",
                        style = MaterialTheme.typography.bodySmall,
                        color = CollectorGold
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Horizontal Costume Carousel
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.testTag("costume_carousel")
            ) {
                items(character.costumes, key = { it.id }) { costume ->
                    CostumeSelectorCard(
                        characterName = character.name,
                        costume = costume,
                        isSelected = costume.id == activeCostume.id,
                        onClick = { onSelectCostume(costume.id) }
                    )
                }

                if (character.costumesContinueToken != null) {
                    item(key = "load_more_costumes_tile") {
                        Surface(
                            onClick = onLoadMoreCostumes,
                            enabled = !isLoadingMoreCostumes,
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                            modifier = Modifier
                                .width(154.dp)
                                .height(206.dp)
                                .border(1.dp, CollectorGold.copy(alpha = 0.6f), RoundedCornerShape(16.dp))
                                .testTag("carousel_load_more_costumes")
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.Center,
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                if (isLoadingMoreCostumes) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(26.dp),
                                        strokeWidth = 2.5.dp,
                                        color = CollectorGold
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Filled.Download,
                                        contentDescription = "Load more costumes",
                                        tint = CollectorGold,
                                        modifier = Modifier.size(30.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = if (isLoadingMoreCostumes) "LOADING SUITS…" else "LOAD MORE SUITS",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = CollectorGold
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "More in Marvel Archive",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Active Costume Spec Sheet Card
            ActiveCostumeLoreCard(
                costume = activeCostume,
                accentColor = animatedSuitAccent,
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            Spacer(modifier = Modifier.height(22.dp))

            // ABILITY POWER GRID SECTION
            SectionHeader(
                icon = Icons.Filled.AutoAwesome,
                title = stringResource(R.string.section_ability_stats),
                modifier = Modifier.padding(horizontal = 16.dp)
            )
            Spacer(modifier = Modifier.height(10.dp))

            AbilityStatsSection(
                effectiveStats = effectiveStats,
                modifiers = activeCostume.statModifiers,
                accentColor = animatedSuitAccent,
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            Spacer(modifier = Modifier.height(22.dp))

            // CLASSIFIED BIOGRAPHY SECTION
            SectionHeader(
                icon = Icons.Filled.HistoryEdu,
                title = stringResource(R.string.section_biography),
                modifier = Modifier.padding(horizontal = 16.dp)
            )
            Spacer(modifier = Modifier.height(10.dp))

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface
            ) {
                Column(
                    modifier = Modifier
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(20.dp))
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .width(3.dp)
                                .height(38.dp)
                                .clip(RoundedCornerShape(50))
                                .background(MarvelCrimson)
                        )
                        Text(
                            text = "\"${character.quote}\"",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontStyle = FontStyle.Italic,
                                fontWeight = FontWeight.Medium
                            ),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    Text(
                        text = character.biographySummary,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "ORIGIN FILE",
                            style = MaterialTheme.typography.labelMedium,
                            color = CollectorGold
                        )
                        Text(
                            text = character.originStory,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            // FEATURE #5A: MULTIVERSE VARIANTS COMPARISON
            SectionHeader(
                icon = Icons.Filled.Public,
                title = "MULTIVERSE VARIANTS (${multiverseVariants.size})",
                modifier = Modifier.padding(horizontal = 16.dp)
            )
            Spacer(modifier = Modifier.height(10.dp))

            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.testTag("multiverse_variants_row")
            ) {
                items(multiverseVariants, key = { "${it.universeCode}_${it.variantName}" }) { variant ->
                    val vColor = Color(variant.accentColorHex)
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        modifier = Modifier
                            .width(230.dp)
                            .border(1.dp, vColor.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(vColor.copy(alpha = 0.22f))
                                        .padding(horizontal = 8.dp, vertical = 3.dp)
                                ) {
                                    Text(
                                        text = variant.universeCode.uppercase(),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = vColor
                                    )
                                }
                                Text(
                                    text = variant.roleLabel.uppercase(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CollectorGold
                                )
                            }
                            Text(
                                text = variant.variantName,
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = variant.differenceNote,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 3,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            // FEATURE #5B: MUST-READ COMIC STORYLINES GUIDE (WITH CHECKLIST)
            SectionHeader(
                icon = Icons.Filled.MenuBook,
                title = "MUST-READ COMICS GUIDE",
                modifier = Modifier.padding(horizontal = 16.dp)
            )
            Spacer(modifier = Modifier.height(10.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                mustReadComics.forEach { comic ->
                    val isRead = comic.id in readComicIds
                    Surface(
                        onClick = { onToggleReadComic(comic.id) },
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(
                                1.dp,
                                if (isRead) HeroBadgeGreen.copy(alpha = 0.65f) else MaterialTheme.colorScheme.outlineVariant,
                                RoundedCornerShape(16.dp)
                            )
                            .testTag("comic_story_${comic.id}")
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(
                                imageVector = if (isRead) Icons.Filled.CheckCircle else Icons.Outlined.Circle,
                                contentDescription = if (isRead) "Marked as read" else "Mark comic as read",
                                tint = if (isRead) HeroBadgeGreen else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier
                                    .padding(top = 2.dp)
                                    .size(22.dp)
                            )
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = comic.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = Color.White,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(MarvelCrimson.copy(alpha = 0.2f))
                                            .padding(horizontal = 7.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = comic.tag,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = CollectorGold
                                        )
                                    }
                                }
                                Text(
                                    text = "${comic.issues} • ${comic.year}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CollectorGold
                                )
                                Text(
                                    text = comic.summary,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            // SIGNATURE POWERS
            SectionHeader(
                icon = Icons.Filled.AutoAwesome,
                title = stringResource(R.string.section_powers),
                modifier = Modifier.padding(horizontal = 16.dp)
            )
            Spacer(modifier = Modifier.height(10.dp))

            FlowRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                character.signaturePowers.forEach { power ->
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.surface)
                            .border(1.dp, animatedSuitAccent.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = power,
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            // SUBJECT PROFILE DOSSIER
            SectionHeader(
                icon = Icons.Filled.Person,
                title = stringResource(R.string.section_dossier_profile),
                modifier = Modifier.padding(horizontal = 16.dp)
            )
            Spacer(modifier = Modifier.height(10.dp))

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface
            ) {
                Column(
                    modifier = Modifier
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(20.dp))
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    DossierFactRow("Real Name", character.realName)
                    DossierFactRow("First Appearance", character.firstAppearance)
                    DossierFactRow("Place of Birth", character.placeOfBirth)
                    DossierFactRow("Species / Race", character.race)
                    DossierFactRow("Height / Weight", "${character.height} • ${character.weight}")
                    DossierFactRow("Alter Egos", character.alterEgos)
                    if (character.aliases.isNotEmpty()) {
                        DossierFactRow("Known Aliases", character.aliases.joinToString(", "))
                    }
                    DossierFactRow("Occupation", character.occupation)
                    DossierFactRow("Base of Operations", character.baseOfOperations)
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            // AFFILIATIONS & CONNECTIONS
            SectionHeader(
                icon = Icons.Filled.Groups,
                title = stringResource(R.string.section_affiliations),
                modifier = Modifier.padding(horizontal = 16.dp)
            )
            Spacer(modifier = Modifier.height(10.dp))

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface
            ) {
                Column(
                    modifier = Modifier
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(20.dp))
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    DossierFactRow("Team Affiliations", character.groupAffiliation)
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    DossierFactRow("Key Relatives & Ties", character.relatives)
                }
            }
        }
    }

    if (showAllCostumesGrid) {
        CostumeArmoryGridDialog(
            character = character,
            activeCostumeId = activeCostume.id,
            isLoadingCostumes = isLoadingCostumes,
            isLoadingMoreCostumes = isLoadingMoreCostumes,
            onSelectCostume = onSelectCostume,
            onInspectCostumeHd = { suitId ->
                onSelectCostume(suitId)
                showAllCostumesGrid = false
                showHdGallery = true
            },
            onLoadMoreCostumes = onLoadMoreCostumes,
            onDismiss = { showAllCostumesGrid = false }
        )
    }

    if (showHdGallery) {
        FullScreenPortraitGallery(
            character = character,
            activeCostume = activeCostume,
            onSelectCostume = onSelectCostume,
            onShareCard = triggerShareCard,
            onDismiss = { showHdGallery = false }
        )
    }
}

@Composable
private fun DetailCircleIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    testTag: String,
    tint: Color = Color.White
) {
    IconButton(
        onClick = onClick,
        modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(Color(0xCC131722))
            .border(1.dp, Color.White.copy(alpha = 0.18f), CircleShape)
            .testTag(testTag)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(22.dp)
        )
    }
}

@Composable
private fun SectionHeader(
    icon: ImageVector,
    title: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MarvelCrimson,
            modifier = Modifier.size(20.dp)
        )
        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onBackground
        )
    }
}

@Composable
private fun CostumeSelectorCard(
    characterName: String,
    costume: MarvelCostume,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val primaryColor = Color(costume.primaryColorHex)
    val secondaryColor = Color(costume.secondaryColorHex)
    val accentColor = Color(costume.accentColorHex)

    Surface(
        modifier = Modifier
            .width(154.dp)
            .clip(RoundedCornerShape(16.dp))
            .border(
                width = if (isSelected) 2.dp else 1.dp,
                color = if (isSelected) CollectorGold else MaterialTheme.colorScheme.outlineVariant,
                shape = RoundedCornerShape(16.dp)
            )
            .clickable(onClick = onClick)
            .testTag("costume_card_${costume.id}"),
        shape = RoundedCornerShape(16.dp),
        color = if (isSelected) MaterialTheme.colorScheme.surfaceVariant else MaterialTheme.colorScheme.surface
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(132.dp)
            ) {
                MarvelCharacterPortrait(
                    name = characterName,
                    imageUrl = costume.imageUrl,
                    costume = costume,
                    modifier = Modifier.fillMaxSize()
                )

                Row(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(6.dp)
                        .clip(RoundedCornerShape(50))
                        .background(Color(0xCC0A0C12))
                        .padding(horizontal = 6.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    SuitSwatchDot(primaryColor)
                    SuitSwatchDot(secondaryColor)
                    SuitSwatchDot(accentColor)
                }

                if (isSelected) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(6.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(CollectorGold)
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "EQUIPPED",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFF1A1200)
                        )
                    }
                }
            }

            Column(
                modifier = Modifier.padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = costume.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = if (isSelected) CollectorGold else MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    minLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = costume.era,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun SuitSwatchDot(color: Color) {
    Box(
        modifier = Modifier
            .size(10.dp)
            .clip(CircleShape)
            .background(color)
            .border(0.7.dp, Color.White.copy(alpha = 0.5f), CircleShape)
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ActiveCostumeLoreCard(
    costume: MarvelCostume,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .border(1.dp, accentColor.copy(alpha = 0.55f), RoundedCornerShape(18.dp))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "EQUIPPED COSTUME",
                        style = MaterialTheme.typography.labelSmall,
                        color = CollectorGold
                    )
                    Text(
                        text = costume.name,
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${costume.era} • ${costume.classification}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    SuitSwatchDot(Color(costume.primaryColorHex))
                    SuitSwatchDot(Color(costume.secondaryColorHex))
                    SuitSwatchDot(Color(costume.accentColorHex))
                }
            }

            Text(
                text = costume.description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                costume.specialFeatures.forEach { feature ->
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(accentColor.copy(alpha = 0.16f))
                            .border(1.dp, accentColor.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Text(
                            text = feature,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DossierFactRow(label: String, value: String) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = label.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            color = CollectorGold
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
