package com.example.aipdfreader.features.pdfreader

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Intent
import android.graphics.Color
import android.graphics.Insets
import android.graphics.Point
import android.net.Uri
import android.os.Bundle
import android.util.DisplayMetrics
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.view.WindowInsets
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.WindowCompat
import androidx.lifecycle.ViewModelProvider
import com.artifex.mupdf.viewer.ContentInputStream
import com.artifex.mupdf.viewer.MuPDFCore
import com.artifex.mupdf.viewer.PageAdapter
import com.artifex.mupdf.viewer.ReaderView
import com.example.aipdfreader.R
import com.example.aipdfreader.databinding.ActivityPdfReaderBinding
import android.content.Context
import android.graphics.RectF
import android.view.inputmethod.InputMethodManager
import com.example.aipdfreader.utils.Constants
import com.example.aipdfreader.utils.PreferencesManager
import com.example.aipdfreader.utils.showToast
import java.lang.reflect.Field
import java.lang.reflect.Modifier
import java.util.Locale

class PdfReaderActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityPdfReaderBinding
    private lateinit var viewModel: PdfReaderViewModel
    private lateinit var preferencesManager: PreferencesManager
    private var pdfUri: Uri? = null
    private var mupdfCore: MuPDFCore? = null
    private var readerView: ReaderView? = null
    private var pageAdapter: PageAdapter? = null
    
    private var displayDPI: Int = 0
    private var layoutEM = 10
    private var isContinuousMode = true
    private var searchManager: SearchManager? = null
    private var textSelectionOverlay: TextSelectionOverlay? = null
    private var searchDialog: android.app.AlertDialog? = null
    private var textActionsBottomSheet: com.google.android.material.bottomsheet.BottomSheetDialog? = null
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Enable edge-to-edge
        WindowCompat.setDecorFitsSystemWindows(window, false)
        window.statusBarColor = Color.TRANSPARENT
        
        binding = ActivityPdfReaderBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        // Get PDF URI from intent
        pdfUri = intent.data
        if (pdfUri == null) {
            showToast("No PDF file provided")
            finish()
            return
        }
        
        // Initialize ViewModel
        viewModel = ViewModelProvider(this)[PdfReaderViewModel::class.java]
        
        // Initialize PreferencesManager
        preferencesManager = PreferencesManager(this)
        
        // Get display DPI
        val metrics = DisplayMetrics()
        windowManager.defaultDisplay.getMetrics(metrics)
        displayDPI = metrics.densityDpi
        
        // Load view mode preference (default to continuous)
        val viewMode = preferencesManager.defaultViewMode
        isContinuousMode = viewMode == Constants.VIEW_MODE_CONTINUOUS
        
        setupToolbar()
        setupBottomControls()
        setupObservers()
        openPdf()
    }
    
    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.setDisplayShowHomeEnabled(true)
        
        binding.toolbar.setNavigationOnClickListener {
            finish()
        }
        
        // Set PDF name in toolbar
        pdfUri?.let { uri ->
            val fileName = uri.lastPathSegment ?: "PDF Document"
            supportActionBar?.title = fileName
        }
    }
    
    private fun setupBottomControls() {
        binding.btnPreviousPage.setOnClickListener {
            readerView?.let { view ->
                val currentPage = view.displayedViewIndex
                if (currentPage > 0) {
                    view.setDisplayedViewIndex(currentPage - 1)
                }
            }
        }
        
        binding.btnNextPage.setOnClickListener {
            readerView?.let { view ->
                val currentPage = view.displayedViewIndex
                val totalPages = mupdfCore?.countPages() ?: 0
                if (currentPage < totalPages - 1) {
                    view.setDisplayedViewIndex(currentPage + 1)
                }
            }
        }
        
        binding.btnAnnotations.setOnClickListener {
            showToast("Annotations - coming soon")
        }
        
        binding.btnHighlights.setOnClickListener {
            showToast("Highlights - coming soon")
        }
    }
    
    private fun setupObservers() {
        viewModel.currentPage.observe(this) { page ->
            updatePageIndicator(page)
        }
        
        viewModel.totalPages.observe(this) { total ->
            updatePageIndicator(viewModel.currentPage.value ?: 0)
        }
        
        viewModel.toolbarsVisible.observe(this) { visible ->
            binding.toolbar.visibility = if (visible) View.VISIBLE else View.GONE
            binding.bottomToolbar.visibility = if (visible) View.VISIBLE else View.GONE
        }
    }
    
    private fun openPdf() {
        try {
            pdfUri?.let { uri ->
                try {
                    // Verify we have permission
                    contentResolver.openFileDescriptor(uri, "r")?.use { pfd ->
                        val size = pfd.statSize
                        
                        // Create MuPDFCore from the URI
                        val inputStream = ContentInputStream(contentResolver, uri, size)
                        mupdfCore = MuPDFCore(inputStream, "application/pdf")
                        
                        if (mupdfCore == null) {
                            showToast("Could not open PDF file")
                            finish()
                            return
                        }
                        
                        // Check if password is needed
                        if (mupdfCore!!.needsPassword()) {
                            showToast("Password-protected PDFs not yet supported")
                            finish()
                            return
                        }
                        
                        // Check if PDF has pages
                        val pageCount = mupdfCore!!.countPages()
                        if (pageCount == 0) {
                            showToast("PDF has no pages")
                            finish()
                            return
                        }
                        
                        // Update ViewModel
                        viewModel.setTotalPages(pageCount)
                        viewModel.setCurrentPage(0)
                        
                        // Create the PDF viewer UI
                        createPdfViewer()
                        
                        // Initialize search and text selection
                        setupSearch()
                        setupTextSelection()
                    } ?: run {
                        showToast("Cannot access PDF file. Permission may have been revoked.")
                        finish()
                    }
                } catch (e: SecurityException) {
                    showToast("Permission denied. Please select the file again.")
                    finish()
                } catch (e: Exception) {
                    showToast("Error opening PDF: ${e.message}")
                    e.printStackTrace()
                    finish()
                }
            } ?: run {
                showToast("No PDF file provided")
                finish()
            }
        } catch (e: Exception) {
            showToast("Error opening PDF: ${e.message}")
            e.printStackTrace()
            finish()
        }
    }
    
    private fun createPdfViewer() {
        mupdfCore?.let { core ->
            // Configure ReaderView for continuous or single page mode
            // MUST be called before creating ReaderView instance
            configureReaderViewScrolling(isContinuousMode)
            
            // Create ReaderView
            readerView = object : ReaderView(this) {
                override fun onMoveToChild(i: Int) {
                    super.onMoveToChild(i)
                    viewModel.setCurrentPage(i)
                    updatePageIndicator(i)
                }
                
                override fun onTapMainDocArea() {
                    toggleToolbars()
                }
                
                override fun onDocMotion() {
                    // Hide toolbars when scrolling
                    if (binding.toolbar.visibility == View.VISIBLE) {
                        viewModel.setToolbarsVisible(false)
                    }
                }
                
                override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
                    super.onSizeChanged(w, h, oldw, oldh)
                    if (core.isReflowable()) {
                        val layoutW = w * 72 / displayDPI
                        val layoutH = h * 72 / displayDPI
                        val currentPage = getDisplayedViewIndex()
                        val newPage = core.layout(currentPage, layoutW, layoutH, layoutEM)
                        refresh()
                        setDisplayedViewIndex(newPage)
                    } else {
                        refresh()
                    }
                }
            }
            
            // Create PageAdapter
            pageAdapter = PageAdapter(this, core)
            readerView?.setAdapter(pageAdapter)
            
            // Add ReaderView to container
            binding.pdfContainer.removeAllViews()
            readerView?.let { view ->
                binding.pdfContainer.addView(view)
            }
            
            // Add text selection overlay on top
            textSelectionOverlay = TextSelectionOverlay(
                this,
                core,
                getCurrentPage = { readerView?.displayedViewIndex ?: 0 },
                getPageScale = { 
                    // Calculate scale factor from view to page coordinates
                    // This is a simplified version - actual scale depends on page size and view size
                    1.0f // TODO: Calculate actual scale
                }
            ).apply {
                layoutParams = android.view.ViewGroup.LayoutParams(
                    android.view.ViewGroup.LayoutParams.MATCH_PARENT,
                    android.view.ViewGroup.LayoutParams.MATCH_PARENT
                )
                setOnTextSelectedListener { text, rect, pageNumber ->
                    showTextActionsMenu(text, rect, pageNumber)
                }
            }
            binding.pdfContainer.addView(textSelectionOverlay)
            
            // Set initial page
            readerView?.setDisplayedViewIndex(0)
        }
    }
    
    private fun setupSearch() {
        mupdfCore?.let { core ->
            searchManager = SearchManager(
                this,
                core,
                onSearchResult = { result ->
                    // Navigate to the page with search result
                    readerView?.setDisplayedViewIndex(result.pageNumber)
                    viewModel.setCurrentPage(result.pageNumber)
                    // Highlight search results (handled by PageView automatically via SearchTaskResult)
                    readerView?.resetupChildren()
                },
                onSearchError = { message ->
                    showToast(message)
                }
            )
        }
    }
    
    private fun setupTextSelection() {
        // Text selection is handled by the overlay
        // Long press on overlay will trigger selection
    }
    
    private fun showSearchDialog(prefillText: String = "") {
        val dialogView = layoutInflater.inflate(R.layout.dialog_search, null)
        val editSearchText = dialogView.findViewById<com.google.android.material.textfield.TextInputEditText>(R.id.edit_search_text)
        val btnSearchPrevious = dialogView.findViewById<android.widget.Button>(R.id.btn_search_previous)
        val btnSearchNext = dialogView.findViewById<android.widget.Button>(R.id.btn_search_next)
        val btnSearchClose = dialogView.findViewById<android.widget.Button>(R.id.btn_search_close)
        
        // Prefill text if provided
        if (prefillText.isNotEmpty()) {
            editSearchText.setText(prefillText)
            editSearchText.setSelection(prefillText.length)
        }
        
        searchDialog = android.app.AlertDialog.Builder(this)
            .setView(dialogView)
            .setTitle(R.string.search)
            .create()
        
        editSearchText.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == android.view.inputmethod.EditorInfo.IME_ACTION_SEARCH) {
                performSearch(editSearchText.text.toString())
            }
            false
        }
        
        btnSearchNext.setOnClickListener {
            val query = editSearchText.text.toString()
            if (query.isNotEmpty()) {
                performSearch(query)
                searchManager?.searchNext()
            }
        }
        
        btnSearchPrevious.setOnClickListener {
            val query = editSearchText.text.toString()
            if (query.isNotEmpty()) {
                performSearch(query)
                searchManager?.searchPrevious()
            }
        }
        
        btnSearchClose.setOnClickListener {
            searchDialog?.dismiss()
            searchManager?.stop()
            // Clear search results
            com.artifex.mupdf.viewer.SearchTaskResult.set(null)
            readerView?.resetupChildren()
        }
        
        // Enable/disable buttons based on text input
        editSearchText.addTextChangedListener(object : android.text.TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: android.text.Editable?) {
                val hasText = s?.isNotEmpty() == true
                btnSearchNext.isEnabled = hasText
                btnSearchPrevious.isEnabled = hasText
            }
        })
        
        searchDialog?.show()
        editSearchText.requestFocus()
        
        // Show keyboard
        val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        imm.showSoftInput(editSearchText, InputMethodManager.SHOW_IMPLICIT)
    }
    
    private fun performSearch(query: String) {
        if (query.isEmpty()) {
            showToast("Please enter search text")
            return
        }
        
        val currentPage = readerView?.displayedViewIndex ?: 0
        searchManager?.setCurrentPage(currentPage)
        searchManager?.search(query, 1, currentPage)
    }
    
    private fun showTextActionsMenu(selectedText: String, bounds: RectF, pageNumber: Int) {
        val bottomSheetView = layoutInflater.inflate(R.layout.bottom_sheet_text_actions, null)
        val textSelected = bottomSheetView.findViewById<android.widget.TextView>(R.id.text_selected_text)
        val btnCopy = bottomSheetView.findViewById<com.google.android.material.button.MaterialButton>(R.id.btn_copy)
        val btnExplain = bottomSheetView.findViewById<com.google.android.material.button.MaterialButton>(R.id.btn_explain)
        val btnTranslate = bottomSheetView.findViewById<com.google.android.material.button.MaterialButton>(R.id.btn_translate)
        val btnHighlight = bottomSheetView.findViewById<com.google.android.material.button.MaterialButton>(R.id.btn_highlight)
        val btnAnnotate = bottomSheetView.findViewById<com.google.android.material.button.MaterialButton>(R.id.btn_annotate)
        val btnSearchInDoc = bottomSheetView.findViewById<com.google.android.material.button.MaterialButton>(R.id.btn_search_in_doc)
        
        if (selectedText.isEmpty()) {
            textSelected.text = "Text selection - extraction in progress..."
            // Try to extract text again or show message
        } else {
            textSelected.text = selectedText
        }
        
        textActionsBottomSheet = com.google.android.material.bottomsheet.BottomSheetDialog(this).apply {
            setContentView(bottomSheetView)
        }
        
        btnCopy.setOnClickListener {
            copyToClipboard(selectedText)
            textActionsBottomSheet?.dismiss()
        }
        
        btnExplain.setOnClickListener {
            // TODO: Implement AI explanation
            showToast("Explain feature coming soon")
            textActionsBottomSheet?.dismiss()
        }
        
        btnTranslate.setOnClickListener {
            // TODO: Implement translation
            showToast("Translate feature coming soon")
            textActionsBottomSheet?.dismiss()
        }
        
        btnHighlight.setOnClickListener {
            // TODO: Implement highlighting
            showToast("Highlight feature coming soon")
            textActionsBottomSheet?.dismiss()
        }
        
        btnAnnotate.setOnClickListener {
            // TODO: Implement annotation
            showToast("Annotation feature coming soon")
            textActionsBottomSheet?.dismiss()
        }
        
        btnSearchInDoc.setOnClickListener {
            textActionsBottomSheet?.dismiss()
            showSearchDialog(selectedText)
        }
        
        textActionsBottomSheet?.show()
    }
    
    private fun copyToClipboard(text: String) {
        val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val clip = ClipData.newPlainText("Selected text", text)
        clipboard.setPrimaryClip(clip)
        showToast("Text copied to clipboard")
    }
    
    private fun toggleToolbars() {
        val currentVisibility = binding.toolbar.visibility == View.VISIBLE
        viewModel.setToolbarsVisible(!currentVisibility)
    }
    
    private fun updatePageIndicator(currentPage: Int) {
        val total = viewModel.totalPages.value ?: 0
        binding.pageIndicator.text = if (total > 0) {
            String.format(Locale.getDefault(), "%d / %d", currentPage + 1, total)
        } else {
            ""
        }
    }
    
    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.menu_pdf_reader, menu)
        // Update view mode menu item title
        menu?.findItem(R.id.action_view_mode)?.title = 
            if (isContinuousMode) getString(R.string.single_page_mode) 
            else getString(R.string.continuous_mode)
        return true
    }
    
    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_search -> {
                showSearchDialog()
                true
            }
            R.id.action_bookmarks -> {
                showToast("Bookmarks feature coming soon")
                true
            }
            R.id.action_annotations -> {
                showToast("Annotations feature coming soon")
                true
            }
            R.id.action_view_mode -> {
                toggleViewMode()
                // Update menu title
                item.title = if (isContinuousMode) getString(R.string.single_page_mode) 
                    else getString(R.string.continuous_mode)
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }
    
    /**
     * Configure ReaderView scrolling mode
     * This changes HORIZONTAL_SCROLLING from true (sideways) to false (continuous vertical)
     * Must be called BEFORE creating ReaderView instances
     */
    private fun configureReaderViewScrolling(continuous: Boolean) {
        // Use the new setter method we added to ReaderView
        // false = continuous (vertical), true = horizontal
        ReaderView.setHorizontalScrolling(!continuous)
        android.util.Log.d("PdfReaderActivity", "HORIZONTAL_SCROLLING set to: ${!continuous}")
    }
    
    /**
     * Toggle between continuous and single page mode
     */
    fun toggleViewMode() {
        isContinuousMode = !isContinuousMode
        preferencesManager.defaultViewMode = if (isContinuousMode) {
            Constants.VIEW_MODE_CONTINUOUS
        } else {
            Constants.VIEW_MODE_SINGLE
        }
        
        // Save current page before recreating
        val currentPage = readerView?.displayedViewIndex ?: 0
        
        // Reconfigure scrolling mode BEFORE recreating ReaderView
        configureReaderViewScrolling(isContinuousMode)
        
        // Recreate the PDF viewer with new mode
        recreatePdfViewer(currentPage)
        
        showToast(if (isContinuousMode) "Continuous mode enabled" else "Single page mode enabled")
    }
    
    /**
     * Recreate the PDF viewer with current settings
     */
    private fun recreatePdfViewer(startPage: Int = 0) {
        mupdfCore?.let { core ->
            // Remove old ReaderView
            readerView?.let { view ->
                binding.pdfContainer.removeView(view)
            }
            pageAdapter?.releaseBitmaps()
            
            // Create new ReaderView with updated mode
            readerView = object : ReaderView(this) {
                override fun onMoveToChild(i: Int) {
                    super.onMoveToChild(i)
                    viewModel.setCurrentPage(i)
                    updatePageIndicator(i)
                }
                
                override fun onTapMainDocArea() {
                    toggleToolbars()
                }
                
                override fun onDocMotion() {
                    if (binding.toolbar.visibility == View.VISIBLE) {
                        viewModel.setToolbarsVisible(false)
                    }
                }
                
                override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
                    super.onSizeChanged(w, h, oldw, oldh)
                    if (core.isReflowable()) {
                        val layoutW = w * 72 / displayDPI
                        val layoutH = h * 72 / displayDPI
                        val currentPage = getDisplayedViewIndex()
                        val newPage = core.layout(currentPage, layoutW, layoutH, layoutEM)
                        refresh()
                        setDisplayedViewIndex(newPage)
                    } else {
                        refresh()
                    }
                }
            }
            
            // Create new PageAdapter
            pageAdapter = PageAdapter(this, core)
            readerView?.setAdapter(pageAdapter)
            
            // Add ReaderView to container
            binding.pdfContainer.removeAllViews()
            readerView?.let { view ->
                binding.pdfContainer.addView(view)
            }
            
            // Set to saved page
            readerView?.setDisplayedViewIndex(startPage)
        }
    }
    
    override fun onDestroy() {
        super.onDestroy()
        pageAdapter?.releaseBitmaps()
        mupdfCore?.onDestroy()
    }
}
