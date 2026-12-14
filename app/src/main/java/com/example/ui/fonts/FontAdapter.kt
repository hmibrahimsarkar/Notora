package com.example.ui.fonts

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.databinding.ItemFontPreviewBinding
import com.example.utils.FontInfo
import com.example.utils.FontManager

class FontAdapter(
    private val fonts: List<FontInfo>,
    private val currentFontId: String,
    private val onFontSelected: (FontInfo) -> Unit
) : RecyclerView.Adapter<FontAdapter.FontViewHolder>() {

    private var selectedId = currentFontId

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FontViewHolder {
        val binding = ItemFontPreviewBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return FontViewHolder(binding)
    }

    override fun onBindViewHolder(holder: FontViewHolder, position: Int) {
        holder.bind(fonts[position])
    }

    override fun getItemCount(): Int = fonts.size

    inner class FontViewHolder(private val binding: ItemFontPreviewBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(fontInfo: FontInfo) {
            val context = binding.root.context
            val tf = FontManager.getTypeface(context, fontInfo.id)

            binding.tvFontName.text = fontInfo.name
            binding.tvFontName.typeface = tf
            binding.tvFontDescription.text = fontInfo.description
            binding.tvFontTag.text = fontInfo.tag

            binding.tvFontSample.text = fontInfo.sampleText
            binding.tvFontSample.typeface = tf

            val isSelected = fontInfo.id == selectedId
            binding.ivSelectedCheck.visibility = if (isSelected) View.VISIBLE else View.GONE
            
            val density = context.resources.displayMetrics.density
            binding.cardFontItem.strokeWidth = if (isSelected) (2.5f * density).toInt() else (1f * density).toInt()
            binding.cardFontItem.strokeColor = if (isSelected) context.getColor(com.example.R.color.primary) else context.getColor(com.example.R.color.card_stroke_light)
            binding.cardFontItem.setCardBackgroundColor(if (isSelected) context.getColor(com.example.R.color.note_color_rose) else context.getColor(com.example.R.color.white))

            binding.root.setOnClickListener {
                selectedId = fontInfo.id
                notifyDataSetChanged()
                onFontSelected(fontInfo)
            }
        }
    }
}
