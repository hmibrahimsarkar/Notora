package com.example.ui.notes

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.data.model.Group
import com.example.data.model.Note
import com.example.databinding.ItemNoteBinding
import com.example.utils.ColorUtils
import com.example.utils.DateFormatterUtils
import com.example.utils.FontManager

class NotesAdapter(
    private val onItemClick: (Note) -> Unit,
    private val onItemLongClick: (Note) -> Unit,
    private val onSelectionChanged: (Int) -> Unit
) : ListAdapter<Note, NotesAdapter.NoteViewHolder>(NoteDiffCallback()) {

    var isSelectionMode = false
        set(value) {
            field = value
            if (!value) selectedIds.clear()
            notifyDataSetChanged()
        }

    val selectedIds = mutableSetOf<Int>()
    private var groupsMap = mapOf<Int, String>()

    fun setGroups(groups: List<Group>) {
        groupsMap = groups.associate { it.id to it.name }
        notifyDataSetChanged()
    }

    fun toggleSelection(id: Int) {
        if (selectedIds.contains(id)) {
            selectedIds.remove(id)
        } else {
            selectedIds.add(id)
        }
        notifyDataSetChanged()
        onSelectionChanged(selectedIds.size)
    }

    fun selectAll() {
        selectedIds.clear()
        selectedIds.addAll(currentList.map { it.id })
        notifyDataSetChanged()
        onSelectionChanged(selectedIds.size)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NoteViewHolder {
        val binding = ItemNoteBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return NoteViewHolder(binding)
    }

    override fun onBindViewHolder(holder: NoteViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class NoteViewHolder(private val binding: ItemNoteBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(note: Note) {
            binding.tvTitle.text = note.title.ifBlank { "শিরোনামহীন নোট" }
            binding.tvContentPreview.text = note.content.ifBlank { "কোনো লেখা নেই…" }
            binding.tvDate.text = DateFormatterUtils.formatBanglaDate(note.updatedAt)

            // Dynamic Font & Colors
            val context = binding.root.context
            val typeface = FontManager.getTypeface(context, note.fontName)
            binding.tvTitle.typeface = typeface
            binding.tvTitle.setTextColor(ColorUtils.parseColorSafely(note.titleColor, "#C9971F"))

            // Apply style & typeface to content preview
            var style = android.graphics.Typeface.NORMAL
            if (note.isBold && note.isItalic) {
                style = android.graphics.Typeface.BOLD_ITALIC
            } else if (note.isBold) {
                style = android.graphics.Typeface.BOLD
            } else if (note.isItalic) {
                style = android.graphics.Typeface.ITALIC
            }
            binding.tvContentPreview.setTypeface(typeface, style)

            var flags = android.graphics.Paint.ANTI_ALIAS_FLAG
            if (note.isUnderline) flags = flags or android.graphics.Paint.UNDERLINE_TEXT_FLAG
            if (note.isStrikethrough) flags = flags or android.graphics.Paint.STRIKE_THRU_TEXT_FLAG
            binding.tvContentPreview.paintFlags = flags

            binding.tvContentPreview.gravity = when (note.textAlign.uppercase()) {
                "CENTER" -> android.view.Gravity.CENTER_HORIZONTAL
                "RIGHT" -> android.view.Gravity.END
                else -> android.view.Gravity.START
            }

            val bgColor = ColorUtils.parseColorSafely(note.noteColor, "#FFFFFF")
            binding.cardNote.setCardBackgroundColor(bgColor)

            // Pin & Lock Indicators
            binding.ivPin.visibility = if (note.isPinned) View.VISIBLE else View.GONE
            binding.ivLock.visibility = if (note.isLocked) View.VISIBLE else View.GONE

            // Group Chip
            val groupName = note.groupId?.let { groupsMap[it] }
            if (groupName != null) {
                binding.chipGroup.text = groupName
                binding.chipGroup.visibility = View.VISIBLE
            } else {
                binding.chipGroup.visibility = View.GONE
            }

            // Multi-Select Mode
            if (isSelectionMode) {
                binding.cbSelect.visibility = View.VISIBLE
                binding.cbSelect.isChecked = selectedIds.contains(note.id)
            } else {
                binding.cbSelect.visibility = View.GONE
            }

            binding.root.setOnClickListener {
                if (isSelectionMode) {
                    toggleSelection(note.id)
                } else {
                    onItemClick(note)
                }
            }

            binding.root.setOnLongClickListener {
                if (!isSelectionMode) {
                    isSelectionMode = true
                    toggleSelection(note.id)
                    onItemLongClick(note)
                }
                true
            }
        }
    }

    class NoteDiffCallback : DiffUtil.ItemCallback<Note>() {
        override fun areItemsTheSame(oldItem: Note, newItem: Note): Boolean = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: Note, newItem: Note): Boolean = oldItem == newItem
    }
}
