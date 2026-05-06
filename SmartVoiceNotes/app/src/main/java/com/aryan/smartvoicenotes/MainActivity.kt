package com.aryan.smartvoicenotes

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.os.Build
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.Image
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.aryan.smartvoicenotes.R
import com.aryan.smartvoicenotes.data.AudioRecorder
import com.aryan.smartvoicenotes.data.NotesRepository
import com.aryan.smartvoicenotes.data.TranscriptionApiClient
import com.aryan.smartvoicenotes.ui.components.SegmentedControl
import com.aryan.smartvoicenotes.ui.model.NoteUiModel
import com.aryan.smartvoicenotes.ui.screens.NoteEditorScreen
import com.aryan.smartvoicenotes.ui.screens.NotesListScreen
import com.aryan.smartvoicenotes.ui.screens.RecordScreen
import com.aryan.smartvoicenotes.ui.screens.TranscriptionScreen
import com.aryan.smartvoicenotes.ui.theme.SmartVoiceNotesTheme
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            SmartVoiceNotesTheme {
                SmartVoiceNotesApp()
            }
        }
    }
}

private enum class AppScreen(val title: String) {
    Record("Record"),
    Transcription("Transcription"),
    Notes("Notes")
}

private const val EMULATOR_BACKEND_BASE_URL = "http://10.0.2.2:8000"
// For physical devices, use adb reverse: adb reverse tcp:8000 tcp:8000
private const val DEVICE_BACKEND_BASE_URL = "http://127.0.0.1:8000"

private fun isRunningOnEmulator(): Boolean {
    return Build.FINGERPRINT.startsWith("generic") ||
        Build.FINGERPRINT.lowercase().contains("emulator") ||
        Build.MODEL.contains("Emulator") ||
        Build.MODEL.contains("Android SDK built for x86") ||
        Build.MANUFACTURER.contains("Genymotion") ||
        Build.BRAND.startsWith("generic") && Build.DEVICE.startsWith("generic") ||
        Build.PRODUCT == "google_sdk"
}

private fun resolveBackendBaseUrl(): String {
    return if (isRunningOnEmulator()) EMULATOR_BACKEND_BASE_URL else DEVICE_BACKEND_BASE_URL
}

