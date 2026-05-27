package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.border
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.filled.Comment
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.material.icons.filled.Lock
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.Image
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.ThumbDown
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.ThumbDown
import com.example.R
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.mutableStateListOf
import android.app.Activity
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.material3.CircularProgressIndicator
import coil.compose.AsyncImage
import coil.request.ImageRequest
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalConfiguration
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.NovelEntity
import com.example.ui.theme.AmberGold
import com.example.ui.theme.LightGrayText
import com.example.ui.theme.MidnightBg
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.MidnightText
import com.example.ui.theme.ParchmentBg
import com.example.ui.theme.ParchmentSurface
import com.example.ui.theme.ParchmentText

data class Chapter(val title: String, val paragraphs: List<String>)

fun parseChapters(fullContent: String): List<Chapter> {
    val items = fullContent.split("[CHAPTER: ")
    val chaptersList = mutableListOf<Chapter>()
    for (item in items) {
        if (item.isBlank()) continue
        val closingBracket = item.indexOf("]")
        if (closingBracket != -1) {
            val title = item.substring(0, closingBracket).trim()
            val body = item.substring(closingBracket + 1).trim()
            val paragraphs = body.split("\n\n")
                .map { it.trim() }
                .filter { it.isNotBlank() }
            chaptersList.add(Chapter(title, paragraphs))
        }
    }
    if (chaptersList.isEmpty()) {
        val paragraphs = fullContent.split("\n\n").map { it.trim() }.filter { it.isNotBlank() }
        chaptersList.add(Chapter("Chapter 1", paragraphs))
    }
    return chaptersList
}

