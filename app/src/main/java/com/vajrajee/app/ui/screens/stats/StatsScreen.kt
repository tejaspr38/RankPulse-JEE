package com.vajrajee.app.ui.screens.stats

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.vajrajee.app.domain.model.DailySubjectBar
import com.vajrajee.app.domain.model.StatsRange
import com.vajrajee.app.domain.model.SubjectHours
import com.vajrajee.app.ui.components.FilterChipPill
import com.vajrajee.app.ui.components.StatusPill
import com.vajrajee.app.ui.components.VajraCard
import com.vajrajee.app.ui.theme.ChemistryEmerald
import com.vajrajee.app.ui.theme.ElevatedSlate
import com.vajrajee.app.ui.theme.MathAmber
import com.vajrajee.app.ui.theme.MutedText
import com.vajrajee.app.ui.theme.PhysicsCyan
import com.vajrajee.app.ui.theme.PrimaryText
import com.vajrajee.app.ui.theme.VoidBlack

@Composable
fun StatsScreen(
    viewModel: StatsViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(VoidBlack)
    ) {
        val isWideTablet = maxWidth >= 700.dp

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(if (isWideTablet) 24.dp else 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Analytics & Consistency",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "PCM balance, 7-day volume, and 90-day streak",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                    StatusPill(
                        text = "${state.currentStreakDays}d Streak",
                        color = MathAmber
                    )
                }
            }

            // Range Toggle: Today / This Week / All Time
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    StatsRange.entries.forEach { range ->
                        FilterChipPill(
                            label = range.label,
                            selected = state.selectedRange == range,
                            accentColor = PhysicsCyan,
                            onClick = { viewModel.setRange(range) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            if (isWideTablet) {
                // Side-by-side Donut Chart + 7-Day Stacked Bar Chart on Tablet
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        PcmDonutCard(state = state, modifier = Modifier.weight(1f))
                        WeeklyVolumeCard(state = state, modifier = Modifier.weight(1f))
                    }
                }
            } else {
                item { PcmDonutCard(state = state, modifier = Modifier.fillMaxWidth()) }
                item { WeeklyVolumeCard(state = state, modifier = Modifier.fillMaxWidth()) }
            }

            // 90-Day GitHub-style Activity Heatmap (Full Width)
            item {
                VajraCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "90-Day Consistency Heatmap",
                            style = MaterialTheme.typography.titleLarge
                        )
                        Text(
                            text = "Less → More",
                            style = MaterialTheme.typography.labelSmall,
                            color = MutedText
                        )
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    NinetyDayHeatmap(
                        hoursByDay = state.heatmapHoursByDay,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(if (isWideTablet) 140.dp else 112.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun PcmDonutCard(state: StatsUiState, modifier: Modifier = Modifier) {
    VajraCard(modifier = modifier) {
        Text(
            text = "PCM Distribution (${state.selectedRange.label})",
            style = MaterialTheme.typography.titleLarge
        )
        Spacer(modifier = Modifier.height(16.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            PcmDonutChart(
                subjectHours = state.subjectHours,
                modifier = Modifier.size(148.dp)
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                val total = state.subjectHours.totalHours.coerceAtLeast(0.01f)
                DonutLegendRow("Physics", state.subjectHours.physicsHours, total, PhysicsCyan)
                DonutLegendRow("Chemistry", state.subjectHours.chemistryHours, total, ChemistryEmerald)
                DonutLegendRow("Mathematics", state.subjectHours.mathHours, total, MathAmber)
            }
        }
    }
}

@Composable
private fun WeeklyVolumeCard(state: StatsUiState, modifier: Modifier = Modifier) {
    VajraCard(modifier = modifier) {
        Text(
            text = "7-Day Study Volume",
            style = MaterialTheme.typography.titleLarge
        )
        Spacer(modifier = Modifier.height(14.dp))
        WeeklyStackedBarChart(
            bars = state.weeklyBars,
            modifier = Modifier
                .fillMaxWidth()
                .height(165.dp)
        )
    }
}

@Composable
private fun PcmDonutChart(
    subjectHours: SubjectHours,
    modifier: Modifier = Modifier
) {
    val total = subjectHours.totalHours
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize().padding(8.dp)) {
            val stroke = Stroke(width = 18.dp.toPx(), cap = StrokeCap.Butt)
            if (total <= 0f) {
                drawArc(
                    color = ElevatedSlate,
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = false,
                    style = stroke
                )
            } else {
                val phySweep = (subjectHours.physicsHours / total) * 360f
                val chemSweep = (subjectHours.chemistryHours / total) * 360f
                val mathSweep = (subjectHours.mathHours / total) * 360f

                var start = -90f
                if (phySweep > 0f) {
                    drawArc(PhysicsCyan, start, phySweep, false, style = stroke)
                    start += phySweep
                }
                if (chemSweep > 0f) {
                    drawArc(ChemistryEmerald, start, chemSweep, false, style = stroke)
                    start += chemSweep
                }
                if (mathSweep > 0f) {
                    drawArc(MathAmber, start, mathSweep, false, style = stroke)
                }
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = String.format("%.1fh", total),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "TOTAL",
                style = MaterialTheme.typography.labelSmall,
                color = MutedText
            )
        }
    }
}

@Composable
private fun DonutLegendRow(
    label: String,
    hours: Float,
    total: Float,
    color: Color
) {
    val pct = ((hours / total) * 100f).toInt().coerceIn(0, 100)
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
                    .size(9.dp)
                    .clip(CircleShape)
                    .background(color)
            )
            Text(text = label, style = MaterialTheme.typography.bodyMedium, color = PrimaryText)
        }
        Text(
            text = String.format("%.1fh (%d%%)", hours, pct),
            style = MaterialTheme.typography.labelLarge,
            color = color
        )
    }
}