@Composable
private fun SmartVoiceNotesApp() {
    val context = LocalContext.current
    val backendBaseUrl = remember { resolveBackendBaseUrl() }
    val recorder = remember(context) { AudioRecorder(context.applicationContext) }
    val notesRepository = remember(context) { NotesRepository(context.applicationContext) }
    val coroutineScope = rememberCoroutineScope()

    var selectedScreen by rememberSaveable { mutableStateOf(AppScreen.Record) }
    var isRecording by rememberSaveable { mutableStateOf(false) }
    var isTranscribing by rememberSaveable { mutableStateOf(false) }
    var isSavingNote by rememberSaveable { mutableStateOf(false) }
    var isUpdatingNote by rememberSaveable { mutableStateOf(false) }
    var transcriptionText by rememberSaveable { mutableStateOf("") }
    var openedNoteId by rememberSaveable { mutableStateOf<String?>(null) }
    var userMessage by rememberSaveable { mutableStateOf<String?>(null) }
    var notes by remember { mutableStateOf<List<NoteUiModel>>(emptyList()) }
    var areNotesLoaded by remember { mutableStateOf(false) }
    val openedNote = remember(notes, openedNoteId) {
        notes.firstOrNull { it.id == openedNoteId }
    }
    val pagerState = rememberPagerState(
        initialPage = selectedScreen.ordinal,
        pageCount = { AppScreen.entries.size }
    )

    fun navigateToScreen(index: Int) {
        selectedScreen = AppScreen.entries[index.coerceIn(0, AppScreen.entries.lastIndex)]
    }

    LaunchedEffect(selectedScreen) {
        if (pagerState.currentPage != selectedScreen.ordinal) {
            pagerState.animateScrollToPage(selectedScreen.ordinal)
        }
    }

    LaunchedEffect(pagerState) {
        snapshotFlow { pagerState.settledPage }.collectLatest { page ->
            val screenFromPager = AppScreen.entries[page]
            if (screenFromPager != selectedScreen) {
                selectedScreen = screenFromPager
            }
        }
    }

    var hasAudioPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.RECORD_AUDIO
            ) == PackageManager.PERMISSION_GRANTED
        )
    }

    LaunchedEffect(Unit) {
        runCatching { notesRepository.loadNotes() }
            .onSuccess { loadedNotes ->
                notes = loadedNotes
            }
            .onFailure { exception ->
                userMessage = exception.toUserMessage()
            }
        areNotesLoaded = true
    }

    fun startRecording() {
        try {
            recorder.start()
            isRecording = true
            userMessage = null
        } catch (exception: Exception) {
            isRecording = false
            userMessage = exception.toUserMessage()
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasAudioPermission = granted
        if (granted) {
            startRecording()
        } else {
            userMessage = "Microphone permission is required to record audio."
        }
    }

    fun stopRecordingAndTranscribe() {
        val audioFile = try {
            recorder.stop()
        } catch (exception: Exception) {
            isRecording = false
            userMessage = exception.toUserMessage()
            return
        }

        isRecording = false
        isTranscribing = true
        userMessage = "Transcribing audio..."

        coroutineScope.launch {
            try {
                val text = TranscriptionApiClient.transcribeAudio(
                    baseUrl = backendBaseUrl,
                    audioFile = audioFile
                )
                if (text.isBlank()) {
                    transcriptionText = ""
                    selectedScreen = AppScreen.Record
                    userMessage = "No speech detected in this recording."
                } else {
                    transcriptionText = text
                    selectedScreen = AppScreen.Transcription
                    userMessage = null
                }
            } catch (exception: Exception) {
                userMessage = exception.toUserMessage()
            } finally {
                isTranscribing = false
                if (audioFile.exists()) {
                    audioFile.delete()
                }
            }
        }
    }

    fun onRecordButtonClicked() {
        if (isTranscribing || isSavingNote || isUpdatingNote) {
            return
        }
        if (isRecording) {
            stopRecordingAndTranscribe()
            return
        }
        if (hasAudioPermission) {
            startRecording()
        } else {
            permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    fun saveCurrentTranscription() {
        val cleanText = transcriptionText.trim()
        if (cleanText.isBlank()) {
            userMessage = "Nothing to save yet. Record and transcribe first."
            return
        }

        isSavingNote = true
        coroutineScope.launch {
            try {
                notes = notesRepository.saveNote(cleanText)
                transcriptionText = ""
                openedNoteId = null
                selectedScreen = AppScreen.Notes
                userMessage = "Saved to Notes."
            } catch (exception: Exception) {
                userMessage = exception.toUserMessage()
            } finally {
                isSavingNote = false
            }
        }
    }

    fun cancelTranscriptionDraft() {
        transcriptionText = ""
        userMessage = null
        selectedScreen = AppScreen.Record
    }

    fun deleteNote(noteId: String) {
        coroutineScope.launch {
            try {
                notes = notesRepository.deleteNote(noteId)
                if (openedNoteId == noteId) {
                    openedNoteId = null
                }
                userMessage = "Note deleted."
            } catch (exception: Exception) {
                userMessage = exception.toUserMessage()
            }
        }
    }

    fun openNote(noteId: String) {
        openedNoteId = noteId
        userMessage = null
    }

    fun saveOpenedNote(updatedText: String) {
        val noteId = openedNoteId ?: return
        isUpdatingNote = true
        coroutineScope.launch {
            try {
                notes = notesRepository.updateNote(noteId = noteId, rawText = updatedText)
                userMessage = "Note updated."
            } catch (exception: Exception) {
                userMessage = exception.toUserMessage()
            } finally {
                isUpdatingNote = false
            }
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            recorder.cancel()
        }
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = Color.Transparent
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                            MaterialTheme.colorScheme.background
                        )
                    )
                )
        ) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 42.dp, end = 26.dp)
                    .size(96.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.tertiary.copy(alpha = 0.16f))
            ) {
                Spacer(modifier = Modifier.size(96.dp))
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 24.dp, vertical = 22.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.hearo_logo),
                        contentDescription = "hearo logo",
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.9f))
                            .padding(6.dp)
                    )

                    Column {
                        Text(
                            text = "Hearo",
                            style = MaterialTheme.typography.displaySmall.copy(
                                fontWeight = FontWeight.SemiBold,
                                letterSpacing = (-0.3).sp
                            ),
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "From voice to clarity",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                letterSpacing = 0.05.sp
                            ),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                SegmentedControl(
                    options = AppScreen.entries.map { it.title },
                    selectedIndex = selectedScreen.ordinal,
                    onSelectedIndexChange = { index ->
                        navigateToScreen(index)
                    }
                )

                Spacer(modifier = Modifier.height(22.dp))

                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier.fillMaxSize(),
                    userScrollEnabled = !(selectedScreen == AppScreen.Notes && openedNote != null)
                ) { page ->
                    when (AppScreen.entries[page]) {
                        AppScreen.Record -> RecordScreen(
                            modifier = Modifier.fillMaxSize(),
                            isRecording = isRecording,
                            isTranscribing = isTranscribing,
                            userMessage = userMessage,
                            onRecordClick = { onRecordButtonClicked() }
                        )
                        AppScreen.Transcription -> TranscriptionScreen(
                            modifier = Modifier.fillMaxSize(),
                            transcriptionText = transcriptionText,
                            isTranscribing = isTranscribing,
                            userMessage = userMessage,
                            isSavingNote = isSavingNote,
                            onCancelClick = { cancelTranscriptionDraft() },
                            onSaveClick = { saveCurrentTranscription() },
                            onTranscriptionChange = { updatedText ->
                                transcriptionText = updatedText
                                if (!isTranscribing && userMessage == "Transcribing audio...") {
                                    userMessage = null
                                }
                            }
                        )
                        AppScreen.Notes -> {
                            if (openedNote == null) {
                                NotesListScreen(
                                    modifier = Modifier.fillMaxSize(),
                                    notes = notes,
                                    isLoading = !areNotesLoaded,
                                    onOpenNote = { noteId -> openNote(noteId) },
                                    onDeleteNote = { noteId -> deleteNote(noteId) }
                                )
                            } else {
                                NoteEditorScreen(
                                    modifier = Modifier.fillMaxSize(),
                                    note = openedNote,
                                    isSaving = isUpdatingNote,
                                    userMessage = userMessage,
                                    onBack = { openedNoteId = null },
                                    onSave = { updatedText -> saveOpenedNote(updatedText) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun Throwable.toUserMessage(): String {
    return message ?: "Something went wrong. Please try again."
}
