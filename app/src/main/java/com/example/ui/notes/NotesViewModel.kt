package com.example.ui.notes

import android.app.Application
import androidx.appcompat.app.AppCompatDelegate
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.model.Group
import com.example.data.model.Note
import com.example.data.pref.AppPrefs
import com.example.data.repository.NoteRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class NotesViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: NoteRepository
    val appPrefs: AppPrefs

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedGroupId = MutableStateFlow<Int?>(null)
    val selectedGroupId: StateFlow<Int?> = _selectedGroupId.asStateFlow()

    val groups: StateFlow<List<Group>>

    val notes: StateFlow<List<Note>>

    init {
        val db = AppDatabase.getDatabase(application)
        appPrefs = AppPrefs(application)
        repository = NoteRepository(db.noteDao(), db.groupDao(), appPrefs)

        groups = repository.allGroups.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            emptyList()
        )

        notes = _searchQuery.flatMapLatest { query ->
            if (query.isNotBlank()) {
                repository.searchNotes(query)
            } else {
                _selectedGroupId.flatMapLatest { groupId ->
                    if (groupId != null) {
                        repository.getNotesByGroup(groupId)
                    } else {
                        repository.allActiveNotes
                    }
                }
            }
        }.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            emptyList()
        )
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun selectGroup(groupId: Int?) {
        _selectedGroupId.value = groupId
    }

    fun toggleTheme(): Boolean {
        val newMode = !appPrefs.isDarkMode
        appPrefs.isDarkMode = newMode
        AppCompatDelegate.setDefaultNightMode(
            if (newMode) AppCompatDelegate.MODE_NIGHT_YES else AppCompatDelegate.MODE_NIGHT_NO
        )
        return newMode
    }

    fun softDeleteNotes(ids: List<Int>) {
        viewModelScope.launch {
            repository.softDeleteNotes(ids)
        }
    }

    fun hideNotes(ids: List<Int>) {
        viewModelScope.launch {
            repository.setNotesHidden(ids, true)
        }
    }

    fun assignGroupToNotes(ids: List<Int>, groupId: Int?) {
        viewModelScope.launch {
            repository.setNotesGroup(ids, groupId)
        }
    }

    fun addGroup(name: String) {
        viewModelScope.launch {
            repository.insertGroup(name)
        }
    }

    fun updateGroup(group: Group) {
        viewModelScope.launch {
            repository.updateGroup(group)
        }
    }

    fun deleteGroup(group: Group) {
        viewModelScope.launch {
            repository.deleteGroup(group)
        }
    }

    suspend fun exportDataJson(): String {
        val notesList = repository.getAllNotesForExport()
        val groupsList = repository.getAllGroupsForExport()
        return com.example.utils.JsonBackupUtils.exportToJson(notesList, groupsList)
    }

    fun importDataJson(jsonStr: String, onResult: (Boolean, Int) -> Unit) {
        viewModelScope.launch {
            val backup = com.example.utils.JsonBackupUtils.importFromJson(jsonStr)
            if (backup != null) {
                repository.importData(backup.notes, backup.groups)
                onResult(true, backup.notes.size)
            } else {
                onResult(false, 0)
            }
        }
    }
}