@Composable
fun NovelDetailOverlay(
    viewModel: NovelViewModel,
    modifier: Modifier = Modifier
) {
    val novel by viewModel.selectedNovel.collectAsState()
    val isReading by viewModel.isReading.collectAsState()
    var showInfoDialog by remember { mutableStateOf(false) }
    var selectedDetailTab by remember { mutableStateOf(1) } // Default to Chapters/Episodes tab for authentic feel
    var isSubscribed by remember { mutableStateOf(false) }

    // Downloads and Sheet selection states
    var showMoreSheet by remember { mutableStateOf(false) }
    var showDownloadPage by remember { mutableStateOf(false) }
    val selectedEpisodesState = remember { mutableStateOf(setOf<Int>()) }

    AnimatedVisibility(
        visible = novel != null && !isReading,
        enter = fadeIn(),
        exit = fadeOut()
    ) {
        val currentNovel = novel ?: return@AnimatedVisibility
        val chapters = parseChapters(currentNovel.content)

        if (showInfoDialog) {
            AlertDialog(
                onDismissRequest = { showInfoDialog = false },
                title = { Text("Book Information", fontWeight = FontWeight.Black) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("• Word Count: ${currentNovel.wordCount}")
                        Text("• Rating: ${currentNovel.rating} / 5.0")
                        Text("• Genre: ${currentNovel.genre}")
                        Text("• Status: Completed & cached locally")
                    }
                },
                confirmButton = {
                    TextButton(onClick = { showInfoDialog = false }) {
                        Text("Close", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    }
                }
            )
        }

        Surface(
            modifier = modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .testTag("novel_details_page"),
            color = Color.Black // Explicitly pure black as requested
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                    // Top Custom Nav Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = { viewModel.openNovelDetails(null) },
                        modifier = Modifier.testTag("detail_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.KeyboardArrowLeft,
                            contentDescription = "Back",
                            modifier = Modifier.size(32.dp),
                            tint = Color.White
                        )
                    }

                    // Symmetrical Action Row matching screenshot top-right
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Subscribe Button rectangle (no border radius)
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(0.dp))
                                .background(if (isSubscribed) MaterialTheme.colorScheme.primary else Color.Transparent)
                                .border(1.dp, if (isSubscribed) Color.Transparent else Color.White.copy(alpha = 0.8f), RoundedCornerShape(0.dp))
                                .clickable { isSubscribed = !isSubscribed }
                                .padding(horizontal = 12.dp, vertical = 5.dp)
                        ) {
                            Text(
                                text = if (isSubscribed) "✓ Subscribed" else "+ Subscribe",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSubscribed) Color.Black else Color.White,
                                    fontSize = 12.sp
                                )
                            )
                        }

                        // Info Icon
                        IconButton(
                            onClick = { showInfoDialog = true },
                            modifier = Modifier.size(24.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Info,
                                contentDescription = "Info",
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        // More options Icon
                        IconButton(
                            onClick = { showMoreSheet = true },
                            modifier = Modifier.size(24.dp).testTag("detail_ellipsis_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.MoreVert,
                                contentDescription = "More",
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }

                // Main Details Content
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp)
                ) {
                    // Center Book Cover
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        BookCover(
                            modifier = Modifier
                                .width(200.dp)
                                .height(290.dp),
                            emoji = currentNovel.coverEmoji,
                            primaryColorHex = currentNovel.primaryColorHex,
                            secondaryColorHex = currentNovel.secondaryColorHex,
                            title = currentNovel.title,
                            author = currentNovel.author,
                            cornerRadius = 12.dp
                        )
                    }

                    // Left-Aligned metadata content (Exactly matching Webtoon screenshot)
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp),
                        horizontalAlignment = Alignment.Start
                    ) {
                        // Ranking tag (electric green, bold) e.g., #4 in Drama
                        val rankNum = remember(currentNovel.id) { (1..5).random() }
                        Text(
                            text = "#$rankNum in ${currentNovel.genre}",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = (-0.1).sp
                            ),
                            modifier = Modifier.padding(bottom = 4.dp)
                        )

                        // Title in massive heavy bold
                        Text(
                            text = currentNovel.title,
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontWeight = FontWeight.Black,
                                color = Color.White,
                                fontSize = 26.sp,
                                lineHeight = 32.sp
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )

                        // Creator credits
                        Text(
                            text = currentNovel.author,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = Color.White.copy(alpha = 0.6f),
                                fontWeight = FontWeight.Bold
                            ),
                            modifier = Modifier.padding(top = 4.dp, bottom = 12.dp)
                        )

                        // Story Description (fully intact and above tabs)
                        Text(
                            text = currentNovel.description,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                lineHeight = 21.sp,
                                color = Color.White.copy(alpha = 0.85f)
                            ),
                            modifier = Modifier.padding(bottom = 16.dp)
                        )

                        // Rounded flow pills (Drama, Opposites Attract, Slow Burn)
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.padding(bottom = 24.dp)
                        ) {
                            val tags = listOf(currentNovel.genre, "Opposites Attract", "Slow Burn Romance")
                            tags.forEach { tag ->
                                Box(
                                    modifier = Modifier
                                        .background(Color(0xFF222222), RoundedCornerShape(4.dp))
                                        .padding(horizontal = 8.dp, vertical = 5.dp)
                                ) {
                                    Text(
                                        text = tag,
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White.copy(alpha = 0.7f),
                                            fontSize = 11.sp
                                        )
                                    )
                                }
                            }
                        }

                        // Left-Aligned Underlined Tabs (Preview, Episodes, Comments, Recommendations)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val tabs = listOf("Preview", "Episodes", "Comments", "Recommendations")
                            tabs.forEachIndexed { index, tabTitle ->
                                val isSelected = selectedDetailTab == index
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable { selectedDetailTab = index }
                                        .testTag("detail_tab_$index")
                                        .padding(vertical = 8.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = tabTitle,
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            fontWeight = if (isSelected) FontWeight.Black else FontWeight.Bold,
                                            color = if (isSelected) Color.White else Color.White.copy(alpha = 0.5f),
                                            fontSize = 12.sp
                                        ),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        textAlign = TextAlign.Center
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    // Underlined indicator
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth(0.5f)
                                            .height(3.dp)
                                            .background(if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent)
                                    )
                                }
                            }
                        }

                        // Divider line between the tabs and the contents
                        HorizontalDivider(color = Color.White.copy(alpha = 0.15f))

                        Spacer(modifier = Modifier.height(20.dp))

                        // Selected Tab Content Area
                        when (selectedDetailTab) {
                            0 -> {
                                // Excerpt Preview
                                val firstChapter = chapters.firstOrNull()
                                if (firstChapter != null) {
                                    Text(
                                        text = "Preview Excerpt: ${firstChapter.title}",
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = Color.White),
                                        modifier = Modifier.padding(bottom = 12.dp)
                                    )
                                    firstChapter.paragraphs.take(2).forEach { paragraph ->
                                        Text(
                                            text = paragraph,
                                            style = MaterialTheme.typography.bodyMedium.copy(
                                                lineHeight = 22.sp,
                                                color = Color.White.copy(alpha = 0.8f)
                                            ),
                                            modifier = Modifier.padding(bottom = 12.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Button(
                                        onClick = { viewModel.startReadingChapter(currentNovel, 0, chapters.size) },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("preview_read_button"),
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = MaterialTheme.colorScheme.primary,
                                            contentColor = Color.Black
                                        )
                                    ) {
                                        Text("Start Reading Now", fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                            1 -> {
                                // Episodes vertical list styled cleanly with dividers & thumbnails mimicking screenshot
                                chapters.forEachIndexed { index, chapter ->
                                    val cleanTitle = remember(chapter.title) {
                                        if (chapter.title.startsWith("Chapter ", ignoreCase = true)) {
                                            val part = chapter.title.substringAfter("Chapter ").trim()
                                            if (part.contains(": ")) part.substringAfter(": ").trim() else part
                                        } else {
                                            chapter.title
                                        }
                                    }

                                    val episodeDate = remember(index) {
                                        val dateList = listOf(
                                            "Sep 10, 2025", "Sep 17, 2025", "Sep 24, 2025", "Oct 1, 2025", "Oct 8, 2025",
                                            "Oct 15, 2025", "Oct 22, 2025", "Oct 29, 2025", "Nov 5, 2025", "Nov 12, 2025",
                                            "Nov 19, 2025", "Nov 26, 2025", "Dec 3, 2025", "Dec 10, 2025", "Dec 17, 2025"
                                        )
                                        if (index < dateList.size) dateList[index] else {
                                            val extraWeeks = index - dateList.size + 1
                                            "Dec ${17 + (extraWeeks * 7) % 28}, 2025"
                                        }
                                    }

                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { viewModel.startReadingChapter(currentNovel, index, chapters.size) }
                                            .testTag("detail_chapter_item_$index")
                                            .padding(vertical = 12.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                // Episode Thumbnail panel
                                                Box(
                                                    modifier = Modifier
                                                        .size(width = 86.dp, height = 64.dp)
                                                        .clip(RoundedCornerShape(6.dp))
                                                        .background(
                                                            androidx.compose.ui.graphics.Brush.linearGradient(
                                                                colors = listOf(
                                                                    Color(0xFF1E1E1E),
                                                                    Color(0xFF282828)
                                                                )
                                                            )
                                                        )
                                                        .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(6.dp)),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    val miniIcon = when {
                                                        currentNovel.coverEmoji == "🧙‍♂️" || currentNovel.title.contains("Codex") || currentNovel.title.contains("Whispering") -> Icons.Default.Star
                                                        currentNovel.coverEmoji == "🌌" || currentNovel.coverEmoji == "🚀" || currentNovel.title.contains("Void") || currentNovel.title.contains("Neon") -> Icons.Default.Bolt
                                                        currentNovel.coverEmoji == "⚙️" || currentNovel.title.contains("Clockwork") || currentNovel.title.contains("Alchemist") -> Icons.Default.Settings
                                                        currentNovel.coverEmoji == "🎭" || currentNovel.title.contains("Masquerade") -> Icons.Default.Lock
                                                        currentNovel.coverEmoji == "✨" || currentNovel.title.contains("Celestia") -> Icons.Default.Favorite
                                                        else -> Icons.Default.Star
                                                    }
                                                    Icon(
                                                        imageVector = miniIcon,
                                                        contentDescription = null,
                                                        tint = Color.White.copy(alpha = 0.5f),
                                                        modifier = Modifier.size(24.dp)
                                                    )
                                                }

                                                Spacer(modifier = Modifier.width(16.dp))

                                                Column {
                                                    Text(
                                                        text = "Ep. ${index + 1} - $cleanTitle",
                                                        style = MaterialTheme.typography.bodyLarge.copy(
                                                            fontWeight = FontWeight.Bold,
                                                            color = Color.White
                                                        ),
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                    Text(
                                                        text = episodeDate,
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = LightGrayText,
                                                        modifier = Modifier.padding(top = 4.dp)
                                                    )
                                                }
                                            }

                                            // Rectangular "Read" Button exactly matching requested flat style
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(0.dp))
                                                    .border(1.dp, Color.White.copy(alpha = 0.40f), RoundedCornerShape(0.dp))
                                                    .clickable { viewModel.startReadingChapter(currentNovel, index, chapters.size) }
                                                    .padding(horizontal = 14.dp, vertical = 6.dp)
                                            ) {
                                                Text(
                                                    text = "Read",
                                                    style = MaterialTheme.typography.bodySmall.copy(
                                                        color = Color.White,
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 12.sp
                                                    )
                                                )
                                            }
                                        }
                                        Spacer(modifier = Modifier.height(12.dp))
                                        HorizontalDivider(color = Color.White.copy(alpha = 0.08f))
                                    }
                                }
                            }
                            2 -> {
                                // Comments feed
                                NovelCommentsSection()
                            }
                            3 -> {
                                // Recommendations
                                NovelRecommendationsSection(viewModel = viewModel)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(48.dp))
                }

                // --- BOTTOM SHEET SLIDE-IN FOR EPISODES SELECTION ---
                if (showMoreSheet) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color.Black.copy(alpha = 0.5f))
                                .clickable { showMoreSheet = false }
                        )

                        androidx.compose.animation.AnimatedVisibility(
                            visible = showMoreSheet,
                            enter = androidx.compose.animation.slideInVertically(initialOffsetY = { it }),
                            exit = androidx.compose.animation.slideOutVertically(targetOffsetY = { it }),
                            modifier = Modifier.align(Alignment.BottomCenter)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                                color = MaterialTheme.colorScheme.surface,
                                tonalElevation = 8.dp,
                                modifier = Modifier.fillMaxWidth().clickable(enabled = false, onClick = {})
                            ) {
                                Column(
                                    modifier = Modifier.padding(24.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(16.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(width = 40.dp, height = 4.dp)
                                            .background(LightGrayText, RoundedCornerShape(2.dp))
                                    )

                                    Text(
                                        text = "Downloads Option",
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )

                                    Button(
                                        onClick = {
                                            showMoreSheet = false
                                            showDownloadPage = true
                                        },
                                        modifier = Modifier.fillMaxWidth().testTag("bottom_sheet_download_episodes_button")
                                    ) {
                                        Text("Download Episodes 📥", fontWeight = FontWeight.Bold)
                                    }

                                    OutlinedButton(
                                        onClick = { showMoreSheet = false },
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text("Cancel")
                                    }
                                }
                            }
                        }
                    }
                }

                // --- EPISODES SELECTION PAGE OVERLAY ---
                if (showDownloadPage) {
                    Surface(
                        modifier = Modifier.fillMaxSize(),
                        color = MaterialTheme.colorScheme.background
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(16.dp)
                        ) {
                            // Header with back button
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
                            ) {
                                IconButton(onClick = { showDownloadPage = false }) {
                                    Icon(
                                        imageVector = Icons.Default.KeyboardArrowLeft,
                                        contentDescription = "Back",
                                        tint = MaterialTheme.colorScheme.onBackground,
                                        modifier = Modifier.size(32.dp)
                                    )
                                }
                                Text(
                                    text = "Select Episodes to Download",
                                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                            }

                            // Select All & Unmark All buttons
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = {
                                        selectedEpisodesState.value = chapters.indices.toSet()
                                    },
                                    modifier = Modifier.weight(1f),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                                    )
                                ) {
                                    Text("Select All", fontWeight = FontWeight.Bold)
                                }

                                OutlinedButton(
                                    onClick = {
                                        selectedEpisodesState.value = emptySet()
                                    },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("Unmark All", fontWeight = FontWeight.Bold)
                                }
                            }

                            // Scrollable list of checkboxes for episodes
                            LazyColumn(
                                modifier = Modifier.weight(1f).fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                itemsIndexed(chapters) { index, chapter ->
                                    val isSelected = selectedEpisodesState.value.contains(index)
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(
                                                if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
                                                else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                                RoundedCornerShape(8.dp)
                                            )
                                            .clickable {
                                                selectedEpisodesState.value = if (isSelected) {
                                                    selectedEpisodesState.value - index
                                                } else {
                                                    selectedEpisodesState.value + index
                                                }
                                            }
                                            .padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = "Episode ${index + 1}: ${chapter.title}",
                                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                            color = MaterialTheme.colorScheme.onBackground
                                        )
                                        Checkbox(
                                            checked = isSelected,
                                            onCheckedChange = { checked ->
                                                selectedEpisodesState.value = if (checked) {
                                                    selectedEpisodesState.value + index
                                                } else {
                                                    selectedEpisodesState.value - index
                                                }
                                            }
                                        )
                                    }
                                }
                            }

                            // Action download button
                            Button(
                                onClick = {
                                    if (selectedEpisodesState.value.isNotEmpty()) {
                                        viewModel.startDownload(currentNovel, selectedEpisodesState.value.toList())
                                        showDownloadPage = false
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 12.dp)
                                    .testTag("start_downloads_button"),
                                enabled = selectedEpisodesState.value.isNotEmpty()
                            ) {
                                Text(
                                    text = "Start Download (${selectedEpisodesState.value.size} Episodes)",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun NovelCommentsSection() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("novel_comments_section"),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 48.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "No comments yet.",
                style = MaterialTheme.typography.bodyMedium.copy(color = LightGrayText),
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun NovelRecommendationsSection(
    viewModel: NovelViewModel,
    modifier: Modifier = Modifier
) {
    val currentNovel by viewModel.selectedNovel.collectAsState()
    val allNovels by viewModel.allNovels.collectAsState()
    val recommendations = remember(currentNovel, allNovels) {
        allNovels.filter { it.id != currentNovel?.id }.take(3)
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("novel_recommendations_section"),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        if (recommendations.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 32.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No recommendations available.",
                    style = MaterialTheme.typography.bodyMedium.copy(color = LightGrayText)
                )
            }
        } else {
            Text(
                text = "Readers Also Liked:",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White
                ),
                modifier = Modifier.padding(bottom = 8.dp)
            )

            recommendations.forEach { recommendedNovel ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { viewModel.openNovelDetails(recommendedNovel) }
                        .testTag("recommended_item_${recommendedNovel.id}"),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFF161616)
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        BookCover(
                            modifier = Modifier
                                .width(56.dp)
                                .height(82.dp),
                            emoji = recommendedNovel.coverEmoji,
                            primaryColorHex = recommendedNovel.primaryColorHex,
                            secondaryColorHex = recommendedNovel.secondaryColorHex,
                            title = recommendedNovel.title,
                            author = recommendedNovel.author,
                            cornerRadius = 6.dp
                        )
                        Spacer(modifier = Modifier.width(16.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = recommendedNovel.title,
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    fontWeight = FontWeight.Black,
                                    color = Color.White
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = recommendedNovel.author,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = LightGrayText,
                                    fontWeight = FontWeight.Bold
                                ),
                                modifier = Modifier.padding(top = 2.dp)
                            )
                            Box(
                                modifier = Modifier
                                    .padding(top = 8.dp)
                                    .background(Color(0xFF222222), RoundedCornerShape(4.dp))
                                    .padding(horizontal = 8.dp, vertical = 3.dp)
                            ) {
                                Text(
                                    text = recommendedNovel.genre,
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 10.sp
                                    )
                                )
                            }
                        }

                        Text(
                            text = "View →",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                }
            }
        }
    }
}

