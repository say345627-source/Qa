package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.work.Constraints
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.example.data.QuranPreloadWorker
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import com.example.data.QuranRepository
import com.example.ui.screens.HomeScreen
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    private lateinit var repository: QuranRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        repository = QuranRepository(applicationContext)
        val preloadConstraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.UNMETERED)
            .build()
        val preloadRequest = OneTimeWorkRequestBuilder<QuranPreloadWorker>()
            .setConstraints(preloadConstraints)
            .build()
        WorkManager.getInstance(applicationContext).enqueueUniqueWork(
            "quran-page-preload-1", ExistingWorkPolicy.KEEP, preloadRequest
        )
        enableEdgeToEdge()

        setContent {
            val themeStyle by repository.themeStyle.collectAsState()
            val bookmarks by repository.bookmarks.collectAsState()
            val lastReadPage by repository.lastReadPage.collectAsState()

            MyApplicationTheme(darkTheme = themeStyle == "dark") {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Surface(
                        modifier = Modifier.fillMaxSize(),
                        color = MaterialTheme.colorScheme.background
                    ) {
                        HomeScreen(
                            themeStyle = themeStyle,
                            onThemeChanged = { repository.setThemeStyle(it) },
                            bookmarks = bookmarks,
                            onToggleBookmark = { bookmark ->
                                if (repository.isBookmarked(bookmark.pageNumber)) {
                                    repository.removeBookmark(bookmark.id)
                                } else {
                                    repository.addBookmark(bookmark)
                                }
                            },
                            onRemoveBookmark = { id -> repository.removeBookmark(id) },
                            lastReadPage = lastReadPage,
                            onPageChanged = { page -> repository.setLastReadPage(page) }
                        )
                    }
                }
            }
        }
    }
}
