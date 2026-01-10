package com.example.aipdfreader.data.database.dao

import androidx.room.*
import com.example.aipdfreader.data.database.entities.Bookmark
import kotlinx.coroutines.flow.Flow

@Dao
interface BookmarkDao {
    
    @Query("SELECT * FROM bookmarks WHERE documentUri = :documentUri ORDER BY pageNumber ASC")
    fun getBookmarksForDocument(documentUri: String): Flow<List<Bookmark>>
    
    @Query("SELECT * FROM bookmarks WHERE documentUri = :documentUri AND pageNumber = :pageNumber LIMIT 1")
    suspend fun getBookmarkForPage(documentUri: String, pageNumber: Int): Bookmark?
    
    @Insert
    suspend fun insertBookmark(bookmark: Bookmark): Long
    
    @Update
    suspend fun updateBookmark(bookmark: Bookmark)
    
    @Delete
    suspend fun deleteBookmark(bookmark: Bookmark)
    
    @Query("DELETE FROM bookmarks WHERE id = :id")
    suspend fun deleteBookmarkById(id: Long)
    
    @Query("DELETE FROM bookmarks WHERE documentUri = :documentUri")
    suspend fun deleteAllBookmarksForDocument(documentUri: String)
}
