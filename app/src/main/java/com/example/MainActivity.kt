package com.example

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.components.RandomHeroModal
import com.example.ui.screens.CharacterDetailScreen
import com.example.ui.screens.DreamTeamScreen
import com.example.ui.screens.MarvelQuizScreen
import com.example.ui.screens.VaultScreen
import com.example.ui.screens.VersusBattleScreen
import com.example.ui.theme.CollectorGold
import com.example.ui.theme.MarvelCodexTheme
import com.example.ui.theme.MarvelCrimson
import com.example.ui.viewmodel.CodexTab
import com.example.ui.viewmodel.MarvelCodexViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )
        setContent {
            MarvelCodexTheme(darkTheme = true) {
                MarvelCodexApp()
            }
        }
    }
}

@Composable
fun MarvelCodexApp(
    viewModel: MarvelCodexViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    AnimatedContent(
        targetState = uiState.selectedCharacter,
        transitionSpec = { fadeIn() togetherWith fadeOut() },
        label = "detail_vs_tabs_transition"
    ) { selectedHero ->
        if (selectedHero != null) {
            val activeSuit = uiState.activeCostume ?: selectedHero.defaultCostume
            CharacterDetailScreen(
                character = selectedHero,
                activeCostume = activeSuit,
                isFavorite = selectedHero.id in uiState.favoriteIds,
                isHydratingDossier = uiState.isHydratingDossier,
                isLoadingCostumes = uiState.isLoadingCostumes,
                isLoadingMoreCostumes = uiState.isLoadingMoreCostumes,
                readComicIds = uiState.readComicIds,
                onToggleReadComic = viewModel::toggleReadComic,
                onLoadMoreCostumes = viewModel::loadMoreCostumesForCurrentCharacter,
                onBack = viewModel::closeCharacter,
                onSelectCostume = viewModel::selectCostume,
                onRandomCostume = viewModel::selectRandomCostumeForCurrentCharacter,
                onRandomCharacter = viewModel::jumpToRandomCharacterDirectly,
                onToggleFavorite = { viewModel.onToggleFavorite(selectedHero.id) }
            )
        } else {
            Scaffold(
                modifier = Modifier.fillMaxSize(),
                containerColor = MaterialTheme.colorScheme.background,
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                bottomBar = {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 4.dp,
                        windowInsets = WindowInsets.navigationBars
                    ) {
                        CodexTab.entries.forEach { tab ->
                            val selected = uiState.activeTab == tab
                            val icon = when (tab) {
                                CodexTab.VAULT -> if (selected) Icons.Filled.AutoStories else Icons.Outlined.AutoStories
                                CodexTab.VERSUS -> if (selected) Icons.Filled.Bolt else Icons.Outlined.Bolt
                                CodexTab.SQUAD -> if (selected) Icons.Filled.Groups else Icons.Outlined.Groups
                                CodexTab.QUIZ -> if (selected) Icons.Filled.Quiz else Icons.Outlined.Quiz
                            }
                            NavigationBarItem(
                                selected = selected,
                                onClick = { viewModel.onSelectTab(tab) },
                                icon = { Icon(imageVector = icon, contentDescription = tab.label) },
                                label = {
                                    Text(
                                        text = tab.label.uppercase(),
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = CollectorGold,
                                    selectedTextColor = CollectorGold,
                                    indicatorColor = MarvelCrimson.copy(alpha = 0.25f),
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}")
                            )
                        }
                    }
                }
            ) { innerPadding ->
                when (uiState.activeTab) {
                    CodexTab.VAULT -> {
                        VaultScreen(
                            uiState = uiState,
                            onSearchQueryChange = viewModel::onSearchQueryChange,
                            onSelectBrowseMode = viewModel::onSelectBrowseMode,
                            onSelectTeam = viewModel::onSelectTeam,
                            onSelectSort = viewModel::onSelectSort,
                            onSelectSuitCategory = viewModel::onSelectSuitCategory,
                            onToggleFavorite = viewModel::onToggleFavorite,
                            onCharacterClick = { viewModel.openCharacter(it) },
                            onOfficialCostumeClick = { character, costumeId ->
                                viewModel.openCharacter(character, costumeId)
                            },
                            onRandomHeroClick = { viewModel.triggerRandomHeroSpotlight(fromFull20k = false) },
                            onLoadMoreOfficialRoster = { viewModel.loadMoreOfficialRoster() },
                            modifier = Modifier.padding(innerPadding)
                        )
                    }

                    CodexTab.VERSUS -> {
                        val fighterA = uiState.versusFighterA
                        val costumeA = uiState.versusCostumeA
                        val fighterB = uiState.versusFighterB
                        val costumeB = uiState.versusCostumeB
                        if (fighterA != null && costumeA != null && fighterB != null && costumeB != null) {
                            VersusBattleScreen(
                                allCharacters = uiState.allCharacters,
                                fighterA = fighterA,
                                costumeA = costumeA,
                                fighterB = fighterB,
                                costumeB = costumeB,
                                tournamentsWon = uiState.tournamentsWon,
                                onSelectFighterA = viewModel::selectVersusFighterA,
                                onSelectCostumeA = viewModel::selectVersusCostumeA,
                                onSelectFighterB = viewModel::selectVersusFighterB,
                                onSelectCostumeB = viewModel::selectVersusCostumeB,
                                onSwapFighters = viewModel::swapVersusFighters,
                                onRandomMatchup = viewModel::randomizeVersusMatchup,
                                onTournamentCompleted = viewModel::recordTournamentCompleted,
                                onInspectCharacter = { viewModel.openCharacter(it) },
                                modifier = Modifier.padding(innerPadding)
                            )
                        }
                    }

                    CodexTab.SQUAD -> {
                        DreamTeamScreen(
                            allCharacters = uiState.allCharacters,
                            squadMembers = uiState.squadMembers,
                            squadName = uiState.squadName,
                            tierAssignments = uiState.tierAssignments,
                            onUpdateSquadName = viewModel::updateSquadName,
                            onAssignSlot = viewModel::assignSquadSlot,
                            onRemoveFromSquad = viewModel::removeFromSquad,
                            onAutoBuildRandomSquad = viewModel::autoBuildRandomSquad,
                            onClearSquad = viewModel::clearSquad,
                            onAssignToTier = viewModel::assignCharacterToTier,
                            onRemoveFromTier = viewModel::removeCharacterFromTier,
                            onAutoRankTierList = viewModel::autoRankTierList,
                            onClearTierList = viewModel::clearTierList,
                            onInspectCharacter = { viewModel.openCharacter(it) },
                            modifier = Modifier.padding(innerPadding)
                        )
                    }

                    CodexTab.QUIZ -> {
                        MarvelQuizScreen(
                            allCharacters = uiState.allCharacters,
                            bestHigherLowerStreak = uiState.bestHigherLowerStreak,
                            bestTriviaScore = uiState.bestTriviaScore,
                            onNewHigherLowerStreak = viewModel::recordHigherLowerStreak,
                            onNewTriviaScore = viewModel::recordTriviaScore,
                            modifier = Modifier.padding(innerPadding)
                        )
                    }
                }
            }
        }
    }

    uiState.randomSpotlight?.let { spotlight ->
        RandomHeroModal(
            spotlight = spotlight,
            onRollAgain = { viewModel.triggerRandomHeroSpotlight(fromFull20k = false) },
            onOpenDossier = viewModel::openRandomSpotlightDossier,
            onDismiss = viewModel::dismissRandomSpotlight
        )
    }
}
