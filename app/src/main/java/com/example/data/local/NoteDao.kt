package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.Note
import kotlinx.coroutines.flow.Flow

@Dao
interface NoteDao {

    @Query("SELECT * FROM notes WHERE isHidden = 0 AND isDeleted = 0 ORDER BY isPinned DESC, updatedAt DESC")
    fun getAllActiveNotes(): Flow<List<Note>>

    @Query("SELECT * FROM notes WHERE isHidden = 0 AND isDeleted = 0 AND (title LIKE '%' || :query || '%' OR content LIKE '%' || :query || '%') ORDER BY isPinned DESC, updatedAt DESC")
    fun searchActiveNotes(query: String): Flow<List<Note>>

    @Query("SELECT * FROM notes WHERE isHidden = 0 AND isDeleted = 0 AND groupId = :groupId ORDER BY isPinned DESC, updatedAt DESC")
    fun getActiveNotesByGroup(groupId: Int): Flow<List<Note>>

    @Query("SELECT * FROM notes WHERE isHidden = 1 AND isDeleted = 0 ORDER BY updatedAt DESC")
    fun getHiddenNotes(): Flow<List<Note>>

    @Query("SELECT * FROM notes WHERE isDeleted = 1 ORDER BY updatedAt DESC")
    fun getTrashNotes(): Flow<List<Note>>

    @Query("SELECT * FROM notes WHERE id = :id LIMIT 1")
    suspend fun getNoteById(id: Int): Note?

    @Query("SELECT * FROM notes WHERE id = :id LIMIT 1")
    fun getNoteByIdFlow(id: Int): Flow<Note?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNote(note: Note): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(notes: List<Note>)

    @Update
    suspend fun updateNote(note: Note)

    @Delete
    suspend fun deleteNote(note: Note)

    @Query("UPDATE notes SET isDeleted = 1, updatedAt = :updatedAt WHERE id IN (:ids)")
    suspend fun softDeleteNotes(ids: List<Int>, updatedAt: Long = System.currentTimeMillis())

    @Query("UPDATE notes SET isDeleted = 0, updatedAt = :updatedAt WHERE id IN (:ids)")
    suspend fun restoreNotes(ids: List<Int>, updatedAt: Long = System.currentTimeMillis())

    @Query("DELETE FROM notes WHERE id IN (:ids)")
    suspend fun permanentDeleteNotes(ids: List<Int>)

    @Query("DELETE FROM notes WHERE isDeleted = 1")
    suspend fun clearTrash()

    @Query("UPDATE notes SET isHidden = :hide, updatedAt = :updatedAt WHERE id IN (:ids)")
    suspend fun setNotesHidden(ids: List<Int>, hide: Boolean, updatedAt: Long = System.currentTimeMillis())

    @Query("UPDATE notes SET groupId = :groupId, updatedAt = :updatedAt WHERE id IN (:ids)")
    suspend fun setNotesGroup(ids: List<Int>, groupId: Int?, updatedAt: Long = System.currentTimeMillis())

    @Query("SELECT * FROM notes WHERE isDeleted = 0")
    suspend fun getAllNonDeletedNotesSync(): List<Note>
}
