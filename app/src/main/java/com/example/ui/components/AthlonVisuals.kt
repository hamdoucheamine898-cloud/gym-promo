package com.example.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.model.MuscleGroup
import com.example.data.model.SportType
import com.example.data.model.TrackPoint
import com.example.ui.theme.AlpineTeal
import com.example.ui.theme.BlazeOrange
import com.example.ui.theme.CobaltPulse
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.util.AthlonFormatters

@Composable
fun SportBadgeIcon(
    sportType: SportType,
    size: Dp = 40.dp,
    modifier: Modifier = Modifier
) {
    val accent = AthlonFormatters.sportColor(sportType)
    val isArabic = com.example.ui.i18n.LocalAthlonStrings.current.isArabic
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(12.dp))
            .background(accent.copy(alpha = 0.14f)),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = sportType.icon,
            contentDescription = sportType.label(isArabic),
            tint = accent,
            modifier = Modifier.size(size * 0.54f)
        )
    }
}

@Composable
fun TabularStatItem(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    valueColor: Color = MaterialTheme.colorScheme.onSurface
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.copy(
                fontFamily = JetBrainsMonoFamily,
                fontWeight = FontWeight.Bold
            ),
            color = valueColor,
            maxLines = 1
        )
    }
}

@Composable
fun WeeklyProgressRing(
    progress: Float,
    label: String,
    valueText: String,
    size: Dp = 84.dp,
    modifier: Modifier = Modifier
) {
    val animatedSweep by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f) * 360f,
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "goal_ring"
    )
    val trackColor = MaterialTheme.colorScheme.surfaceVariant
    val primaryColor = MaterialTheme.colorScheme.primary
    val secondaryColor = MaterialTheme.colorScheme.secondary

    Box(modifier = modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokeWidth = 8.dp.toPx()
            val inset = strokeWidth / 2f
            val arcSize = Size(this.size.width - strokeWidth, this.size.height - strokeWidth)
            drawArc(
                color = trackColor,
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )
            if (animatedSweep > 0f) {
                drawArc(
                    brush = Brush.sweepGradient(listOf(primaryColor, secondaryColor, primaryColor)),
                    startAngle = -90f,
                    sweepAngle = animatedSweep,
                    useCenter = false,
                    topLeft = Offset(inset, inset),
                    size = arcSize,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                )
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = valueText,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontFamily = JetBrainsMonoFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}

@Composable
fun RouteMapCanvas(
    points: List<TrackPoint>,
    accentColor: Color = BlazeOrange,
    modifier: Modifier = Modifier
) {
    val gridColor = MaterialTheme.colorScheme.outlineVariant
    val surfaceBg = MaterialTheme.colorScheme.surfaceContainerHigh

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(surfaceBg)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Subtle topographic grid backdrop
            val stepX = w / 6f
            val stepY = h / 4f
            for (i in 1 until 6) {
                drawLine(
                    color = gridColor.copy(alpha = 0.55f),
                    start = Offset(stepX * i, 0f),
                    end = Offset(stepX * i, h),
                    strokeWidth = 1.dp.toPx()
                )
            }
            for (j in 1 until 4) {
                drawLine(
                    color = gridColor.copy(alpha = 0.55f),
                    start = Offset(0f, stepY * j),
                    end = Offset(w, stepY * j),
                    strokeWidth = 1.dp.toPx()
                )
            }

            if (points.size >= 2) {
                val minLat = points.minOf { it.lat }
                val maxLat = points.maxOf { it.lat }
                val minLon = points.minOf { it.lon }
                val maxLon = points.maxOf { it.lon }
                val latSpan = (maxLat - minLat).coerceAtLeast(0.0002)
                val lonSpan = (maxLon - minLon).coerceAtLeast(0.0002)
                val pad = 20.dp.toPx()
                val usableW = (w - pad * 2).coerceAtLeast(10f)
                val usableH = (h - pad * 2).coerceAtLeast(10f)

                val mapped = points.map { p ->
                    val x = pad + ((p.lon - minLon) / lonSpan).toFloat() * usableW
                    val y = pad + (1f - ((p.lat - minLat) / latSpan).toFloat()) * usableH
                    Offset(x, y)
                }

                val path = Path().apply {
                    moveTo(mapped.first().x, mapped.first().y)
                    for (i in 1 until mapped.size) {
                        lineTo(mapped[i].x, mapped[i].y)
                    }
                }

                // Glow underlay
                drawPath(
                    path = path,
                    color = accentColor.copy(alpha = 0.22f),
                    style = Stroke(
                        width = 8.dp.toPx(),
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round
                    )
                )
                // Crisp route polyline
                drawPath(
                    path = path,
                    color = accentColor,
                    style = Stroke(
                        width = 3.2.dp.toPx(),
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round
                    )
                )
                // Start marker
                drawCircle(
                    color = AlpineTeal,
                    radius = 5.dp.toPx(),
                    center = mapped.first()
                )
                // End marker
                drawCircle(
                    color = Color.White,
                    radius = 6.dp.toPx(),
                    center = mapped.last()
                )
                drawCircle(
                    color = accentColor,
                    radius = 3.5.dp.toPx(),
                    center = mapped.last()
                )
            }
        }
    }
}

@Composable
fun MuscleVolumeBreakdownBar(
    volumeByMuscle: Map<MuscleGroup, Double>,
    isArabic: Boolean,
    modifier: Modifier = Modifier
) {
    val total = volumeByMuscle.values.sum().coerceAtLeast(1.0)
    val sorted = volumeByMuscle.entries.sortedByDescending { it.value }.take(4)
    val palette = listOf(BlazeOrange, CobaltPulse, AlpineTeal, Color(0xFF8B5CF6))

    Column(modifier = modifier.fillMaxWidth()) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp)
                .clip(RoundedCornerShape(5.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant)
        ) {
            var xOffset = 0f
            sorted.forEachIndexed { idx, entry ->
                val width = (entry.value / total).toFloat() * size.width
                if (width > 1f) {
                    drawRoundRect(
                        color = palette[idx % palette.size],
                        topLeft = Offset(xOffset, 0f),
                        size = Size((width - 2.dp.toPx()).coerceAtLeast(2f), size.height),
                        cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                    )
                    xOffset += width
                }
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            sorted.forEachIndexed { idx, entry ->
                val pct = ((entry.value / total) * 100).toInt()
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(palette[idx % palette.size])
                    )
                    Text(
                        text = "${entry.key.label(isArabic)} $pct%",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
fun SectionHeaderRow(
    title: String,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground
        )
        if (actionLabel != null && onActionClick != null) {
            androidx.compose.material3.TextButton(
                onClick = onActionClick,
                modifier = Modifier.padding(0.dp)
            ) {
                Text(
                    text = actionLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}
