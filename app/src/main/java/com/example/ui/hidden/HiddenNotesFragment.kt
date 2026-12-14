package com.example.ui.hidden

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.StaggeredGridLayoutManager
import com.example.databinding.FragmentHiddenNotesBinding
import com.example.ui.editor.EditorActivity
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class HiddenNotesFragment : Fragment() {

    private var _binding: FragmentHiddenNotesBinding? = null
    private val binding get() = _binding!!

    private val viewModel: HiddenNotesViewModel by viewModels()
    private lateinit var adapter: HiddenNotesAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHiddenNotesBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.toolbarHidden.setNavigationOnClickListener {
            findNavController().navigateUp()
        }

        adapter = HiddenNotesAdapter(
            notes = emptyList(),
            onNoteClick = { note ->
                val intent = Intent(requireContext(), EditorActivity::class.java).apply {
                    putExtra(EditorActivity.EXTRA_NOTE_ID, note.id)
                }
                startActivity(intent)
            },
            onUnhide = { note ->
                viewModel.unhideNote(note.id)
                Toast.makeText(requireContext(), "নোটটি প্রকাশ করা হয়েছে", Toast.LENGTH_SHORT).show()
            },
            onDelete = { note ->
                viewModel.deleteNote(note.id)
                Toast.makeText(requireContext(), "নোটটি ট্র্যাশে পাঠানো হয়েছে", Toast.LENGTH_SHORT).show()
            }
        )

        binding.rvHidden.layoutManager = StaggeredGridLayoutManager(2, StaggeredGridLayoutManager.VERTICAL)
        binding.rvHidden.adapter = adapter

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.hiddenNotes.collectLatest { list ->
                    adapter.updateNotes(list)
                    binding.layoutEmptyHidden.visibility = if (list.isEmpty()) View.VISIBLE else View.GONE
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
