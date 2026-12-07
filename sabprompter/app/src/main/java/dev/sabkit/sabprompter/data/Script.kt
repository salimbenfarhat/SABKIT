package dev.sabkit.sabprompter.data

import java.util.UUID

data class Script(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val content: String,
    val createdAt: Long = System.currentTimeMillis(),
    val scrollSpeed: Float = 50f, // 1 to 100 scale
    val fontSize: Float = 28f,   // sp
    val isMirrored: Boolean = false
)
