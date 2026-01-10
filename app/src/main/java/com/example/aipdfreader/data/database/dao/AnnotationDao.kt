package com.example.aipdfreader.data.database.dao

import androidx.room.*
import com.example.aipdfreader.data.database.entities.Annotation
import kotlinx.coroutines.flow.Flow

@Dao
interface AnnotationDao {
    
    @Query("SELECT * FROM annotations WHERE documentUri = :documentUri ORDER BY pageNumber ASC, createdAt ASC")
    fun getAnnotationsForDocument(documentUri: String): Flow<List<Annotation>>
    
    @Query("SELECT * FROM annotations WHERE documentUri = :documentUri AND pageNumber = :pageNumber")
    suspend fun getAnnotationsForPage(documentUri: String, pageNumber: Int): List<Annotation>
    
    @Insert
    suspend fun insertAnnotation(annotation: Annotation): Long
    
    @Update
    suspend fun updateAnnotation(annotation: Annotation)
    
    @Delete
    suspend fun deleteAnnotation(annotation: Annotation)
    
    @Query("DELETE FROM annotations WHERE id = :id")
    suspend fun deleteAnnotationById(id: Long)
    
    @Query("DELETE FROM annotations WHERE documentUri = :documentUri")
    suspend fun deleteAllAnnotationsForDocument(documentUri: String)
}
