package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "notes")
data class Note(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val content: String,
    val timestamp: Long = System.currentTimeMillis(),
    val language: String = "en",
    val fontSize: Float = 16f,
    val themeName: String = "Cosmic Dark",
    val voiceName: String = "Default",
    val voicePitch: Float = 1.0f,
    val voiceRate: Float = 1.0f,
    val isSynced: Boolean = false
)
