package com.example.ui.editor

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.util.TypedValue
import android.view.Gravity
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.MenuItem
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.R
import com.example.databinding.ActivityEditorBinding
import com.example.databinding.BottomSheetColorsBinding
import com.example.databinding.BottomSheetFontsBinding
import com.example.databinding.DialogPasswordBinding
import com.example.databinding.ItemColorSwatchBinding
import com.example.ui.fonts.FontAdapter
import com.example.utils.ColorUtils
import com.example.utils.FontManager
import com.example.utils.PdfExporter
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

import androidx.appcompat.widget.PopupMenu
import com.example.ui.editor.dialogs.ColorPickerBottomSheetHelper
import com.example.ui.editor.dialogs.ColorTarget
import com.example.ui.editor.dialogs.FontSelectorBottomSheetHelper
import com.example.utils.DateFormatterUtils

class EditorActivity : AppCompatActivity() {

    private lateinit var binding: ActivityEditorBinding
    private val viewModel: EditorViewModel by viewModels()
    private lateinit var undoRedoHelper: UndoRedoHelper

    // SAF PDF Launcher
    private val exportPdfLauncher = registerForActivityResult(
        ActivityResultContracts.CreateDocument("application/pdf")
    ) { uri ->
        uri?.let {
            val note = viewModel.currentNote.value ?: return@let
            contentResolver.openOutputStream(it)?.use { stream ->
                val success = PdfExporter.exportNoteToPdf(this, note, stream)
                if (success) {
                    Toast.makeText(this, "PDF এক্সপোর্ট সম্পন্ন হয়েছে", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(this, "PDF তৈরি করতে সমস্যা হয়েছে", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEditorBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val noteId = intent.getIntExtra(EXTRA_NOTE_ID, 0)
        viewModel.loadNote(noteId)

        setupToolbar()
        setupUndoRedo()
        setupTextWatchers()
        setupBottomBar()
        observeNote()
    }

    private fun setupToolbar() {
        binding.btnBack.setOnClickListener {
            saveAndFinish()
        }

        binding.btnUndo.setOnClickListener {
            undoRedoHelper.undo()
        }

        binding.btnRedo.setOnClickListener {
            undoRedoHelper.redo()
        }

        binding.btnOverflowMenu.setOnClickListener { view ->
            showOverflowPopupMenu(view)
        }

        binding.fabSave.setOnClickListener {
            saveAndFinish()
        }
    }

    private fun showOverflowPopupMenu(anchorView: View) {
        val popup = PopupMenu(this, anchorView)
        popup.menuInflater.inflate(R.menu.menu_editor, popup.menu)
        popup.setOnMenuItemClickListener { menuItem ->
            when (menuItem.itemId) {
                R.id.action_copy -> {
                    copyToClipboard()
                    true
                }
                R.id.action_share -> {
                    shareNoteText()
                    true
                }
                R.id.action_pdf -> {
                    val note = viewModel.currentNote.value
                    val fileName = (note?.title?.ifBlank { "নোট" } ?: "নোট") + ".pdf"
                    exportPdfLauncher.launch(fileName)
                    true
                }
                R.id.action_group -> {
                    showGroupSelectionDialog()
                    true
                }
                R.id.action_delete -> {
                    viewModel.deleteNote()
                    Toast.makeText(this, "নোটটি ট্র্যাশে সরানো হয়েছে", Toast.LENGTH_SHORT).show()
                    finish()
                    true
                }
                else -> false
            }
        }
        popup.show()
    }

    private fun setupUndoRedo() {
        undoRedoHelper = UndoRedoHelper(binding.etTitle, binding.etContent)
    }

    private fun setupTextWatchers() {
        val watcher = object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                val title = binding.etTitle.text.toString()
                val content = binding.etContent.text.toString()
                viewModel.onContentChanged(title, content)
                updateWordCount(content)
            }
            override fun afterTextChanged(s: Editable?) {}
        }

        binding.etTitle.addTextChangedListener(watcher)
        binding.etContent.addTextChangedListener(watcher)
    }

    private fun toBengaliDigits(number: String): String {
        val enDigits = charArrayOf('0', '1', '2', '3', '4', '5', '6', '7', '8', '9')
        val bnDigits = charArrayOf('০', '১', '২', '৩', '৪', '৫', '৬', '৭', '৮', '৯')
        var result = number
        for (i in 0..9) {
            result = result.replace(enDigits[i], bnDigits[i])
        }
        return result
    }

    private fun updateWordCount(content: String) {
        val trimmed = content.trim()
        val wordCount = if (trimmed.isEmpty()) 0 else trimmed.split("\\s+".toRegex()).size
        val charCount = content.length

        val wordStr = toBengaliDigits(wordCount.toString())
        val charStr = toBengaliDigits(charCount.toString())
        binding.tvEditorWordCount.text = "$wordStr শব্দ | $charStr অক্ষর"
    }

    private fun setupBottomBar() {
        binding.btnFormatAa.setOnClickListener {
            showTextFormatDialog()
        }

        binding.btnFont.setOnClickListener {
            showFontPickerBottomSheet()
        }

        binding.btnColor.setOnClickListener {
            showColorPickerBottomSheet()
        }

        binding.btnPin.setOnClickListener {
            viewModel.togglePin()
        }

        binding.btnLock.setOnClickListener {
            verifyOrSetPassword {
                viewModel.toggleLock()
            }
        }
    }

    private fun showTextFormatDialog() {
        val note = viewModel.currentNote.value ?: return
        showTextFormatBottomSheet(
            context = this,
            initialBold = note.isBold,
            initialItalic = note.isItalic,
            initialUnderline = note.isUnderline,
            initialStrikethrough = note.isStrikethrough,
            initialTextAlign = note.textAlign,
            initialLineBreakMode = note.lineBreakMode,
            initialFontSize = note.fontSize,
            initialLineSpacing = note.lineSpacing,
            onFormatChanged = { b, i, u, s, align, breakMode, size, spacing ->
                viewModel.updateTextFormatting(b, i, u, s, align, breakMode, size, spacing)
            }
        )
    }

    private fun observeNote() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.currentNote.collectLatest { note ->
                    note ?: return@collectLatest

                    if (binding.etTitle.text.toString() != note.title) {
                        binding.etTitle.setText(note.title)
                    }
                    if (binding.etContent.text.toString() != note.content) {
                        binding.etContent.setText(note.content)
                    }

                    val dateMs = if (note.updatedAt > 0) note.updatedAt else System.currentTimeMillis()
                    binding.tvEditorDate.text = DateFormatterUtils.formatFullBanglaDateTime(dateMs)

                    undoRedoHelper.setInitialState(note.title, note.content)
                    applyStyling(
                        fontName = note.fontName,
                        titleColorHex = note.titleColor,
                        noteColorHex = note.noteColor,
                        isPinned = note.isPinned,
                        isLocked = note.isLocked,
                        isBold = note.isBold,
                        isItalic = note.isItalic,
                        isUnderline = note.isUnderline,
                        isStrikethrough = note.isStrikethrough,
                        textAlign = note.textAlign,
                        lineBreakMode = note.lineBreakMode,
                        fontSize = note.fontSize,
                        lineSpacing = note.lineSpacing
                    )
                }
            }
        }
    }

