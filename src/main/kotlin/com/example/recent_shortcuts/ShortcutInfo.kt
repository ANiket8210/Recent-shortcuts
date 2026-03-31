package com.example.recent_shortcuts

import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter

/**
 * Data class representing information about a keyboard shortcut that was used.
 */
data class ShortcutInfo(
    val actionId: String,
    val actionText: String,
    val shortcutText: String,
    val timestampMillis: Long = System.currentTimeMillis()
) {
    val timestamp: LocalDateTime
        get() = LocalDateTime.ofInstant(Instant.ofEpochMilli(timestampMillis), ZoneId.systemDefault())

    fun getFormattedTime(): String {
        return timestamp.format(DateTimeFormatter.ofPattern("HH:mm:ss"))
    }
}

