package com.example.aipdfreader.features.home

import android.content.Context
import android.net.Uri
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.aipdfreader.BaseViewModel
import com.example.aipdfreader.data.database.AppDatabase
import com.example.aipdfreader.data.database.entities.PdfDocument
import com.example.aipdfreader.data.repository.PdfRepository
import com.example.aipdfreader.utils.getFileName
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

class HomeViewModel(private val repository: PdfRepository) : BaseViewModel() {
    
    private val _pdfDocuments = MutableStateFlow<List<PdfDocument>>(emptyList())
    val pdfDocuments: StateFlow<List<PdfDocument>> = _pdfDocuments.asStateFlow()
    
    private val _errorMessage = MutableLiveData<String?>()
    val errorMessage: LiveData<String?> = _errorMessage
    
    init {
        loadPdfDocuments()
    }
    
    private fun loadPdfDocuments() {
        viewModelScope.launch {
            repository.getAllDocuments()
                .catch { e ->
                    _errorMessage.value = "Error loading PDFs: ${e.message}"
                }
                .collect { documents ->
                    _pdfDocuments.value = documents
                }
        }
    }
    
    fun addPdfDocument(uri: Uri, context: Context) {
        viewModelScope.launch {
            try {
                val fileName = uri.getFileName(context)
                val existingDoc = repository.getDocumentByUri(uri.toString())
                
                if (existingDoc != null) {
                    // Update last opened time
                    val updatedDoc = existingDoc.copy(
                        lastOpened = System.currentTimeMillis(),
                        lastPage = existingDoc.lastPage
                    )
                    repository.updateDocument(updatedDoc)
                } else {
                    // Create new document entry
                    // Note: We'll need to get page count from MuPDF later
                    // For now, we'll set it to 0 and update it when the PDF is opened
                    val document = PdfDocument(
                        uri = uri.toString(),
                        name = fileName,
                        path = uri.path ?: "",
                        lastOpened = System.currentTimeMillis(),
                        totalPages = 0, // Will be updated when PDF is opened
                        lastPage = 0,
                        thumbnailPath = null,
                        fileSize = getFileSize(uri, context)
                    )
                    repository.insertDocument(document)
                }
            } catch (e: Exception) {
                _errorMessage.value = "Error adding PDF: ${e.message}"
            }
        }
    }
    
    private fun getFileSize(uri: Uri, context: Context): Long {
        return try {
            context.contentResolver.openFileDescriptor(uri, "r")?.use { pfd ->
                pfd.statSize
            } ?: 0L
        } catch (e: Exception) {
            0L
        }
    }
    
    fun errorMessageShown() {
        _errorMessage.value = null
    }
    
    fun sortByRecent() {
        viewModelScope.launch {
            repository.getAllDocuments().collect { documents ->
                _pdfDocuments.value = documents.sortedByDescending { it.lastOpened }
            }
        }
    }
    
    fun sortByName() {
        viewModelScope.launch {
            repository.getAllDocumentsSortedByName().collect { documents ->
                _pdfDocuments.value = documents
            }
        }
    }
    
    fun sortBySize() {
        viewModelScope.launch {
            repository.getAllDocumentsSortedBySize().collect { documents ->
                _pdfDocuments.value = documents
            }
        }
    }
}

class HomeViewModelFactory(private val context: Context) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        val database = AppDatabase.getDatabase(context)
        val repository = PdfRepository(database)
        @Suppress("UNCHECKED_CAST")
        return HomeViewModel(repository) as T
    }
}
