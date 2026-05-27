package com.example.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Pause
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.NovelEntity
import com.example.ui.theme.AmberGold
import com.example.ui.theme.LightGrayText

// 1. SEARCH SCREEN
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun NovelSearchScreen(
    viewModel: NovelViewModel,
    modifier: Modifier = Modifier
) {
    val allNovels by viewModel.allNovels.collectAsState()
    var searchQuery by remember { mutableStateOf("") }

    val recommendedTags = listOf("Codex", "Cyberpunk", "Alchemy", "Mansion", "Science", "Love", "Mystery")

    val filteredNovels = remember(searchQuery, allNovels) {
        if (searchQuery.isBlank()) {
            emptyList()
        } else {
            allNovels.filter { novel ->
                novel.title.contains(searchQuery, ignoreCase = true) ||
                novel.author.contains(searchQuery, ignoreCase = true) ||
                novel.genre.contains(searchQuery, ignoreCase = true) ||
                novel.description.contains(searchQuery, ignoreCase = true)
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(top = 16.dp)
            .testTag("search_screen")
    ) {
        // Search Header
        Text(
            text = "Discover Novels",
            style = MaterialTheme.typography.headlineLarge.copy(
                fontWeight = FontWeight.Black,
                letterSpacing = (-0.5).sp
            ),
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp)
        )

        // Elegant Search Bar
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("Search by title, author, key term...", color = LightGrayText) },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = "Search Icon",
                    tint = MaterialTheme.colorScheme.primary
                )
            },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { searchQuery = "" }) {
                        Icon(
                            imageVector = Icons.Default.Clear,
                            contentDescription = "Clear Search",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp)
                .testTag("search_bar_input"),
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f),
                unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                focusedContainerColor = MaterialTheme.colorScheme.surface
            )
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 80.dp)
        ) {
            if (searchQuery.isBlank()) {
                // Show recommendation keywords/tags when there is no query
                item {
                    Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 20.dp)) {
                        Text(
                            text = "Recommended Fields",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            modifier = Modifier.padding(bottom = 12.dp)
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            recommendedTags.forEach { tag ->
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    tonalElevation = 1.dp,
                                    modifier = Modifier.clickable { searchQuery = tag }
                                ) {
                                    Text(
                                        text = tag,
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(30.dp))

                        // Small guide banner
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.05f)
                            ),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "📚",
                                    fontSize = 28.sp,
                                    modifier = Modifier.padding(end = 12.dp)
                                )
                                Column {
                                    Text(
                                        text = "Search our complete local index",
                                        fontWeight = FontWeight.Bold,
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                    Text(
                                        text = "Type episodes, themes or specific character names to unearth hidden tales.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = LightGrayText
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                if (filteredNovels.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 80.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "🔍",
                                    fontSize = 48.sp,
                                    modifier = Modifier.padding(bottom = 16.dp)
                                )
                                Text(
                                    text = "No matching novels found",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                                Text(
                                    text = "Try focusing on basic genres, author names or edit your spelling.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = LightGrayText,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(horizontal = 32.dp, vertical = 8.dp)
                                )
                            }
                        }
                    }
                } else {
                    item {
                        Text(
                            text = "Results (${filteredNovels.size})",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp)
                        )
                    }
                    items(filteredNovels) { novel ->
                        Box(modifier = Modifier.padding(horizontal = 20.dp)) {
                            NovelCardHorizontal(
                                novel = novel,
                                onClick = { viewModel.openNovelDetails(novel) }
                            )
                        }
                    }
                }
            }
        }
    }
}

