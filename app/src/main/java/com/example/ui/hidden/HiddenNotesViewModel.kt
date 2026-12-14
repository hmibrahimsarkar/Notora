package com.example.ui.hidden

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

class HiddenNotesViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: NoteRepository
    val hiddenNotes: StateFlow<List<Note>>

    init {
        val db = AppDatabase.getDatabase(application)
        repository = NoteRepository(db.noteDao(), db.groupDao(), AppPrefs(application))
        hiddenNotes = repository.hiddenNotes.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            emptyList()
        )
    }

    fun unhideNote(id: Int) {
        viewModelScope.launch {
            repository.setNotesHidden(listOf(id), false)
        }
    }

    fun deleteNote(id: Int) {
        viewModelScope.launch {
            repository.softDeleteNotes(listOf(id))
        }
    }
}
