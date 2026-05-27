package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "novels")
data class NovelEntity(
    @PrimaryKey val id: String,
    val title: String,
    val author: String,
    val description: String,
    val content: String, // Full reading text of the novel (all chapters or custom text)
    val chaptersJson: String, // Serialized list of chapter titles/headers if applicable
    val genre: String,
    val rating: Float,
    val wordCount: String,
    val isTopPick: Boolean = false,
    val isFeatured: Boolean = false,
    val isNewlyReleased: Boolean = false,
    val isTrending: Boolean = false,
    val coverEmoji: String = "📖",
    val primaryColorHex: String = "#2A3D66", // Stylized background color for cover
    val secondaryColorHex: String = "#1D2331",
    val coverUrl: String? = null
)
