package com.example.notesapplication

import kotlinx.coroutines.flow.Flow

class NoteMDRepository(private val noteMDDao: NoteMDDao) {
    val allNotes: Flow<List<NoteMD>> = noteMDDao.getAllNotes()

    suspend fun insert(note: NoteMD) = noteMDDao.insert(note)

    suspend fun update(note: NoteMD) = noteMDDao.update(note)

    suspend fun delete(note: NoteMD) = noteMDDao.delete(note)
}