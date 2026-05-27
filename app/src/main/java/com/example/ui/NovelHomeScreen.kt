package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.LightGrayText

@Composable
fun NovelHomeScreen(
    viewModel: NovelViewModel,
    modifier: Modifier = Modifier
) {
    val topPicks by viewModel.topPicks.collectAsState()
    val continueReading by viewModel.continueReading.collectAsState()
    val featuredSeries by viewModel.featuredSeries.collectAsState()
    val newlyReleased by viewModel.newlyReleased.collectAsState()
    val popularNovels by viewModel.popularNovels.collectAsState()
    val trendingNovels by viewModel.trendingNovels.collectAsState()

    val selectedGenre by viewModel.selectedGenre.collectAsState()
    val filteredNovels by viewModel.filteredByGenreNovels.collectAsState()

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("home_screen_feed"),
        contentPadding = PaddingValues(bottom = 80.dp) // Generous bottom scroll padding
    ) {
        // App Custom Brand Header Bar
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Novel Reader",
                    style = MaterialTheme.typography.headlineLarge.copy(
                        fontWeight = FontWeight.Black,
                        letterSpacing = (-0.5).sp
                    ),
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }

        // Section 1: Top Picks For You (Horizontal List)
        if (topPicks.isNotEmpty()) {
            item {
                SectionHeader(title = "Top Picks For You")
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(topPicks) { novel ->
                        BookCover(
                            modifier = Modifier
                                .width(100.dp)
                                .height(145.dp)
                                .clickable { viewModel.openNovelDetails(novel) }
                                .testTag("novel_card_${novel.id}"),
                            emoji = novel.coverEmoji,
                            primaryColorHex = novel.primaryColorHex,
                            secondaryColorHex = novel.secondaryColorHex,
                            title = novel.title,
                            author = novel.author
                        )
                    }
                }
                Spacer(modifier = Modifier.height(28.dp))
            }
        }

        // Section 2: Continue Reading (Shown only if there are models in active read progress)
        item {
            AnimatedVisibility(visible = continueReading.isNotEmpty()) {
                Column {
                    SectionHeader(title = "Continue Reading")
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(continueReading) { progressItem ->
                            ContinueReadingCard(
                                item = progressItem,
                                onResume = {
                                    // Resume where they left off by opening reading screen directly
                                    viewModel.startReading(
                                        com.example.data.NovelEntity(
                                            id = progressItem.id,
                                            title = progressItem.title,
                                            author = progressItem.author,
                                            description = progressItem.description,
                                            content = progressItem.content,
                                            chaptersJson = progressItem.chaptersJson,
                                            genre = progressItem.genre,
                                            rating = progressItem.rating,
                                            wordCount = progressItem.wordCount,
                                            isTopPick = progressItem.isTopPick,
                                            isFeatured = progressItem.isFeatured,
                                            isNewlyReleased = progressItem.isNewlyReleased,
                                            isTrending = progressItem.isTrending,
                                            coverEmoji = progressItem.coverEmoji,
                                            primaryColorHex = progressItem.primaryColorHex,
                                            secondaryColorHex = progressItem.secondaryColorHex
                                        )
                                    )
                                }
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(28.dp))
                }
            }
        }

        // Section 3: Featured Series (Horizontal List)
        if (featuredSeries.isNotEmpty()) {
            item {
                SectionHeader(title = "Featured Series")
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(featuredSeries) { novel ->
                        NovelCardVertical(
                            novel = novel,
                            onClick = { viewModel.openNovelDetails(novel) }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(28.dp))
            }
        }

        // Section 4: Newly Released (Horizontal list of cards)
        if (newlyReleased.isNotEmpty()) {
            item {
                SectionHeader(title = "Newly Released")
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(newlyReleased) { novel ->
                        NovelCardVertical(
                            novel = novel,
                            onClick = { viewModel.openNovelDetails(novel) }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(28.dp))
            }
        }

        // Section 4b: Popular Novels (Horizontal list of cards)
        if (popularNovels.isNotEmpty()) {
            item {
                SectionHeader(title = "Popular")
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(popularNovels) { novel ->
                        NovelCardVertical(
                            novel = novel,
                            onClick = { viewModel.openNovelDetails(novel) }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(28.dp))
            }
        }

        // Section 5: Trending Novels (Vertical indexed leaderboard items)
        if (trendingNovels.isNotEmpty()) {
            item {
                SectionHeader(title = "Trending Novels")
            }
            itemsIndexed(trendingNovels) { index, novel ->
                Box(modifier = Modifier.padding(horizontal = 20.dp)) {
                    NovelCardHorizontal(
                        novel = novel,
                        index = index + 1,
                        onClick = { viewModel.openNovelDetails(novel) }
                    )
                }
            }
            item {
                Spacer(modifier = Modifier.height(28.dp))
            }
        }

        // Section 6: Popular Genres (Filters scroll with results directly nested under)
        item {
            SectionHeader(title = "Popular Genres")
            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp)
            ) {
                items(viewModel.availableGenres) { genre ->
                    val isSelected = (genre == selectedGenre)
                    FilterChip(
                        selected = isSelected,
                        onClick = { viewModel.selectGenre(genre) },
                        label = { Text(text = genre, fontWeight = FontWeight.Bold) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                            containerColor = MaterialTheme.colorScheme.surface,
                            labelColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                        ),
                        modifier = Modifier.testTag("genre_chip_$genre")
                    )
                }
            }
        }

        // Nested genre content results
        if (filteredNovels.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No novels in this genre yet.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = LightGrayText
                    )
                }
            }
        } else {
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

@Composable
fun SectionHeader(
    title: String,
    modifier: Modifier = Modifier
) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleMedium.copy(
            fontWeight = FontWeight.ExtraBold,
            fontSize = 19.sp,
            letterSpacing = (-0.2).sp
        ),
        color = MaterialTheme.colorScheme.onBackground,
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 12.dp)
    )
}
