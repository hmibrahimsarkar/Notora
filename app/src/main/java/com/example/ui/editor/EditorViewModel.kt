package com.example.ui.editor

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.model.Group
import com.example.data.model.Note
import com.example.data.pref.AppPrefs
import com.example.data.repository.NoteRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class EditorViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: NoteRepository
    val appPrefs: AppPrefs

    private val _currentNote = MutableStateFlow<Note?>(null)
    val currentNote: StateFlow<Note?> = _currentNote.asStateFlow()

    val groups: StateFlow<List<Group>>

    private var autoSaveJob: Job? = null
    private var isLoaded = false

    init {
        val db = AppDatabase.getDatabase(application)
        appPrefs = AppPrefs(application)
        repository = NoteRepository(db.noteDao(), db.groupDao(), appPrefs)

        groups = repository.allGroups.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            emptyList()
        )
    }

    fun loadNote(id: Int) {
        if (isLoaded) return
        isLoaded = true
        viewModelScope.launch {
            if (id == 0) {
                // New note
                _currentNote.value = Note(
                    title = "",
                    content = "",
                    fontName = appPrefs.defaultFont,
                    titleColor = "#8B1E3F",
                    noteColor = "#FFFDF5"
                )
            } else {
                val existing = repository.getNoteById(id)
                _currentNote.value = existing ?: Note(title = "", content = "")
            }
        }
    }

    fun onContentChanged(title: String, content: String) {
        val note = _currentNote.value ?: return
        if (note.title == title && note.content == content) return
        
        val updated = note.copy(
            title = title,
            content = content,
            updatedAt = System.currentTimeMillis()
        )
        _currentNote.value = updated

        // 300ms Debounce Auto-Save
        autoSaveJob?.cancel()
        autoSaveJob = viewModelScope.launch {
            delay(300)
            saveCurrentNoteSync()
        }
    }

    fun setFont(fontName: String) {
        val note = _currentNote.value ?: return
        val updated = note.copy(fontName = fontName, updatedAt = System.currentTimeMillis())
        _currentNote.value = updated
        saveCurrentNoteImmediate(updated)
    }

    fun setNoteColor(noteColor: String) {
        val note = _currentNote.value ?: return
        val updated = note.copy(noteColor = noteColor, updatedAt = System.currentTimeMillis())
        _currentNote.value = updated
        saveCurrentNoteImmediate(updated)
    }

    fun setTitleColor(titleColor: String) {
        val note = _currentNote.value ?: return
        val updated = note.copy(titleColor = titleColor, updatedAt = System.currentTimeMillis())
        _currentNote.value = updated
        saveCurrentNoteImmediate(updated)
    }

    fun togglePin() {
        val note = _currentNote.value ?: return
        val updated = note.copy(isPinned = !note.isPinned, updatedAt = System.currentTimeMillis())
        _currentNote.value = updated
        saveCurrentNoteImmediate(updated)
    }

    fun toggleLock() {
        val note = _currentNote.value ?: return
        val updated = note.copy(isLocked = !note.isLocked, updatedAt = System.currentTimeMillis())
        _currentNote.value = updated
        saveCurrentNoteImmediate(updated)
    }

    fun setGroupId(groupId: Int?) {
        val note = _currentNote.value ?: return
        val updated = note.copy(groupId = groupId, updatedAt = System.currentTimeMillis())
        _currentNote.value = updated
        saveCurrentNoteImmediate(updated)
    }

    fun updateTextFormatting(
        isBold: Boolean,
        isItalic: Boolean,
        isUnderline: Boolean,
        isStrikethrough: Boolean,
        textAlign: String,
        lineBreakMode: String,
        fontSize: Int,
        lineSpacing: Float
    ) {
        val note = _currentNote.value ?: return
        val updated = note.copy(
            isBold = isBold,
            isItalic = isItalic,
            isUnderline = isUnderline,
            isStrikethrough = isStrikethrough,
            textAlign = textAlign,
            lineBreakMode = lineBreakMode,
            fontSize = fontSize,
            lineSpacing = lineSpacing,
            updatedAt = System.currentTimeMillis()
        )
        _currentNote.value = updated
        saveCurrentNoteImmediate(updated)
    }

    fun saveCurrentNoteImmediate(noteToSave: Note? = _currentNote.value) {
        val note = noteToSave ?: return
        if (note.title.isBlank() && note.content.isBlank()) return
        viewModelScope.launch {
            val id = repository.saveNote(note)
            if (note.id == 0) {
                _currentNote.value = note.copy(id = id.toInt())
            }
        }
    }

    private suspend fun saveCurrentNoteSync() {
        val note = _currentNote.value ?: return
        if (note.title.isBlank() && note.content.isBlank()) return
        val id = repository.saveNote(note)
        if (note.id == 0) {
            _currentNote.value = note.copy(id = id.toInt())
        }
    }

    fun deleteNote() {
        val note = _currentNote.value ?: return
        if (note.id != 0) {
            viewModelScope.launch {
                repository.softDeleteNotes(listOf(note.id))
            }
        }
    }
}
