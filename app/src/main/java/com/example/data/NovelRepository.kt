package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.tasks.await
import android.util.Log

class NovelRepository(private val novelDao: NovelDao) {

    val allNovels: Flow<List<NovelEntity>> = novelDao.getAllNovels()

    val continueReading: Flow<List<NovelWithProgress>> = novelDao.getContinueReadingNovels()

    suspend fun syncNovelsFromFirebase() {
        try {
            val snapshot = FirebaseService.db.collection("novels").get().await()
            val novels = snapshot.documents.map { doc ->
                val data = doc.data ?: emptyMap()
                val genres = (data["genres"] as? List<*>)?.joinToString(", ") ?: "Unknown"

                NovelEntity(
                    id = doc.id,
                    title = data["title"] as? String ?: "Untitled",
                    author = "Unknown Author", // author not in screenshot
                    description = data["description"] as? String ?: "",
                    content = "", // Content might be in chapters subcollection
                    chaptersJson = "[]",
                    genre = genres,
                    rating = 4.5f, // default
                    wordCount = "Unknown",
                    isTopPick = false,
                    isFeatured = true,
                    isNewlyReleased = false,
                    isTrending = true,
                    coverEmoji = "📖",
                    primaryColorHex = "#2A3D66",
                    secondaryColorHex = "#1D2331",
                    coverUrl = data["cover_url"] as? String
                )
            }
            if (novels.isNotEmpty()) {
                novelDao.insertNovels(novels)
            }
        } catch (e: Exception) {
            Log.e("NovelRepository", "Error syncing items: ${e.message}")
        }
    }

    suspend fun getChapterPages(novelId: String, chapterNumber: Int): List<String> {
        return try {
            val snapshot = FirebaseService.db.collection("novels")
                .document(novelId)
                .collection("chapters")
                .whereEqualTo("chapter_number", chapterNumber)
                .get()
                .await()

            if (!snapshot.isEmpty) {
                val doc = snapshot.documents.first()
                val pagesMap = doc.get("pages") as? Map<String, String> ?: emptyMap()
                pagesMap.toSortedMap(compareBy { it.toIntOrNull() ?: 0 }).values.toList()
            } else {
                emptyList()
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun getNovelById(id: String): Flow<NovelEntity?> = novelDao.getNovelById(id)

    suspend fun getNovelByIdSuspend(id: String): NovelEntity? = novelDao.getNovelByIdSuspend(id)

    fun getProgressForNovelFlow(novelId: String): Flow<ReadingProgressEntity?> =
        novelDao.getProgressForNovelFlow(novelId)

    suspend fun getProgressForNovel(novelId: String): ReadingProgressEntity? =
        novelDao.getProgressForNovel(novelId)

    suspend fun updateReadingProgress(
        novelId: String,
        lastReadPosition: Int,
        lastReadChapterIndex: Int,
        progressPercent: Float
    ) {
        val progress = ReadingProgressEntity(
            novelId = novelId,
            lastReadPosition = lastReadPosition,
            lastReadChapterIndex = lastReadChapterIndex,
            progressPercent = progressPercent,
            lastReadTime = System.currentTimeMillis()
        )
        novelDao.insertProgress(progress)
    }

    suspend fun deleteProgress(novelId: String) {
        novelDao.deleteProgressForNovel(novelId)
    }

    suspend fun clearAllProgress() {
        novelDao.clearAllProgress()
    }
}
