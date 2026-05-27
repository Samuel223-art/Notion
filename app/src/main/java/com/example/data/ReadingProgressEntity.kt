package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "reading_progress")
data class ReadingProgressEntity(
    @PrimaryKey val novelId: String,
    val lastReadPosition: Int = 0, // Paragraph or character index
    val lastReadChapterIndex: Int = 0,
    val progressPercent: Float = 0.0f,
    val lastReadTime: Long = System.currentTimeMillis()
)