    private fun applyStyling(
        fontName: String,
        titleColorHex: String,
        noteColorHex: String,
        isPinned: Boolean,
        isLocked: Boolean,
        isBold: Boolean = false,
        isItalic: Boolean = false,
        isUnderline: Boolean = false,
        isStrikethrough: Boolean = false,
        textAlign: String = "LEFT",
        lineBreakMode: String = "LINE_BY_LINE",
        fontSize: Int = 18,
        lineSpacing: Float = 1.6f
    ) {
        val typeface = FontManager.getTypeface(this, fontName)
        binding.etTitle.typeface = typeface

        var style = Typeface.NORMAL
        if (isBold && isItalic) {
            style = Typeface.BOLD_ITALIC
        } else if (isBold) {
            style = Typeface.BOLD
        } else if (isItalic) {
            style = Typeface.ITALIC
        }
        binding.etContent.setTypeface(typeface, style)

        var flags = Paint.ANTI_ALIAS_FLAG
        if (isUnderline) flags = flags or Paint.UNDERLINE_TEXT_FLAG
        if (isStrikethrough) flags = flags or Paint.STRIKE_THRU_TEXT_FLAG
        binding.etContent.paintFlags = flags

        binding.etContent.gravity = when (textAlign.uppercase()) {
            "CENTER" -> Gravity.TOP or Gravity.CENTER_HORIZONTAL
            "RIGHT" -> Gravity.TOP or Gravity.END
            else -> Gravity.TOP or Gravity.START
        }

        binding.etContent.setTextSize(TypedValue.COMPLEX_UNIT_SP, fontSize.toFloat())
        binding.etContent.setLineSpacing(0f, lineSpacing)

        when (lineBreakMode) {
            "OFF" -> binding.etContent.setHorizontallyScrolling(true)
            else -> binding.etContent.setHorizontallyScrolling(false)
        }

        val parsedTitleColor = ColorUtils.parseColorSafely(titleColorHex, "#C9971F")
        binding.etTitle.setTextColor(parsedTitleColor)

        if (noteColorHex.isNotBlank() && noteColorHex != "#FFFFFF" && noteColorHex != "#FFFDF6") {
            val parsedCardColor = ColorUtils.parseColorSafely(noteColorHex, "#FFFDF6")
            binding.cardPaperCanvas.setCardBackgroundColor(parsedCardColor)
        }

        val activeColor = getColor(R.color.amber_accent)
        val defaultIconColor = getColor(R.color.primary)

        binding.btnPin.setColorFilter(if (isPinned) activeColor else defaultIconColor)
        binding.btnLock.setColorFilter(if (isLocked) activeColor else defaultIconColor)

        updateWordCount(binding.etContent.text.toString())
    }

