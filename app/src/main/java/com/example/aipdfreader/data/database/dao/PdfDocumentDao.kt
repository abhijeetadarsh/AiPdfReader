package com.example.aipdfreader.data.database.dao

import androidx.room.*
import com.example.aipdfreader.data.database.entities.PdfDocument
import kotlinx.coroutines.flow.Flow

@Dao
interface PdfDocumentDao {
    
    @Query("SELECT * FROM pdf_documents ORDER BY lastOpened DESC")
    fun getAllDocuments(): Flow<List<PdfDocument>>
    
    @Query("SELECT * FROM pdf_documents WHERE uri = :uri LIMIT 1")
    suspend fun getDocumentByUri(uri: String): PdfDocument?
    
    @Query("SELECT * FROM pdf_documents ORDER BY name ASC")
    fun getAllDocumentsSortedByName(): Flow<List<PdfDocument>>
    
    @Query("SELECT * FROM pdf_documents ORDER BY fileSize DESC")
    fun getAllDocumentsSortedBySize(): Flow<List<PdfDocument>>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDocument(document: PdfDocument)
    
    @Update
    suspend fun updateDocument(document: PdfDocument)
    
    @Delete
    suspend fun deleteDocument(document: PdfDocument)
    
    @Query("DELETE FROM pdf_documents WHERE uri = :uri")
    suspend fun deleteDocumentByUri(uri: String)
}