data class CustomComment(
    val author: String,
    val avatarText: String,
    val avatarColor: Color,
    val content: String,
    val date: String,
    val likesCount: Int,
    val repliesCount: Int = 0,
    val imageResId: Int? = null,
    val isLiked: Boolean = false,
    val isDisliked: Boolean = false
)

@Composable
fun NovelReadingCanvas(
    viewModel: NovelViewModel,
    modifier: Modifier = Modifier
) {
    val novel by viewModel.selectedNovel.collectAsState()
    val isReading by viewModel.isReading.collectAsState()
    val currentChapterIndex by viewModel.currentChapterIndex.collectAsState()
    val chapterPages by viewModel.currentChapterPages.collectAsState()
    val isLoadingPages by viewModel.isLoadingPages.collectAsState()
    val fontSizeSp by viewModel.fontSizeSp.collectAsState()
    val parchmentEnabled by viewModel.parchmentThemeEnabled.collectAsState()
    val favoritedIds by viewModel.favoritedIds.collectAsState()

    AnimatedVisibility(
        visible = isReading && novel != null,
        enter = fadeIn(),
        exit = fadeOut()
    ) {
        val currentNovel = novel ?: return@AnimatedVisibility
        val chapters = parseChapters(currentNovel.content)
        val safeChapterIndex = currentChapterIndex.coerceIn(0, chapters.size - 1)
        val activeChapter = chapters[safeChapterIndex]

        // Custom local reading colors depending on selected theme override
        val bgReadingColor = if (parchmentEnabled) ParchmentBg else MidnightBg
        val textReadingColor = if (parchmentEnabled) ParchmentText else MidnightText
        val surfaceControlsColor = if (parchmentEnabled) ParchmentSurface else MidnightSurface

        // Track changes to Chapter to auto-save novel reading progress
        LaunchedEffect(safeChapterIndex, currentNovel.id) {
            val totalChapters = chapters.size
            val progressPercentString = (safeChapterIndex + 1).toFloat() / totalChapters
            viewModel.saveProgress(
                novelId = currentNovel.id,
                paragraphIndex = 0,
                chapterIndex = safeChapterIndex,
                percent = progressPercentString
            )
        }

        var showBars by remember { mutableStateOf(true) }
        var showChaptersDrawer by remember { mutableStateOf(false) }
        var activeLockChapterTitle by remember { mutableStateOf<String?>(null) }
        val context = LocalContext.current

        var showSeeMorePage by remember { mutableStateOf(false) }
        var showCommentsPage by remember { mutableStateOf(false) }

        // Customizable reading settings
        var isAutoPlayOn by remember { mutableStateOf(false) }
        var autoPlaySpeed by remember { mutableStateOf(4f) }
        var isTimeOn by remember { mutableStateOf(false) }
        val enableVolumeKeysScroll by viewModel.volumeKeysScrollEnabled.collectAsState()
        var chapterReminding by remember { mutableStateOf(true) }
        var displaySystemStatusBar by remember { mutableStateOf(true) }
        var simulatedBrightness by remember { mutableStateOf(0.6f) }
        var enableFullScreenOnBiggerDevices by remember { mutableStateOf(true) }

        // Episode reader custom comments list
        val commentsList = remember {
            mutableStateListOf(
                CustomComment(
                    author = "T☆",
                    avatarText = "T",
                    avatarColor = Color(0xFF8A9A86),
                    content = "this is stress bro",
                    date = "04-12",
                    likesCount = 8096,
                    repliesCount = 10
                ),
                CustomComment(
                    author = "୧⍤⃝>",
                    avatarText = "S",
                    avatarColor = Color(0xFFE91E63),
                    content = "0:12 my dumb ahh would've gone right",
                    date = "04-08",
                    likesCount = 1510,
                    repliesCount = 6
                ),
                CustomComment(
                    author = "Wamumun (Water Munes)",
                    avatarText = "W",
                    avatarColor = Color(0xFF2196F3),
                    content = "Slow down bro, I'm not in a hurry",
                    date = "04-09",
                    likesCount = 691,
                    imageResId = R.drawable.img_corgi_shocked
                )
            )
        }
        var newCommentText by remember { mutableStateOf("") }
        val scrollState = rememberScrollState()

        // Toggle OS status bar visibility dynamically based on user setting and visibility flag
        LaunchedEffect(showBars, displaySystemStatusBar) {
            val activity = context as? Activity
            val window = activity?.window
            if (window != null) {
                val windowInsetsController = WindowCompat.getInsetsController(window, window.decorView)
                if (showBars && displaySystemStatusBar) {
                    windowInsetsController.show(WindowInsetsCompat.Type.statusBars())
                } else {
                    windowInsetsController.hide(WindowInsetsCompat.Type.statusBars())
                }
            }
        }

        // Clean-up and restore status bar visibility on exit/dispose
        DisposableEffect(Unit) {
            onDispose {
                val activity = context as? Activity
                val window = activity?.window
                if (window != null) {
                    val windowInsetsController = WindowCompat.getInsetsController(window, window.decorView)
                    windowInsetsController.show(WindowInsetsCompat.Type.statusBars())
                }
            }
        }

        Box(
            modifier = modifier
                .fillMaxSize()
                .background(bgReadingColor)
                .clickable(
                    interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                    indication = null
                ) {
                    showBars = !showBars
                }
                .testTag("reading_canvas")
        ) {
            // High-fidelity smooth Auto Play scroll loop
            val isCurrentlyInReadingPage = !showSeeMorePage && !showCommentsPage && isReading
            if (isAutoPlayOn && isCurrentlyInReadingPage) {
                LaunchedEffect(autoPlaySpeed) {
                    while (isActive) {
                        delay(25)
                        if (scrollState.value < scrollState.maxValue) {
                            scrollState.scrollBy(autoPlaySpeed)
                        } else {
                            isAutoPlayOn = false
                        }
                    }
                }
            }

            // Force stop autoplay when entering comments page or exiting reading mode
            LaunchedEffect(showCommentsPage, isReading) {
                if (showCommentsPage || !isReading) {
                    isAutoPlayOn = false
                }
            }

            // Listen to physical volume key scroll signals
            LaunchedEffect(Unit) {
                viewModel.volumeScrollSignal.collect { isDown ->
                    if (enableVolumeKeysScroll) {
                        val amount = 450
                        if (isDown) {
                            scrollState.animateScrollTo((scrollState.value + amount).coerceAtMost(scrollState.maxValue))
                        } else {
                            scrollState.animateScrollTo((scrollState.value - amount).coerceAtLeast(0))
                        }
                    }
                }
            }

            // 1. Scrollable core reading body (covers full screen behind top/bottom bars)
            val isTablet = LocalConfiguration.current.screenWidthDp > 600
            val contentModifier = if (isTablet && !enableFullScreenOnBiggerDevices) {
                Modifier
                    .width(600.dp)
                    .align(Alignment.TopCenter)
                    .fillMaxHeight()
                    .clickable(
                        interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                        indication = null
                    ) {
                        showBars = !showBars
                    }
                    .verticalScroll(scrollState)
                    .padding(horizontal = 20.dp)
            } else {
                Modifier
                    .fillMaxSize()
                    .clickable(
                        interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                        indication = null
                    ) {
                        showBars = !showBars
                    }
                    .verticalScroll(scrollState)
                    .padding(horizontal = 20.dp)
            }

            Column(
                modifier = contentModifier
            ) {
                // Dynamic Spacer at the top under the status bar
                Spacer(modifier = Modifier.statusBarsPadding().height(64.dp))

                if (isLoadingPages) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(400.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                    }
                } else if (chapterPages.isNotEmpty()) {
                    // Render image pages if available from Firebase
                    chapterPages.forEachIndexed { index, imageUrl ->
                        val isGif = imageUrl.lowercase().endsWith(".gif")
                        AsyncImage(
                            model = ImageRequest.Builder(LocalContext.current)
                                .data(imageUrl)
                                .crossfade(true)
                                .build(),
                            contentDescription = "Page $index",
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            contentScale = ContentScale.FillWidth
                        )
                    }
                } else {
                    // Paragraphs as Graphic Manga/Webtoon panels (Fallback to text content)
                    activeChapter.paragraphs.forEachIndexed { index, para ->
                        MangaComicPanel(
                            index = index,
                            text = para,
                            genre = currentNovel.genre,
                            fontSizeSp = fontSizeSp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))

                // Chapter Traversal Controls (Previous / Next)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = {
                            if (safeChapterIndex > 0) {
                                viewModel.saveProgress(currentNovel.id, 0, safeChapterIndex - 1, (safeChapterIndex).toFloat() / chapters.size)
                            }
                        },
                        enabled = safeChapterIndex > 0,
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = textReadingColor,
                            disabledContentColor = textReadingColor.copy(alpha = 0.3f)
                        ),
                        border = ButtonDefaults.outlinedButtonBorder.copy(),
                        modifier = Modifier.width(135.dp)
                    ) {
                        Text(text = "← Prev", fontWeight = FontWeight.Bold)
                    }

                    Text(
                        text = "${safeChapterIndex + 1} of ${chapters.size}",
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = textReadingColor
                    )

                    Button(
                        onClick = {
                            if (safeChapterIndex < chapters.size - 1) {
                                viewModel.saveProgress(currentNovel.id, 0, safeChapterIndex + 1, (safeChapterIndex + 2).toFloat() / chapters.size)
                            } else {
                                // Finished book state
                                viewModel.stopReading()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (parchmentEnabled) AmberGold else Color(0xFFDCA134),
                            contentColor = Color.White
                        ),
                        modifier = Modifier.width(135.dp)
                    ) {
                        Text(
                            text = if (safeChapterIndex == chapters.size - 1) "Finish 🎉" else "Next →",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // Dynamic Spacer at the bottom to clear the sticky bottom menu
                Spacer(modifier = Modifier.navigationBarsPadding().height(80.dp))
            }

            // Visually dim the core area based on simulated screen brightness settings
            if (simulatedBrightness < 1.0f) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 1.0f - simulatedBrightness))
                )
            }

            // 2. Top Navigation Bar (matching App Theme, stuck to top with 100% width, sliding animation)
            AnimatedVisibility(
                visible = showBars,
                enter = slideInVertically(initialOffsetY = { -it }) + fadeIn(),
                exit = slideOutVertically(targetOffsetY = { -it }) + fadeOut(),
                modifier = Modifier.align(Alignment.TopCenter)
            ) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("floating_top_nav"),
                    color = Color(0xFF121212)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .height(56.dp)
                            .padding(horizontal = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = { viewModel.stopReading() },
                            modifier = Modifier.testTag("reading_close_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.ArrowBack,
                                contentDescription = "Stop Reading",
                                tint = Color.White
                            )
                        }

                        Text(
                            text = "Episode ${safeChapterIndex + 1}",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )

                        IconButton(
                            onClick = { /* Ellipsis Options Toggle */ }
                        ) {
                            Icon(
                                imageVector = Icons.Default.MoreVert,
                                contentDescription = "Options",
                                tint = Color.White
                            )
                        }
                    }
                }
            }

            // 3. Bottom Menu / Settings Panel Switcher
            AnimatedVisibility(
                visible = showBars,
                enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
                exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
                modifier = Modifier.align(Alignment.BottomCenter)
            ) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("floating_bottom_menu"),
                    color = Color(0xFF121212)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .height(56.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceAround
                    ) {
                        // List icon (Opens chapters selection list drawer)
                        IconButton(
                            onClick = { showChaptersDrawer = true }
                        ) {
                            Icon(
                                imageVector = Icons.Default.List,
                                contentDescription = "Episodes List",
                                tint = Color.White
                            )
                        }

                        // Favorite add-to-library icon
                        val isBookFavorited = favoritedIds.contains(currentNovel.id)
                        IconButton(
                            onClick = { viewModel.toggleFavorite(currentNovel.id) },
                            modifier = Modifier.testTag("reader_favorite_button")
                        ) {
                            Icon(
                                imageVector = if (isBookFavorited) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                                contentDescription = "Favorite",
                                tint = if (isBookFavorited) Color(0xFFFFC107) else Color.White
                            )
                        }

                        // Settings icon (Direct to See More Settings Page)
                        IconButton(
                            onClick = {
                                showSeeMorePage = true
                                showBars = false
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Settings,
                                contentDescription = "Settings",
                                tint = Color.White
                            )
                        }

                        // Comment / Discussion icon
                        IconButton(
                            onClick = { showCommentsPage = true }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Comment,
                                contentDescription = "Comments",
                                tint = Color.White
                            )
                        }
                    }
                }
            }

            // 4. Dark Scrim when chapters drawer slides in
            AnimatedVisibility(
                visible = showChaptersDrawer,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier.fillMaxSize()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.55f))
                        .clickable(
                            interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                            indication = null
                        ) {
                            showChaptersDrawer = false
                        }
                )
            }

            // 5. Sliding Chapters Selector Drawer (Slides in cleanly from the Left)
            AnimatedVisibility(
                visible = showChaptersDrawer,
                enter = slideInHorizontally(initialOffsetX = { -it }),
                exit = slideOutHorizontally(targetOffsetX = { -it }),
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .fillMaxHeight()
                    .fillMaxWidth(0.82f)
            ) {
                Surface(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth()
                        .testTag("sliding_chapters_drawer"),
                    color = Color(0xFF1A1A1A)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .statusBarsPadding()
                            .navigationBarsPadding()
                    ) {
                        // "Contents" Title block centered at the top exactly matching the user's reference
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 18.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "Contents",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White,
                                    fontSize = 19.sp,
                                    letterSpacing = 0.5.sp
                                ),
                                modifier = Modifier.padding(bottom = 8.dp)
                            )

                            // Blue/Indigo highlight indicator bar under the title
                            Box(
                                modifier = Modifier
                                    .width(62.dp)
                                    .height(3.dp)
                                    .background(Color.White)
                            )
                        }

                        // Thin subtle elegant dividing boundary
                        HorizontalDivider(
                            color = Color.White.copy(alpha = 0.12f),
                            thickness = 1.dp
                        )

                        // Vertical list scroll layout
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(vertical = 4.dp)
                        ) {
                            itemsIndexed(chapters) { index, chapter ->
                                val cleanTitle = remember(chapter.title) {
                                    if (chapter.title.startsWith("Chapter ", ignoreCase = true)) {
                                        val part = chapter.title.substringAfter("Chapter ").trim()
                                        if (part.contains(": ")) part.substringAfter(": ").trim() else part
                                    } else {
                                        chapter.title
                                    }
                                }

                                val isCurrent = index == safeChapterIndex
                                val isLocked = index >= 6 // Locke'd chapters index representation for premium look

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(
                                            if (isCurrent) Color.White.copy(alpha = 0.04f) else Color.Transparent
                                        )
                                        .clickable {
                                            if (isLocked) {
                                                activeLockChapterTitle = "Chapter ${index + 1} $cleanTitle"
                                            } else {
                                                viewModel.saveProgress(
                                                    currentNovel.id,
                                                    0,
                                                    index,
                                                    (index + 1).toFloat() / chapters.size
                                                )
                                                showChaptersDrawer = false
                                            }
                                        }
                                        .padding(horizontal = 16.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    // Sequence position
                                    Text(
                                        text = "${index + 1}",
                                        style = MaterialTheme.typography.bodyLarge.copy(
                                            fontWeight = FontWeight.Bold,
                                            color = if (isCurrent) MaterialTheme.colorScheme.primary else Color(0xFFC0C0C0),
                                            fontSize = 15.sp
                                        ),
                                        modifier = Modifier.width(32.dp),
                                        textAlign = TextAlign.Start
                                    )

                                    // Rectangular Crop aspect ratio comic/novel thumbnail matching user screenshot
                                    Box(
                                        modifier = Modifier
                                            .size(width = 72.dp, height = 44.dp)
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(
                                                Brush.linearGradient(
                                                    colors = listOf(
                                                        Color(0xFF2C2C2C),
                                                        Color(0xFF1B1B1B)
                                                    )
                                                )
                                            )
                                            .border(
                                                width = 1.dp,
                                                color = Color.White.copy(alpha = 0.08f),
                                                shape = RoundedCornerShape(4.dp)
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        val miniIcon = when {
                                            currentNovel.coverEmoji == "🧙‍♂️" || currentNovel.title.contains("Codex") || currentNovel.title.contains("Whispering") -> Icons.Default.Star
                                            currentNovel.coverEmoji == "🌌" || currentNovel.coverEmoji == "🚀" || currentNovel.title.contains("Void") || currentNovel.title.contains("Neon") -> Icons.Default.Bolt
                                            currentNovel.coverEmoji == "⚙️" || currentNovel.title.contains("Clockwork") || currentNovel.title.contains("Alchemist") -> Icons.Default.Settings
                                            currentNovel.coverEmoji == "🎭" || currentNovel.title.contains("Masquerade") -> Icons.Default.Lock
                                            currentNovel.coverEmoji == "✨" || currentNovel.title.contains("Celestia") -> Icons.Default.Favorite
                                            else -> Icons.Default.Star
                                        }
                                        Icon(
                                            imageVector = miniIcon,
                                            contentDescription = null,
                                            tint = Color.White.copy(alpha = 0.5f),
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }

                                    Spacer(modifier = Modifier.width(16.dp))

                                    // Episode textual identities
                                    Column(
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text(
                                            text = "Chapter ${index + 1}",
                                            style = MaterialTheme.typography.bodyMedium.copy(
                                                fontWeight = FontWeight.SemiBold,
                                                color = if (isCurrent) MaterialTheme.colorScheme.primary else Color.White,
                                                fontSize = 13.sp
                                            ),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = cleanTitle,
                                            style = MaterialTheme.typography.bodySmall.copy(
                                                color = if (isCurrent) MaterialTheme.colorScheme.primary.copy(alpha = 0.75f) else Color.Gray,
                                                fontWeight = FontWeight.Medium,
                                                fontSize = 11.sp
                                            ),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }

                                    // Lock indicator configuration on the right
                                    if (isLocked) {
                                        Icon(
                                            imageVector = Icons.Default.Lock,
                                            contentDescription = "Locked Chapter",
                                            tint = Color.White.copy(alpha = 0.45f),
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 6. Premium Coin/Ad-unlock Dialog
            if (activeLockChapterTitle != null) {
                AlertDialog(
                    onDismissRequest = { activeLockChapterTitle = null },
                    title = {
                        Text(
                            text = "Unlock Episode? 🪙",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        )
                    },
                    text = {
                        Text(
                            text = "Would you like to unlock \"$activeLockChapterTitle\" using 10 Coins, or unlock with an Ad or Subscription?",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = Color.White.copy(alpha = 0.82f)
                            )
                        )
                    },
                    confirmButton = {
                        Button(
                            onClick = {
                                activeLockChapterTitle = null
                                // For a great user experience, simulate unlocking the chapter and navigating directly to it!
                                showChaptersDrawer = false
                                // Find index of the clicked chapter
                                val matchIndex = chapters.indexOfFirst {
                                    val clean = if (it.title.startsWith("Chapter ", ignoreCase = true)) {
                                        val part = it.title.substringAfter("Chapter ").trim()
                                        if (part.contains(": ")) part.substringAfter(": ").trim() else part
                                    } else {
                                        it.title
                                    }
                                    activeLockChapterTitle?.contains(clean) == true
                                }
                                if (matchIndex != -1) {
                                    viewModel.saveProgress(
                                        currentNovel.id,
                                        0,
                                        matchIndex,
                                        (matchIndex + 1).toFloat() / chapters.size
                                    )
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = Color.Black
                            )
                        ) {
                            Text("Unlock Now", fontWeight = FontWeight.Bold)
                        }
                    },
                    dismissButton = {
                        TextButton(
                            onClick = { activeLockChapterTitle = null }
                        ) {
                            Text("Cancel", color = Color.White.copy(alpha = 0.6f))
                        }
                    },
                    containerColor = Color(0xFF151515),
                    titleContentColor = Color.White,
                    textContentColor = Color.White
                )
            }

            // 7. Ambient Info Overlay Panel (Time clock status display)
            if (isTimeOn) {
                Row(
                    modifier = Modifier
                        .statusBarsPadding()
                        .padding(top = 74.dp, end = 16.dp)
                        .align(Alignment.TopEnd)
                        .background(Color.Black.copy(alpha = 0.75f), RoundedCornerShape(12.dp))
                        .border(1.dp, Color.White.copy(alpha = 0.15f), RoundedCornerShape(12.dp))
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Schedule,
                        contentDescription = "Time",
                        tint = Color.White.copy(alpha = 0.9f),
                        modifier = Modifier.size(12.dp)
                    )
                    val currentTime = remember {
                        val formatter = java.text.SimpleDateFormat("HH:mm", java.util.Locale.getDefault())
                        formatter.format(java.util.Date())
                    }
                    Text(
                        text = currentTime,
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontSize = 11.sp,
                            color = Color.White.copy(alpha = 0.9f),
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                }
            }

            // 11. AUTOPLAY SPEED CONTROLLER HUD (Visible when autoplay is active)
            AnimatedVisibility(
                visible = isAutoPlayOn,
                enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
                exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
                modifier = Modifier.align(Alignment.BottomCenter)
            ) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .testTag("autoplay_controller_hud"),
                    color = Color(0xEB161616) // Sleek dark matching client design
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp, vertical = 20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Slider Row (Slowest speed indicator -> Slider -> Fastest speed indicator)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Schedule,
                                contentDescription = "Slow Speed",
                                tint = Color.White.copy(alpha = 0.6f),
                                modifier = Modifier.size(24.dp)
                            )

                            Slider(
                                value = autoPlaySpeed,
                                onValueChange = { autoPlaySpeed = it },
                                valueRange = 1f..12f,
                                colors = SliderDefaults.colors(
                                    thumbColor = Color.White,
                                    activeTrackColor = Color.White,
                                    inactiveTrackColor = Color.White.copy(alpha = 0.15f)
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(horizontal = 12.dp)
                                    .testTag("autoplay_speed_slider")
                            )

                            Icon(
                                imageVector = Icons.Default.Bolt,
                                contentDescription = "Fast Speed",
                                tint = Color.White,
                                modifier = Modifier.size(24.dp)
                            )
                        }

                        // "Quit Autoplay" pill button matching screenshot aesthetics
                        Button(
                            onClick = {
                                isAutoPlayOn = false
                                showBars = true // restore standard bar systems after quitting
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF333333),
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(50),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("quit_autoplay_btn"),
                            contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.PowerSettingsNew,
                                    contentDescription = "Quit Power Icon",
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Quit Autoplay",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            // 9. COMPLETE NEW FULLPAGE FOR COMMENTS
            AnimatedVisibility(
                visible = showCommentsPage,
                enter = slideInHorizontally(initialOffsetX = { it }),
                exit = slideOutHorizontally(targetOffsetX = { it }),
                modifier = Modifier.fillMaxSize()
            ) {
                Surface(
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("comments_full_page"),
                    color = Color(0xFF151515)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .statusBarsPadding()
                            .navigationBarsPadding()
                    ) {
                        // Title bar with Back navigation
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp)
                                .padding(horizontal = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                onClick = { showCommentsPage = false }
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ArrowBack,
                                    contentDescription = "Back to reading",
                                    tint = Color.White
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Episode Discussion 💬",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White
                                )
                            )
                        }

                        // Subtle divider
                        HorizontalDivider(color = Color.White.copy(alpha = 0.12f))

                        // Comments scrollable area
                        LazyColumn(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            item {
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = "All Comments (${commentsList.size})",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                            }

                            itemsIndexed(commentsList) { index, comment ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 10.dp),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    // Circular Avatar representing the modern design
                                    Box(
                                        modifier = Modifier
                                            .size(42.dp)
                                            .background(comment.avatarColor, CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = comment.avatarText,
                                            style = MaterialTheme.typography.bodyMedium.copy(
                                                color = Color.White,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 16.sp
                                            )
                                        )
                                    }

                                    // Comment core information details & actions
                                    Column(
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        // Author name
                                        Text(
                                            text = comment.author,
                                            style = MaterialTheme.typography.bodySmall.copy(
                                                color = Color.White.copy(alpha = 0.6f),
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 13.sp
                                            )
                                        )

                                        // Comment context/content text
                                        Text(
                                            text = comment.content,
                                            style = MaterialTheme.typography.bodyMedium.copy(
                                                color = Color.White,
                                                fontWeight = FontWeight.SemiBold,
                                                fontSize = 14.sp
                                            ),
                                            modifier = Modifier.padding(top = 4.dp)
                                        )

                                        // Optional attached image (e.g. shocked Corgi dog)
                                        if (comment.imageResId != null) {
                                            Spacer(modifier = Modifier.height(8.dp))
                                            Image(
                                                painter = painterResource(id = comment.imageResId),
                                                contentDescription = "shocked corgi dog",
                                                modifier = Modifier
                                                    .width(190.dp)
                                                    .height(210.dp)
                                                    .clip(RoundedCornerShape(12.dp))
                                                    .background(Color(0xFF222222)),
                                                contentScale = ContentScale.Crop
                                            )
                                        }

                                        Spacer(modifier = Modifier.height(10.dp))

                                        // Action bar (Date, Reply, Like, Dislike)
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = comment.date,
                                                style = MaterialTheme.typography.bodySmall.copy(
                                                    color = Color.White.copy(alpha = 0.4f),
                                                    fontSize = 11.sp
                                                )
                                            )

                                            Text(
                                                text = "Reply",
                                                style = MaterialTheme.typography.bodySmall.copy(
                                                    color = Color.White.copy(alpha = 0.5f),
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 11.sp
                                                ),
                                                modifier = Modifier
                                                    .padding(start = 16.dp)
                                                    .clickable { /* Reply logic */ }
                                            )

                                            Spacer(modifier = Modifier.weight(1f))

                                            // Like button and count
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                modifier = Modifier.clickable {
                                                    val isNowLiked = !comment.isLiked
                                                    val newCount = if (isNowLiked) comment.likesCount + 1 else comment.likesCount - 1
                                                    commentsList[index] = comment.copy(
                                                        isLiked = isNowLiked,
                                                        likesCount = newCount,
                                                        isDisliked = if (isNowLiked) false else comment.isDisliked
                                                    )
                                                }
                                            ) {
                                                Icon(
                                                    imageVector = if (comment.isLiked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                                                    contentDescription = "Like",
                                                    tint = if (comment.isLiked) Color(0xFFF44336) else Color.White.copy(alpha = 0.4f),
                                                    modifier = Modifier.size(17.dp)
                                                )
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text(
                                                    text = if (comment.likesCount >= 1000) String.format("%,d", comment.likesCount) else comment.likesCount.toString(),
                                                    style = MaterialTheme.typography.bodySmall.copy(
                                                        color = Color.White.copy(alpha = 0.4f),
                                                        fontSize = 11.sp
                                                    )
                                                )
                                            }

                                            Spacer(modifier = Modifier.width(14.dp))

                                            // Dislike button
                                            Icon(
                                                imageVector = if (comment.isDisliked) Icons.Filled.ThumbDown else Icons.Outlined.ThumbDown,
                                                contentDescription = "Dislike",
                                                tint = if (comment.isDisliked) Color.White else Color.White.copy(alpha = 0.4f),
                                                modifier = Modifier
                                                    .size(17.dp)
                                                    .clickable {
                                                        val isNowDisliked = !comment.isDisliked
                                                        commentsList[index] = comment.copy(
                                                            isDisliked = isNowDisliked,
                                                            isLiked = if (isNowDisliked) false else comment.isLiked,
                                                            likesCount = if (comment.isLiked && isNowDisliked) comment.likesCount - 1 else comment.likesCount
                                                        )
                                                    }
                                            )
                                        }

                                        // Optional collapsible reply indicators
                                        if (comment.repliesCount > 0) {
                                            Row(
                                                modifier = Modifier
                                                    .padding(top = 10.dp)
                                                    .clickable { /* Expand replies */ },
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .width(28.dp)
                                                        .height(1.dp)
                                                        .background(Color.White.copy(alpha = 0.15f))
                                                )
                                                Text(
                                                    text = "View ${comment.repliesCount} replies",
                                                    color = Color.White.copy(alpha = 0.5f),
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    modifier = Modifier.padding(start = 8.dp)
                                                )
                                                Icon(
                                                    imageVector = Icons.Default.KeyboardArrowDown,
                                                    contentDescription = "Expand Replies",
                                                    tint = Color.White.copy(alpha = 0.5f),
                                                    modifier = Modifier.size(14.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            item {
                                Spacer(modifier = Modifier.height(16.dp))
                            }
                        }

                        HorizontalDivider(color = Color.White.copy(alpha = 0.12f))

                        // Writer interactive Input Bar at the very bottom
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xFF1C1C1C))
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedTextField(
                                value = newCommentText,
                                onValueChange = { newCommentText = it },
                                placeholder = {
                                    Text(
                                        "Write an episode comment...",
                                        color = Color.White.copy(alpha = 0.4f),
                                        fontSize = 13.sp
                                    )
                                },
                                maxLines = 3,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("comment_input_box"),
                                textStyle = MaterialTheme.typography.bodyMedium.copy(color = Color.White),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                                    unfocusedBorderColor = Color.White.copy(alpha = 0.15f),
                                    focusedContainerColor = Color(0xFF262626),
                                    unfocusedContainerColor = Color(0xFF222222)
                                ),
                                shape = RoundedCornerShape(12.dp)
                            )

                            IconButton(
                                onClick = {
                                    if (newCommentText.isNotBlank()) {
                                        commentsList.add(
                                            CustomComment(
                                                author = "You",
                                                avatarText = "Y",
                                                avatarColor = Color(0xFF673AB7),
                                                content = newCommentText.trim(),
                                                date = "05-25",
                                                likesCount = 0
                                            )
                                        )
                                        newCommentText = ""
                                    }
                                },
                                modifier = Modifier
                                    .size(46.dp)
                                    .background(MaterialTheme.colorScheme.primary, RoundedCornerShape(12.dp))
                                    .testTag("comment_submit_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Send,
                                    contentDescription = "Post Comment",
                                    tint = Color.Black,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }

            // 10. FULL-SCREEN SEE MORE SETTINGS PAGE
            AnimatedVisibility(
                visible = showSeeMorePage,
                enter = slideInHorizontally(initialOffsetX = { it }),
                exit = slideOutHorizontally(targetOffsetX = { it }),
                modifier = Modifier.fillMaxSize()
            ) {
                Surface(
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("see_more_settings_page"),
                    color = Color(0xFF151515)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .statusBarsPadding()
                            .navigationBarsPadding()
                    ) {
                        // Header Title row with back button
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp)
                                .padding(horizontal = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                onClick = {
                                    showSeeMorePage = false
                                    showBars = true
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ArrowBack,
                                    contentDescription = "Back to settings panel",
                                    tint = Color.White
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "See More Settings",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White
                                )
                            )
                        }

                        HorizontalDivider(color = Color.White.copy(alpha = 0.12f))

                        // Scrollable settings list
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp)
                                .verticalScroll(rememberScrollState())
                        ) {
                            Spacer(modifier = Modifier.height(16.dp))

                            Text(
                                text = "CORE READER PREFERENCES",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.primary,
                                letterSpacing = 1.sp,
                                modifier = Modifier.padding(bottom = 12.dp)
                            )

                            // 1. Simulated Brightness Slider Block
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 12.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "Screen Brightness",
                                            style = MaterialTheme.typography.bodyMedium.copy(
                                                fontWeight = FontWeight.Bold,
                                                color = Color.White
                                            )
                                        )
                                        Text(
                                            text = "Reduce or increase simulated reader brightness",
                                            style = MaterialTheme.typography.bodySmall.copy(
                                                color = Color.LightGray.copy(alpha = 0.6f),
                                                fontSize = 11.sp
                                            )
                                        )
                                    }
                                    Text(
                                        text = "${(simulatedBrightness * 100).toInt()}%",
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    )
                                }
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.WbSunny,
                                        contentDescription = "Min Brightness",
                                        tint = Color.White.copy(alpha = 0.4f),
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Slider(
                                        value = simulatedBrightness,
                                        onValueChange = { simulatedBrightness = it },
                                        valueRange = 0.15f..1.0f,
                                        colors = SliderDefaults.colors(
                                            thumbColor = Color.White,
                                            activeTrackColor = MaterialTheme.colorScheme.primary,
                                            inactiveTrackColor = Color.White.copy(alpha = 0.15f)
                                        ),
                                        modifier = Modifier
                                            .weight(1f)
                                            .padding(horizontal = 12.dp)
                                            .testTag("settings_brightness_slider")
                                    )
                                    Icon(
                                        imageVector = Icons.Default.WbSunny,
                                        contentDescription = "Max Brightness",
                                        tint = Color.White,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                            }

                            HorizontalDivider(color = Color.White.copy(alpha = 0.05f))

                            // 2. Auto Play Switch Block with Integrated Scroll Speed Slider
                            SettingsToggleRow(
                                title = "Auto Play Continuous Scrolling",
                                subtitle = "Automatically scroll through panels without tapping",
                                checked = isAutoPlayOn,
                                onCheckedChange = {
                                    isAutoPlayOn = it
                                    if (it) {
                                        showBars = false
                                    }
                                }
                            )

                            if (isAutoPlayOn) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(start = 8.dp, bottom = 12.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "Auto Play Scroll Speed",
                                                style = MaterialTheme.typography.bodyMedium.copy(
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color.White
                                                )
                                            )
                                            Text(
                                                text = "Set continuous reading velocity",
                                                style = MaterialTheme.typography.bodySmall.copy(
                                                    color = Color.LightGray.copy(alpha = 0.6f),
                                                    fontSize = 11.sp
                                                )
                                            )
                                        }
                                        Text(
                                            text = "${autoPlaySpeed.toInt()}x",
                                            style = MaterialTheme.typography.bodyMedium.copy(
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                        )
                                    }
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(top = 8.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Schedule,
                                            contentDescription = "Slow Speed",
                                            tint = Color.White.copy(alpha = 0.6f),
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Slider(
                                            value = autoPlaySpeed,
                                            onValueChange = { autoPlaySpeed = it },
                                            valueRange = 1f..12f,
                                            colors = SliderDefaults.colors(
                                                thumbColor = Color.White,
                                                activeTrackColor = MaterialTheme.colorScheme.primary,
                                                inactiveTrackColor = Color.White.copy(alpha = 0.15f)
                                            ),
                                            modifier = Modifier
                                                .weight(1f)
                                                .padding(horizontal = 12.dp)
                                                .testTag("settings_autoplay_speed_slider")
                                        )
                                        Icon(
                                            imageVector = Icons.Default.Bolt,
                                            contentDescription = "Fast Speed",
                                            tint = Color.White,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }

                            HorizontalDivider(color = Color.White.copy(alpha = 0.05f))

                            // 3. Tablet Display / Full Screen Switch Block
                            SettingsToggleRow(
                                title = "Force Full Screen on Bigger Devices",
                                subtitle = "Stretch panel content to full width on iPads and tablets",
                                checked = enableFullScreenOnBiggerDevices,
                                onCheckedChange = { enableFullScreenOnBiggerDevices = it }
                            )

                            HorizontalDivider(color = Color.White.copy(alpha = 0.05f))

                            // 4. Show Time Switch Block
                            SettingsToggleRow(
                                title = "Display Current Time",
                                subtitle = "Shows current local time on reading canvas",
                                checked = isTimeOn,
                                onCheckedChange = { isTimeOn = it }
                            )

                            // 5. Volume Keys Scrolling Switch Block
                            SettingsToggleRow(
                                title = "Enable Volume Keys Scrolling",
                                subtitle = "Scroll up and down using your device physical volume buttons",
                                checked = enableVolumeKeysScroll,
                                onCheckedChange = { viewModel.setVolumeKeysScrollEnabled(it) }
                            )

                            HorizontalDivider(
                                color = Color.White.copy(alpha = 0.08f),
                                modifier = Modifier.padding(vertical = 12.dp)
                            )

                            Text(
                                text = "ADDITIONAL NOVEL FEATURES",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.primary,
                                letterSpacing = 1.sp,
                                modifier = Modifier.padding(bottom = 12.dp)
                            )

                            // 6. Chapter Reminding Option
                            SettingsToggleRow(
                                title = "Chapter Recalibration Reminding",
                                subtitle = "Gentle push alert intervals on chapter increments",
                                checked = chapterReminding,
                                onCheckedChange = { chapterReminding = it }
                            )

                            // 7. Display system status bar Option
                            SettingsToggleRow(
                                title = "Display System Status Bar",
                                subtitle = "Persistent exposure of system's battery, wifi status",
                                checked = displaySystemStatusBar,
                                onCheckedChange = { displaySystemStatusBar = it }
                            )

                            Spacer(modifier = Modifier.height(28.dp))

                            // 8. Central Reset Button
                            Button(
                                onClick = {
                                    isAutoPlayOn = false
                                    autoPlaySpeed = 4f
                                    isTimeOn = false
                                    viewModel.setVolumeKeysScrollEnabled(false)
                                    chapterReminding = true
                                    displaySystemStatusBar = true
                                    simulatedBrightness = 0.6f
                                    enableFullScreenOnBiggerDevices = true
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFFC62828),
                                    contentColor = Color.White
                                ),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("reset_settings_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Refresh,
                                    contentDescription = "Reset Settings",
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Reset All Settings",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                            }

                            Spacer(modifier = Modifier.height(32.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SettingsToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp)
            .clickable { onCheckedChange(!checked) },
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall.copy(
                    color = Color.Gray,
                    fontSize = 11.sp
                )
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.Black,
                checkedTrackColor = MaterialTheme.colorScheme.primary,
                uncheckedThumbColor = Color.Gray,
                uncheckedTrackColor = Color(0xFF333333)
            )
        )
    }
}

@Composable
fun MangaComicPanel(
    index: Int,
    text: String,
    genre: String,
    fontSizeSp: Int
) {
    val themedIcon = remember(genre, index) {
        when (genre.lowercase()) {
            "fantasy" -> if (index % 2 == 0) Icons.Default.Star else Icons.Default.WbSunny
            "sci-fi", "science fiction", "cyberpunk" -> if (index % 2 == 0) Icons.Default.Bolt else Icons.Default.Settings
            "steampunk" -> if (index % 2 == 0) Icons.Default.Settings else Icons.Default.PowerSettingsNew
            "tragedy", "horror", "action", "suspense" -> if (index % 2 == 0) Icons.Default.Lock else Icons.Default.Info
            "romance" -> Icons.Default.Favorite
            else -> if (index % 2 == 0) Icons.Default.Star else Icons.Default.List
        }
    }

    val panelHeight = remember(index) {
        when (index % 3) {
            0 -> 240.dp
            1 -> 180.dp
            else -> 220.dp
        }
    }

    val backgroundBrush = remember(index, genre) {
        val darkColors = when (genre.lowercase()) {
            "fantasy" -> listOf(Color(0xFF1B0B2E), Color(0xFF0D031A))
            "sci-fi", "science fiction", "cyberpunk" -> listOf(Color(0xFF031625), Color(0xFF010A14))
            "steampunk" -> listOf(Color(0xFF2B1A04), Color(0xFF140C01))
            "tragedy", "horror", "action", "suspense" -> listOf(Color(0xFF210404), Color(0xFF0E0101))
            "romance" -> listOf(Color(0xFF2E0B19), Color(0xFF1A030D))
            else -> listOf(Color(0xFF1E1E1E), Color(0xFF0F0F0F))
        }
        Brush.linearGradient(
            colors = listOf(darkColors[0], darkColors[1], darkColors[0].copy(alpha = 0.8f))
        )
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp)
            .border(2.dp, Color.White.copy(alpha = 0.15f), RoundedCornerShape(4.dp))
            .testTag("manga_panel_$index"),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        shape = RoundedCornerShape(4.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(panelHeight)
                .background(backgroundBrush)
        ) {
            // Graphical Manga element Canvas (Speed lines or atmospheric details)
            androidx.compose.foundation.Canvas(modifier = Modifier.fillMaxSize()) {
                val center = size / 2f
                val radius = size.minDimension

                when (index % 3) {
                    0 -> {
                        // Dynamic Radial speed lines for dramatic focus
                        val lineCount = 20
                        for (i in 0 until lineCount) {
                            val angle = (i * (360.0 / lineCount)) * (Math.PI / 180.0)
                            val cosVal = kotlin.math.cos(angle).toFloat()
                            val sinVal = kotlin.math.sin(angle).toFloat()
                            val startX = center.width + (radius * 0.18f) * cosVal
                            val startY = center.height + (radius * 0.18f) * sinVal
                            val endX = center.width + (radius * 0.9f) * cosVal
                            val endY = center.height + (radius * 0.9f) * sinVal
                            drawLine(
                                color = Color.White.copy(alpha = 0.12f),
                                start = Offset(startX, startY),
                                end = Offset(endX, endY),
                                strokeWidth = 1.5.dp.toPx()
                            )
                        }
                    }
                    1 -> {
                        // Atmospheric horizontal wind action lines
                        val lineCount = 8
                        for (i in 0 until lineCount) {
                            val y = (size.height / (lineCount + 1)) * (i + 1)
                            val thickness = if (i % 2 == 0) 2.dp.toPx() else 1.dp.toPx()
                            drawLine(
                                color = Color.White.copy(alpha = 0.10f),
                                start = Offset(0f, y),
                                end = Offset(size.width, y),
                                strokeWidth = thickness
                            )
                        }
                    }
                    else -> {
                        // Cross-hatching shading grid corners
                        val gridSize = 12.dp.toPx()
                        for (x in 0..6) {
                            drawLine(
                                color = Color.White.copy(alpha = 0.08f),
                                start = Offset(x * gridSize, 0f),
                                end = Offset(0f, x * gridSize),
                                strokeWidth = 1.dp.toPx()
                            )
                        }
                    }
                }
            }

            // Manga artwork layers - icon close-up with light emission glow
            Box(
                modifier = Modifier
                    .align(if (index % 2 == 0) Alignment.CenterEnd else Alignment.CenterStart)
                    .padding(horizontal = 24.dp)
                    .size(80.dp)
                    .background(Color.White.copy(alpha = 0.04f), CircleShape)
                    .border(1.dp, Color.White.copy(alpha = 0.08f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = themedIcon,
                    contentDescription = null,
                    tint = Color.White.copy(alpha = 0.35f),
                    modifier = Modifier.size(42.dp)
                )
            }

            // Dialogue layout (Speech cloud / Narration block) overlayed beautifully
            val textAlignment = if (index % 2 == 0) Alignment.TopStart else Alignment.BottomEnd
            val textPadding = if (index % 2 == 0) {
                Modifier.padding(top = 16.dp, start = 16.dp, end = 100.dp, bottom = 12.dp)
            } else {
                Modifier.padding(top = 12.dp, start = 100.dp, end = 16.dp, bottom = 16.dp)
            }

            Box(
                modifier = Modifier
                    .align(textAlignment)
                    .then(textPadding)
            ) {
                if (index % 3 == 1) {
                    // Type A: Classic Manga Narrative Block (Square, pale yellow, solid borders)
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFFDF6E2)),
                        shape = RoundedCornerShape(2.dp),
                        modifier = Modifier.border(1.5.dp, Color.Black, RoundedCornerShape(2.dp))
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text(
                                text = "NARRATION:",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Black,
                                    color = Color(0xFFA52A2A),
                                    fontSize = 8.sp
                                )
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = text,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = Color.Black,
                                    fontSize = (fontSizeSp - 2).coerceAtLeast(10).sp,
                                    lineHeight = ((fontSizeSp - 2) * 1.4f).coerceAtLeast(14f).sp
                                )
                            )
                        }
                    }
                } else {
                    // Type B: Elegant Hand-Drawn Styled Conversation Speech Bubble
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.border(1.5.dp, Color.Black, RoundedCornerShape(14.dp))
                    ) {
                        Box(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = text,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.Black,
                                    fontSize = (fontSizeSp - 1).coerceAtLeast(11).sp,
                                    lineHeight = ((fontSizeSp - 1) * 1.45f).coerceAtLeast(15f).sp
                                )
                            )
                        }
                    }
                }
            }
        }
    }
}
