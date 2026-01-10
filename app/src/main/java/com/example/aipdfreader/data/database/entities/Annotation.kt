package com.example.aipdfreader.data.database.entities

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "annotations")
data class Annotation(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id")
    val id: Long = 0,
    @ColumnInfo(name = "documentUri")
    val documentUri: String,
    @ColumnInfo(name = "pageNumber")
    val pageNumber: Int,
    @ColumnInfo(name = "note")
    val note: String,
    @ColumnInfo(name = "rectJson")
    val rectJson: String,
    @ColumnInfo(name = "createdAt")
    val createdAt: Long
)