// 2. LIBRARY SCREEN
@Composable
fun NovelLibraryScreen(
    viewModel: NovelViewModel,
    modifier: Modifier = Modifier
) {
    val continueReading by viewModel.continueReading.collectAsState()
    val allNovels by viewModel.allNovels.collectAsState()
    val favoritedIds by viewModel.favoritedIds.collectAsState()

    val libraryNovels = remember(allNovels, favoritedIds) {
        allNovels.filter { favoritedIds.contains(it.id) }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(top = 16.dp)
            .testTag("library_screen"),
        contentPadding = PaddingValues(bottom = 80.dp)
    ) {
        // Library Header
        item {
            Text(
                text = "My Library 📚",
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontWeight = FontWeight.Black,
                    letterSpacing = (-0.5).sp
                ),
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp)
            )
        }

        // Library overview statistics cards in raw Row
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Card(
                    modifier = Modifier.weight(1f),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Shelf Total", style = MaterialTheme.typography.bodySmall, color = LightGrayText)
                        Text(
                            text = "${libraryNovels.size}",
                            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Black)
                        )
                    }
                }
                Card(
                    modifier = Modifier.weight(1f),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Reading", style = MaterialTheme.typography.bodySmall, color = LightGrayText)
                        Text(
                            text = "${continueReading.size}",
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontWeight = FontWeight.Black,
                                color = MaterialTheme.colorScheme.primary
                            )
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }

        if (libraryNovels.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 40.dp)
                        .padding(horizontal = 32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("📖", fontSize = 56.sp)
                        Text(
                            "Your Library is empty",
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            "Favorite a book inside the reading canvas with the heart icon to add it here!",
                            textAlign = TextAlign.Center,
                            style = MaterialTheme.typography.bodySmall,
                            color = LightGrayText
                        )
                    }
                }
            }
        } else {
            // Display library novels as beautifully ordered block items
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    libraryNovels.chunked(2).forEach { rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            rowItems.forEach { novel ->
                                val chapters = parseChapters(novel.content)
                                val progress = continueReading.find { it.id == novel.id }
                                val lastRead = progress?.lastReadChapterIndex ?: -1
                                val unreadChaptersCount = (chapters.size - (lastRead + 1)).coerceAtLeast(0)

                                Card(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable { viewModel.openNovelDetails(novel) }
                                        .testTag("library_novel_block_${novel.id}"),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    shape = RoundedCornerShape(16.dp),
                                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        BookCover(
                                            modifier = Modifier
                                                .width(100.dp)
                                                .height(145.dp),
                                            emoji = novel.coverEmoji,
                                            primaryColorHex = novel.primaryColorHex,
                                            secondaryColorHex = novel.secondaryColorHex,
                                            title = novel.title,
                                            author = novel.author,
                                            coverUrl = novel.coverUrl,
                                            cornerRadius = 10.dp
                                        )
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text(
                                                text = novel.title,
                                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                textAlign = TextAlign.Center,
                                                modifier = Modifier.fillMaxWidth()
                                            )
                                            Text(
                                                text = "By ${novel.author}",
                                                style = MaterialTheme.typography.bodySmall.copy(color = LightGrayText, fontSize = 10.sp),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                textAlign = TextAlign.Center,
                                                modifier = Modifier.fillMaxWidth()
                                            )
                                        }

                                        // Badge block: display unread episodes added since last read
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = if (unreadChaptersCount > 0) MaterialTheme.colorScheme.primaryContainer else Color.White.copy(alpha = 0.08f)
                                        ) {
                                            Text(
                                                text = if (unreadChaptersCount > 0) {
                                                    "🔥 $unreadChaptersCount new episodes"
                                                } else {
                                                    "✓ All caught up"
                                                },
                                                style = MaterialTheme.typography.bodySmall.copy(
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 10.sp,
                                                    color = if (unreadChaptersCount > 0) MaterialTheme.colorScheme.onPrimaryContainer else Color.White.copy(alpha = 0.7f)
                                                ),
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                                textAlign = TextAlign.Center
                                            )
                                        }
                                    }
                                }
                            }
                            if (rowItems.size < 2) {
                                repeat(2 - rowItems.size) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// 3. DOWNLOADS SCREEN
@Composable
fun NovelDownloadsScreen(
    viewModel: NovelViewModel,
    modifier: Modifier = Modifier
) {
    val downloadingNovels by viewModel.downloadingNovels.collectAsState()
    var expandedNovelId by remember { mutableStateOf<String?>(null) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(top = 16.dp)
            .testTag("downloads_screen"),
        contentPadding = PaddingValues(bottom = 80.dp)
    ) {
        item {
            Text(
                text = "Downloads 📥",
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontWeight = FontWeight.Black,
                    letterSpacing = (-0.5).sp
                ),
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp)
            )
        }

        if (downloadingNovels.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 100.dp)
                        .padding(horizontal = 40.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Surface(
                            modifier = Modifier.size(120.dp),
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text("📥", fontSize = 48.sp)
                            }
                        }
                        Text(
                            "Nothing in the tube",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black),
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            "Select chapters from any novel details page to start downloading them for offline reading.",
                            textAlign = TextAlign.Center,
                            style = MaterialTheme.typography.bodyMedium,
                            color = LightGrayText,
                            lineHeight = 20.sp
                        )
                    }
                }
            }
        } else {
            items(downloadingNovels) { novelState ->
                val progressPercent = viewModel.getNovelDownloadProgress(novelState)
                val isExpanded = expandedNovelId == novelState.novelId

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 8.dp)
                        .clickable {
                            expandedNovelId = if (isExpanded) null else novelState.novelId
                        }
                        .testTag("download_novel_card_${novelState.novelId}"),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)),
                    shape = RoundedCornerShape(24.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            BookCover(
                                modifier = Modifier
                                    .width(70.dp)
                                    .height(100.dp),
                                emoji = novelState.coverEmoji,
                                primaryColorHex = novelState.primaryColorHex,
                                secondaryColorHex = novelState.secondaryColorHex,
                                title = novelState.title,
                                author = "",
                                coverUrl = novelState.coverUrl,
                                cornerRadius = 12.dp
                            )

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = novelState.title,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    val statusText = if (novelState.isPaused) "Paused" else "Downloading"
                                    val statusColor = if (novelState.isPaused) LightGrayText else MaterialTheme.colorScheme.primary

                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(statusColor)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = statusText,
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            color = statusColor,
                                            fontWeight = FontWeight.Bold
                                        )
                                    )
                                }
                                Spacer(modifier = Modifier.height(12.dp))
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    LinearProgressIndicator(
                                        progress = { progressPercent / 100f },
                                        modifier = Modifier.weight(1f).height(8.dp).clip(CircleShape),
                                        color = MaterialTheme.colorScheme.primary,
                                        trackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)
                                    )
                                    Text(
                                        text = "$progressPercent%",
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Black)
                                    )
                                }
                            }

                            // Controls
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                IconButton(
                                    onClick = {
                                        if (novelState.isPaused) {
                                            viewModel.resumeNovelDownload(novelState.novelId)
                                        } else {
                                            viewModel.pauseNovelDownload(novelState.novelId)
                                        }
                                    }
                                ) {
                                    Icon(
                                        imageVector = if (novelState.isPaused) Icons.Default.PlayArrow else Icons.Default.Pause,
                                        contentDescription = "Toggle Pause",
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                                IconButton(
                                    onClick = { viewModel.deleteNovelDownload(novelState.novelId) }
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = "Delete",
                                        tint = MaterialTheme.colorScheme.error.copy(alpha = 0.6f)
                                    )
                                }
                            }
                        }

                        // Detailed list of downloading episodes if expanded
                        if (isExpanded) {
                            HorizontalDivider(color = Color.White.copy(alpha = 0.1f))
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "Downloading Episode details:",
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                    color = LightGrayText
                                )
                                novelState.episodes.forEach { ep ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(Color.White.copy(alpha = 0.04f), RoundedCornerShape(8.dp))
                                            .padding(horizontal = 12.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = ep.title,
                                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                                            )
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Text(
                                                text = when {
                                                    ep.isDownloaded -> "Completed ✓"
                                                    ep.isDownloading -> "Downloading (${(ep.progress * 100).toInt()}%)..."
                                                    else -> "Queued ⏳"
                                                },
                                                style = MaterialTheme.typography.bodySmall.copy(
                                                    fontSize = 10.sp,
                                                    color = when {
                                                        ep.isDownloaded -> Color(0xFF4CAF50)
                                                        ep.isDownloading -> MaterialTheme.colorScheme.primary
                                                        else -> LightGrayText
                                                    }
                                                )
                                            )
                                        }

                                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                                            if (!ep.isDownloaded) {
                                                IconButton(
                                                    onClick = {
                                                        if (ep.isDownloading) {
                                                            viewModel.pauseEpisodeDownload(novelState.novelId, ep.episodeIndex)
                                                        } else {
                                                            viewModel.resumeEpisodeDownload(novelState.novelId, ep.episodeIndex)
                                                        }
                                                    },
                                                    modifier = Modifier.size(32.dp)
                                                ) {
                                                    if (ep.isDownloading) {
                                                        Box(
                                                            modifier = Modifier.size(16.dp),
                                                            contentAlignment = Alignment.Center
                                                        ) {
                                                            Row(
                                                                horizontalArrangement = Arrangement.spacedBy(2.dp),
                                                                verticalAlignment = Alignment.CenterVertically
                                                            ) {
                                                                Box(modifier = Modifier.size(width = 3.dp, height = 10.dp).background(MaterialTheme.colorScheme.onSurface))
                                                                Box(modifier = Modifier.size(width = 3.dp, height = 10.dp).background(MaterialTheme.colorScheme.onSurface))
                                                            }
                                                        }
                                                    } else {
                                                        Icon(
                                                            imageVector = Icons.Default.PlayArrow,
                                                            contentDescription = "Resume episode",
                                                            tint = MaterialTheme.colorScheme.primary,
                                                            modifier = Modifier.size(16.dp)
                                                        )
                                                    }
                                                }
                                            }

                                            IconButton(
                                                onClick = { viewModel.deleteEpisodeDownload(novelState.novelId, ep.episodeIndex) },
                                                modifier = Modifier.size(32.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Delete,
                                                    contentDescription = "Delete episode",
                                                    tint = MaterialTheme.colorScheme.error.copy(alpha = 0.8f),
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun StatItem(label: String, value: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = label, style = MaterialTheme.typography.bodySmall, color = LightGrayText)
            Text(text = value, style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Black))
        }
    }
}

