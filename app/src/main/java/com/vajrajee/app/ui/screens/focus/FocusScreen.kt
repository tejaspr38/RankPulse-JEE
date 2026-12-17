package com.vajrajee.app.ui.screens.focus

import android.content.Intent
import android.net.Uri
import android.provider.Settings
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.vajrajee.app.domain.model.Subject
import com.vajrajee.app.domain.model.TimerMode
import com.vajrajee.app.service.BlockerPermissionHelper
import com.vajrajee.app.service.FocusTimerState
import com.vajrajee.app.ui.components.FilterChipPill
import com.vajrajee.app.ui.components.StatusPill
import com.vajrajee.app.ui.components.VajraCard
import com.vajrajee.app.ui.components.accentColor
import com.vajrajee.app.ui.theme.AlertCrimson
import com.vajrajee.app.ui.theme.ElevatedSlate
import com.vajrajee.app.ui.theme.MutedText
import com.vajrajee.app.ui.theme.PrimaryText
import com.vajrajee.app.ui.theme.SubtleBorder
import com.vajrajee.app.ui.theme.SuccessGreen
import com.vajrajee.app.ui.theme.VoidBlack

@Composable
fun FocusScreen(
    viewModel: FocusViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val timer = state.timerState
    val subjectColor = timer.selectedSubject.accentColor()
    val context = LocalContext.current

    val hasUsage = BlockerPermissionHelper.hasUsageStatsPermission(context)
    val hasAccessibility = BlockerPermissionHelper.isAccessibilityServiceEnabled(context)
    val hasOverlay = BlockerPermissionHelper.canDrawOverlays(context)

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
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Deep Focus & Shield",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Select subject & mode. Distractions stay locked out.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            if (isWideTablet) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(
                            modifier = Modifier.weight(1.1f),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            SubjectSelectorRow(timer, viewModel)
                            ModeSelectorRow(timer, subjectColor, viewModel)
                            TimerRingCard(timer, subjectColor, viewModel, ringSize = 240.dp)
                        }
                        Column(
                            modifier = Modifier.weight(0.9f),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            StrictModeAndPermissionsCard(
                                timer = timer,
                                hasAccessibility = hasAccessibility,
                                hasUsage = hasUsage,
                                hasOverlay = hasOverlay,
                                viewModel = viewModel
                            )
                            BlockedAppsCard(state, subjectColor, viewModel)
                        }
                    }
                }
            } else {
                item { SubjectSelectorRow(timer, viewModel) }
                item { ModeSelectorRow(timer, subjectColor, viewModel) }
                item { TimerRingCard(timer, subjectColor, viewModel, ringSize = 210.dp) }
                item {
                    StrictModeAndPermissionsCard(
                        timer = timer,
                        hasAccessibility = hasAccessibility,
                        hasUsage = hasUsage,
                        hasOverlay = hasOverlay,
                        viewModel = viewModel
                    )
                }
                item { BlockedAppsCard(state, subjectColor, viewModel) }
            }
        }
    }
}

@Composable
private fun SubjectSelectorRow(timer: FocusTimerState, viewModel: FocusViewModel) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Subject.entries.forEach { subject ->
            FilterChipPill(
                label = subject.displayName,
                selected = timer.selectedSubject == subject,
                accentColor = subject.accentColor(),
                onClick = { viewModel.selectSubject(subject) },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun ModeSelectorRow(
    timer: FocusTimerState,
    subjectColor: Color,
    viewModel: FocusViewModel
) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(TimerMode.entries) { mode ->
            FilterChipPill(
                label = mode.title,
                selected = timer.selectedMode == mode,
                accentColor = subjectColor,
                onClick = { viewModel.selectMode(mode) }
            )
        }
    }
}

