package com.example.aipdfreader.data.repository

import com.example.aipdfreader.data.database.AppDatabase
import com.example.aipdfreader.data.database.entities.Annotation
import com.example.aipdfreader.data.database.entities.Bookmark
import com.example.aipdfreader.data.database.entities.Highlight
import com.example.aipdfreader.data.database.entities.PdfDocument
import kotlinx.coroutines.flow.Flow

class PdfRepository(private val database: AppDatabase) {
    
    // PDF Documents
    fun getAllDocuments(): Flow<List<PdfDocument>> = database.pdfDocumentDao().getAllDocuments()
    
    fun getAllDocumentsSortedByName(): Flow<List<PdfDocument>> = 
        database.pdfDocumentDao().getAllDocumentsSortedByName()
    
    fun getAllDocumentsSortedBySize(): Flow<List<PdfDocument>> = 
        database.pdfDocumentDao().getAllDocumentsSortedBySize()
    
    suspend fun getDocumentByUri(uri: String): PdfDocument? = 
        database.pdfDocumentDao().getDocumentByUri(uri)
    
    suspend fun insertDocument(document: PdfDocument) = 
        database.pdfDocumentDao().insertDocument(document)
    
    suspend fun updateDocument(document: PdfDocument) = 
        database.pdfDocumentDao().updateDocument(document)
    
    suspend fun deleteDocument(document: PdfDocument) = 
        database.pdfDocumentDao().deleteDocument(document)
    
    // Highlights
    fun getHighlightsForDocument(documentUri: String): Flow<List<Highlight>> = 
        database.highlightDao().getHighlightsForDocument(documentUri)
    
    suspend fun getHighlightsForPage(documentUri: String, pageNumber: Int): List<Highlight> = 
        database.highlightDao().getHighlightsForPage(documentUri, pageNumber)
    
    suspend fun insertHighlight(highlight: Highlight): Long = 
        database.highlightDao().insertHighlight(highlight)
    
    suspend fun deleteHighlight(highlight: Highlight) = 
        database.highlightDao().deleteHighlight(highlight)
    
    suspend fun deleteHighlightById(id: Long) = 
        database.highlightDao().deleteHighlightById(id)
    
    // Annotations
    fun getAnnotationsForDocument(documentUri: String): Flow<List<Annotation>> = 
        database.annotationDao().getAnnotationsForDocument(documentUri)
    
    suspend fun getAnnotationsForPage(documentUri: String, pageNumber: Int): List<Annotation> = 
        database.annotationDao().getAnnotationsForPage(documentUri, pageNumber)
    
    suspend fun insertAnnotation(annotation: Annotation): Long = 
        database.annotationDao().insertAnnotation(annotation)
    
    suspend fun updateAnnotation(annotation: Annotation) = 
        database.annotationDao().updateAnnotation(annotation)
    
    suspend fun deleteAnnotation(annotation: Annotation) = 
        database.annotationDao().deleteAnnotation(annotation)
    
    suspend fun deleteAnnotationById(id: Long) = 
        database.annotationDao().deleteAnnotationById(id)
    
    // Bookmarks
    fun getBookmarksForDocument(documentUri: String): Flow<List<Bookmark>> = 
        database.bookmarkDao().getBookmarksForDocument(documentUri)
    
    suspend fun getBookmarkForPage(documentUri: String, pageNumber: Int): Bookmark? = 
        database.bookmarkDao().getBookmarkForPage(documentUri, pageNumber)
    
    suspend fun insertBookmark(bookmark: Bookmark): Long = 
        database.bookmarkDao().insertBookmark(bookmark)
    
    suspend fun deleteBookmark(bookmark: Bookmark) = 
        database.bookmarkDao().deleteBookmark(bookmark)
    
    suspend fun deleteBookmarkById(id: Long) = 
        database.bookmarkDao().deleteBookmarkById(id)
}
