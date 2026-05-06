package com.aryan.smartvoicenotes.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

@Composable
fun EmptyNotesState(
    hasSearchQuery: Boolean,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(modifier = Modifier.size(130.dp), contentAlignment = Alignment.Center) {
            Box(
                modifier = Modifier
                    .size(width = 84.dp, height = 104.dp)
                    .offset(x = (-14).dp, y = 8.dp)
                    .softShadow(
                        shape = RoundedCornerShape(22.dp),
                        elevation = 4.dp,
                        alpha = 0.06f
                    )
                    .background(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(22.dp)
                    )
            )
            Box(
                modifier = Modifier
                    .size(width = 84.dp, height = 104.dp)
                    .offset(x = 12.dp, y = (-6).dp)
                    .softShadow(
                        shape = RoundedCornerShape(22.dp),
                        elevation = 5.dp,
                        alpha = 0.08f
                    )
                    .background(
                        color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(22.dp)
                    )
                    .border(
                        width = 1.dp,
                        color = MaterialTheme.colorScheme.outline,
                        shape = RoundedCornerShape(22.dp)
                    )
            )
        }

        Text(
            text = if (hasSearchQuery) "No matching notes" else "No notes yet",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center
        )
        Text(
            text = if (hasSearchQuery) {
                "Try another keyword."
            } else {
                "Save a transcript and it appears here instantly."
            },
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}
