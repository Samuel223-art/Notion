package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.dp
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.lifecycle.lifecycleScope
import com.example.data.NovelDatabase
import com.example.data.NovelRepository
import com.example.ui.NovelDetailOverlay
import com.example.ui.NovelHomeScreen
import com.example.ui.NovelDownloadsScreen
import com.example.ui.NovelLibraryScreen
import com.example.ui.NovelProfileScreen
import com.example.ui.NovelReadingCanvas
import com.example.ui.NovelSearchScreen
import com.example.ui.NovelViewModel
import com.example.ui.theme.LightGrayText
import com.example.ui.theme.MyApplicationTheme

enum class NovelTab(val label: String) {
    HOME("Home"),
    SEARCH("Search"),
    LIBRARY("Library"),
    DOWNLOADS("Downloads"),
    PROFILE("Profile")
}

class MainActivity : ComponentActivity() {
    private lateinit var database: NovelDatabase
    private lateinit var repository: NovelRepository
    private lateinit var viewModel: NovelViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Initialize Firebase manually with provided config
        com.example.data.FirebaseService.initialize(this)

        // Initialize Database, Repository, and ViewModel within LifecycleScope
        database = NovelDatabase.getDatabase(this, lifecycleScope)
        repository = NovelRepository(database.novelDao())
        viewModel = NovelViewModel(repository, applicationContext)

        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                var activeTab by remember { mutableStateOf(NovelTab.HOME) }
                val isReading by viewModel.isReading.collectAsState()
                val selectedNovel by viewModel.selectedNovel.collectAsState()

                val allNovels by viewModel.allNovels.collectAsState()

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    bottomBar = {
                        if (!isReading && selectedNovel == null && allNovels.isNotEmpty()) {
                            NavigationBar(
                                containerColor = MaterialTheme.colorScheme.surface,
                                tonalElevation = 8.dp,
                                modifier = Modifier.testTag("main_bottom_navigation")
                            ) {
                                NovelTab.entries.forEach { tab ->
                                    val isSelected = activeTab == tab
                                    NavigationBarItem(
                                        selected = isSelected,
                                        onClick = { activeTab = tab },
                                        icon = {
                                            val icon = when (tab) {
                                                NovelTab.HOME -> Icons.Default.Home
                                                NovelTab.SEARCH -> Icons.Default.Search
                                                NovelTab.LIBRARY -> Icons.Default.Favorite
                                                NovelTab.DOWNLOADS -> Icons.Default.ArrowDropDown
                                                NovelTab.PROFILE -> Icons.Default.Person
                                            }
                                            Icon(
                                                imageVector = icon,
                                                contentDescription = tab.label
                                            )
                                        },
                                        label = {
                                            Text(
                                                text = tab.label,
                                                style = MaterialTheme.typography.labelSmall
                                            )
                                        },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = MaterialTheme.colorScheme.primary,
                                            unselectedIconColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                                            selectedTextColor = MaterialTheme.colorScheme.primary,
                                            unselectedTextColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                                            indicatorColor = MaterialTheme.colorScheme.primaryContainer
                                        ),
                                        modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}")
                                    )
                                }
                            }
                        }
                    }
                ) { innerPadding ->
                    val inAppNotification by viewModel.showInAppNotification.collectAsState()

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(if (!isReading && selectedNovel == null) innerPadding else androidx.compose.foundation.layout.PaddingValues())
                    ) {
                        if (allNovels.isEmpty()) {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    androidx.compose.material3.CircularProgressIndicator(
                                        color = MaterialTheme.colorScheme.primary,
                                        strokeWidth = 3.dp
                                    )
                                    Spacer(modifier = Modifier.height(16.dp))
                                    Text(
                                        text = "Waking up the library...",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = LightGrayText
                                    )
                                }
                            }
                        } else if (isReading) {
                            // Active full-screen distraction-free reading mode (globally overlayed)
                            NovelReadingCanvas(viewModel = viewModel)
                        } else if (selectedNovel != null) {
                            // First-class screen for displaying Novel details
                            NovelDetailOverlay(viewModel = viewModel)
                        } else {
                            // Display correct content according to selected navigation tab
                            when (activeTab) {
                                NovelTab.HOME -> NovelHomeScreen(viewModel = viewModel)
                                NovelTab.SEARCH -> NovelSearchScreen(viewModel = viewModel)
                                NovelTab.LIBRARY -> NovelLibraryScreen(viewModel = viewModel)
                                NovelTab.DOWNLOADS -> NovelDownloadsScreen(viewModel = viewModel)
                                NovelTab.PROFILE -> NovelProfileScreen(viewModel = viewModel)
                            }
                        }

                        // Beautiful overlay for visual downloads notification banner
                        androidx.compose.animation.AnimatedVisibility(
                            visible = inAppNotification != null,
                            enter = androidx.compose.animation.fadeIn() + androidx.compose.animation.slideInVertically(initialOffsetY = { -it }),
                            exit = androidx.compose.animation.fadeOut() + androidx.compose.animation.slideOutVertically(targetOffsetY = { -it }),
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .padding(top = 40.dp)
                                .padding(horizontal = 24.dp)
                        ) {
                            Card(
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                                shape = RoundedCornerShape(16.dp),
                                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("📥 ", fontSize = 20.sp)
                                    Text(
                                        text = inAppNotification ?: "",
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    override fun onKeyDown(keyCode: Int, event: android.view.KeyEvent?): Boolean {
        if (viewModel.isReading.value && viewModel.volumeKeysScrollEnabled.value) {
            if (keyCode == android.view.KeyEvent.KEYCODE_VOLUME_UP) {
                viewModel.triggerVolumeScroll(isDown = false)
                return true
            } else if (keyCode == android.view.KeyEvent.KEYCODE_VOLUME_DOWN) {
                viewModel.triggerVolumeScroll(isDown = true)
                return true
            }
        }
        return super.onKeyDown(keyCode, event)
    }
}
