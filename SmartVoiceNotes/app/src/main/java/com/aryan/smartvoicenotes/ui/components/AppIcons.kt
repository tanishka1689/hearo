package com.aryan.smartvoicenotes.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp

@Composable
fun AppMicIcon(
    tint: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val stroke = size.width * 0.08f
        val capsuleWidth = size.width * 0.38f
        val capsuleHeight = size.height * 0.46f
        val left = (size.width - capsuleWidth) / 2f
        val top = size.height * 0.14f

        drawRoundRect(
            color = tint,
            topLeft = Offset(left, top),
            size = Size(capsuleWidth, capsuleHeight),
            cornerRadius = CornerRadius(capsuleWidth / 2f, capsuleWidth / 2f),
            style = Stroke(width = stroke)
        )

        drawLine(
            color = tint,
            start = Offset(size.width * 0.5f, size.height * 0.62f),
            end = Offset(size.width * 0.5f, size.height * 0.8f),
            strokeWidth = stroke,
            cap = StrokeCap.Round
        )
        drawLine(
            color = tint,
            start = Offset(size.width * 0.3f, size.height * 0.86f),
            end = Offset(size.width * 0.7f, size.height * 0.86f),
            strokeWidth = stroke,
            cap = StrokeCap.Round
        )

        drawArc(
            color = tint,
            startAngle = 200f,
            sweepAngle = 140f,
            useCenter = false,
            topLeft = Offset(size.width * 0.2f, size.height * 0.34f),
            size = Size(size.width * 0.6f, size.height * 0.45f),
            style = Stroke(width = stroke)
        )
    }
}

@Composable
fun AppCopyIcon(
    tint: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val stroke = 1.9.dp.toPx()
        drawRoundRect(
            color = tint.copy(alpha = 0.7f),
            topLeft = Offset(size.width * 0.16f, size.height * 0.28f),
            size = Size(size.width * 0.56f, size.height * 0.56f),
            cornerRadius = CornerRadius(5.dp.toPx(), 5.dp.toPx()),
            style = Stroke(width = stroke)
        )
        drawRoundRect(
            color = tint,
            topLeft = Offset(size.width * 0.3f, size.height * 0.14f),
            size = Size(size.width * 0.56f, size.height * 0.56f),
            cornerRadius = CornerRadius(5.dp.toPx(), 5.dp.toPx()),
            style = Stroke(width = stroke)
        )
    }
}

@Composable
fun AppSaveIcon(
    tint: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val stroke = 2.dp.toPx()
        val radius = 5.dp.toPx()

        drawRoundRect(
            color = tint,
            topLeft = Offset(size.width * 0.15f, size.height * 0.14f),
            size = Size(size.width * 0.7f, size.height * 0.66f),
            cornerRadius = CornerRadius(radius, radius),
            style = Stroke(width = stroke)
        )
        drawLine(
            color = tint,
            start = Offset(size.width * 0.5f, size.height * 0.24f),
            end = Offset(size.width * 0.5f, size.height * 0.56f),
            strokeWidth = stroke,
            cap = StrokeCap.Round
        )
        drawLine(
            color = tint,
            start = Offset(size.width * 0.39f, size.height * 0.45f),
            end = Offset(size.width * 0.5f, size.height * 0.56f),
            strokeWidth = stroke,
            cap = StrokeCap.Round
        )
        drawLine(
            color = tint,
            start = Offset(size.width * 0.61f, size.height * 0.45f),
            end = Offset(size.width * 0.5f, size.height * 0.56f),
            strokeWidth = stroke,
            cap = StrokeCap.Round
        )
    }
}

@Composable
fun AppCheckIcon(
    tint: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val stroke = 2.2.dp.toPx()
        drawLine(
            color = tint,
            start = Offset(size.width * 0.2f, size.height * 0.54f),
            end = Offset(size.width * 0.44f, size.height * 0.78f),
            strokeWidth = stroke,
            cap = StrokeCap.Round
        )
        drawLine(
            color = tint,
            start = Offset(size.width * 0.44f, size.height * 0.78f),
            end = Offset(size.width * 0.82f, size.height * 0.28f),
            strokeWidth = stroke,
            cap = StrokeCap.Round
        )
    }
}

@Composable
fun AppClockIcon(
    tint: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val stroke = 1.8.dp.toPx()
        val radius = size.minDimension * 0.42f
        val center = Offset(size.width * 0.5f, size.height * 0.5f)
        drawCircle(
            color = tint,
            radius = radius,
            center = center,
            style = Stroke(width = stroke)
        )
        drawLine(
            color = tint,
            start = center,
            end = Offset(size.width * 0.5f, size.height * 0.31f),
            strokeWidth = stroke,
            cap = StrokeCap.Round
        )
        drawLine(
            color = tint,
            start = center,
            end = Offset(size.width * 0.66f, size.height * 0.56f),
            strokeWidth = stroke,
            cap = StrokeCap.Round
        )
    }
}

@Composable
fun AppVoxaLogo(
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        drawRoundRect(
            brush = Brush.linearGradient(
                colors = listOf(
                    Color(0xFF0B63F3),
                    Color(0xFF1A8FFF),
                    Color(0xFF00A89E)
                )
            ),
            cornerRadius = CornerRadius(size.minDimension * 0.32f, size.minDimension * 0.32f)
        )

        val path = Path().apply {
            moveTo(size.width * 0.2f, size.height * 0.26f)
            lineTo(size.width * 0.36f, size.height * 0.74f)
            lineTo(size.width * 0.5f, size.height * 0.47f)
            lineTo(size.width * 0.64f, size.height * 0.74f)
            lineTo(size.width * 0.8f, size.height * 0.26f)
        }
        drawPath(
            path = path,
            color = Color.White,
            style = Stroke(
                width = size.minDimension * 0.11f,
                cap = StrokeCap.Round
            )
        )
    }
}
