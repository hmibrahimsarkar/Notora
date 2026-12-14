package com.example.utils

import com.example.data.model.Group
import com.example.data.model.Note
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

data class BackupData(
    val version: Int = 1,
    val timestamp: Long = System.currentTimeMillis(),
    val notes: List<Note>,
    val groups: List<Group>
)

object JsonBackupUtils {

    private val gson = Gson()

    fun exportToJson(notes: List<Note>, groups: List<Group>): String {
        val backup = BackupData(notes = notes, groups = groups)
        return gson.toJson(backup)
    }

    fun importFromJson(jsonStr: String): BackupData? {
        return try {
            val type = object : TypeToken<BackupData>() {}.type
            gson.fromJson<BackupData>(jsonStr, type)
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}
