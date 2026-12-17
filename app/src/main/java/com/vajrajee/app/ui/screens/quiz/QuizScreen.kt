package com.vajrajee.app.ui.screens.quiz

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.vajrajee.app.domain.model.Subject
import com.vajrajee.app.ui.components.FilterChipPill
import com.vajrajee.app.ui.components.StatusPill
import com.vajrajee.app.ui.components.SubjectBadge
import com.vajrajee.app.ui.components.VajraCard
import com.vajrajee.app.ui.components.accentColor
import com.vajrajee.app.ui.theme.AlertCrimson
import com.vajrajee.app.ui.theme.ElevatedSlate
import com.vajrajee.app.ui.theme.MutedText
import com.vajrajee.app.ui.theme.ObsidianCard
import com.vajrajee.app.ui.theme.PhysicsCyan
import com.vajrajee.app.ui.theme.PrimaryText
import com.vajrajee.app.ui.theme.SubtleBorder
import com.vajrajee.app.ui.theme.SuccessGreen
import com.vajrajee.app.ui.theme.VoidBlack

@Composable
fun QuizScreen(
    initialMistakesOnly: Boolean,
    onBack: () -> Unit,
    viewModel: QuizViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val session = state.session

    LaunchedEffect(initialMistakesOnly) {
        if (initialMistakesOnly) {
            viewModel.toggleMistakeFilter(true)
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(VoidBlack),
        contentAlignment = Alignment.TopCenter
    ) {
        val isWideTablet = maxWidth >= 700.dp

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 880.dp),
            contentPadding = PaddingValues(if (isWideTablet) 24.dp else 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = onBack) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Back",
                                tint = PrimaryText
                            )
                        }
                        Column {
                            Text(
                                text = "JEE Formula & Concept Drill",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Score: ${session.totalScore} (+4 / -1) • ${session.correctCount}/${session.attemptedCount} correct",
                                style = MaterialTheme.typography.labelSmall,
                                color = PhysicsCyan
                            )
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Timer,
                            contentDescription = null,
                            tint = MutedText
                        )
                        Text(
                            text = " ${session.questionElapsedSeconds}s",
                            fontFamily = FontFamily.Monospace,
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }

            // Filters (All vs Review Mistakes + PCM)
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChipPill(
                            label = "All Questions",
                            selected = !session.filterMistakesOnly,
                            onClick = { viewModel.toggleMistakeFilter(false) }
                        )
                    }
                    item {
                        FilterChipPill(
                            label = "Review Mistakes (${state.mistakeCount})",
                            selected = session.filterMistakesOnly,
                            accentColor = AlertCrimson,
                            onClick = { viewModel.toggleMistakeFilter(true) }
                        )
                    }
                    items(Subject.entries) { subj ->
                        FilterChipPill(
                            label = subj.shortName,
                            selected = session.filterSubject == subj,
                            accentColor = subj.accentColor(),
                            onClick = {
                                viewModel.setSubjectFilter(
                                    if (session.filterSubject == subj) null else subj
                                )
                            }
                        )
                    }
                }
            }

            // Question Card
            val question = state.currentQuestion
            if (question == null) {
                item {
                    VajraCard {
                        Text(
                            text = if (session.filterMistakesOnly) {
                                "Zero mistakes logged! Keep your accuracy sharp."
                            } else {
                                "No questions match this filter."
                            },
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                }
            } else {
                item {
                    VajraCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            SubjectBadge(question.subject)
                            StatusPill(
                                text = "Q${session.currentIndex + 1}/${state.questions.size} • ${question.topic}",
                                color = MutedText
                            )
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = question.questionText,
                            style = MaterialTheme.typography.titleLarge,
                            color = PrimaryText
                        )
                    }
                }

                val options = listOf(question.optionA, question.optionB, question.optionC, question.optionD)
                val labels = listOf("A", "B", "C", "D")

                if (isWideTablet) {
                    // 2x2 Option Grid on Tablet
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            listOf(0 to 1, 2 to 3).forEach { (leftIdx, rightIdx) ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    OptionTile(
                                        label = labels[leftIdx],
                                        text = options[leftIdx],
                                        isSelected = session.selectedOptionIndex == leftIdx,
                                        isCorrectOption = leftIdx == question.correctOptionIndex,
                                        isSubmitted = session.isSubmitted,
                                        onClick = { viewModel.selectOption(leftIdx) },
                                        modifier = Modifier.weight(1f)
                                    )
                                    OptionTile(
                                        label = labels[rightIdx],
                                        text = options[rightIdx],
                                        isSelected = session.selectedOptionIndex == rightIdx,
                                        isCorrectOption = rightIdx == question.correctOptionIndex,
                                        isSubmitted = session.isSubmitted,
                                        onClick = { viewModel.selectOption(rightIdx) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }
                } else {
                    items(options.indices.toList()) { idx ->
                        OptionTile(
                            label = labels[idx],
                            text = options[idx],
                            isSelected = session.selectedOptionIndex == idx,
                            isCorrectOption = idx == question.correctOptionIndex,
                            isSubmitted = session.isSubmitted,
                            onClick = { viewModel.selectOption(idx) },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                // Explanation Card after submission
                if (session.isSubmitted) {
                    item {
                        val isRight = session.selectedOptionIndex == question.correctOptionIndex
                        VajraCard(
                            borderColor = if (isRight) SuccessGreen else AlertCrimson,
                            containerColor = ElevatedSlate
                        ) {
                            Text(
                                text = if (isRight) "Correct (+4)" else "Incorrect (-1) • Saved to Mistake Log",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (isRight) SuccessGreen else AlertCrimson
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = question.explanation,
                                style = MaterialTheme.typography.bodyLarge,
                                color = PrimaryText
                            )
                        }
                    }
                }

                // Submit / Next Button
                item {
                    Button(
                        onClick = {
                            if (session.isSubmitted) viewModel.nextQuestion() else viewModel.submitAnswer()
                        },
                        enabled = session.selectedOptionIndex != null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = PhysicsCyan,
                            contentColor = VoidBlack
                        )
                    ) {
                        Text(
                            text = if (session.isSubmitted) "Next Question" else "Lock Answer",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun OptionTile(
    label: String,
    text: String,
    isSelected: Boolean,
    isCorrectOption: Boolean,
    isSubmitted: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val border = when {
        !isSubmitted && isSelected -> PhysicsCyan
        isSubmitted && isCorrectOption -> SuccessGreen
        isSubmitted && isSelected && !isCorrectOption -> AlertCrimson
        else -> SubtleBorder
    }
    val bg = when {
        isSubmitted && isCorrectOption -> SuccessGreen.copy(alpha = 0.14f)
        isSubmitted && isSelected && !isCorrectOption -> AlertCrimson.copy(alpha = 0.14f)
        isSelected -> PhysicsCyan.copy(alpha = 0.12f)
        else -> ObsidianCard
    }

    Surface(
        modifier = modifier.clickable(enabled = !isSubmitted, onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = bg,
        border = BorderStroke(1.dp, border)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                color = border
            )
            Text(
                text = text,
                style = MaterialTheme.typography.bodyLarge,
                color = PrimaryText
            )
        }
    }
}
