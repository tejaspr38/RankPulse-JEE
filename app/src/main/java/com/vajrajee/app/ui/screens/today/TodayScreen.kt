package com.vajrajee.app.ui.screens.today

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.EditCalendar
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.vajrajee.app.domain.model.Subject
import com.vajrajee.app.domain.model.SubjectHours
import com.vajrajee.app.ui.components.StatusPill
import com.vajrajee.app.ui.components.SubjectBadge
import com.vajrajee.app.ui.components.VajraCard
import com.vajrajee.app.ui.components.accentColor
import com.vajrajee.app.ui.components.priorityColor
import com.vajrajee.app.ui.theme.AlertCrimson
import com.vajrajee.app.ui.theme.ChemistryEmerald
import com.vajrajee.app.ui.theme.ElevatedSlate
import com.vajrajee.app.ui.theme.MathAmber
import com.vajrajee.app.ui.theme.MutedText
import com.vajrajee.app.ui.theme.PhysicsCyan
import com.vajrajee.app.ui.theme.PrimaryText
import com.vajrajee.app.ui.theme.SubtleBorder
import com.vajrajee.app.ui.theme.VoidBlack

@Composable
fun TodayScreen(
    onStartFocusForSubject: (Subject) -> Unit,
    onOpenQuiz: (mistakesOnly: Boolean) -> Unit,
    onOpenBacklogs: () -> Unit,
    viewModel: TodayViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var showEditDatesDialog by remember { mutableStateOf(false) }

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
            // 1. Header + Live JEE Countdown Pills
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = state.greeting,
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Lock in. Every problem compounds.",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                        IconButton(onClick = { showEditDatesDialog = true }) {
                            Icon(
                                imageVector = Icons.Rounded.EditCalendar,
                                contentDescription = "Edit JEE Target Dates",
                                tint = MutedText
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CountdownPill(
                            label = "JEE MAIN",
                            days = state.daysToJeeMain,
                            accent = PhysicsCyan,
                            modifier = Modifier
                                .weight(1f)
                                .clickable { showEditDatesDialog = true }
                        )
                        CountdownPill(
                            label = "JEE ADV",
                            days = state.daysToJeeAdvanced,
                            accent = MathAmber,
                            modifier = Modifier
                                .weight(1f)
                                .clickable { showEditDatesDialog = true }
                        )
                    }
                }
            }

            if (isWideTablet) {
                // 2-Column Tablet Dashboard
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            TodayStudyRingCard(
                                state = state,
                                onStartFocusForSubject = onStartFocusForSubject
                            )
                            FormulaQuizQuickCard(
                                mistakeCount = state.mistakeCount,
                                onOpenQuiz = onOpenQuiz,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            DailyQuoteCard(state = state, context = context)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Due Backlogs",
                                    style = MaterialTheme.typography.titleLarge
                                )
                                Text(
                                    text = "View All",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = PhysicsCyan,
                                    modifier = Modifier.clickable { onOpenBacklogs() }
                                )
                            }
                            state.dueBacklogs.take(4).forEach { backlog ->
                                DueBacklogCard(
                                    backlog = backlog,
                                    onClick = onOpenBacklogs,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                }
            } else {
                // Phone Single-Column Layout
                item { DailyQuoteCard(state = state, context = context) }
                item {
                    TodayStudyRingCard(
                        state = state,
                        onStartFocusForSubject = onStartFocusForSubject
                    )
                }
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Quick Actions & Due Backlogs",
                            style = MaterialTheme.typography.titleLarge
                        )
                        Text(
                            text = "View All",
                            style = MaterialTheme.typography.labelLarge,
                            color = PhysicsCyan,
                            modifier = Modifier.clickable { onOpenBacklogs() }
                        )
                    }
                }
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        item {
                            FormulaQuizQuickCard(
                                mistakeCount = state.mistakeCount,
                                onOpenQuiz = onOpenQuiz,
                                modifier = Modifier.width(220.dp)
                            )
                        }
                        items(state.dueBacklogs, key = { it.id }) { backlog ->
                            DueBacklogCard(
                                backlog = backlog,
                                onClick = onOpenBacklogs,
                                modifier = Modifier.width(230.dp)
                            )
                        }
                    }
                }
            }
        }
    }

    if (showEditDatesDialog) {
        EditTargetDatesDialog(
            currentMainDays = state.daysToJeeMain,
            currentAdvDays = state.daysToJeeAdvanced,
            currentGoalHours = state.dailyGoalHours,
            onDismiss = { showEditDatesDialog = false },
            onSave = { mainDays, advDays, goalHrs ->
                viewModel.updateTargetDates(mainDays, advDays)
                viewModel.updateDailyGoal(goalHrs)
                showEditDatesDialog = false
            }
        )
    }
}

