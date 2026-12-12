package com.example.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.SportsMma
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.AbilityStats
import com.example.data.model.StatModifiers
import com.example.ui.theme.CollectorGold
import com.example.ui.theme.HeroBadgeGreen
import com.example.ui.theme.StatCombatColor
import com.example.ui.theme.StatDurabilityColor
import com.example.ui.theme.StatIntelligenceColor
import com.example.ui.theme.StatPowerColor
import com.example.ui.theme.StatSpeedColor
import com.example.ui.theme.StatStrengthColor
import com.example.ui.theme.VillainBadgeRed
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun AbilityStatsSection(
    effectiveStats: AbilityStats,
    modifiers: StatModifiers,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp
    ) {
        Column(
            modifier = Modifier
                .border(
                    1.dp,
                    MaterialTheme.colorScheme.outlineVariant,
                    RoundedCornerShape(20.dp)
                )
                .padding(16.dp)
        ) {
            // Top Overall Rating Banner
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "COMBAT POWER INDEX",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = if (modifiers.hasChanges) {
                            "Suit Modifiers Active"
                        } else {
                            "Baseline Power Grid"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = if (modifiers.hasChanges) CollectorGold else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .background(accentColor.copy(alpha = 0.16f))
                        .border(1.dp, accentColor.copy(alpha = 0.6f), RoundedCornerShape(14.dp))
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Bolt,
                        contentDescription = null,
                        tint = CollectorGold,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = effectiveStats.overallRating.toString(),
                        style = MaterialTheme.typography.headlineLarge,
                        color = Color.White
                    )
                    Text(
                        text = "/100",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Animated Hexagonal Radar Chart
            PowerRadarChart(
                stats = effectiveStats,
                accentColor = accentColor,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp)
            )

            Spacer(modifier = Modifier.height(18.dp))

            // 6 Animated Stat Bars
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                StatProgressRow(
                    label = "INTELLIGENCE",
                    value = effectiveStats.intelligence,
                    delta = modifiers.intelligence,
                    color = StatIntelligenceColor,
                    icon = Icons.Filled.Psychology
                )
                StatProgressRow(
                    label = "STRENGTH",
                    value = effectiveStats.strength,
                    delta = modifiers.strength,
                    color = StatStrengthColor,
                    icon = Icons.Filled.FitnessCenter
                )
                StatProgressRow(
                    label = "SPEED",
                    value = effectiveStats.speed,
                    delta = modifiers.speed,
                    color = StatSpeedColor,
                    icon = Icons.Filled.Speed
                )
                StatProgressRow(
                    label = "DURABILITY",
                    value = effectiveStats.durability,
                    delta = modifiers.durability,
                    color = StatDurabilityColor,
                    icon = Icons.Filled.Shield
                )
                StatProgressRow(
                    label = "ENERGY / POWER",
                    value = effectiveStats.power,
                    delta = modifiers.power,
                    color = StatPowerColor,
                    icon = Icons.Filled.AutoAwesome
                )
                StatProgressRow(
                    label = "COMBAT SKILL",
                    value = effectiveStats.combat,
                    delta = modifiers.combat,
                    color = StatCombatColor,
                    icon = Icons.Filled.SportsMma
                )
            }
        }
    }
}

