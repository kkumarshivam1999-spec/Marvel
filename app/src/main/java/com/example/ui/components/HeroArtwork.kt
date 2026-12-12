package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import com.example.data.model.CharacterAlignment
import com.example.data.model.MarvelCostume
import com.example.ui.theme.AntiHeroBadgeAmber
import com.example.ui.theme.ArcReactorCyan
import com.example.ui.theme.HeroBadgeGreen
import com.example.ui.theme.VillainBadgeRed

@Composable
fun MarvelCharacterPortrait(
    name: String,
    imageUrl: String,
    costume: MarvelCostume,
    modifier: Modifier = Modifier,
    contentDescription: String = "$name in ${costume.name}"
) {
    val primaryColor = Color(costume.primaryColorHex)
    val secondaryColor = Color(costume.secondaryColorHex)
    val accentColor = Color(costume.accentColorHex)

    Box(
        modifier = modifier
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        primaryColor.copy(alpha = 0.55f),
                        Color(0xFF0A0C12),
                        secondaryColor.copy(alpha = 0.35f)
                    )
                )
            )
    ) {
        if (imageUrl.isNotBlank()) {
            SubcomposeAsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(imageUrl)
                    .addHeader("User-Agent", "MarvelCodexAndroid/1.0 (Educational Comic Encyclopedia)")
                    .crossfade(280)
                    .build(),
                contentDescription = contentDescription,
                contentScale = ContentScale.Crop,
                alignment = Alignment.TopCenter,
                colorFilter = if (costume.applySuitColorGrade) {
                    ColorFilter.tint(primaryColor.copy(alpha = 0.22f), BlendMode.SrcAtop)
                } else {
                    null
                },
                loading = {
                    StylizedComicFallback(
                        name = name,
                        primaryColor = primaryColor,
                        secondaryColor = secondaryColor,
                        accentColor = accentColor
                    )
                },
                error = {
                    StylizedComicFallback(
                        name = name,
                        primaryColor = primaryColor,
                        secondaryColor = secondaryColor,
                        accentColor = accentColor
                    )
                },
                modifier = Modifier.fillMaxSize()
            )
        } else {
            StylizedComicFallback(
                name = name,
                primaryColor = primaryColor,
                secondaryColor = secondaryColor,
                accentColor = accentColor
            )
        }

        // Suit-themed rim lighting & comic halftone corner overlay
        if (costume.applySuitColorGrade) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                Color.Transparent,
                                primaryColor.copy(alpha = 0.28f),
                                secondaryColor.copy(alpha = 0.36f)
                            )
                        )
                    )
            )
        }

        // Subtle comic halftone dots in top corner
        Canvas(modifier = Modifier.fillMaxSize()) {
            val spacing = 14.dp.toPx()
            val dotRadius = 1.4.dp.toPx()
            val maxCols = 6
            val maxRows = 5
            for (row in 0 until maxRows) {
                for (col in 0 until maxCols) {
                    val alpha = (0.18f - (row + col) * 0.018f).coerceAtLeast(0.02f)
                    drawCircle(
                        color = accentColor.copy(alpha = alpha),
                        radius = dotRadius,
                        center = Offset(
                            x = size.width - (col + 1) * spacing,
                            y = (row + 1) * spacing
                        )
                    )
                }
            }
        }
    }
}

@Composable
private fun StylizedComicFallback(
    name: String,
    primaryColor: Color,
    secondaryColor: Color,
    accentColor: Color
) {
    val initials = name
        .split(" ", "-")
        .filter { it.isNotBlank() }
        .take(2)
        .joinToString("") { it.first().uppercase() }
        .ifEmpty { "M" }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        primaryColor.copy(alpha = 0.85f),
                        Color(0xFF10141D),
                        secondaryColor.copy(alpha = 0.7f)
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                color = accentColor.copy(alpha = 0.14f),
                radius = size.minDimension * 0.42f,
                center = Offset(size.width * 0.5f, size.height * 0.44f)
            )
            drawLine(
                color = Color.White.copy(alpha = 0.07f),
                start = Offset(0f, size.height * 0.75f),
                end = Offset(size.width, size.height * 0.25f),
                strokeWidth = 28.dp.toPx()
            )
        }
        Text(
            text = initials,
            style = MaterialTheme.typography.displayLarge.copy(fontSize = 54.sp),
            color = Color.White.copy(alpha = 0.9f)
        )
    }
}

@Composable
fun AlignmentPill(
    alignment: CharacterAlignment,
    modifier: Modifier = Modifier
) {
    val badgeColor = when (alignment) {
        CharacterAlignment.HERO -> HeroBadgeGreen
        CharacterAlignment.VILLAIN -> VillainBadgeRed
        CharacterAlignment.ANTI_HERO -> AntiHeroBadgeAmber
        CharacterAlignment.COSMIC -> ArcReactorCyan
    }

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(badgeColor.copy(alpha = 0.18f))
            .border(1.dp, badgeColor.copy(alpha = 0.5f), RoundedCornerShape(50))
            .padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(badgeColor)
        )
        Text(
            text = alignment.label.uppercase(),
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = badgeColor
        )
    }
}
