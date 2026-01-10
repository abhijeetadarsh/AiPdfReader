package com.example.aipdfreader.features.home

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.aipdfreader.data.database.entities.PdfDocument
import com.example.aipdfreader.databinding.FragmentHomeBinding
import com.example.aipdfreader.features.home.adapters.PdfListAdapter
import com.example.aipdfreader.utils.hasReadPermission
import com.example.aipdfreader.utils.showToast
import kotlinx.coroutines.launch

class HomeFragment : Fragment() {
    
    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!
    
    private val viewModel: HomeViewModel by viewModels {
        HomeViewModelFactory(requireContext())
    }
    
    private lateinit var pdfAdapter: PdfListAdapter
    
    private val openPdfLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            result.data?.data?.let { uri ->
                // Take persistent URI permissions so we can access the file later
                try {
                    requireContext().contentResolver.takePersistableUriPermission(
                        uri,
                        Intent.FLAG_GRANT_READ_URI_PERMISSION
                    )
                    viewModel.addPdfDocument(uri, requireContext())
                } catch (e: SecurityException) {
                    showToast("Could not get permission to access file")
                }
            }
        }
    }
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        setupRecyclerView()
        setupObservers()
        setupClickListeners()
    }
    
    private fun setupRecyclerView() {
        pdfAdapter = PdfListAdapter { document ->
            openPdfViewer(document.uri)
        }
        
        binding.recyclerViewPdfs.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = pdfAdapter
        }
    }
    
    private fun setupObservers() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.pdfDocuments.collect { documents ->
                if (documents.isEmpty()) {
                    binding.emptyState.visibility = View.VISIBLE
                    binding.recyclerViewPdfs.visibility = View.GONE
                } else {
                    binding.emptyState.visibility = View.GONE
                    binding.recyclerViewPdfs.visibility = View.VISIBLE
                    pdfAdapter.submitList(documents)
                }
            }
        }
        
        viewModel.errorMessage.observe(viewLifecycleOwner) { message ->
            message?.let {
                showToast(it)
                viewModel.errorMessageShown()
            }
        }
    }
    
    private fun setupClickListeners() {
        binding.fabOpenPdf.setOnClickListener {
            openFilePicker()
        }
    }
    
    private fun openFilePicker() {
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "application/pdf"
            addFlags(Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION)
        }
        openPdfLauncher.launch(intent)
    }
    
    private fun openPdfViewer(uriString: String) {
        val uri = Uri.parse(uriString)
        
        // Check if we have permission to access this URI
        if (uri.hasReadPermission(requireContext())) {
            // We have permission, proceed
            val intent = Intent(requireContext(), com.example.aipdfreader.features.pdfreader.PdfReaderActivity::class.java).apply {
                action = Intent.ACTION_VIEW
                data = uri
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            startActivity(intent)
        } else {
            // No permission - this can happen if:
            // 1. The file was selected but persistent permissions weren't granted
            // 2. Permissions were revoked by the system
            showToast("Permission needed. Please select the file again using the + button.")
        }
    }
    
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
