package com.aryan.smartvoicenotes.data

import android.content.Context
import com.aryan.smartvoicenotes.ui.model.NoteUiModel
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.UUID
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

class NotesRepository(
    context: Context
) {
    private val preferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    suspend fun loadNotes(): List<NoteUiModel> = withContext(Dispatchers.IO) {
        readNotes()
    }

    suspend fun saveNote(rawText: String): List<NoteUiModel> = withContext(Dispatchers.IO) {
        val cleanText = rawText.trim()
        require(cleanText.isNotBlank()) { "Cannot save an empty note." }

        val existingNotes = readNotes().toMutableList()
        val now = System.currentTimeMillis()
        val newNote = NoteUiModel(
            id = UUID.randomUUID().toString(),
            text = cleanText,
            timestamp = formatTimestamp(now),
            createdAtMillis = now
        )

        existingNotes.add(0, newNote)
        val updatedNotes = existingNotes.take(MAX_NOTE_COUNT)
        writeNotes(updatedNotes)
        updatedNotes
    }

    suspend fun deleteNote(noteId: String): List<NoteUiModel> = withContext(Dispatchers.IO) {
        val updatedNotes = readNotes().filterNot { it.id == noteId }
        writeNotes(updatedNotes)
        updatedNotes
    }

    suspend fun updateNote(noteId: String, rawText: String): List<NoteUiModel> = withContext(Dispatchers.IO) {
        val cleanText = rawText.trim()
        require(cleanText.isNotBlank()) { "Note cannot be empty." }

        val now = System.currentTimeMillis()
        val existingNotes = readNotes().toMutableList()
        val noteIndex = existingNotes.indexOfFirst { it.id == noteId }
        if (noteIndex == -1) {
            throw IllegalArgumentException("Note not found.")
        }

        val previousNote = existingNotes[noteIndex]
        existingNotes[noteIndex] = previousNote.copy(
            text = cleanText,
            timestamp = formatTimestamp(now),
            createdAtMillis = now
        )

        val updatedNotes = existingNotes.sortedByDescending { it.createdAtMillis }
        writeNotes(updatedNotes)
        updatedNotes
    }

    private fun readNotes(): List<NoteUiModel> {
        val payload = preferences.getString(KEY_NOTES_JSON, null) ?: return emptyList()

        return runCatching {
            val notesArray = JSONArray(payload)
            buildList {
                for (index in 0 until notesArray.length()) {
                    val noteJson = notesArray.optJSONObject(index) ?: continue
                    val text = noteJson
                        .optString("text")
                        .ifBlank { noteJson.optString("preview") }
                        .trim()
                    if (text.isBlank()) continue

                    val createdAtMillis = noteJson.optLong("createdAtMillis", 0L)
                    add(
                        NoteUiModel(
                            id = noteJson.optString("id", UUID.randomUUID().toString()),
                            text = text,
                            timestamp = noteJson.optString("timestamp", formatTimestamp(createdAtMillis)),
                            createdAtMillis = createdAtMillis
                        )
                    )
                }
            }
        }.getOrElse {
            emptyList()
        }.sortedByDescending { it.createdAtMillis }
    }

    private fun writeNotes(notes: List<NoteUiModel>) {
        val notesArray = JSONArray()
        notes.forEach { note ->
            notesArray.put(
                JSONObject().apply {
                    put("id", note.id)
                    put("text", note.text)
                    put("timestamp", note.timestamp)
                    put("createdAtMillis", note.createdAtMillis)
                }
            )
        }
        preferences.edit().putString(KEY_NOTES_JSON, notesArray.toString()).apply()
    }

    private fun formatTimestamp(timestampMillis: Long): String {
        if (timestampMillis <= 0L) {
            return ""
        }

        val nowCalendar = Calendar.getInstance()
        val noteCalendar = Calendar.getInstance().apply {
            timeInMillis = timestampMillis
        }

        val timeFormat = SimpleDateFormat("h:mm a", Locale.getDefault())
        val dateTimeFormat = SimpleDateFormat("MMM d, h:mm a", Locale.getDefault())

        return when {
            isSameDay(nowCalendar, noteCalendar) -> {
                "Today, ${timeFormat.format(Date(timestampMillis))}"
            }
            isYesterday(nowCalendar, noteCalendar) -> {
                "Yesterday, ${timeFormat.format(Date(timestampMillis))}"
            }
            else -> {
                dateTimeFormat.format(Date(timestampMillis))
            }
        }
    }

    private fun isSameDay(first: Calendar, second: Calendar): Boolean {
        return first.get(Calendar.YEAR) == second.get(Calendar.YEAR) &&
            first.get(Calendar.DAY_OF_YEAR) == second.get(Calendar.DAY_OF_YEAR)
    }

    private fun isYesterday(now: Calendar, note: Calendar): Boolean {
        val yesterday = (now.clone() as Calendar).apply {
            add(Calendar.DAY_OF_YEAR, -1)
        }
        return isSameDay(yesterday, note)
    }

    private companion object {
        const val PREFS_NAME = "voxa_preferences"
        const val KEY_NOTES_JSON = "notes_json"
        const val MAX_NOTE_COUNT = 300
    }
}
