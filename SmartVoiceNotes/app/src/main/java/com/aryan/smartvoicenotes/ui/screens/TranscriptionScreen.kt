package com.aryan.smartvoicenotes.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import com.aryan.smartvoicenotes.ui.components.ActionPillButton
import com.aryan.smartvoicenotes.ui.components.AppCheckIcon
import com.aryan.smartvoicenotes.ui.components.AppCopyIcon
import com.aryan.smartvoicenotes.ui.components.AppSaveIcon
import com.aryan.smartvoicenotes.ui.components.PremiumCard
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun TranscriptionScreen(
    transcriptionText: String,
    onTranscriptionChange: (String) -> Unit,
    isTranscribing: Boolean,
    isSavingNote: Boolean,
    userMessage: String?,
    onCancelClick: () -> Unit,
    onSaveClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showCopiedState by remember { mutableStateOf(false) }
    val clipboardManager = LocalClipboardManager.current
    val coroutineScope = rememberCoroutineScope()

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(bottom = 8.dp)
    ) {
        Text(
            text = "Transcript",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            text = "Edit your voice note before saving",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        if (isTranscribing) {
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                CircularProgressIndicator(
                    modifier = Modifier.height(18.dp),
                    strokeWidth = 2.dp,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Transcribing latest recording...",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }

        userMessage?.takeIf { message ->
            message.contains("failed", ignoreCase = true) ||
                message.contains("error", ignoreCase = true)
        }?.let { message ->
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = message,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        PremiumCard(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            BasicTextField(
                value = transcriptionText,
                onValueChange = {
                    onTranscriptionChange(it)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 280.dp),
                textStyle = MaterialTheme.typography.bodyLarge.copy(
                    color = MaterialTheme.colorScheme.onSurface
                ),
                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                decorationBox = { innerTextField ->
                    Box {
                        if (transcriptionText.isBlank()) {
                            Text(
                                text = "Your transcription appears here",
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        innerTextField()
                    }
                }
            )
        }

        Spacer(modifier = Modifier.height(18.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            ActionPillButton(
                label = if (isSavingNote) "Saving..." else "Save",
                onClick = onSaveClick,
                modifier = Modifier.weight(1f),
                primary = true,
                enabled = !isSavingNote && transcriptionText.isNotBlank(),
                leadingIcon = { tint, iconModifier ->
                    AppSaveIcon(
                        tint = tint,
                        modifier = iconModifier
                    )
                }
            )
            ActionPillButton(
                label = "Cancel",
                onClick = onCancelClick,
                modifier = Modifier.weight(1f),
                primary = false,
                enabled = !isTranscribing && !isSavingNote && transcriptionText.isNotBlank()
            )
            ActionPillButton(
                label = if (showCopiedState) "Copied" else "Copy",
                onClick = {
                    clipboardManager.setText(AnnotatedString(transcriptionText))
                    showCopiedState = true
                    coroutineScope.launch {
                        delay(1500)
                        showCopiedState = false
                    }
                },
                modifier = Modifier.weight(1f),
                primary = showCopiedState,
                enabled = transcriptionText.isNotBlank(),
                leadingIcon = { tint, iconModifier ->
                    if (showCopiedState) {
                        AppCheckIcon(
                            tint = tint,
                            modifier = iconModifier
                        )
                    } else {
                        AppCopyIcon(
                            tint = tint,
                            modifier = iconModifier
                        )
                    }
                }
            )
        }
    }
}
