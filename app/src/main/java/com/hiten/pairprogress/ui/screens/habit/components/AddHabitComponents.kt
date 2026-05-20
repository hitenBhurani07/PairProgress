package com.hiten.pairprogress.ui.screens.habit.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.hiten.pairprogress.domain.model.HabitCreationStep

val AmoledBlack = Color.Black
val PanelGlass = Color.White.copy(alpha = 0.06f)
val PanelBorder = Color.White.copy(alpha = 0.12f)
val NeonGreen = Color(0xFF00E676)
val NeonCyan = Color(0xFF22D3EE)
val DisciplineRed = Color(0xFFFF4D6D)

@Composable
fun StepHeader(
    step: HabitCreationStep,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        StepRail(currentStep = step)
        Spacer(modifier = Modifier.height(24.dp))
        Text(
            text = title,
            color = Color.White,
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.ExtraBold
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = subtitle,
            color = Color.White.copy(alpha = 0.64f),
            style = MaterialTheme.typography.bodyLarge
        )
    }
}

@Composable
fun StepRail(currentStep: HabitCreationStep) {
    val steps = listOf(
        HabitCreationStep.TYPE,
        HabitCreationStep.DETAILS,
        HabitCreationStep.TRACKING,
        HabitCreationStep.REMINDERS
    )
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        steps.forEach { step ->
            val active = step == currentStep || currentStep.isAfter(step)
            val color by animateColorAsState(
                targetValue = if (active) NeonGreen else Color.White.copy(alpha = 0.12f),
                label = "stepRailColor"
            )
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(4.dp)
                    .background(color, RoundedCornerShape(100.dp))
            )
        }
    }
}

@Composable
fun SelectableGlowCard(
    title: String,
    description: String,
    icon: ImageVector,
    selected: Boolean,
    accent: Color,
    modifier: Modifier = Modifier,
    warning: Boolean = false,
    onClick: () -> Unit
) {
    val scale by animateFloatAsState(
        targetValue = if (selected) 1.02f else 1f,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = 420f),
        label = "selectableCardScale"
    )
    val borderColor by animateColorAsState(
        targetValue = if (selected) accent else Color.White.copy(alpha = if (warning) 0.22f else 0.12f),
        label = "selectableCardBorder"
    )
    val backgroundBrush = Brush.verticalGradient(
        listOf(
            if (selected) accent.copy(alpha = 0.18f) else Color.White.copy(alpha = 0.07f),
            Color.White.copy(alpha = if (selected) 0.08f else 0.035f)
        )
    )

    Surface(
        modifier = modifier
            .scale(scale)
            .clickable(role = Role.RadioButton, onClick = onClick),
        color = Color.Transparent,
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(if (selected) 2.dp else 1.dp, borderColor)
    ) {
        Row(
            modifier = Modifier
                .background(backgroundBrush)
                .padding(20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .background(accent.copy(alpha = if (selected) 0.22f else 0.1f), RoundedCornerShape(18.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(28.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(title, color = Color.White, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    description,
                    color = Color.White.copy(alpha = 0.62f),
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun GlowChip(
    text: String,
    selected: Boolean,
    accent: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val background = if (selected) accent.copy(alpha = 0.2f) else Color.White.copy(alpha = 0.06f)
    val border = if (selected) accent else Color.White.copy(alpha = 0.12f)
    Text(
        text = text,
        color = if (selected) Color.White else Color.White.copy(alpha = 0.72f),
        modifier = modifier
            .border(1.dp, border, RoundedCornerShape(100.dp))
            .background(background, RoundedCornerShape(100.dp))
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        style = MaterialTheme.typography.labelLarge,
        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
    )
}

@Composable
fun PremiumButton(
    text: String,
    enabled: Boolean,
    accent: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp),
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = accent,
            contentColor = Color.Black,
            disabledContainerColor = Color.White.copy(alpha = 0.08f),
            disabledContentColor = Color.White.copy(alpha = 0.32f)
        )
    ) {
        Text(text = text, fontWeight = FontWeight.ExtraBold)
    }
}

@Composable
fun GlassPanel(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(PanelGlass, RoundedCornerShape(24.dp))
            .border(1.dp, PanelBorder, RoundedCornerShape(24.dp))
            .padding(18.dp),
        content = content
    )
}
