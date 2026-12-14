package com.example.ui.trash

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.model.Note
import com.example.data.pref.AppPrefs
import com.example.data.repository.NoteRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class TrashViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: NoteRepository
    val trashNotes: StateFlow<List<Note>>

    init {
        val db = AppDatabase.getDatabase(application)
        repository = NoteRepository(db.noteDao(), db.groupDao(), AppPrefs(application))
        trashNotes = repository.trashNotes.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            emptyList()
        )
    }

    fun restoreNote(id: Int) {
        viewModelScope.launch {
            repository.restoreNotes(listOf(id))
        }
    }

    fun permanentDeleteNote(id: Int) {
        viewModelScope.launch {
            repository.permanentDeleteNotes(listOf(id))
        }
    }

    fun clearTrash() {
        viewModelScope.launch {
            repository.clearTrash()
        }
    }
}
