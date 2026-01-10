package com.example.aipdfreader.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.aipdfreader.data.database.dao.AnnotationDao
import com.example.aipdfreader.data.database.dao.BookmarkDao
import com.example.aipdfreader.data.database.dao.HighlightDao
import com.example.aipdfreader.data.database.dao.PdfDocumentDao
import com.example.aipdfreader.data.database.entities.Annotation
import com.example.aipdfreader.data.database.entities.Bookmark
import com.example.aipdfreader.data.database.entities.Highlight
import com.example.aipdfreader.data.database.entities.PdfDocument
import com.example.aipdfreader.utils.Constants

@Database(
    entities = [PdfDocument::class, Highlight::class, Annotation::class, Bookmark::class],
    version = 1,
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {
    
    abstract fun pdfDocumentDao(): PdfDocumentDao
    abstract fun highlightDao(): HighlightDao
    abstract fun annotationDao(): AnnotationDao
    abstract fun bookmarkDao(): BookmarkDao
    
    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null
        
        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    Constants.DATABASE_NAME
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
