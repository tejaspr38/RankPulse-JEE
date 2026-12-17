package com.vajrajee.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.vajrajee.app.domain.model.Subject
import com.vajrajee.app.ui.theme.AlertCrimson
import com.vajrajee.app.ui.theme.ChemistryEmerald
import com.vajrajee.app.ui.theme.ElevatedSlate
import com.vajrajee.app.ui.theme.MathAmber
import com.vajrajee.app.ui.theme.MutedText
import com.vajrajee.app.ui.theme.ObsidianCard
import com.vajrajee.app.ui.theme.PhysicsCyan
import com.vajrajee.app.ui.theme.PrimaryText
import com.vajrajee.app.ui.theme.SubtleBorder

fun Subject.accentColor(): Color = when (this) {
    Subject.PHYSICS -> PhysicsCyan
    Subject.CHEMISTRY -> ChemistryEmerald
    Subject.MATHEMATICS -> MathAmber
}

@Composable
fun VajraCard(
    modifier: Modifier = Modifier,
    borderColor: Color = SubtleBorder,
    containerColor: Color = ObsidianCard,
    cornerRadius: Dp = 16.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    Surface(
        modifier = modifier
            .clip(shape)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        shape = shape,
        color = containerColor,
        border = BorderStroke(1.dp, borderColor)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            content = content
        )
    }
}

@Composable
fun SubjectBadge(
    subject: Subject,
    modifier: Modifier = Modifier
) {
    val color = subject.accentColor()
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(color.copy(alpha = 0.14f))
            .border(1.dp, color.copy(alpha = 0.35f), RoundedCornerShape(50))
            .padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(7.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(
            text = subject.shortName,
            style = MaterialTheme.typography.labelSmall,
            color = color,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
fun StatusPill(
    text: String,
    color: Color = MutedText,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(color.copy(alpha = 0.12f))
            .border(1.dp, color.copy(alpha = 0.3f), RoundedCornerShape(50))
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = color
        )
    }
}

@Composable
fun FilterChipPill(
    label: String,
    selected: Boolean,
    accentColor: Color = PrimaryText,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bg = if (selected) accentColor.copy(alpha = 0.16f) else ElevatedSlate
    val border = if (selected) accentColor.copy(alpha = 0.55f) else SubtleBorder
    val textColor = if (selected) accentColor else MutedText

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(bg)
            .border(1.dp, border, RoundedCornerShape(50))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = textColor
        )
    }
}

fun priorityColor(priorityName: String): Color = when (priorityName.uppercase()) {
    "HIGH" -> AlertCrimson
    "MEDIUM" -> MathAmber
    else -> MutedText
}
