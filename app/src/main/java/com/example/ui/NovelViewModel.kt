package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.NovelEntity
import com.example.data.NovelRepository
import com.example.data.NovelWithProgress
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch

import kotlinx.coroutines.delay

data class DownloadEpisodeState(
    val episodeIndex: Int,
    val title: String,
    val isDownloaded: Boolean = false,
    val isDownloading: Boolean = false,
    val progress: Float = 0.0f
)

data class NovelDownloadState(
    val novelId: String,
    val title: String,
    val coverEmoji: String,
    val primaryColorHex: String,
    val secondaryColorHex: String,
    val coverUrl: String? = null,
    val isPaused: Boolean = false,
    val episodes: List<DownloadEpisodeState> = emptyList()
)

class NovelViewModel(
    private val repository: NovelRepository,
    private val context: android.content.Context
) : ViewModel() {

    // SharedPreferences backed Favorites
    private val sharedPrefs = context.getSharedPreferences("novel_prefs", android.content.Context.MODE_PRIVATE)
    private val _favoritedIds = MutableStateFlow<Set<String>>(emptySet())
    val favoritedIds: StateFlow<Set<String>> = _favoritedIds.asStateFlow()

    // Download queues
    private val _downloadingNovels = MutableStateFlow<List<NovelDownloadState>>(emptyList())
    val downloadingNovels: StateFlow<List<NovelDownloadState>> = _downloadingNovels.asStateFlow()

    // In-app alert notification
    private val _showInAppNotification = MutableStateFlow<String?>(null)
    val showInAppNotification: StateFlow<String?> = _showInAppNotification.asStateFlow()

    init {
        // Load favorited IDs of novels from SharedPreferences
        val favs = sharedPrefs.getStringSet("favorited_ids", emptySet()) ?: emptySet()
        _favoritedIds.value = favs.toSet()

        // Sync novels from Firebase on startup
        viewModelScope.launch {
            try {
                repository.syncNovelsFromFirebase()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        // Background loop that simulates active downloading tasks when there are pending downloads
        viewModelScope.launch {
            while (true) {
                delay(1200) // update progressive ticks
                _downloadingNovels.value = _downloadingNovels.value.map { novelState ->
                    if (novelState.isPaused) {
                        novelState
                    } else {
                        var modified = false
                        val updatedEpisodes = novelState.episodes.map { ep ->
                            if (ep.isDownloading && !ep.isDownloaded) {
                                val newProgress = (ep.progress + 0.15f).coerceAtMost(1.0f)
                                val done = newProgress >= 1.0f
                                modified = true
                                ep.copy(
                                    progress = newProgress,
                                    isDownloaded = done,
                                    isDownloading = !done
                                )
                            } else {
                                ep
                            }
                        }

                        // Start downloading the first non-downloaded episode if none are active
                        val finalEpisodes = if (!modified) {
                            var startedOne = false
                            updatedEpisodes.map { ep ->
                                if (!ep.isDownloaded && !ep.isDownloading && !startedOne) {
                                    startedOne = true
                                    ep.copy(isDownloading = true, progress = 0.0f)
                                } else {
                                    ep
                                }
                            }
                        } else {
                            updatedEpisodes
                        }

                        novelState.copy(episodes = finalEpisodes)
                    }
                }
            }
        }
    }

    fun toggleFavorite(novelId: String) {
        val current = _favoritedIds.value.toMutableSet()
        if (current.contains(novelId)) {
            current.remove(novelId)
        } else {
            current.add(novelId)
        }
        _favoritedIds.value = current
        sharedPrefs.edit().putStringSet("favorited_ids", current.toSet()).apply()
    }

    fun triggerInAppNotification(message: String) {
        _showInAppNotification.value = message
        viewModelScope.launch {
            delay(3500)
            if (_showInAppNotification.value == message) {
                _showInAppNotification.value = null
            }
        }
    }

    private fun sendSystemNotification(title: String, message: String) {
        try {
            val notificationManager = context.getSystemService(android.content.Context.NOTIFICATION_SERVICE) as android.app.NotificationManager
            val channelId = "novel_downloads"
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                val channel = android.app.NotificationChannel(channelId, "Downloads", android.app.NotificationManager.IMPORTANCE_HIGH)
                notificationManager.createNotificationChannel(channel)
            }
            val builder = androidx.core.app.NotificationCompat.Builder(context, channelId)
                .setSmallIcon(android.R.drawable.stat_sys_download)
                .setContentTitle(title)
                .setContentText(message)
                .setPriority(androidx.core.app.NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true)

            notificationManager.notify(System.currentTimeMillis().toInt(), builder.build())
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun startDownload(novel: NovelEntity, episodeIndices: List<Int>) {
        val existing = _downloadingNovels.value.find { it.novelId == novel.id }
        val newEpisodes = episodeIndices.map { index ->
            DownloadEpisodeState(
                episodeIndex = index,
                title = "Episode ${index + 1}",
                isDownloaded = false,
                isDownloading = false,
                progress = 0.0f
            )
        }

        if (existing != null) {
            val merged = (existing.episodes + newEpisodes).distinctBy { it.episodeIndex }
            _downloadingNovels.value = _downloadingNovels.value.map {
                if (it.novelId == novel.id) it.copy(episodes = merged) else it
            }
        } else {
            val newState = NovelDownloadState(
                novelId = novel.id,
                title = novel.title,
                coverEmoji = novel.coverEmoji,
                primaryColorHex = novel.primaryColorHex,
                secondaryColorHex = novel.secondaryColorHex,
                coverUrl = novel.coverUrl,
                isPaused = false,
                episodes = newEpisodes
            )
            _downloadingNovels.value = _downloadingNovels.value + newState
        }

        // Send notifications
        sendSystemNotification("Download Started 📥", "Started downloading ${episodeIndices.size} episodes of ${novel.title}")
        triggerInAppNotification("The downloads has started")
    }

    fun pauseNovelDownload(novelId: String) {
        _downloadingNovels.value = _downloadingNovels.value.map {
            if (it.novelId == novelId) it.copy(isPaused = true) else it
        }
    }

    fun resumeNovelDownload(novelId: String) {
        _downloadingNovels.value = _downloadingNovels.value.map {
            if (it.novelId == novelId) it.copy(isPaused = false) else it
        }
    }

    fun deleteNovelDownload(novelId: String) {
        _downloadingNovels.value = _downloadingNovels.value.filter { it.novelId != novelId }
    }

    fun pauseEpisodeDownload(novelId: String, episodeIndex: Int) {
        _downloadingNovels.value = _downloadingNovels.value.map { novelState ->
            if (novelState.novelId == novelId) {
                novelState.copy(episodes = novelState.episodes.map { ep ->
                    if (ep.episodeIndex == episodeIndex) ep.copy(isDownloading = false) else ep
                })
            } else {
                novelState
            }
        }
    }

    fun resumeEpisodeDownload(novelId: String, episodeIndex: Int) {
        _downloadingNovels.value = _downloadingNovels.value.map { novelState ->
            if (novelState.novelId == novelId) {
                novelState.copy(episodes = novelState.episodes.map { ep ->
                    if (ep.episodeIndex == episodeIndex) ep.copy(isDownloading = true) else ep
                })
            } else {
                novelState
            }
        }
    }

    fun deleteEpisodeDownload(novelId: String, episodeIndex: Int) {
        _downloadingNovels.value = _downloadingNovels.value.mapNotNull { novelState ->
            if (novelState.novelId == novelId) {
                val remain = novelState.episodes.filter { it.episodeIndex != episodeIndex }
                if (remain.isEmpty()) null else novelState.copy(episodes = remain)
            } else {
                novelState
            }
        }
    }

    fun getNovelDownloadProgress(novelState: NovelDownloadState): Int {
        if (novelState.episodes.isEmpty()) return 0
        val total = novelState.episodes.size
        val completedCount = novelState.episodes.count { it.isDownloaded }
        val activeProgressSum = novelState.episodes.filter { ep -> ep.isDownloading && !ep.isDownloaded }.sumOf { it.progress.toDouble() }
        val percentage = ((completedCount + activeProgressSum) / total) * 100
        return percentage.toInt().coerceIn(0, 100)
    }

    // All books
    val allNovels: StateFlow<List<NovelEntity>> = repository.allNovels
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Section 1: Top Picks For You
    val topPicks: StateFlow<List<NovelEntity>> = allNovels
        .map { novels -> novels.filter { it.isTopPick } }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Section 2: Continue Reading
    val continueReading: StateFlow<List<NovelWithProgress>> = repository.continueReading
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Section 3: Featured Series
    val featuredSeries: StateFlow<List<NovelEntity>> = allNovels
        .map { novels -> novels.filter { it.isFeatured } }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Section 4: Newly Released
    val newlyReleased: StateFlow<List<NovelEntity>> = allNovels
        .map { novels -> novels.filter { it.isNewlyReleased } }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Section 4b: Popular Novels
    val popularNovels: StateFlow<List<NovelEntity>> = allNovels
        .map { novels -> novels.filter { it.rating >= 4.7f } }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Section 5: Trending Novels
    val trendingNovels: StateFlow<List<NovelEntity>> = allNovels
        .map { novels -> novels.filter { it.isTrending } }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Section 6: Popular Genres
    val availableGenres = listOf("All", "Fantasy", "Sci-Fi", "Adventure", "Mystery", "Romance")

    private val _selectedGenre = MutableStateFlow("All")
    val selectedGenre: StateFlow<String> = _selectedGenre.asStateFlow()

    // Filtered novels based on chosen genre
    val filteredByGenreNovels: StateFlow<List<NovelEntity>> = combine(allNovels, _selectedGenre) { novels, genre ->
        if (genre == "All") novels else novels.filter { it.genre.equals(genre, ignoreCase = true) }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // Active screen navigation / state
    private val _selectedNovel = MutableStateFlow<NovelEntity?>(null)
    val selectedNovel: StateFlow<NovelEntity?> = _selectedNovel.asStateFlow()

    private val _isReading = MutableStateFlow(false)
    val isReading: StateFlow<Boolean> = _isReading.asStateFlow()

    private val _currentChapterIndex = MutableStateFlow(0)
    val currentChapterIndex: StateFlow<Int> = _currentChapterIndex.asStateFlow()

    private val _currentChapterPages = MutableStateFlow<List<String>>(emptyList())
    val currentChapterPages: StateFlow<List<String>> = _currentChapterPages.asStateFlow()

    private val _isLoadingPages = MutableStateFlow(false)
    val isLoadingPages: StateFlow<Boolean> = _isLoadingPages.asStateFlow()

    // Font size control for reading pane (accessibility and comfort)
    private val _fontSizeSp = MutableStateFlow(18)
    val fontSizeSp: StateFlow<Int> = _fontSizeSp.asStateFlow()

    // Custom background theme state for reading canvas
    private val _parchmentThemeEnabled = MutableStateFlow(true)
    val parchmentThemeEnabled: StateFlow<Boolean> = _parchmentThemeEnabled.asStateFlow()

    fun selectGenre(genre: String) {
        _selectedGenre.value = genre
    }

    fun openNovelDetails(novel: NovelEntity?) {
        _selectedNovel.value = novel
        if (novel != null) {
            // Check if there is existing progress for this novel to resume
            viewModelScope.launch {
                val progress = repository.getProgressForNovel(novel.id)
                val chapterIdx = progress?.lastReadChapterIndex ?: 0
                _currentChapterIndex.value = chapterIdx
                loadChapterPages(novel.id, chapterIdx)
            }
        }
    }

    fun markAsRead(novelId: String) {
        // Simple mock bookmark/favorite or toggle
    }

    private fun loadChapterPages(novelId: String, chapterIndex: Int) {
        viewModelScope.launch {
            _isLoadingPages.value = true
            try {
                // chapterIndex is 0-based, Firebase chapter_number is 1-based
                val pages = repository.getChapterPages(novelId, chapterIndex + 1)
                _currentChapterPages.value = pages
            } catch (e: Exception) {
                e.printStackTrace()
                _currentChapterPages.value = emptyList()
            } finally {
                _isLoadingPages.value = false
            }
        }
    }

    fun startReading(novel: NovelEntity) {
        _selectedNovel.value = novel
        _isReading.value = true
        viewModelScope.launch {
            val progress = repository.getProgressForNovel(novel.id)
            val chapterIdx = progress?.lastReadChapterIndex ?: 0
            _currentChapterIndex.value = chapterIdx
            loadChapterPages(novel.id, chapterIdx)
        }
    }

    fun startReadingChapter(novel: NovelEntity, chapterIndex: Int, totalChapters: Int) {
        _selectedNovel.value = novel
        _currentChapterIndex.value = chapterIndex
        _isReading.value = true
        loadChapterPages(novel.id, chapterIndex)
        saveProgress(
            novelId = novel.id,
            paragraphIndex = 0,
            chapterIndex = chapterIndex,
            percent = (chapterIndex + 1).toFloat() / totalChapters
        )
    }

    fun stopReading() {
        _isReading.value = false
    }

    fun increaseFontSize() {
        if (_fontSizeSp.value < 28) {
            _fontSizeSp.value += 2
        }
    }

    fun setFontSize(size: Int) {
        _fontSizeSp.value = size.coerceIn(14, 28)
    }

    fun decreaseFontSize() {
        if (_fontSizeSp.value > 14) {
            _fontSizeSp.value -= 2
        }
    }

    fun toggleReadingTheme() {
        _parchmentThemeEnabled.value = !_parchmentThemeEnabled.value
    }

    // Save reading progress to database
    fun saveProgress(novelId: String, paragraphIndex: Int, chapterIndex: Int, percent: Float) {
        val oldIndex = _currentChapterIndex.value
        if (oldIndex != chapterIndex) {
            _currentChapterIndex.value = chapterIndex
            loadChapterPages(novelId, chapterIndex)
        }
        viewModelScope.launch {
            repository.updateReadingProgress(
                novelId = novelId,
                lastReadPosition = paragraphIndex,
                lastReadChapterIndex = chapterIndex,
                progressPercent = percent
            )
        }
    }

    fun resetAllReadingProgress() {
        viewModelScope.launch {
            repository.clearAllProgress()
        }
    }

    private val _volumeKeysScrollEnabled = MutableStateFlow(false)
    val volumeKeysScrollEnabled: StateFlow<Boolean> = _volumeKeysScrollEnabled.asStateFlow()

    fun setVolumeKeysScrollEnabled(enabled: Boolean) {
        _volumeKeysScrollEnabled.value = enabled
    }

    private val _volumeScrollSignal = MutableSharedFlow<Boolean>(extraBufferCapacity = 1)
    val volumeScrollSignal = _volumeScrollSignal.asSharedFlow()

    fun triggerVolumeScroll(isDown: Boolean) {
        viewModelScope.launch {
            _volumeScrollSignal.emit(isDown)
        }
    }
}
