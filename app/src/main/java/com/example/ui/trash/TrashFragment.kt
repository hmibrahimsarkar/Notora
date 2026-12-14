package com.example.ui.trash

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
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.R
import com.example.databinding.FragmentTrashBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class TrashFragment : Fragment() {

    private var _binding: FragmentTrashBinding? = null
    private val binding get() = _binding!!

    private val viewModel: TrashViewModel by viewModels()
    private lateinit var adapter: TrashAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentTrashBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.toolbarTrash.setNavigationOnClickListener {
            findNavController().navigateUp()
        }

        binding.toolbarTrash.setOnMenuItemClickListener { menuItem ->
            if (menuItem.itemId == R.id.action_clear_trash) {
                MaterialAlertDialogBuilder(requireContext())
                    .setTitle("ট্র্যাশ খালি করুন")
                    .setMessage("আপনি কি ট্র্যাশের সব নোট স্থায়ীভাবে মুছে ফেলতে চান?")
                    .setPositiveButton("হ্যাঁ, ডিলিট করুন") { _, _ ->
                        viewModel.clearTrash()
                        Toast.makeText(requireContext(), "ট্র্যাশ খালি করা হয়েছে", Toast.LENGTH_SHORT).show()
                    }
                    .setNegativeButton("বাতিল", null)
                    .show()
                true
            } else false
        }

        adapter = TrashAdapter(
            notes = emptyList(),
            onRestore = { note ->
                viewModel.restoreNote(note.id)
                Toast.makeText(requireContext(), "নোটটি পুনরুদ্ধার করা হয়েছে", Toast.LENGTH_SHORT).show()
            },
            onDeletePermanent = { note ->
                viewModel.permanentDeleteNote(note.id)
                Toast.makeText(requireContext(), "নোটটি স্থায়ীভাবে মোছা হয়েছে", Toast.LENGTH_SHORT).show()
            }
        )

        binding.rvTrash.layoutManager = LinearLayoutManager(requireContext())
        binding.rvTrash.adapter = adapter

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.trashNotes.collectLatest { list ->
                    adapter.updateNotes(list)
                    binding.layoutEmptyTrash.visibility = if (list.isEmpty()) View.VISIBLE else View.GONE
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
