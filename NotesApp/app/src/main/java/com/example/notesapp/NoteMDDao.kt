package com.example.notesapplication


import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface NoteMDDao {
    @Query("SELECT * FROM notes_md ORDER BY date DESC")
    fun getAllNotes(): Flow<List<NoteMD>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(note: NoteMD)

    @Update
    suspend fun update(note: NoteMD)

    @Delete
    suspend fun delete(note: NoteMD)
}
