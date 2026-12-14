package com.example.ui.notes

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.ActionMode
import android.view.LayoutInflater
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.StaggeredGridLayoutManager
import com.example.R
import com.example.data.model.Group
import com.example.data.model.Note
import com.example.databinding.DialogGroupManagerBinding
import com.example.databinding.DialogPasswordBinding
import com.example.databinding.FragmentNotesListBinding
import com.example.ui.editor.EditorActivity
import com.example.ui.info.InfoActivity
import com.example.ui.groups.GroupAdapter
import com.example.utils.DateFormatterUtils
import com.example.utils.UpdateChecker
import com.google.android.material.chip.Chip
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

import androidx.core.view.GravityCompat

class NotesListFragment : Fragment() {

    private var _binding: FragmentNotesListBinding? = null
    private val binding get() = _binding!!

    private val viewModel: NotesViewModel by viewModels()
    private lateinit var adapter: NotesAdapter
    private var actionMode: ActionMode? = null

    // SAF Json Export & Import launchers
    private val exportJsonLauncher = registerForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        uri?.let {
            lifecycleScope.launch {
                val json = viewModel.exportDataJson()
                requireContext().contentResolver.openOutputStream(it)?.use { stream ->
                    stream.write(json.toByteArray())
                }
                Toast.makeText(requireContext(), "ব্যাকআপ সফলভাবে সেভ হয়েছে", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private val importJsonLauncher = registerForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        uri?.let {
            requireContext().contentResolver.openInputStream(it)?.use { stream ->
                val json = stream.bufferedReader().use { reader -> reader.readText() }
                viewModel.importDataJson(json) { success, count ->
                    if (success) {
                        Toast.makeText(requireContext(), "$count টি নোট সফলভাবে রিস্টোর করা হয়েছে", Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(requireContext(), "ব্যাকআপ ফাইল পড়ার সমস‍্যা হয়েছে", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentNotesListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupToolbar()
        setupRecyclerView()
        setupSearch()
        setupFAB()
        observeData()

        binding.tvTodayDate.text = DateFormatterUtils.getTodayBanglaDate()
    }

    private fun setupToolbar() {
        binding.toolbar.setNavigationOnClickListener {
            binding.drawerLayout.openDrawer(GravityCompat.START)
        }

        binding.navView.setNavigationItemSelectedListener { menuItem ->
            binding.drawerLayout.closeDrawer(GravityCompat.START)
            when (menuItem.itemId) {
                R.id.drawer_all_notes -> {
                    viewModel.selectGroup(null)
                    true
                }
                R.id.drawer_groups -> {
                    showGroupManagerDialog()
                    true
                }
                R.id.drawer_hidden -> {
                    openHiddenNotesWithAuth()
                    true
                }
                R.id.drawer_trash -> {
                    findNavController().navigate(R.id.action_notesList_to_trash)
                    true
                }
                R.id.drawer_theme -> {
                    viewModel.toggleTheme()
                    true
                }
                R.id.drawer_backup -> {
                    showBackupRestoreOptions()
                    true
                }
                R.id.drawer_update -> {
                    showUpdateOptionsDialog()
                    true
                }
                R.id.drawer_about -> {
                    InfoActivity.start(requireContext(), InfoActivity.TAB_ABOUT)
                    true
                }
                R.id.drawer_faq -> {
                    InfoActivity.start(requireContext(), InfoActivity.TAB_FAQ)
                    true
                }
                R.id.drawer_privacy -> {
                    InfoActivity.start(requireContext(), InfoActivity.TAB_PRIVACY)
                    true
                }
                R.id.drawer_terms -> {
                    InfoActivity.start(requireContext(), InfoActivity.TAB_TERMS)
                    true
                }
                else -> false
            }
        }

        binding.toolbar.setOnMenuItemClickListener { menuItem ->
            when (menuItem.itemId) {
                R.id.action_theme -> {
                    viewModel.toggleTheme()
                    true
                }
                R.id.action_groups -> {
                    showGroupManagerDialog()
                    true
                }
                R.id.action_hidden -> {
                    openHiddenNotesWithAuth()
                    true
                }
                R.id.action_trash -> {
                    findNavController().navigate(R.id.action_notesList_to_trash)
                    true
                }
                R.id.action_backup -> {
                    showBackupRestoreOptions()
                    true
                }
                R.id.action_about -> {
                    InfoActivity.start(requireContext(), InfoActivity.TAB_ABOUT)
                    true
                }
                else -> false
            }
        }
    }

    private fun setupRecyclerView() {
        adapter = NotesAdapter(
            onItemClick = { note ->
                if (note.isLocked) {
                    verifyLockPassword {
                        openEditor(note.id)
                    }
                } else {
                    openEditor(note.id)
                }
            },
            onItemLongClick = { _ ->
                startActionMode()
            },
            onSelectionChanged = { count ->
                actionMode?.title = "$count টি সিলেক্টড"
                if (count == 0) actionMode?.finish()
            }
        )

        binding.rvNotes.layoutManager = StaggeredGridLayoutManager(2, StaggeredGridLayoutManager.VERTICAL)
        binding.rvNotes.adapter = adapter
    }

    private fun setupSearch() {
        binding.etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                viewModel.setSearchQuery(s.toString())
            }
            override fun afterTextChanged(s: Editable?) {}
        })
    }

    private fun setupFAB() {
        binding.fabAddNote.setOnClickListener {
            openEditor(0)
        }
    }

    private fun openEditor(noteId: Int) {
        val intent = Intent(requireContext(), EditorActivity::class.java).apply {
            putExtra(EditorActivity.EXTRA_NOTE_ID, noteId)
        }
        startActivity(intent)
    }

    private fun observeData() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.notes.collectLatest { notesList ->
                        adapter.submitList(notesList)
                        binding.tvNoteCount.text = String.format(getString(R.string.note_count_format), notesList.size)
                        binding.layoutEmptyState.visibility = if (notesList.isEmpty()) View.VISIBLE else View.GONE
                    }
                }

                launch {
                    viewModel.groups.collectLatest { groupsList ->
                        adapter.setGroups(groupsList)
                        populateGroupChips(groupsList)
                    }
                }
            }
        }
    }

    private fun populateGroupChips(groups: List<Group>) {
        binding.chipGroupFilters.removeAllViews()

        // "All Notes" chip
        val allChip = Chip(requireContext()).apply {
            text = "সকল নোট"
            isCheckable = true
            isChecked = (viewModel.selectedGroupId.value == null)
            setOnClickListener { viewModel.selectGroup(null) }
        }
        binding.chipGroupFilters.addView(allChip)

        for (g in groups) {
            val chip = Chip(requireContext()).apply {
                text = g.name
                isCheckable = true
                isChecked = (viewModel.selectedGroupId.value == g.id)
                setOnClickListener { viewModel.selectGroup(g.id) }
            }
            binding.chipGroupFilters.addView(chip)
        }
    }

    private fun startActionMode() {
        if (actionMode != null) return
        actionMode = requireActivity().startActionMode(object : ActionMode.Callback {
            override fun onCreateActionMode(mode: ActionMode, menu: Menu): Boolean {
                mode.menuInflater.inflate(R.menu.menu_action_mode, menu)
                return true
            }

            override fun onPrepareActionMode(mode: ActionMode, menu: Menu): Boolean = false

            override fun onActionItemClicked(mode: ActionMode, item: MenuItem): Boolean {
                val selectedList = adapter.selectedIds.toList()
                return when (item.itemId) {
                    R.id.action_select_all -> {
                        adapter.selectAll()
                        true
                    }
                    R.id.action_assign_group -> {
                        showAssignGroupDialog(selectedList) {
                            mode.finish()
                        }
                        true
                    }
                    R.id.action_hide_notes -> {
                        verifyLockPassword {
                            viewModel.hideNotes(selectedList)
                            Toast.makeText(requireContext(), "নোটগুলো হাইড করা হয়েছে", Toast.LENGTH_SHORT).show()
                            mode.finish()
                        }
                        true
                    }
                    R.id.action_delete_notes -> {
                        viewModel.softDeleteNotes(selectedList)
                        Toast.makeText(requireContext(), "নোটগুলো ট্র্যাশে পাঠানো হয়েছে", Toast.LENGTH_SHORT).show()
                        mode.finish()
                        true
                    }
                    else -> false
                }
            }

            override fun onDestroyActionMode(mode: ActionMode) {
                adapter.isSelectionMode = false
                actionMode = null
            }
        })
    }

    private fun showAssignGroupDialog(selectedIds: List<Int>, onComplete: () -> Unit) {
        val groupsList = viewModel.groups.value
        val options = mutableListOf("কোনো গ্রুপ নয়")
        options.addAll(groupsList.map { it.name })

        MaterialAlertDialogBuilder(requireContext())
            .setTitle("গ্রুপ সিলেক্ট করুন")
            .setItems(options.toTypedArray()) { _, which ->
                val selectedGroupId = if (which == 0) null else groupsList[which - 1].id
                viewModel.assignGroupToNotes(selectedIds, selectedGroupId)
                onComplete()
            }
            .show()
    }

    private fun showGroupManagerDialog() {
        val dialogBinding = DialogGroupManagerBinding.inflate(layoutInflater)
        val dialog = MaterialAlertDialogBuilder(requireContext())
            .setView(dialogBinding.root)
            .create()

        var groupAdapter: GroupAdapter? = null
        groupAdapter = GroupAdapter(
            groups = viewModel.groups.value,
            onEdit = { group ->
                showEditGroupDialog(group)
            },
            onDelete = { group ->
                viewModel.deleteGroup(group)
            }
        )
        dialogBinding.rvGroups.adapter = groupAdapter
        dialogBinding.rvGroups.layoutManager = androidx.recyclerview.widget.LinearLayoutManager(requireContext())

        dialogBinding.btnAddGroup.setOnClickListener {
            val name = dialogBinding.etNewGroupName.text.toString().trim()
            if (name.isNotEmpty()) {
                viewModel.addGroup(name)
                dialogBinding.etNewGroupName.setText("")
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.groups.collectLatest { list ->
                groupAdapter.updateGroups(list)
            }
        }

        dialog.show()
    }

    private fun showEditGroupDialog(group: Group) {
        val input = EditText(requireContext()).apply {
            setText(group.name)
        }
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("গ্রুপ রিনেম করুন")
            .setView(input)
            .setPositiveButton("সেভ") { _, _ ->
                val newName = input.text.toString().trim()
                if (newName.isNotEmpty()) {
                    viewModel.updateGroup(group.copy(name = newName))
                }
            }
            .setNegativeButton("বাতিল", null)
            .show()
    }

    private fun openHiddenNotesWithAuth() {
        verifyLockPassword {
            findNavController().navigate(R.id.action_notesList_to_hidden)
        }
    }

    private fun verifyLockPassword(onSuccess: () -> Unit) {
        val prefs = viewModel.appPrefs
        val dialogBinding = DialogPasswordBinding.inflate(layoutInflater)

        if (!prefs.hasPassword()) {
            dialogBinding.tvDialogTitle.text = getString(R.string.set_password)
            MaterialAlertDialogBuilder(requireContext())
                .setView(dialogBinding.root)
                .setPositiveButton("সেট করুন") { _, _ ->
                    val pwd = dialogBinding.etPassword.text.toString().trim()
                    if (pwd.length >= 4) {
                        prefs.savePassword(pwd)
                        Toast.makeText(requireContext(), getString(R.string.password_set_success), Toast.LENGTH_SHORT).show()
                        onSuccess()
                    } else {
                        Toast.makeText(requireContext(), "কমপক্ষে ৪ অক্ষরের পাসওয়ার্ড দিন", Toast.LENGTH_SHORT).show()
                    }
                }
                .setNegativeButton("বাতিল", null)
                .show()
        } else {
            dialogBinding.tvDialogTitle.text = getString(R.string.enter_password)
            MaterialAlertDialogBuilder(requireContext())
                .setView(dialogBinding.root)
                .setPositiveButton("প্রবেশ") { _, _ ->
                    val pwd = dialogBinding.etPassword.text.toString().trim()
                    if (prefs.verifyPassword(pwd)) {
                        onSuccess()
                    } else {
                        Toast.makeText(requireContext(), getString(R.string.password_incorrect), Toast.LENGTH_SHORT).show()
                    }
                }
                .setNegativeButton("বাতিল", null)
                .show()
        }
    }

    private fun showBackupRestoreOptions() {
        val options = arrayOf("নোট ব্যাকআপ নিন (Export JSON)", "ব্যাকআপ ফাইল থেকে রিস্টোর (Import JSON)")
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.title_backup_restore)
            .setItems(options) { _, which ->
                if (which == 0) {
                    exportJsonLauncher.launch("Notora_Backup_${System.currentTimeMillis()}.json")
                } else {
                    importJsonLauncher.launch(arrayOf("application/json"))
                }
            }
            .show()
    }

    private fun showUpdateOptionsDialog() {
        val prefs = viewModel.appPrefs
        val currentRepo = prefs.githubRepo
        val options = arrayOf(
            "নতুন আপডেট পরীক্ষা করুন",
            "গিটহাব রিপোজিটরি পরিবর্তন ($currentRepo)"
        )
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("অ্যাপ আপডেট ও রিলিজ")
            .setItems(options) { _, which ->
                when (which) {
                    0 -> UpdateChecker.checkForUpdate(requireActivity(), isManualCheck = true)
                    1 -> showChangeRepoDialog()
                }
            }
            .setNegativeButton("বাতিল", null)
            .show()
    }

    private fun showChangeRepoDialog() {
        val prefs = viewModel.appPrefs
        val input = EditText(requireContext()).apply {
            setText(prefs.githubRepo)
            hint = "username/repository"
        }
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("গিটহাব রিপোজিটরি সেট করুন")
            .setMessage("GitHub Releases থেকে রিলিজ ও আপডেট তথ্য পাওয়ার জন্য রিপোজিটরির নাম দিন:")
            .setView(input)
            .setPositiveButton("সংরক্ষণ") { _, _ ->
                val newRepo = input.text.toString().trim()
                if (newRepo.isNotEmpty()) {
                    prefs.githubRepo = newRepo
                    Toast.makeText(requireContext(), "রিপোজিটরি সংরক্ষিত হয়েছে", Toast.LENGTH_SHORT).show()
                    UpdateChecker.checkForUpdate(requireActivity(), isManualCheck = true)
                }
            }
            .setNegativeButton("বাতিল", null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
