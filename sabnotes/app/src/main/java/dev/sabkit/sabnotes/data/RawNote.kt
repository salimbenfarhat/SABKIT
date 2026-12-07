package dev.sabkit.sabnotes.data

import java.util.UUID

enum class NoteStatus {
    INBOX,
    PROCESSED,
    ARCHIVED
}

data class RawNote(
    val id: String = UUID.randomUUID().toString(),
    val content: String,
    val createdAt: Long = System.currentTimeMillis(),
    val status: NoteStatus = NoteStatus.INBOX,
    val tags: List<String> = emptyList()
)
