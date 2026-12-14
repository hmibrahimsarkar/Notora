package com.example.ui.editor

import android.text.Editable
import android.text.TextWatcher
import android.widget.EditText
import java.util.ArrayDeque

data class TextSnapshot(
    val title: String,
    val content: String
)

class UndoRedoHelper(
    private val titleEditText: EditText,
    private val contentEditText: EditText
) {
    private val undoStack = ArrayDeque<TextSnapshot>()
    private val redoStack = ArrayDeque<TextSnapshot>()

    private var isUndoOrRedo = false
    private var lastSnapshot: TextSnapshot? = null

    init {
        val watcher = object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                if (isUndoOrRedo) return
                val currentTitle = titleEditText.text.toString()
                val currentContent = contentEditText.text.toString()
                
                // Avoid pushing identical snapshot repeatedly
                if (lastSnapshot == null || lastSnapshot!!.title != currentTitle || lastSnapshot!!.content != currentContent) {
                    lastSnapshot?.let { undoStack.push(it) }
                    lastSnapshot = TextSnapshot(currentTitle, currentContent)
                    redoStack.clear()
                    
                    // Cap stack size at 50
                    if (undoStack.size > 50) {
                        undoStack.removeLast()
                    }
                }
            }
        }

        titleEditText.addTextChangedListener(watcher)
        contentEditText.addTextChangedListener(watcher)
    }

    val canUndo: Boolean
        get() = !undoStack.isEmpty()

    val canRedo: Boolean
        get() = !redoStack.isEmpty()

    fun undo() {
        if (!canUndo) return
        isUndoOrRedo = true
        
        val currentTitle = titleEditText.text.toString()
        val currentContent = contentEditText.text.toString()
        redoStack.push(TextSnapshot(currentTitle, currentContent))

        val previous = undoStack.pop()
        lastSnapshot = previous
        titleEditText.setText(previous.title)
        contentEditText.setText(previous.content)
        
        titleEditText.setSelection(previous.title.length)
        contentEditText.setSelection(previous.content.length)

        isUndoOrRedo = false
    }

    fun redo() {
        if (!canRedo) return
        isUndoOrRedo = true

        val currentTitle = titleEditText.text.toString()
        val currentContent = contentEditText.text.toString()
        undoStack.push(TextSnapshot(currentTitle, currentContent))

        val next = redoStack.pop()
        lastSnapshot = next
        titleEditText.setText(next.title)
        contentEditText.setText(next.content)

        titleEditText.setSelection(next.title.length)
        contentEditText.setSelection(next.content.length)

        isUndoOrRedo = false
    }

    fun setInitialState(title: String, content: String) {
        isUndoOrRedo = true
        lastSnapshot = TextSnapshot(title, content)
        undoStack.clear()
        redoStack.clear()
        isUndoOrRedo = false
    }
}
