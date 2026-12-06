package com.example.notesapplication

import android.app.Application
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class NoteMDViewModel(private val repository: NoteMDRepository) : ViewModel() {
    val notes: StateFlow<List<NoteMD>> = repository.allNotes.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )

    fun addNote(title: String, content: String, date: String, isImportant: Boolean = false) {
        viewModelScope.launch {
            repository.insert(NoteMD(title = title, content = content, date = date, isImportant = isImportant))
        }
    }

    fun updateNote(note: NoteMD) {
        viewModelScope.launch {
            repository.update(note)
        }
    }

    fun deleteNote(note: NoteMD) {
        viewModelScope.launch {
            repository.delete(note)
        }
    }

    companion object {
        fun provideFactory(application: Application): ViewModelProvider.Factory {
            return NoteMDViewModelFactory(NoteMDRepository(NoteMDDatabase.getDatabase(application).noteMDDao()))
        }
    }
}

class NoteMDViewModelFactory(private val repository: NoteMDRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(NoteMDViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return NoteMDViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}































