package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

data class NovelWithProgress(
    val id: String,
    val title: String,
    val author: String,
    val description: String,
    val content: String,
    val chaptersJson: String,
    val genre: String,
    val rating: Float,
    val wordCount: String,
    val isTopPick: Boolean,
    val isFeatured: Boolean,
    val isNewlyReleased: Boolean,
    val isTrending: Boolean,
    val coverEmoji: String,
    val primaryColorHex: String,
    val secondaryColorHex: String,
    val coverUrl: String?,
    // progress columns
    val lastReadPosition: Int,
    val lastReadChapterIndex: Int,
    val progressPercent: Float,
    val lastReadTime: Long
)

@Dao
interface NovelDao {
    @Query("SELECT * FROM novels")
    fun getAllNovels(): Flow<List<NovelEntity>>

    @Query("SELECT * FROM novels WHERE id = :id")
    fun getNovelById(id: String): Flow<NovelEntity?>

    @Query("SELECT * FROM novels WHERE id = :id")
    suspend fun getNovelByIdSuspend(id: String): NovelEntity?

    @Query("SELECT * FROM reading_progress WHERE novelId = :novelId")
    suspend fun getProgressForNovel(novelId: String): ReadingProgressEntity?

    @Query("SELECT * FROM reading_progress WHERE novelId = :novelId")
    fun getProgressForNovelFlow(novelId: String): Flow<ReadingProgressEntity?>

    @Query("""
        SELECT n.id, n.title, n.author, n.description, n.content, n.chaptersJson, n.genre, n.rating, n.wordCount,
               n.isTopPick, n.isFeatured, n.isNewlyReleased, n.isTrending, n.coverEmoji, n.primaryColorHex, n.secondaryColorHex, n.coverUrl,
               p.lastReadPosition, p.lastReadChapterIndex, p.progressPercent, p.lastReadTime
        FROM novels n
        INNER JOIN reading_progress p ON n.id = p.novelId
        ORDER BY p.lastReadTime DESC
    """)
    fun getContinueReadingNovels(): Flow<List<NovelWithProgress>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNovel(novel: NovelEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNovels(novels: List<NovelEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProgress(progress: ReadingProgressEntity)

    @Query("DELETE FROM reading_progress WHERE novelId = :novelId")
    suspend fun deleteProgressForNovel(novelId: String)

    @Query("DELETE FROM reading_progress")
    suspend fun clearAllProgress()
}
