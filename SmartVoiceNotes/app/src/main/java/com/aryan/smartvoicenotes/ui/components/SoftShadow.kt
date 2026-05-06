package com.aryan.smartvoicenotes.ui.components

import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

fun Modifier.softShadow(
    shape: Shape,
    elevation: Dp = 6.dp,
    alpha: Float = 0.1f
): Modifier {
    return this.graphicsLayer {
        shadowElevation = elevation.toPx()
        this.shape = shape
        clip = false
        ambientShadowColor = Color.Black.copy(alpha = alpha * 0.8f)
        spotShadowColor = Color.Black.copy(alpha = alpha)
    }
}
