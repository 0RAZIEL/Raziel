package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "transcriptions")
data class TranscriptionItem(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val videoName: String,
    val fullText: String,
    val timestampedCaptions: String, // Store as simple newline-separated timestamped text
    val language: String = "en",
    val timestamp: Long = System.currentTimeMillis(),
    val isSynced: Boolean = false
)
