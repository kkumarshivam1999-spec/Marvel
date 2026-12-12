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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.components.RandomHeroModal
import com.example.ui.screens.CharacterDetailScreen
import com.example.ui.screens.VaultScreen
import com.example.ui.theme.MarvelCodexTheme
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
        label = "screen_transition"
    ) { selectedHero ->
        if (selectedHero != null) {
            val activeSuit = uiState.activeCostume ?: selectedHero.defaultCostume
            CharacterDetailScreen(
                character = selectedHero,
                activeCostume = activeSuit,
                isFavorite = selectedHero.id in uiState.favoriteIds,
                isHydratingDossier = uiState.isHydratingDossier,
                onBack = viewModel::closeCharacter,
                onSelectCostume = viewModel::selectCostume,
                onRandomCostume = viewModel::selectRandomCostumeForCurrentCharacter,
                onRandomCharacter = viewModel::jumpToRandomCharacterDirectly,
                onToggleFavorite = { viewModel.onToggleFavorite(selectedHero.id) }
            )
        } else {
            VaultScreen(
                uiState = uiState,
                onSearchQueryChange = viewModel::onSearchQueryChange,
                onSelectBrowseMode = viewModel::onSelectBrowseMode,
                onSelectWikiScope = viewModel::onSelectWikiScope,
                onSelectLetter = viewModel::onSelectLetter,
                onLoadMoreWiki = viewModel::loadMoreWikiDirectory,
                onSelectTeam = viewModel::onSelectTeam,
                onSelectSort = viewModel::onSelectSort,
                onToggleFavorite = viewModel::onToggleFavorite,
                onCharacterClick = { viewModel.openCharacter(it) },
                onRandomHeroClick = { viewModel.triggerRandomHeroSpotlight(fromFull20k = true) }
            )
        }
    }

    uiState.randomSpotlight?.let { spotlight ->
        RandomHeroModal(
            spotlight = spotlight,
            onRollAgain = { viewModel.triggerRandomHeroSpotlight(fromFull20k = true) },
            onOpenDossier = viewModel::openRandomSpotlightDossier,
            onDismiss = viewModel::dismissRandomSpotlight
        )
    }
}
