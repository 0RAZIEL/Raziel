package com.example.data

import kotlinx.coroutines.flow.Flow

class AppRepository(private val appDao: AppDao) {
    val allNotes: Flow<List<Note>> = appDao.getAllNotes()
    val allTranscriptions: Flow<List<TranscriptionItem>> = appDao.getAllTranscriptions()

    suspend fun getNoteById(id: Int): Note? = appDao.getNoteById(id)

    suspend fun insertNote(note: Note): Long = appDao.insertNote(note)

    suspend fun deleteNote(note: Note) = appDao.deleteNote(note)

    suspend fun insertTranscription(item: TranscriptionItem): Long = appDao.insertTranscription(item)

    suspend fun deleteTranscription(item: TranscriptionItem) = appDao.deleteTranscription(item)
}
