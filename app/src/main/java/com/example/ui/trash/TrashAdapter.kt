package com.example.ui.trash

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.data.model.Note
import com.example.databinding.ItemNoteBinding
import com.example.utils.DateFormatterUtils

class TrashAdapter(
    private var notes: List<Note>,
    private val onRestore: (Note) -> Unit,
    private val onDeletePermanent: (Note) -> Unit
) : RecyclerView.Adapter<TrashAdapter.TrashViewHolder>() {

    fun updateNotes(newNotes: List<Note>) {
        notes = newNotes
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TrashViewHolder {
        val binding = ItemNoteBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return TrashViewHolder(binding)
    }

    override fun onBindViewHolder(holder: TrashViewHolder, position: Int) {
        holder.bind(notes[position])
    }

    override fun getItemCount(): Int = notes.size

    inner class TrashViewHolder(private val binding: ItemNoteBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(note: Note) {
            binding.tvTitle.text = note.title.ifBlank { "মুছে ফেলা নোট" }
            binding.tvContentPreview.text = note.content.ifBlank { "কোনো লেখা নেই…" }
            binding.tvDate.text = "মুছে ফেলা হয়েছে: " + DateFormatterUtils.formatBanglaDate(note.updatedAt)

            binding.root.setOnClickListener {
                val context = binding.root.context
                com.google.android.material.dialog.MaterialAlertDialogBuilder(context)
                    .setTitle(note.title.ifBlank { "নোট পরিচালনা" })
                    .setMessage("এই নোটটি নিয়ে আপনি কী করতে চান?")
                    .setPositiveButton("পুনরুদ্ধার") { _, _ -> onRestore(note) }
                    .setNegativeButton("স্থায়ীভাবে মুছুন") { _, _ -> onDeletePermanent(note) }
                    .setNeutralButton("বাতিল", null)
                    .show()
            }
        }
    }
}