@Composable
private fun DailyQuoteCard(state: TodayUiState, context: Context) {
    state.dailyQuote?.let { quote ->
        VajraCard(borderColor = SubtleBorder) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                StatusPill(text = "DAILY PROTOCOL • 7:00 AM", color = MathAmber)
                Row {
                    IconButton(
                        onClick = {
                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            clipboard.setPrimaryClip(
                                ClipData.newPlainText("Vajra Quote", "\"${quote.text}\" — ${quote.author}")
                            )
                            Toast.makeText(context, "Quote copied", Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ContentCopy,
                            contentDescription = "Copy quote",
                            tint = MutedText,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    IconButton(
                        onClick = {
                            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, "\"${quote.text}\" — ${quote.author}\n#VajraJEE")
                            }
                            context.startActivity(Intent.createChooser(sendIntent, "Share Discipline Quote"))
                        },
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Share,
                            contentDescription = "Share quote",
                            tint = MutedText,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "\"${quote.text}\"",
                style = MaterialTheme.typography.titleLarge,
                color = PrimaryText
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "— ${quote.author}",
                style = MaterialTheme.typography.labelSmall,
                color = MutedText
            )
        }
    }
}

@Composable
private fun TodayStudyRingCard(
    state: TodayUiState,
    onStartFocusForSubject: (Subject) -> Unit
) {
    VajraCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            StudyGoalRing(
                subjectHours = state.todaySubjectHours,
                goalHours = state.dailyGoalHours,
                modifier = Modifier.size(134.dp)
            )

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Today's Focus",
                    style = MaterialTheme.typography.titleLarge
                )
                SubjectMiniStat("Physics", state.todaySubjectHours.physicsHours, PhysicsCyan)
                SubjectMiniStat("Chemistry", state.todaySubjectHours.chemistryHours, ChemistryEmerald)
                SubjectMiniStat("Math", state.todaySubjectHours.mathHours, MathAmber)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = { onStartFocusForSubject(state.lastSubject) },
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = state.lastSubject.accentColor(),
                contentColor = VoidBlack
            )
        ) {
            Icon(
                imageVector = Icons.Rounded.PlayArrow,
                contentDescription = null,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "Resume ${state.lastSubject.displayName}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun FormulaQuizQuickCard(
    mistakeCount: Int,
    onOpenQuiz: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    VajraCard(
        modifier = modifier,
        borderColor = ChemistryEmerald.copy(alpha = 0.45f),
        onClick = { onOpenQuiz(false) }
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Quiz,
                contentDescription = null,
                tint = ChemistryEmerald
            )
            Text(
                text = "5-Min Formula Drill",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "15 curated JEE PCM questions • +4 / -1 marking",
            style = MaterialTheme.typography.bodyMedium
        )
        Spacer(modifier = Modifier.height(10.dp))
        StatusPill(
            text = if (mistakeCount > 0) "$mistakeCount Mistakes to Review" else "Start Drill",
            color = if (mistakeCount > 0) AlertCrimson else ChemistryEmerald
        )
    }
}

