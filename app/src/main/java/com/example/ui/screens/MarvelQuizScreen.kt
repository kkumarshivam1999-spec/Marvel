package com.example.ui.screens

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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import com.example.ui.components.MarvelCharacterPortrait
import com.example.ui.theme.ArcReactorCyan
import com.example.ui.theme.CollectorGold
import com.example.ui.theme.HeroBadgeGreen
import com.example.ui.theme.MarvelCrimson
import com.example.ui.theme.VillainBadgeRed

private enum class QuizGameMode { HIGHER_LOWER, TRIVIA }

private data class StatCategory(val label: String, val selector: (MarvelCharacter) -> Int)

private val QUIZ_STATS = listOf(
    StatCategory("INTELLIGENCE") { it.baseStats.intelligence },
    StatCategory("STRENGTH") { it.baseStats.strength },
    StatCategory("SPEED") { it.baseStats.speed },
    StatCategory("DURABILITY") { it.baseStats.durability },
    StatCategory("ENERGY / POWER") { it.baseStats.power },
    StatCategory("COMBAT SKILL") { it.baseStats.combat }
)

private data class HigherLowerRound(
    val left: MarvelCharacter,
    val right: MarvelCharacter,
    val stat: StatCategory
)

private data class TriviaQuestion(
    val target: MarvelCharacter,
    val prompt: String,
    val showPortrait: Boolean,
    val options: List<String>,
    val correctAnswer: String
)

@Composable
fun MarvelQuizScreen(
    allCharacters: List<MarvelCharacter>,
    bestHigherLowerStreak: Int,
    bestTriviaScore: Int,
    onNewHigherLowerStreak: (Int) -> Unit,
    onNewTriviaScore: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var mode by remember { mutableStateOf(QuizGameMode.HIGHER_LOWER) }
    val pool = remember(allCharacters) {
        allCharacters.filter { it.imageUrl.isNotBlank() }.ifEmpty { allCharacters }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 720.dp)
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
                    text = "MARVEL ARCADE QUIZ",
                    style = MaterialTheme.typography.displaySmall,
                    color = Color.White
                )
                Text(
                    text = "Test your Marvel knowledge with Stat Clash & Hero Trivia",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Mode Switcher
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(14.dp))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                QuizModeTab(
                    label = "HIGHER OR LOWER",
                    icon = Icons.Filled.SwapVert,
                    selected = mode == QuizGameMode.HIGHER_LOWER,
                    onClick = { mode = QuizGameMode.HIGHER_LOWER },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("quiz_mode_higher_lower")
                )
                QuizModeTab(
                    label = "GUESS HERO & SUIT",
                    icon = Icons.Filled.Quiz,
                    selected = mode == QuizGameMode.TRIVIA,
                    onClick = { mode = QuizGameMode.TRIVIA },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("quiz_mode_trivia")
                )
            }

            if (pool.size < 4) {
                Text(
                    text = "Loading Marvel characters for quiz…",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else if (mode == QuizGameMode.HIGHER_LOWER) {
                HigherLowerGamePanel(
                    pool = pool,
                    bestStreak = bestHigherLowerStreak,
                    onNewStreak = onNewHigherLowerStreak
                )
            } else {
                TriviaGamePanel(
                    pool = pool,
                    bestScore = bestTriviaScore,
                    onNewScore = onNewTriviaScore
                )
            }
        }
    }
}

