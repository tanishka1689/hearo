package com.aryan.smartvoicenotes.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import com.aryan.smartvoicenotes.ui.theme.AppPrimary
import com.aryan.smartvoicenotes.ui.theme.AppSecondaryText

@Composable
fun FloatingMicButton(
    isRecording: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.94f else 1f,
        animationSpec = tween(durationMillis = 140),
        label = "mic-press-scale"
    )
    val pulse = remember { Animatable(0f) }

    LaunchedEffect(isRecording) {
        if (!isRecording) {
            pulse.snapTo(0f)
            return@LaunchedEffect
        }
        while (true) {
            pulse.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 950)
            )
            pulse.animateTo(
                targetValue = 0f,
                animationSpec = tween(durationMillis = 950)
            )
        }
    }

    val pulseScale = 1f + (0.16f * pulse.value)
    val pulseAlpha = 0.06f + (0.22f * (1f - pulse.value))

    Box(
        modifier = modifier.size(232.dp),
        contentAlignment = Alignment.Center
    ) {
        if (isRecording) {
            Box(
                modifier = Modifier
                    .size(194.dp * pulseScale)
                    .clip(CircleShape)
                    .background(AppPrimary.copy(alpha = pulseAlpha))
            )
        }

        Box(
            modifier = Modifier
                .size(176.dp)
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                }
                .softShadow(
                    shape = CircleShape,
                    elevation = 10.dp,
                    alpha = 0.12f
                )
                .clip(CircleShape)
                .background(
                    brush = Brush.linearGradient(
                        colors = listOf(Color(0xFFFFFFFF), Color(0xFFEAF2FF))
                    )
                )
                .border(
                    width = 1.5.dp,
                    color = Color.White.copy(alpha = 0.92f),
                    shape = CircleShape
                )
                .clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    onClick = onClick
                ),
            contentAlignment = Alignment.Center
        ) {
            AppMicIcon(
                tint = if (isRecording) AppPrimary else AppSecondaryText,
                modifier = Modifier.size(54.dp)
            )
        }
    }
}