    private fun showFontPickerBottomSheet() {
        val currentNote = viewModel.currentNote.value
        val currentFont = currentNote?.fontName ?: "default"
        val sampleSnippet = currentNote?.title.orEmpty().ifBlank { currentNote?.content.orEmpty() }

        FontSelectorBottomSheetHelper.show(
            context = this,
            initialFontId = currentFont,
            sampleSnippet = sampleSnippet,
            onFontSelected = { fontId ->
                viewModel.setFont(fontId)
            }
        )
    }

    private fun showColorPickerBottomSheet() {
        val currentNote = viewModel.currentNote.value
        val selectedNoteColor = currentNote?.noteColor ?: "#FFFDF5"
        val selectedTitleColor = currentNote?.titleColor ?: "#D4A017"

        ColorPickerBottomSheetHelper.show(
            context = this,
            initialTitleColor = selectedTitleColor,
            initialContentColor = selectedNoteColor,
            onColorSelected = { target, hex ->
                if (target == ColorTarget.TITLE) {
                    viewModel.setTitleColor(hex)
                } else {
                    viewModel.setNoteColor(hex)
                }
            }
        )
    }

    private fun showGroupSelectionDialog() {
        val groupsList = viewModel.groups.value
        val options = mutableListOf("কোনো গ্রুপ নয়")
        options.addAll(groupsList.map { it.name })

        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.select_group)
            .setItems(options.toTypedArray()) { _, which ->
                val selectedGroupId = if (which == 0) null else groupsList[which - 1].id
                viewModel.setGroupId(selectedGroupId)
            }
            .show()
    }

    private fun verifyOrSetPassword(onSuccess: () -> Unit) {
        val prefs = viewModel.appPrefs
        val dialogBinding = DialogPasswordBinding.inflate(layoutInflater)

        if (!prefs.hasPassword()) {
            dialogBinding.tvDialogTitle.text = getString(R.string.set_password)
            MaterialAlertDialogBuilder(this)
                .setView(dialogBinding.root)
                .setPositiveButton("সেট করুন") { _, _ ->
                    val pwd = dialogBinding.etPassword.text.toString().trim()
                    if (pwd.length >= 4) {
                        prefs.savePassword(pwd)
                        Toast.makeText(this, getString(R.string.password_set_success), Toast.LENGTH_SHORT).show()
                        onSuccess()
                    } else {
                        Toast.makeText(this, "কমপক্ষে ৪ অক্ষরের পাসওয়ার্ড দিন", Toast.LENGTH_SHORT).show()
                    }
                }
                .setNegativeButton("বাতিল", null)
                .show()
        } else {
            onSuccess()
        }
    }

    private fun copyToClipboard() {
        val title = binding.etTitle.text.toString()
        val content = binding.etContent.text.toString()
        val textToCopy = "$title\n\n$content"

        val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val clip = ClipData.newPlainText("Notora Note", textToCopy)
        clipboard.setPrimaryClip(clip)
        Toast.makeText(this, "নোট ক্লিপবোর্ডে কপি করা হয়েছে", Toast.LENGTH_SHORT).show()
    }

    private fun shareNoteText() {
        val title = binding.etTitle.text.toString()
        val content = binding.etContent.text.toString()
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, title)
            putExtra(Intent.EXTRA_TEXT, "$title\n\n$content\n\n— Notora থেকে শেয়ারকৃত")
        }
        startActivity(Intent.createChooser(shareIntent, "শেয়ার করুন"))
    }

    private fun saveAndFinish() {
        viewModel.saveCurrentNoteImmediate()
        finish()
    }

    override fun onBackPressed() {
        saveAndFinish()
        super.onBackPressed()
    }

    companion object {
        const val EXTRA_NOTE_ID = "extra_note_id"
    }
}

private val Int.dp: Int
    get() = (this * android.content.res.Resources.getSystem().displayMetrics.density).toInt()
