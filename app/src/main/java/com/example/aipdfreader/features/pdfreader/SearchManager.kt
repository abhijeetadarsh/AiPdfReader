package com.example.aipdfreader.features.pdfreader

import android.content.Context
import com.artifex.mupdf.viewer.MuPDFCore
import com.artifex.mupdf.viewer.SearchTask
import com.artifex.mupdf.viewer.SearchTaskResult

class SearchManager(
    private val context: Context,
    private val core: MuPDFCore,
    private val onSearchResult: (SearchTaskResult) -> Unit,
    private val onSearchError: (String) -> Unit
) {
    
    private var searchTask: SearchTask? = null
    private var currentSearchText: String = ""
    private var currentPage: Int = 0
    
    init {
        searchTask = object : SearchTask(context, core) {
            override fun onTextFound(result: SearchTaskResult) {
                currentPage = result.pageNumber
                SearchTaskResult.set(result)
                onSearchResult(result)
            }
        }
    }
    
    fun search(text: String, direction: Int = 1, startPage: Int = -1) {
        if (text.isEmpty()) {
            onSearchError("Search text cannot be empty")
            return
        }
        
        currentSearchText = text
        val displayPage = if (startPage == -1) currentPage else startPage
        searchTask?.go(text, direction, displayPage, -1)
    }
    
    fun searchNext() {
        if (currentSearchText.isNotEmpty()) {
            search(currentSearchText, 1, currentPage)
        }
    }
    
    fun searchPrevious() {
        if (currentSearchText.isNotEmpty()) {
            search(currentSearchText, -1, currentPage)
        }
    }
    
    fun stop() {
        searchTask?.stop()
    }
    
    fun setCurrentPage(page: Int) {
        currentPage = page
    }
}