// 4. PROFILE SCREEN
@Composable
fun NovelProfileScreen(
    viewModel: NovelViewModel,
    modifier: Modifier = Modifier
) {
    val parchmentThemeEnabled by viewModel.parchmentThemeEnabled.collectAsState()
    val fontSizeSp by viewModel.fontSizeSp.collectAsState()
    val continueReading by viewModel.continueReading.collectAsState()

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(top = 16.dp)
            .testTag("profile_screen"),
        contentPadding = PaddingValues(bottom = 80.dp)
    ) {
        // Profile Header
        item {
            Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 20.dp)) {
                Text(
                    text = "My Profile",
                    style = MaterialTheme.typography.headlineLarge.copy(
                        fontWeight = FontWeight.Black,
                        letterSpacing = (-0.8).sp
                    ),
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Manage your reading and experience",
                    style = MaterialTheme.typography.bodyMedium,
                    color = LightGrayText
                )
            }
        }

        // Profile Avatar Card (Premium Style)
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                ),
                shape = RoundedCornerShape(32.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.1f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .clip(CircleShape)
                            .background(
                                brush = Brush.linearGradient(
                                    colors = listOf(
                                        MaterialTheme.colorScheme.primary,
                                        MaterialTheme.colorScheme.tertiary
                                    )
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = "👑", fontSize = 36.sp)
                    }

                    Spacer(modifier = Modifier.width(20.dp))

                    Column {
                        Text(
                            text = "Faith Smart",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black)
                        )
                        Text(
                            text = "Premium Member • Level 42",
                            style = MaterialTheme.typography.bodySmall,
                            color = LightGrayText
                        )
                    }
                }
            }
        }

        // Statistics Row
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatItem(label = "Books Read", value = "12", modifier = Modifier.weight(1f))
                StatItem(label = "Minutes", value = "2.4k", modifier = Modifier.weight(1f))
                StatItem(label = "Rank", value = "#514", modifier = Modifier.weight(1f))
            }
        }

        // App/Reading Preferences Settings Header
        item {
            Text(
                text = "Reading Preferences",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 8.dp)
            )
        }

        // Toggle Parchment Switch Row
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 4.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Parchment Paper Theme", style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold))
                        Text(
                            "Warm, sepia background for long-duration reading comfort.",
                            style = MaterialTheme.typography.bodySmall,
                            color = LightGrayText
                        )
                    }
                    Switch(
                        checked = parchmentThemeEnabled,
                        onCheckedChange = { viewModel.toggleReadingTheme() },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = MaterialTheme.colorScheme.primary,
                            checkedTrackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)
                        ),
                        modifier = Modifier.testTag("switch_parchment_theme")
                    )
                }
            }
        }

        // Font Size Adjuster Row Controls
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 4.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Reading Text Size", style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold))
                    Text(
                        "Adapt text rendering scale up to comfortable sizes for clear focus.",
                        style = MaterialTheme.typography.bodySmall,
                        color = LightGrayText,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = { viewModel.decreaseFontSize() },
                                modifier = Modifier
                                    .background(MaterialTheme.colorScheme.background, CircleShape)
                                    .testTag("profile_decrease_font")
                            ) {
                                Icon(Icons.Default.KeyboardArrowDown, contentDescription = "Decrease Font Size")
                            }

                            Text(
                                text = "${fontSizeSp}sp",
                                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )

                            IconButton(
                                onClick = { viewModel.increaseFontSize() },
                                modifier = Modifier
                                    .background(MaterialTheme.colorScheme.background, CircleShape)
                                    .testTag("profile_increase_font")
                            ) {
                                Icon(Icons.Default.KeyboardArrowUp, contentDescription = "Increase Font Size")
                            }
                        }

                        // Text Live preview box
                        Text(
                            text = "Abc",
                            fontSize = fontSizeSp.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(end = 6.dp)
                        )
                    }
                }
            }
        }

        // Statistics header
        item {
            Text(
                text = "System Metadata",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 8.dp)
            )
        }

        // Info metadata cards list
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 4.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Active User Session", style = MaterialTheme.typography.bodyMedium, color = LightGrayText)
                        Text("2026-05-24 17:05:00", style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold))
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Application Version", style = MaterialTheme.typography.bodyMedium, color = LightGrayText)
                        Text("1.1.0-prod", style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold))
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Active Reads", style = MaterialTheme.typography.bodyMedium, color = LightGrayText)
                        Text("${continueReading.size} series", style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold))
                    }
                }
            }
            Spacer(modifier = Modifier.height(30.dp))
        }
    }
}
