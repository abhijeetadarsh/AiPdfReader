package com.example.aipdfreader.data.database.dao

import androidx.room.*
import com.example.aipdfreader.data.database.entities.Highlight
import kotlinx.coroutines.flow.Flow

@Dao
interface HighlightDao {
    
    @Query("SELECT * FROM highlights WHERE documentUri = :documentUri ORDER BY pageNumber ASC, createdAt ASC")
    fun getHighlightsForDocument(documentUri: String): Flow<List<Highlight>>
    
    @Query("SELECT * FROM highlights WHERE documentUri = :documentUri AND pageNumber = :pageNumber")
    suspend fun getHighlightsForPage(documentUri: String, pageNumber: Int): List<Highlight>
    
    @Insert
    suspend fun insertHighlight(highlight: Highlight): Long
    
    @Update
    suspend fun updateHighlight(highlight: Highlight)
    
    @Delete
    suspend fun deleteHighlight(highlight: Highlight)
    
    @Query("DELETE FROM highlights WHERE id = :id")
    suspend fun deleteHighlightById(id: Long)
    
    @Query("DELETE FROM highlights WHERE documentUri = :documentUri")
    suspend fun deleteAllHighlightsForDocument(documentUri: String)
}