@Composable
private fun QuizModeTab(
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
        modifier = modifier.height(46.dp)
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
private fun HigherLowerGamePanel(
    pool: List<MarvelCharacter>,
    bestStreak: Int,
    onNewStreak: (Int) -> Unit
) {
    var streak by remember { mutableIntStateOf(0) }
    var round by remember(pool) { mutableStateOf(generateHigherLowerRound(pool)) }
    var selectedSide by remember { mutableStateOf<Int?>(null) } // 0 = left, 1 = right

    val leftVal = round.stat.selector(round.left)
    val rightVal = round.stat.selector(round.right)
    val isRevealed = selectedSide != null
    val answeredCorrect = when (selectedSide) {
        0 -> leftVal >= rightVal
        1 -> rightVal >= leftVal
        else -> false
    }

    fun pickSide(side: Int) {
        if (isRevealed) return
        selectedSide = side
        val won = if (side == 0) leftVal >= rightVal else rightVal >= leftVal
        if (won) {
            val nextStreak = streak + 1
            streak = nextStreak
            onNewStreak(nextStreak)
        } else {
            streak = 0
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // Scoreboard Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            ScoreBadgeCard(
                label = "CURRENT STREAK",
                value = streak.toString(),
                icon = Icons.Filled.LocalFireDepartment,
                accent = MarvelCrimson,
                modifier = Modifier.weight(1f)
            )
            ScoreBadgeCard(
                label = "BEST STREAK",
                value = maxOf(bestStreak, streak).toString(),
                icon = Icons.Filled.EmojiEvents,
                accent = CollectorGold,
                modifier = Modifier.weight(1f)
            )
        }

        // Question Prompt
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .border(1.dp, CollectorGold.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                    .padding(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "WHO HAS HIGHER",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "${round.stat.label}?",
                    style = MaterialTheme.typography.displaySmall,
                    color = CollectorGold
                )
            }
        }

        // Two Hero Contender Cards
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            HigherLowerCard(
                character = round.left,
                statLabel = round.stat.label,
                statValue = leftVal,
                isRevealed = isRevealed,
                isSelected = selectedSide == 0,
                isWinner = leftVal >= rightVal,
                onClick = { pickSide(0) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("hl_left_card")
            )
            HigherLowerCard(
                character = round.right,
                statLabel = round.stat.label,
                statValue = rightVal,
                isRevealed = isRevealed,
                isSelected = selectedSide == 1,
                isWinner = rightVal >= leftVal,
                onClick = { pickSide(1) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("hl_right_card")
            )
        }

        if (isRevealed) {
            val resultColor = if (answeredCorrect) HeroBadgeGreen else VillainBadgeRed
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = resultColor.copy(alpha = 0.14f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .border(1.dp, resultColor.copy(alpha = 0.6f), RoundedCornerShape(16.dp))
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (answeredCorrect) "CORRECT! STREAK +1" else "WRONG! STREAK RESET",
                            style = MaterialTheme.typography.headlineSmall,
                            color = resultColor
                        )
                        Text(
                            text = "${round.left.name} ($leftVal) vs ${round.right.name} ($rightVal)",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Button(
                        onClick = {
                            selectedSide = null
                            round = generateHigherLowerRound(pool)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MarvelCrimson),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.testTag("hl_next_button")
                    ) {
                        Text("NEXT")
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun HigherLowerCard(
    character: MarvelCharacter,
    statLabel: String,
    statValue: Int,
    isRevealed: Boolean,
    isSelected: Boolean,
    isWinner: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val borderColor = when {
        !isRevealed -> MaterialTheme.colorScheme.outline
        isWinner -> HeroBadgeGreen
        isSelected -> VillainBadgeRed
        else -> MaterialTheme.colorScheme.outlineVariant
    }

    Box(
        modifier = modifier
            .aspectRatio(0.72f)
            .clip(RoundedCornerShape(18.dp))
            .border(if (isRevealed && (isWinner || isSelected)) 2.5.dp else 1.dp, borderColor, RoundedCornerShape(18.dp))
            .clickable(enabled = !isRevealed, onClick = onClick)
    ) {
        MarvelCharacterPortrait(
            name = character.name,
            imageUrl = character.imageUrl,
            costume = character.defaultCostume,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to Color.Transparent,
                        0.5f to Color(0x550A0C12),
                        1.0f to Color(0xFA0A0C12)
                    )
                )
        )

        if (isRevealed) {
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xE60A0C12))
                    .border(1.5.dp, borderColor, RoundedCornerShape(16.dp))
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = statValue.toString(),
                        style = MaterialTheme.typography.displayMedium,
                        color = if (isWinner) HeroBadgeGreen else Color.White
                    )
                    Text(
                        text = statLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = CollectorGold
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            Text(
                text = character.name.uppercase(),
                style = MaterialTheme.typography.headlineMedium,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = if (isRevealed) character.realName else "Tap to choose",
                style = MaterialTheme.typography.bodySmall,
                color = CollectorGold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun TriviaGamePanel(
    pool: List<MarvelCharacter>,
    bestScore: Int,
    onNewScore: (Int) -> Unit
) {
    var score by remember { mutableIntStateOf(0) }
    var question by remember(pool) { mutableStateOf(generateTriviaQuestion(pool)) }
    var chosenOption by remember { mutableStateOf<String?>(null) }

    val isAnswered = chosenOption != null
    val isCorrect = chosenOption == question.correctAnswer

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            ScoreBadgeCard(
                label = "TRIVIA SCORE",
                value = score.toString(),
                icon = Icons.Filled.CheckCircle,
                accent = ArcReactorCyan,
                modifier = Modifier.weight(1f)
            )
            ScoreBadgeCard(
                label = "HIGH SCORE",
                value = maxOf(bestScore, score).toString(),
                icon = Icons.Filled.EmojiEvents,
                accent = CollectorGold,
                modifier = Modifier.weight(1f)
            )
        }

        Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(20.dp))
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (question.showPortrait) {
                    MarvelCharacterPortrait(
                        name = question.target.name,
                        imageUrl = question.target.imageUrl,
                        costume = question.target.defaultCostume,
                        modifier = Modifier
                            .size(180.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .border(1.5.dp, CollectorGold.copy(alpha = 0.7f), RoundedCornerShape(18.dp))
                    )
                }

                Text(
                    text = question.prompt,
                    style = MaterialTheme.typography.headlineSmall,
                    color = Color.White,
                    textAlign = TextAlign.Center
                )
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            question.options.forEachIndexed { idx, option ->
                val bgColor = when {
                    !isAnswered -> MaterialTheme.colorScheme.surface
                    option == question.correctAnswer -> HeroBadgeGreen.copy(alpha = 0.22f)
                    option == chosenOption -> VillainBadgeRed.copy(alpha = 0.22f)
                    else -> MaterialTheme.colorScheme.surface
                }
                val borderColor = when {
                    !isAnswered -> MaterialTheme.colorScheme.outline
                    option == question.correctAnswer -> HeroBadgeGreen
                    option == chosenOption -> VillainBadgeRed
                    else -> MaterialTheme.colorScheme.outlineVariant
                }

                Surface(
                    onClick = {
                        if (!isAnswered) {
                            chosenOption = option
                            if (option == question.correctAnswer) {
                                val nextScore = score + 10
                                score = nextScore
                                onNewScore(nextScore)
                            }
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    color = bgColor,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .border(1.5.dp, borderColor, RoundedCornerShape(14.dp))
                        .testTag("trivia_option_$idx")
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        Text(
                            text = option,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        if (isAnswered) {
            Button(
                onClick = {
                    chosenOption = null
                    question = generateTriviaQuestion(pool)
                },
                colors = ButtonDefaults.buttonColors(containerColor = MarvelCrimson),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("trivia_next_button")
            ) {
                Text(
                    text = if (isCorrect) "SPOT ON! NEXT QUESTION →" else "ANSWER: ${question.correctAnswer.uppercase()} • NEXT →",
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}

@Composable
private fun ScoreBadgeCard(
    label: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = modifier
    ) {
        Row(
            modifier = Modifier
                .border(1.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(24.dp))
            Column {
                Text(text = label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(text = value, style = MaterialTheme.typography.headlineMedium, color = Color.White)
            }
        }
    }
}

private fun generateHigherLowerRound(pool: List<MarvelCharacter>): HigherLowerRound {
    val stat = QUIZ_STATS.random()
    val shuffled = pool.shuffled()
    val left = shuffled.first()
    val right = shuffled.drop(1).firstOrNull { stat.selector(it) != stat.selector(left) } ?: shuffled[1]
    return HigherLowerRound(left = left, right = right, stat = stat)
}

private fun generateTriviaQuestion(pool: List<MarvelCharacter>): TriviaQuestion {
    val featuredPool = pool.filter { it.isFeatured }.ifEmpty { pool }
    val target = featuredPool.random()
    val distractors = pool.filter { it.id != target.id }.shuffled().take(3)
    val questionType = (0..2).random()

    return when (questionType) {
        0 -> {
            // Guess hero by portrait!
            val options = (distractors.map { it.name } + target.name).shuffled()
            TriviaQuestion(
                target = target,
                prompt = "Identify this Marvel character from their archive portrait!",
                showPortrait = true,
                options = options,
                correctAnswer = target.name
            )
        }
        1 -> {
            // Guess hero by iconic costume!
            val suit = target.costumes.random()
            val options = (distractors.map { it.name } + target.name).shuffled()
            TriviaQuestion(
                target = target,
                prompt = "Which Marvel character wears the '${suit.name}' (${suit.classification})?",
                showPortrait = false,
                options = options,
                correctAnswer = target.name
            )
        }
        else -> {
            // Guess real identity!
            val validTargets = pool.filter {
                it.realName.isNotBlank() && !it.realName.equals(it.name, ignoreCase = true)
            }.ifEmpty { listOf(target) }
            val chosen = validTargets.random()
            val wrongReal = pool.filter { it.id != chosen.id && it.realName.isNotBlank() }
                .shuffled()
                .map { it.realName }
                .distinct()
                .take(3)
            val options = (wrongReal + chosen.realName).shuffled()
            TriviaQuestion(
                target = chosen,
                prompt = "What is the true secret identity of ${chosen.name}?",
                showPortrait = true,
                options = options,
                correctAnswer = chosen.realName
            )
        }
    }
}
