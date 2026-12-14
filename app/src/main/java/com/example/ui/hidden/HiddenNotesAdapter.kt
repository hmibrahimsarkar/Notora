package com.example.ui.hidden

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.data.model.Note
import com.example.databinding.ItemNoteBinding
import com.example.utils.DateFormatterUtils

class HiddenNotesAdapter(
    private var notes: List<Note>,
    private val onNoteClick: (Note) -> Unit,
    private val onUnhide: (Note) -> Unit,
    private val onDelete: (Note) -> Unit
) : RecyclerView.Adapter<HiddenNotesAdapter.HiddenViewHolder>() {

    fun updateNotes(newNotes: List<Note>) {
        notes = newNotes
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HiddenViewHolder {
        val binding = ItemNoteBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return HiddenViewHolder(binding)
    }

    override fun onBindViewHolder(holder: HiddenViewHolder, position: Int) {
        holder.bind(notes[position])
    }

    override fun getItemCount(): Int = notes.size

    inner class HiddenViewHolder(private val binding: ItemNoteBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(note: Note) {
            binding.tvTitle.text = note.title.ifBlank { "গোপন নোট" }
            binding.tvContentPreview.text = note.content.ifBlank { "কোনো লেখা নেই…" }
            binding.tvDate.text = DateFormatterUtils.formatBanglaDate(note.updatedAt)

            binding.root.setOnClickListener {
                val context = binding.root.context
                val options = arrayOf("সম্পাদনা / দেখুন", "প্রকাশ করুন (Unhide)", "ট্র্যাশে ফেলুন")
                com.google.android.material.dialog.MaterialAlertDialogBuilder(context)
                    .setTitle(note.title.ifBlank { "গোপন নোট অপশন" })
                    .setItems(options) { _, which ->
                        when (which) {
                            0 -> onNoteClick(note)
                            1 -> onUnhide(note)
                            2 -> onDelete(note)
                        }
                    }
                    .show()
            }
        }
    }
}
