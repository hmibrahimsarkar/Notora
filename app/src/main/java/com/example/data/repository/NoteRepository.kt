package com.example.data.repository

import com.example.data.local.GroupDao
import com.example.data.local.NoteDao
import com.example.data.model.Group
import com.example.data.model.Note
import com.example.data.pref.AppPrefs
import kotlinx.coroutines.flow.Flow

class NoteRepository(
    private val noteDao: NoteDao,
    private val groupDao: GroupDao,
    val appPrefs: AppPrefs
) {
    val allActiveNotes: Flow<List<Note>> = noteDao.getAllActiveNotes()
    val allGroups: Flow<List<Group>> = groupDao.getAllGroups()
    val hiddenNotes: Flow<List<Note>> = noteDao.getHiddenNotes()
    val trashNotes: Flow<List<Note>> = noteDao.getTrashNotes()

    fun searchNotes(query: String): Flow<List<Note>> {
        return noteDao.searchActiveNotes(query)
    }

    fun getNotesByGroup(groupId: Int): Flow<List<Note>> {
        return noteDao.getActiveNotesByGroup(groupId)
    }

    suspend fun getNoteById(id: Int): Note? {
        return noteDao.getNoteById(id)
    }

    fun getNoteByIdFlow(id: Int): Flow<Note?> {
        return noteDao.getNoteByIdFlow(id)
    }

    suspend fun saveNote(note: Note): Long {
        return if (note.id == 0) {
            noteDao.insertNote(note)
        } else {
            noteDao.updateNote(note)
            note.id.toLong()
        }
    }

    suspend fun insertNote(note: Note): Long = noteDao.insertNote(note)

    suspend fun updateNote(note: Note) = noteDao.updateNote(note)

    suspend fun softDeleteNotes(ids: List<Int>) = noteDao.softDeleteNotes(ids)

    suspend fun restoreNotes(ids: List<Int>) = noteDao.restoreNotes(ids)

    suspend fun permanentDeleteNotes(ids: List<Int>) = noteDao.permanentDeleteNotes(ids)

    suspend fun clearTrash() = noteDao.clearTrash()

    suspend fun setNotesHidden(ids: List<Int>, hide: Boolean) = noteDao.setNotesHidden(ids, hide)

    suspend fun setNotesGroup(ids: List<Int>, groupId: Int?) = noteDao.setNotesGroup(ids, groupId)

    // Group actions
    suspend fun insertGroup(name: String): Long = groupDao.insertGroup(Group(name = name))

    suspend fun updateGroup(group: Group) = groupDao.updateGroup(group)

    suspend fun deleteGroup(group: Group) = groupDao.deleteGroup(group)

    // Backup & Restore
    suspend fun getAllNotesForExport(): List<Note> = noteDao.getAllNonDeletedNotesSync()
    suspend fun getAllGroupsForExport(): List<Group> = groupDao.getAllGroupsSync()

    suspend fun importData(notes: List<Note>, groups: List<Group>) {
        groupDao.insertAll(groups)
        noteDao.insertAll(notes)
    }
}
