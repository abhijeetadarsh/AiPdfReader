package com.example.aipdfreader.data.database.entities

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "highlights")
data class Highlight(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id")
    val id: Long = 0,
    @ColumnInfo(name = "documentUri")
    val documentUri: String,
    @ColumnInfo(name = "pageNumber")
    val pageNumber: Int,
    @ColumnInfo(name = "text")
    val text: String,
    @ColumnInfo(name = "color")
    val color: Int,
    @ColumnInfo(name = "rectJson")
    val rectJson: String, // Store coordinates as JSON
    @ColumnInfo(name = "createdAt")
    val createdAt: Long
)
