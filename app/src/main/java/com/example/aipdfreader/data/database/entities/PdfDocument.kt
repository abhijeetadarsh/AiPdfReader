package com.example.aipdfreader.data.database.entities

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "pdf_documents")
data class PdfDocument(
    @PrimaryKey
    @ColumnInfo(name = "uri")
    val uri: String,
    @ColumnInfo(name = "name")
    val name: String,
    @ColumnInfo(name = "path")
    val path: String,
    @ColumnInfo(name = "lastOpened")
    val lastOpened: Long,
    @ColumnInfo(name = "totalPages")
    val totalPages: Int,
    @ColumnInfo(name = "lastPage")
    val lastPage: Int = 0,
    @ColumnInfo(name = "thumbnailPath")
    val thumbnailPath: String? = null,
    @ColumnInfo(name = "fileSize")
    val fileSize: Long
)