@Composable
private fun TimerRingCard(
    timer: FocusTimerState,
    subjectColor: Color,
    viewModel: FocusViewModel,
    ringSize: androidx.compose.ui.unit.Dp
) {
    VajraCard(borderColor = if (timer.isRunning) subjectColor.copy(alpha = 0.6f) else SubtleBorder) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            val totalSeconds = if (timer.selectedMode.isStopwatch) {
                3600
            } else {
                (timer.selectedMode.focusMinutes * 60).coerceAtLeast(1)
            }
            val displaySec = if (timer.selectedMode.isStopwatch) timer.elapsedSeconds else timer.remainingSeconds
            val progress = if (timer.selectedMode.isStopwatch) {
                (timer.elapsedSeconds % 3600) / 3600f
            } else {
                timer.remainingSeconds.toFloat() / totalSeconds.toFloat()
            }

            Box(
                modifier = Modifier.size(ringSize),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize().padding(10.dp)) {
                    val stroke = Stroke(width = 14.dp.toPx(), cap = StrokeCap.Round)
                    drawArc(
                        color = ElevatedSlate,
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        style = stroke
                    )
                    drawArc(
                        color = subjectColor,
                        startAngle = -90f,
                        sweepAngle = 360f * progress,
                        useCenter = false,
                        style = stroke
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = formatTimer(displaySec),
                        fontFamily = FontFamily.Monospace,
                        fontSize = 38.sp,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryText
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = timer.selectedMode.subtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = MutedText
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (!timer.isRunning) {
                Button(
                    onClick = { viewModel.startTimer() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = subjectColor,
                        contentColor = VoidBlack
                    )
                ) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Start ${timer.selectedSubject.displayName} Session",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (!timer.strictMode) {
                        OutlinedButton(
                            onClick = {
                                if (timer.isPaused) viewModel.resumeTimer() else viewModel.pauseTimer()
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(
                                imageVector = if (timer.isPaused) Icons.Rounded.PlayArrow else Icons.Rounded.Pause,
                                contentDescription = null
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(if (timer.isPaused) "Resume" else "Pause")
                        }
                        Button(
                            onClick = { viewModel.stopAndSaveTimer() },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = AlertCrimson,
                                contentColor = PrimaryText
                            )
                        ) {
                            Icon(Icons.Rounded.Stop, contentDescription = null)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Finish & Log")
                        }
                    } else {
                        StatusPill(
                            text = "STRICT MODE ACTIVE — LOCKED UNTIL ZERO",
                            color = AlertCrimson,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StrictModeAndPermissionsCard(
    timer: FocusTimerState,
    hasAccessibility: Boolean,
    hasUsage: Boolean,
    hasOverlay: Boolean,
    viewModel: FocusViewModel
) {
    val context = LocalContext.current
    VajraCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Lock,
                    contentDescription = null,
                    tint = if (timer.strictMode) AlertCrimson else MutedText
                )
                Column {
                    Text(
                        text = "Strict Mode",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "Prevents pausing or disabling blocker until timer ends",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
            Switch(
                checked = timer.strictMode,
                onCheckedChange = { viewModel.toggleStrictMode(it) },
                colors = SwitchDefaults.colors(
                    checkedThumbColor = VoidBlack,
                    checkedTrackColor = AlertCrimson
                )
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        Text(
            text = "Shield Permissions",
            style = MaterialTheme.typography.labelLarge,
            color = PrimaryText
        )
        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            PermissionBadge(
                label = "Accessibility",
                granted = hasAccessibility,
                onClick = {
                    context.startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
                },
                modifier = Modifier.weight(1f)
            )
            PermissionBadge(
                label = "Usage Stats",
                granted = hasUsage,
                onClick = {
                    context.startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS))
                },
                modifier = Modifier.weight(1f)
            )
            PermissionBadge(
                label = "Overlay",
                granted = hasOverlay,
                onClick = {
                    val intent = Intent(
                        Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                        Uri.parse("package:${context.packageName}")
                    )
                    context.startActivity(intent)
                },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun BlockedAppsCard(
    state: FocusUiState,
    subjectColor: Color,
    viewModel: FocusViewModel
) {
    VajraCard {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(Icons.Rounded.Shield, contentDescription = null, tint = subjectColor)
            Text(
                text = "Blocked Apps During Focus",
                style = MaterialTheme.typography.titleLarge
            )
        }
        Spacer(modifier = Modifier.height(8.dp))

        val combinedApps = if (state.installedApps.isNotEmpty()) {
            state.installedApps.take(12).map { Triple(it.packageName, it.appName, it.isBlocked) }
        } else {
            state.blockedApps.map { Triple(it.packageName, it.appName, it.isBlocked) }
        }

        combinedApps.forEach { (pkg, name, blocked) ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { viewModel.toggleBlockedApp(pkg, name, !blocked) }
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = name, style = MaterialTheme.typography.bodyLarge)
                    Text(text = pkg, style = MaterialTheme.typography.labelSmall)
                }
                Checkbox(
                    checked = blocked,
                    onCheckedChange = { viewModel.toggleBlockedApp(pkg, name, it) },
                    colors = CheckboxDefaults.colors(
                        checkedColor = AlertCrimson,
                        checkmarkColor = PrimaryText
                    )
                )
            }
        }
    }
}

@Composable
private fun PermissionBadge(
    label: String,
    granted: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val color = if (granted) SuccessGreen else AlertCrimson
    Box(
        modifier = modifier.clickable(onClick = onClick)
    ) {
        StatusPill(
            text = if (granted) "✓ $label" else "Enable $label",
            color = color,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

private fun formatTimer(totalSeconds: Int): String {
    val hrs = totalSeconds / 3600
    val mins = (totalSeconds % 3600) / 60
    val secs = totalSeconds % 60
    return if (hrs > 0) {
        String.format("%02d:%02d:%02d", hrs, mins, secs)
    } else {
        String.format("%02d:%02d", mins, secs)
    }
}
