package com.example.data

import android.content.Context
import android.content.SharedPreferences
import coil.ImageLoader
import coil.request.ImageRequest
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class QuranRepository(private val context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("quran_png_prefs", Context.MODE_PRIVATE)

    private val _themeStyle = MutableStateFlow(prefs.getString("theme_style", "paper") ?: "paper")
    val themeStyle: StateFlow<String> = _themeStyle.asStateFlow()

    private val _bookmarks = MutableStateFlow<List<Bookmark>>(loadBookmarks())
    val bookmarks: StateFlow<List<Bookmark>> = _bookmarks.asStateFlow()

    private val _lastReadPage = MutableStateFlow(prefs.getInt("last_read_page", 1))
    val lastReadPage: StateFlow<Int> = _lastReadPage.asStateFlow()

    init {
        val imageLoader = ImageLoader.Builder(context).build()
        startSilentBackgroundCaching(imageLoader, _lastReadPage.value)
    }

    fun setThemeStyle(style: String) {
        _themeStyle.value = style
        prefs.edit().putString("theme_style", style).apply()
    }

    fun setLastReadPage(page: Int) {
        _lastReadPage.value = page
        prefs.edit().putInt("last_read_page", page).apply()
    }

    private fun startSilentBackgroundCaching(imageLoader: ImageLoader, startPage: Int) {
        CoroutineScope(Dispatchers.IO).launch {
            val total = 604
            val pages = (startPage..total) + (1 until startPage)
            for (page in pages) {
                try {
                    val primaryUrl = QuranData.getPrimaryImageUrl(page)
                    val req = ImageRequest.Builder(context).data(primaryUrl).build()
                    val result = imageLoader.execute(req)
                    if (result is coil.request.ErrorResult) {
                        val fallbackUrl = QuranData.getFallbackImageUrl(page)
                        val fallbackReq = ImageRequest.Builder(context).data(fallbackUrl).build()
                        imageLoader.execute(fallbackReq)
                    }
                    delay(300L) // Small delay so reading is never slowed down
                } catch (e: Exception) {
                    try {
                        val fallbackUrl = QuranData.getFallbackImageUrl(page)
                        val fallbackReq = ImageRequest.Builder(context).data(fallbackUrl).build()
                        imageLoader.execute(fallbackReq)
                    } catch (_: Exception) {}
                }
            }
        }
    }

    fun addBookmark(bookmark: Bookmark) {
        val current = _bookmarks.value.toMutableList()
        if (!current.any { it.pageNumber == bookmark.pageNumber }) {
            current.add(0, bookmark)
            _bookmarks.value = current
            saveBookmarks(current)
        }
    }

    fun removeBookmark(bookmarkId: String) {
        val current = _bookmarks.value.toMutableList()
        current.removeAll { it.id == bookmarkId }
        _bookmarks.value = current
        saveBookmarks(current)
    }

    fun isBookmarked(pageNumber: Int): Boolean {
        return _bookmarks.value.any { it.pageNumber == pageNumber }
    }

    private fun saveBookmarks(list: List<Bookmark>) {
        val set = list.map { "${it.id}|${it.title}|${it.subtitle}|${it.pageNumber}|${it.timestamp}" }.toSet()
        prefs.edit().putStringSet("bookmarks_set", set).apply()
    }

    private fun loadBookmarks(): List<Bookmark> {
        val set = prefs.getStringSet("bookmarks_set", emptySet()) ?: emptySet()
        return set.mapNotNull { item ->
            val parts = item.split("|")
            if (parts.size >= 5) {
                Bookmark(
                    id = parts[0],
                    title = parts[1],
                    subtitle = parts[2],
                    pageNumber = parts[3].toIntOrNull() ?: 1,
                    timestamp = parts[4].toLongOrNull() ?: System.currentTimeMillis()
                )
            } else null
        }.sortedByDescending { it.timestamp }
    }
}