@Composable
private fun WeeklyStackedBarChart(
    bars: List<DailySubjectBar>,
    modifier: Modifier = Modifier
) {
    val maxHours = (bars.maxOfOrNull { it.totalHours } ?: 1f).coerceAtLeast(4f)

    Column(modifier = modifier) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            val count = bars.size.coerceAtLeast(1)
            val slotWidth = size.width / count
            val barWidth = slotWidth * 0.48f

            bars.forEachIndexed { index, bar ->
                val x = index * slotWidth + (slotWidth - barWidth) / 2f
                val bgHeight = size.height
                drawRoundRect(
                    color = ElevatedSlate,
                    topLeft = Offset(x, 0f),
                    size = Size(barWidth, bgHeight),
                    cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                )

                var currentBottom = size.height
                val segments = listOf(
                    bar.physicsHours to PhysicsCyan,
                    bar.chemistryHours to ChemistryEmerald,
                    bar.mathHours to MathAmber
                )
                segments.forEach { (hrs, color) ->
                    if (hrs > 0f) {
                        val segH = (hrs / maxHours) * size.height
                        drawRect(
                            color = color,
                            topLeft = Offset(x, currentBottom - segH),
                            size = Size(barWidth, segH)
                        )
                        currentBottom -= segH
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            bars.forEach { bar ->
                Text(
                    text = bar.dayLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = MutedText
                )
            }
        }
    }
}

@Composable
private fun NinetyDayHeatmap(
    hoursByDay: Map<Long, Float>,
    modifier: Modifier = Modifier
) {
    val sortedValues = hoursByDay.entries.sortedBy { it.key }.map { it.value }
    Canvas(modifier = modifier) {
        val cols = 15 // 15 weeks/columns x 6 rows = 90 days
        val rows = 6
        val spacing = 4.dp.toPx()
        val cellWidth = (size.width - spacing * (cols - 1)) / cols
        val cellHeight = (size.height - spacing * (rows - 1)) / rows
        val cellSize = minOf(cellWidth, cellHeight)

        for (i in 0 until minOf(sortedValues.size, cols * rows)) {
            val col = i / rows
            val row = i % rows
            val hrs = sortedValues[i]
            val color = when {
                hrs <= 0.1f -> ElevatedSlate
                hrs < 2.5f -> ChemistryEmerald.copy(alpha = 0.30f)
                hrs < 5.0f -> ChemistryEmerald.copy(alpha = 0.60f)
                else -> ChemistryEmerald
            }
            drawRoundRect(
                color = color,
                topLeft = Offset(col * (cellSize + spacing), row * (cellSize + spacing)),
                size = Size(cellSize, cellSize),
                cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx())
            )
        }
    }
}
