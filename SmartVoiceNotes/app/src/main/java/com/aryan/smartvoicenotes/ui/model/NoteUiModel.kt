package com.aryan.smartvoicenotes.ui.model

data class NoteUiModel(
    val id: String,
    val text: String,
    val timestamp: String,
    val createdAtMillis: Long
) {
    val preview: String
        get() = text
            .replace("\n", " ")
            .replace(Regex("\\s+"), " ")
            .trim()
}