@Composable
private fun PowerRadarChart(
    stats: AbilityStats,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    val animSpec = spring<Float>(
        dampingRatio = Spring.DampingRatioMediumBouncy,
        stiffness = Spring.StiffnessLow
    )
    val intel by animateFloatAsState(stats.intelligence / 100f, animSpec, label = "radar_int")
    val str by animateFloatAsState(stats.strength / 100f, animSpec, label = "radar_str")
    val spd by animateFloatAsState(stats.speed / 100f, animSpec, label = "radar_spd")
    val dur by animateFloatAsState(stats.durability / 100f, animSpec, label = "radar_dur")
    val pwr by animateFloatAsState(stats.power / 100f, animSpec, label = "radar_pwr")
    val cmb by animateFloatAsState(stats.combat / 100f, animSpec, label = "radar_cmb")

    val values = listOf(intel, str, spd, dur, pwr, cmb)
    val labels = listOf("INT", "STR", "SPD", "DUR", "PWR", "CMB")
    val outlineColor = MaterialTheme.colorScheme.outline

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.size(180.dp)) {
            val center = Offset(size.width / 2f, size.height / 2f)
            val maxRadius = size.minDimension * 0.44f
            val angleStep = (2.0 * PI) / 6.0

            // Concentric guide hexagons (25%, 50%, 75%, 100%)
            for (step in 1..4) {
                val r = maxRadius * (step / 4f)
                val gridPath = Path()
                for (i in 0 until 6) {
                    val angle = angleStep * i - PI / 2.0
                    val x = center.x + (r * cos(angle)).toFloat()
                    val y = center.y + (r * sin(angle)).toFloat()
                    if (i == 0) gridPath.moveTo(x, y) else gridPath.lineTo(x, y)
                }
                gridPath.close()
                drawPath(
                    path = gridPath,
                    color = outlineColor.copy(alpha = 0.55f),
                    style = Stroke(width = 1.dp.toPx())
                )
            }

            // Axis spokes
            for (i in 0 until 6) {
                val angle = angleStep * i - PI / 2.0
                val end = Offset(
                    x = center.x + (maxRadius * cos(angle)).toFloat(),
                    y = center.y + (maxRadius * sin(angle)).toFloat()
                )
                drawLine(
                    color = outlineColor.copy(alpha = 0.45f),
                    start = center,
                    end = end,
                    strokeWidth = 1.dp.toPx()
                )
            }

            // Stat Polygon
            val statPath = Path()
            val vertices = mutableListOf<Offset>()
            for (i in 0 until 6) {
                val angle = angleStep * i - PI / 2.0
                val r = maxRadius * values[i].coerceIn(0.08f, 1f)
                val pt = Offset(
                    x = center.x + (r * cos(angle)).toFloat(),
                    y = center.y + (r * sin(angle)).toFloat()
                )
                vertices.add(pt)
                if (i == 0) statPath.moveTo(pt.x, pt.y) else statPath.lineTo(pt.x, pt.y)
            }
            statPath.close()

            drawPath(
                path = statPath,
                color = accentColor.copy(alpha = 0.28f)
            )
            drawPath(
                path = statPath,
                color = accentColor,
                style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round)
            )

            // Glowing vertex dots
            vertices.forEach { pt ->
                drawCircle(
                    color = CollectorGold,
                    radius = 4.dp.toPx(),
                    center = pt
                )
            }
        }

        // Axis labels positioned cleanly around the radar
        RadarAxisTag(labels[0], Alignment.TopCenter)
        RadarAxisTag(labels[1], Alignment.TopEnd, Modifier.padding(top = 42.dp, end = 34.dp))
        RadarAxisTag(labels[2], Alignment.BottomEnd, Modifier.padding(bottom = 42.dp, end = 34.dp))
        RadarAxisTag(labels[3], Alignment.BottomCenter)
        RadarAxisTag(labels[4], Alignment.BottomStart, Modifier.padding(bottom = 42.dp, start = 34.dp))
        RadarAxisTag(labels[5], Alignment.TopStart, Modifier.padding(top = 42.dp, start = 34.dp))
    }
}

@Composable
private fun androidx.compose.foundation.layout.BoxScope.RadarAxisTag(
    text: String,
    alignment: Alignment,
    modifier: Modifier = Modifier
) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = modifier.align(alignment)
    )
}

@Composable
private fun StatProgressRow(
    label: String,
    value: Int,
    delta: Int,
    color: Color,
    icon: ImageVector
) {
    val animatedFraction by animateFloatAsState(
        targetValue = (value / 100f).coerceIn(0f, 1f),
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "stat_bar_$label"
    )

    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = color,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (delta != 0) {
                    val deltaColor = if (delta > 0) HeroBadgeGreen else VillainBadgeRed
                    val sign = if (delta > 0) "+" else ""
                    Text(
                        text = "$sign$delta SUIT",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = deltaColor,
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(deltaColor.copy(alpha = 0.16f))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
                Text(
                    text = value.toString(),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = color
                )
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(50))
                .background(MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(animatedFraction)
                    .height(8.dp)
                    .clip(RoundedCornerShape(50))
                    .background(color)
            )
        }
    }
}
