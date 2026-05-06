package com.aryan.smartvoicenotes.ui.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp
import kotlin.math.PI
import kotlin.math.sin

@Composable
fun AnimatedWaveform(
    isActive: Boolean,
    modifier: Modifier = Modifier,
    barCount: Int = 28
) {
    val transition = rememberInfiniteTransition(label = "waveform")
    val progress = transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (isActive) 1100 else 2800),
            repeatMode = RepeatMode.Restart
        ),
        label = "wave-progress"
    )

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(3.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.Bottom
    ) {
        repeat(barCount) { index ->
            val wave = ((sin(progress.value * 2f * PI.toFloat() + index * 0.45f) + 1f) / 2f)
            val normalized = if (isActive) 0.24f + wave * 0.76f else 0.14f + wave * 0.18f
            val barHeight = lerp(7.dp, 44.dp, normalized)

            WaveformBar(
                height = barHeight,
                color = MaterialTheme.colorScheme.primary.copy(
                    alpha = if (isActive) 0.78f else 0.28f
                )
            )
        }
    }
}

@Composable
private fun WaveformBar(
    height: Dp,
    color: Color
) {
    Box(
        modifier = Modifier
            .width(3.dp)
            .height(height)
            .clip(RoundedCornerShape(50))
            .background(color)
    )
}
