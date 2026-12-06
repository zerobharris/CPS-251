package com.example.notesapplication

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [NoteMD::class], version = 1, exportSchema = false)
abstract class NoteMDDatabase : RoomDatabase() {
    abstract fun noteMDDao(): NoteMDDao

    companion object {
        @Volatile
        private var INSTANCE: NoteMDDatabase? = null

        fun getDatabase(context: Context): NoteMDDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    NoteMDDatabase::class.java,
                    "note_md_db"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}