package com.vajrajee.app.ui.screens.shield

import android.content.Intent
import android.net.Uri
import android.provider.Settings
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.vajrajee.app.service.BlockerPermissionHelper
import com.vajrajee.app.ui.components.StatusPill
import com.vajrajee.app.ui.components.VajraCard
import com.vajrajee.app.ui.screens.focus.FocusUiState
import com.vajrajee.app.ui.screens.focus.FocusViewModel
import com.vajrajee.app.ui.theme.AlertCrimson
import com.vajrajee.app.ui.theme.MutedText
import com.vajrajee.app.ui.theme.PhysicsCyan
import com.vajrajee.app.ui.theme.PrimaryText
import com.vajrajee.app.ui.theme.SuccessGreen
import com.vajrajee.app.ui.theme.VoidBlack

@Composable
fun ShieldScreen(
    onOpenFocus: () -> Unit,
    viewModel: FocusViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val timer = state.timerState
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
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Distraction Shield",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Block distracting apps automatically during focus sessions",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                    StatusPill(
                        text = if (timer.isRunning && timer.blockerActive) "SHIELD ACTIVE" else "STANDBY",
                        color = if (timer.isRunning && timer.blockerActive) AlertCrimson else MutedText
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
                            modifier = Modifier.weight(0.95f),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            ShieldStatusAndStrictCard(
                                isRunning = timer.isRunning,
                                blockerActive = timer.blockerActive,
                                strictMode = timer.strictMode,
                                onToggleStrict = { viewModel.toggleStrictMode(it) },
                                onOpenFocus = onOpenFocus
                            )
                            PermissionsCard(
                                hasAccessibility = hasAccessibility,
                                hasUsage = hasUsage,
                                hasOverlay = hasOverlay
                            )
                        }
                        BlockedAppsListCard(
                            state = state,
                            viewModel = viewModel,
                            modifier = Modifier.weight(1.05f)
                        )
                    }
                }
            } else {
                item {
                    ShieldStatusAndStrictCard(
                        isRunning = timer.isRunning,
                        blockerActive = timer.blockerActive,
                        strictMode = timer.strictMode,
                        onToggleStrict = { viewModel.toggleStrictMode(it) },
                        onOpenFocus = onOpenFocus
                    )
                }
                item {
                    PermissionsCard(
                        hasAccessibility = hasAccessibility,
                        hasUsage = hasUsage,
                        hasOverlay = hasOverlay
                    )
                }
                item {
                    BlockedAppsListCard(
                        state = state,
                        viewModel = viewModel,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

@Composable
private fun ShieldStatusAndStrictCard(
    isRunning: Boolean,
    blockerActive: Boolean,
    strictMode: Boolean,
    onToggleStrict: (Boolean) -> Unit,
    onOpenFocus: () -> Unit
) {
    VajraCard(
        borderColor = if (isRunning && blockerActive) AlertCrimson.copy(alpha = 0.55f) else com.vajrajee.app.ui.theme.SubtleBorder
    ) {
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
                    tint = if (strictMode) AlertCrimson else MutedText
                )
                Column {
                    Text(
                        text = "Strict Mode",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "Locks the blocker and prevents pausing until timer reaches 00:00",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
            Switch(
                checked = strictMode,
                onCheckedChange = onToggleStrict,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = VoidBlack,
                    checkedTrackColor = AlertCrimson
                )
            )
        }

        if (!isRunning) {
            Spacer(modifier = Modifier.height(14.dp))
            Button(
                onClick = onOpenFocus,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = PhysicsCyan,
                    contentColor = VoidBlack
                )
            ) {
                Text(
                    text = "Go to Focus Timer to Activate Shield",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun PermissionsCard(
    hasAccessibility: Boolean,
    hasUsage: Boolean,
    hasOverlay: Boolean
) {
    val context = LocalContext.current
    VajraCard {
        Text(
            text = "Required Android Permissions",
            style = MaterialTheme.typography.titleLarge
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Grant these 3 permissions so RankPulse Shield can detect and block apps in real time.",
            style = MaterialTheme.typography.bodyMedium
        )
        Spacer(modifier = Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ShieldPermissionPill(
                label = "Accessibility",
                granted = hasAccessibility,
                onClick = { context.startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) },
                modifier = Modifier.weight(1f)
            )
            ShieldPermissionPill(
                label = "Usage Stats",
                granted = hasUsage,
                onClick = { context.startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)) },
                modifier = Modifier.weight(1f)
            )
            ShieldPermissionPill(
                label = "Overlay",
                granted = hasOverlay,
                onClick = {
                    context.startActivity(
                        Intent(
                            Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                            Uri.parse("package:${context.packageName}")
                        )
                    )
                },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun BlockedAppsListCard(
    state: FocusUiState,
    viewModel: FocusViewModel,
    modifier: Modifier = Modifier
) {
    VajraCard(modifier = modifier) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(Icons.Rounded.Shield, contentDescription = null, tint = AlertCrimson)
            Text(
                text = "Blocked Apps List",
                style = MaterialTheme.typography.titleLarge
            )
        }
        Spacer(modifier = Modifier.height(8.dp))

        val combinedApps = if (state.installedApps.isNotEmpty()) {
            state.installedApps.map { Triple(it.packageName, it.appName, it.isBlocked) }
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
private fun ShieldPermissionPill(
    label: String,
    granted: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val color = if (granted) SuccessGreen else AlertCrimson
    Box(modifier = modifier.clickable(onClick = onClick)) {
        StatusPill(
            text = if (granted) "✓ $label" else "Enable $label",
            color = color,
            modifier = Modifier.fillMaxWidth()
        )
    }
}
