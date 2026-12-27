package com.example.ui.screens

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.example.data.Bookmark

sealed class AppScreen {
    object Mushaf : AppScreen()
    object Index : AppScreen()
    object Bookmarks : AppScreen()
}

@Composable
fun HomeScreen(
    themeStyle: String,
    onThemeChanged: (String) -> Unit,
    bookmarks: List<Bookmark>,
    onToggleBookmark: (Bookmark) -> Unit,
    onRemoveBookmark: (String) -> Unit,
    lastReadPage: Int,
    onPageChanged: (Int) -> Unit
) {
    var currentScreen by remember { mutableStateOf<AppScreen>(AppScreen.Mushaf) }
    var jumpPage by remember { mutableStateOf<Int?>(null) }

    val targetPage = jumpPage ?: lastReadPage

    when (currentScreen) {
        AppScreen.Mushaf -> {
            if (jumpPage != null) {
                jumpPage = null
            }
            MushafScreen(
                initialPage = targetPage,
                themeStyle = themeStyle,
                onThemeChanged = onThemeChanged,
                isBookmarked = { page -> bookmarks.any { it.pageNumber == page } },
                onToggleBookmark = onToggleBookmark,
                onPageChanged = onPageChanged,
                onOpenIndex = { currentScreen = AppScreen.Index },
                onOpenBookmarks = { currentScreen = AppScreen.Bookmarks }
            )
        }
        AppScreen.Index -> {
            IndexScreen(
                onPageSelected = { page ->
                    jumpPage = page
                    currentScreen = AppScreen.Mushaf
                },
                onBack = { currentScreen = AppScreen.Mushaf }
            )
        }
        AppScreen.Bookmarks -> {
            Scaffold(
                topBar = {
                    @OptIn(ExperimentalMaterial3Api::class)
                    TopAppBar(
                        title = { Text("المحفوظات") },
                        navigationIcon = {
                            IconButton(onClick = { currentScreen = AppScreen.Mushaf }) {
                                Icon(
                                    imageVector = Icons.Default.ArrowBack,
                                    contentDescription = "رجوع"
                                )
                            }
                        }
                    )
                }
            ) { innerPadding ->
                Surface(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
                    BookmarksScreen(
                        bookmarks = bookmarks,
                        onPageSelected = { page ->
                            jumpPage = page
                            currentScreen = AppScreen.Mushaf
                        },
                        onRemoveBookmark = onRemoveBookmark
                    )
                }
            }
        }
    }
}
