package com.example.notesapplication

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "notes_md")
data class NoteMD(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val content: String,
    val date: String,
    val isImportant: Boolean = false
)