package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "notes")
data class Note(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val title: String,
    val content: String,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val fontName: String = "default",
    val titleColor: String = "#8B1E3F",
    val noteColor: String = "#FFFDF5",
    val isPinned: Boolean = false,
    val isLocked: Boolean = false,
    val isHidden: Boolean = false,
    val groupId: Int? = null,
    val isDeleted: Boolean = false,
    val isBold: Boolean = false,
    val isItalic: Boolean = false,
    val isUnderline: Boolean = false,
    val isStrikethrough: Boolean = false,
    val textAlign: String = "LEFT",
    val lineBreakMode: String = "LINE_BY_LINE",
    val fontSize: Int = 18,
    val lineSpacing: Float = 1.6f
)
