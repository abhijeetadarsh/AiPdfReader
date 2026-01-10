package com.example.aipdfreader.features.pdfreader

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

class PdfReaderViewModel : ViewModel() {
    
    private val _currentPage = MutableLiveData<Int>(0)
    val currentPage: LiveData<Int> = _currentPage
    
    private val _totalPages = MutableLiveData<Int>(0)
    val totalPages: LiveData<Int> = _totalPages
    
    private val _toolbarsVisible = MutableLiveData<Boolean>(true)
    val toolbarsVisible: LiveData<Boolean> = _toolbarsVisible
    
    fun setCurrentPage(page: Int) {
        _currentPage.value = page
    }
    
    fun setTotalPages(total: Int) {
        _totalPages.value = total
    }
    
    fun setToolbarsVisible(visible: Boolean) {
        _toolbarsVisible.value = visible
    }
}
