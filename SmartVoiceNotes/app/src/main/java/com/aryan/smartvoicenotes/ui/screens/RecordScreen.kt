package com.aryan.smartvoicenotes.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.aryan.smartvoicenotes.ui.components.AnimatedWaveform
import com.aryan.smartvoicenotes.ui.components.FloatingMicButton

@Composable
fun RecordScreen(
    isRecording: Boolean,
    isTranscribing: Boolean,
    userMessage: String?,
    onRecordClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 6.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        FloatingMicButton(
            isRecording = isRecording,
            onClick = onRecordClick
        )

        Spacer(modifier = Modifier.height(30.dp))

        Text(
            text = when {
                isRecording -> "Recording..."
                isTranscribing -> "Uploading and transcribing..."
                else -> "Tap to Record"
            },
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = when {
                isRecording -> "Tap again to stop and transcribe"
                isTranscribing -> "Please wait while your audio is processed"
                else -> "Capture your note in one take"
            },
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        if (isTranscribing) {
            Spacer(modifier = Modifier.height(14.dp))
            CircularProgressIndicator(
                color = MaterialTheme.colorScheme.primary
            )
        }

        userMessage?.let { message ->
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = message,
                style = MaterialTheme.typography.bodySmall,
                color = if (message.contains("failed", ignoreCase = true) ||
                    message.contains("error", ignoreCase = true)
                ) {
                    MaterialTheme.colorScheme.error
                } else {
                    MaterialTheme.colorScheme.primary
                }
            )
        }

        Spacer(modifier = Modifier.height(34.dp))

        AnimatedWaveform(
            isActive = isRecording,
            modifier = Modifier
                .fillMaxWidth(0.78f)
                .height(62.dp)
        )

        Spacer(modifier = Modifier.height(14.dp))

        AnimatedVisibility(
            visible = isRecording,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            Text(
                text = "Recording in progress",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}
