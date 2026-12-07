package dev.sabkit.sabprompter.data

import java.util.UUID

data class RecordingEntry(
    val id: String = UUID.randomUUID().toString(),
    val scriptId: String,
    val scriptTitle: String,
    val scriptContent: String,
    val videoUriString: String,
    val durationMs: Long,
    val recordedAt: Long = System.currentTimeMillis()
)
