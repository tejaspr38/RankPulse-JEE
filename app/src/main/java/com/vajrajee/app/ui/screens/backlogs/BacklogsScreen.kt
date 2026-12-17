package com.vajrajee.app.ui.screens.backlogs

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.EventRepeat
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.vajrajee.app.data.local.entity.BacklogItemEntity
import com.vajrajee.app.domain.model.BacklogStatus
import com.vajrajee.app.domain.model.Priority
import com.vajrajee.app.domain.model.Subject
import com.vajrajee.app.domain.model.TaskType
import com.vajrajee.app.ui.components.FilterChipPill
import com.vajrajee.app.ui.components.StatusPill
import com.vajrajee.app.ui.components.SubjectBadge
import com.vajrajee.app.ui.components.VajraCard
import com.vajrajee.app.ui.components.accentColor
import com.vajrajee.app.ui.components.priorityColor
import com.vajrajee.app.ui.theme.ChemistryEmerald
import com.vajrajee.app.ui.theme.ElevatedSlate
import com.vajrajee.app.ui.theme.MathAmber
import com.vajrajee.app.ui.theme.MutedText
import com.vajrajee.app.ui.theme.PhysicsCyan
import com.vajrajee.app.ui.theme.SuccessGreen
import com.vajrajee.app.ui.theme.VoidBlack
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Composable
fun BacklogsScreen(
    onOpenQuiz: () -> Unit,
    viewModel: BacklogsViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var showAddDialog by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = VoidBlack,
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = PhysicsCyan,
                contentColor = VoidBlack
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Add Backlog")
            }
        }
    ) { innerPadding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            val isWideTablet = maxWidth >= 700.dp
            val chunkedItems = if (isWideTablet) state.items.chunked(2) else emptyList()

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(if (isWideTablet) 24.dp else 16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Backlogs & Revision",
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Mastered chapters auto-schedule D+1, D+7, D+21 drills",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                        IconButton(onClick = onOpenQuiz) {
                            Icon(
                                imageVector = Icons.Rounded.Quiz,
                                contentDescription = "Open Formula Quiz",
                                tint = ChemistryEmerald
                            )
                        }
                    }
                }

                // Subject Filter Pills
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item {
                            FilterChipPill(
                                label = "All",
                                selected = state.selectedSubject == null,
                                onClick = { viewModel.setSubjectFilter(null) }
                            )
                        }
                        items(Subject.entries) { subject ->
                            FilterChipPill(
                                label = subject.displayName,
                                selected = state.selectedSubject == subject,
                                accentColor = subject.accentColor(),
                                onClick = { viewModel.setSubjectFilter(subject) }
                            )
                        }
                    }
                }

                // Status Filter Pills
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item {
                            FilterChipPill(
                                label = "Any Status",
                                selected = state.selectedStatus == null,
                                onClick = { viewModel.setStatusFilter(null) }
                            )
                        }
                        items(BacklogStatus.entries) { status ->
                            FilterChipPill(
                                label = status.label,
                                selected = state.selectedStatus == status,
                                accentColor = PhysicsCyan,
                                onClick = { viewModel.setStatusFilter(status) }
                            )
                        }
                    }
                }

                // Revision Due Section (Spaced Repetition)
                if (state.pendingRevisions.isNotEmpty()) {
                    item {
                        VajraCard(borderColor = MathAmber.copy(alpha = 0.45f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.EventRepeat,
                                    contentDescription = null,
                                    tint = MathAmber
                                )
                                Text(
                                    text = "Revision Due (${state.pendingRevisions.size})",
                                    style = MaterialTheme.typography.titleLarge
                                )
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            state.pendingRevisions.take(5).forEach { rev ->
                                val dueDate = LocalDate.ofEpochDay(rev.dueEpochDay)
                                    .format(DateTimeFormatter.ofPattern("dd MMM"))
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 6.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = rev.chapterName,
                                            style = MaterialTheme.typography.bodyLarge,
                                            fontWeight = FontWeight.Medium
                                        )
                                        Text(
                                            text = "${rev.subject.shortName} • Day +${rev.offsetDays} • Due $dueDate",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MathAmber
                                        )
                                    }
                                    OutlinedButton(
                                        onClick = { viewModel.markRevisionDone(rev.id) },
                                        shape = RoundedCornerShape(10.dp),
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                                    ) {
                                        Text("Done", style = MaterialTheme.typography.labelLarge)
                                    }
                                }
                            }
                        }
                    }
                }

                // Backlog Items: 2-column grid on Tablet, 1-column on Phone
                if (isWideTablet) {
                    items(chunkedItems) { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            pair.forEach { item ->
                                BacklogItemCard(
                                    item = item,
                                    viewModel = viewModel,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            if (pair.size == 1) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                } else {
                    items(state.items, key = { it.id }) { item ->
                        BacklogItemCard(
                            item = item,
                            viewModel = viewModel,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                item { Spacer(modifier = Modifier.height(72.dp)) }
            }
        }
    }

    if (showAddDialog) {
        AddBacklogDialog(
            onDismiss = { showAddDialog = false },
            onAdd = { subject, chapter, taskType, priority, days, hours ->
                viewModel.addBacklog(subject, chapter, taskType, priority, days, hours)
                showAddDialog = false
            }
        )
    }
}

@Composable
private fun BacklogItemCard(
    item: BacklogItemEntity,
    viewModel: BacklogsViewModel,
    modifier: Modifier = Modifier
) {
    val targetDateStr = LocalDate.ofEpochDay(item.targetEpochDay)
        .format(DateTimeFormatter.ofPattern("dd MMM"))
    VajraCard(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SubjectBadge(item.subject)
                StatusPill(
                    text = item.priority.label.uppercase(),
                    color = priorityColor(item.priority.name)
                )
            }
            IconButton(
                onClick = { viewModel.deleteBacklog(item.id) },
                modifier = Modifier.size(28.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.DeleteOutline,
                    contentDescription = "Delete",
                    tint = MutedText,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = item.chapterName,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "${item.taskType.label} • Target $targetDateStr • ${item.estimatedHours}h est.",
            style = MaterialTheme.typography.bodyMedium
        )

        Spacer(modifier = Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            BacklogStatus.entries.forEach { statusOption ->
                val selected = item.status == statusOption
                val pillColor = when (statusOption) {
                    BacklogStatus.MASTERED -> SuccessGreen
                    BacklogStatus.IN_PROGRESS -> PhysicsCyan
                    BacklogStatus.PENDING -> MutedText
                }
                FilterChipPill(
                    label = statusOption.label,
                    selected = selected,
                    accentColor = pillColor,
                    onClick = { viewModel.cycleOrSetStatus(item, statusOption) },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun AddBacklogDialog(
    onDismiss: () -> Unit,
    onAdd: (Subject, String, TaskType, Priority, Long, Float) -> Unit
) {
    var selectedSubject by remember { mutableStateOf(Subject.PHYSICS) }
    var chapter by remember { mutableStateOf("") }
    var selectedTaskType by remember { mutableStateOf(TaskType.PYQS) }
    var selectedPriority by remember { mutableStateOf(Priority.HIGH) }
    var hoursText by remember { mutableStateOf("3.0") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ElevatedSlate,
        title = { Text("Add JEE Backlog") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Subject.entries.forEach { s ->
                        FilterChipPill(
                            label = s.shortName,
                            selected = selectedSubject == s,
                            accentColor = s.accentColor(),
                            onClick = { selectedSubject = s },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                OutlinedTextField(
                    value = chapter,
                    onValueChange = { chapter = it },
                    label = { Text("Chapter Name") },
                    singleLine = true
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    TaskType.entries.forEach { t ->
                        FilterChipPill(
                            label = t.label,
                            selected = selectedTaskType == t,
                            accentColor = PhysicsCyan,
                            onClick = { selectedTaskType = t }
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Priority.entries.forEach { p ->
                        FilterChipPill(
                            label = p.label,
                            selected = selectedPriority == p,
                            accentColor = priorityColor(p.name),
                            onClick = { selectedPriority = p },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                OutlinedTextField(
                    value = hoursText,
                    onValueChange = { hoursText = it },
                    label = { Text("Estimated Hours") },
                    singleLine = true
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val hrs = hoursText.toFloatOrNull() ?: 2.0f
                    onAdd(selectedSubject, chapter, selectedTaskType, selectedPriority, 2L, hrs)
                },
                colors = ButtonDefaults.buttonColors(containerColor = PhysicsCyan, contentColor = VoidBlack)
            ) {
                Text("Add")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