@Composable
private fun DueBacklogCard(
    backlog: com.vajrajee.app.data.local.entity.BacklogItemEntity,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    VajraCard(
        modifier = modifier,
        onClick = onClick
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            SubjectBadge(backlog.subject)
            StatusPill(
                text = backlog.priority.label.uppercase(),
                color = priorityColor(backlog.priority.name)
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = backlog.chapterName,
            style = MaterialTheme.typography.titleMedium,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "${backlog.taskType.label} • ${backlog.estimatedHours}h est.",
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

@Composable
private fun CountdownPill(
    label: String,
    days: Long,
    accent: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    VajraCard(
        modifier = modifier,
        cornerRadius = 14.dp,
        borderColor = accent.copy(alpha = 0.35f)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = accent
                )
                Text(
                    text = "${days}d left",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }
            Icon(
                imageVector = Icons.Rounded.Bolt,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun StudyGoalRing(
    subjectHours: SubjectHours,
    goalHours: Float,
    modifier: Modifier = Modifier
) {
    val safeGoal = goalHours.coerceAtLeast(1f)
    val total = subjectHours.totalHours
    val phySweep = ((subjectHours.physicsHours / safeGoal) * 360f).coerceIn(0f, 360f)
    val chemSweep = ((subjectHours.chemistryHours / safeGoal) * 360f).coerceIn(0f, 360f - phySweep)
    val mathSweep = ((subjectHours.mathHours / safeGoal) * 360f).coerceIn(0f, 360f - phySweep - chemSweep)

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize().padding(6.dp)) {
            val stroke = Stroke(width = 14.dp.toPx(), cap = StrokeCap.Round)
            drawArc(
                color = ElevatedSlate,
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                style = stroke
            )
            var currentStart = -90f
            if (phySweep > 0f) {
                drawArc(
                    color = PhysicsCyan,
                    startAngle = currentStart,
                    sweepAngle = phySweep,
                    useCenter = false,
                    style = stroke
                )
                currentStart += phySweep
            }
            if (chemSweep > 0f) {
                drawArc(
                    color = ChemistryEmerald,
                    startAngle = currentStart,
                    sweepAngle = chemSweep,
                    useCenter = false,
                    style = stroke
                )
                currentStart += chemSweep
            }
            if (mathSweep > 0f) {
                drawArc(
                    color = MathAmber,
                    startAngle = currentStart,
                    sweepAngle = mathSweep,
                    useCenter = false,
                    style = stroke
                )
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = String.format("%.1fh", total),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "of ${safeGoal.toInt()}h",
                style = MaterialTheme.typography.labelSmall,
                color = MutedText
            )
        }
    }
}

@Composable
private fun SubjectMiniStat(
    name: String,
    hours: Float,
    color: androidx.compose.ui.graphics.Color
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
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(color)
            )
            Text(text = name, style = MaterialTheme.typography.bodyMedium, color = PrimaryText)
        }
        Text(
            text = String.format("%.1fh", hours),
            style = MaterialTheme.typography.labelLarge,
            color = color
        )
    }
}

@Composable
private fun EditTargetDatesDialog(
    currentMainDays: Long,
    currentAdvDays: Long,
    currentGoalHours: Float,
    onDismiss: () -> Unit,
    onSave: (Long, Long, Float) -> Unit
) {
    var mainDaysText by remember { mutableStateOf(currentMainDays.toString()) }
    var advDaysText by remember { mutableStateOf(currentAdvDays.toString()) }
    var goalText by remember { mutableStateOf(currentGoalHours.toInt().toString()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ElevatedSlate,
        title = { Text("JEE Targets & Daily Goal") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = mainDaysText,
                    onValueChange = { mainDaysText = it.filter(Char::isDigit) },
                    label = { Text("Days until JEE Main") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = advDaysText,
                    onValueChange = { advDaysText = it.filter(Char::isDigit) },
                    label = { Text("Days until JEE Advanced") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = goalText,
                    onValueChange = { goalText = it.filter(Char::isDigit) },
                    label = { Text("Daily Study Goal (hours)") },
                    singleLine = true
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val m = mainDaysText.toLongOrNull() ?: currentMainDays
                    val a = advDaysText.toLongOrNull() ?: currentAdvDays
                    val g = goalText.toFloatOrNull() ?: currentGoalHours
                    onSave(m, a, g)
                }
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
