package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.rememberTransformableState
import androidx.compose.foundation.gestures.transformable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Brightness6
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import java.io.File
import com.example.data.Bookmark
import com.example.data.QuranData
import kotlinx.coroutines.launch
import kotlin.math.absoluteValue

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MushafScreen(
    initialPage: Int,
    themeStyle: String,
    onThemeChanged: (String) -> Unit,
    isBookmarked: (Int) -> Boolean,
    onToggleBookmark: (Bookmark) -> Unit,
    onPageChanged: (Int) -> Unit,
    onOpenIndex: () -> Unit,
    onOpenBookmarks: () -> Unit
) {
    val pagerState = rememberPagerState(initialPage = (initialPage - 1).coerceIn(0, 603)) { 604 }
    var uiVisible by remember { mutableStateOf(true) }
    var showJumpDialog by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()

    val currentPageNum = pagerState.currentPage + 1
    val currentSurah = remember(currentPageNum) {
        QuranData.surahs.lastOrNull { it.startPage <= currentPageNum } ?: QuranData.surahs[0]
    }
    val currentJuz = remember(currentPageNum) {
        QuranData.juzs.lastOrNull { it.startPage <= currentPageNum }?.juzNumber ?: 1
    }

    LaunchedEffect(currentPageNum) {
        onPageChanged(currentPageNum)
    }

    val backgroundColor = when (themeStyle) {
        "paper" -> Color(0xFFFBF6E9)
        "dark" -> Color(0xFF121212)
        else -> Color(0xFFFFFFFF)
    }

    val frameColor = when (themeStyle) {
        "dark" -> Color(0xFFD4AF37).copy(alpha = 0.4f)
        else -> Color(0xFFC5A059).copy(alpha = 0.7f)
    }

    val colorFilter = remember(themeStyle) {
        when (themeStyle) {
            "dark" -> ColorFilter.colorMatrix(
                ColorMatrix(
                    floatArrayOf(
                        -1f, 0f, 0f, 0f, 255f,
                        0f, -1f, 0f, 0f, 255f,
                        0f, 0f, -1f, 0f, 255f,
                        0f, 0f, 0f, 1f, 0f
                    )
                )
            )
            else -> null
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundColor)
    ) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize(),
            reverseLayout = false
        ) { pageIndex ->
            val pageNum = pageIndex + 1
            var useFallback by remember(pageNum) { mutableStateOf(false) }
            val localPageFile = File(LocalContext.current.filesDir, "quran_pages/page_$pageNum.png")
            val imageUrl: Any = if (localPageFile.exists() && localPageFile.length() > 0L) localPageFile else if (useFallback) QuranData.getFallbackImageUrl(pageNum) else QuranData.getPrimaryImageUrl(pageNum)

            val pageOffset = (pagerState.currentPage - pageIndex) + pagerState.currentPageOffsetFraction
            val animRotationY = (-pageOffset * 25f).coerceIn(-50f, 50f)
            val animScaleEffect = (1f - (pageOffset.absoluteValue * 0.1f)).coerceIn(0.85f, 1.0f)

            var scale by remember { mutableStateOf(1.12f) }
            var offset by remember { mutableStateOf(Offset.Zero) }
            val isZoomed = scale > 1.05f

            val transformableState = rememberTransformableState { zoomChange, offsetChange, _ ->
                scale = (scale * zoomChange).coerceIn(1.0f, 3.0f)
                offset = if (scale > 1.0f) offset + offsetChange else Offset.Zero
            }

            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(isZoomed) {
                        detectTapGestures(
                            onTap = { tapOffset ->
                                val width = size.width
                                val xRatio = tapOffset.x / width
                                when {
                                    xRatio < 0.2f -> {
                                        if (pagerState.currentPage < 603) {
                                            coroutineScope.launch {
                                                pagerState.animateScrollToPage(
                                                    pagerState.currentPage + 1,
                                                    animationSpec = androidx.compose.animation.core.tween(300, easing = androidx.compose.animation.core.EaseOutCubic)
                                                )
                                            }
                                        }
                                    }
                                    xRatio > 0.8f -> {
                                        if (pagerState.currentPage > 0) {
                                            coroutineScope.launch {
                                                pagerState.animateScrollToPage(
                                                    pagerState.currentPage - 1,
                                                    animationSpec = androidx.compose.animation.core.tween(300, easing = androidx.compose.animation.core.EaseOutCubic)
                                                )
                                            }
                                        }
                                    }
                                    else -> {
                                        uiVisible = !uiVisible
                                    }
                                }
                            }
                        )
                    }
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                        .graphicsLayer {
                            cameraDistance = 12f * density
                            this.rotationY = animRotationY
                            scaleX = animScaleEffect
                            scaleY = animScaleEffect
                        }
                ) {
                    Card(
                        modifier = Modifier.fillMaxSize(),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.5.dp, frameColor),
                        colors = CardDefaults.cardColors(containerColor = backgroundColor),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(4.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Surface(
                                modifier = Modifier.fillMaxSize(),
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(0.75.dp, frameColor.copy(alpha = 0.5f)),
                                color = Color.Transparent
                            ) {
                                SubcomposeAsyncImage(
                                    model = ImageRequest.Builder(LocalContext.current)
                                        .data(imageUrl)
                                        .crossfade(true)
                                        .build(),
                                    contentDescription = "صفحة المصحف $pageNum",
                                    contentScale = ContentScale.Fit,
                                    colorFilter = colorFilter,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(4.dp)
                                        .graphicsLayer(
                                            scaleX = scale,
                                            scaleY = scale,
                                            translationX = if (isZoomed) offset.x else 0f,
                                            translationY = if (isZoomed) offset.y else 0f
                                        )
                                        .transformable(transformableState),
                                    loading = {
                                        Box(
                                            modifier = Modifier.fillMaxSize(),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                                        }
                                    },
                                    error = { state ->
                                        if (!useFallback) {
                                            // Switch automatically to the independent mirror if the main CDN fails.
                                            LaunchedEffect(pageNum) {
                                                useFallback = true
                                            }
                                            Box(
                                                modifier = Modifier.fillMaxSize(),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                    CircularProgressIndicator()
                                                    Spacer(modifier = Modifier.height(12.dp))
                                                    Text("جاري تجربة مصدر بديل للمصحف")
                                                }
                                            }
                                        } else {
                                            val errorMsg = state.result.throwable.localizedMessage ?: "Network error"
                                            Column(
                                                modifier = Modifier.fillMaxSize().padding(16.dp),
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                verticalArrangement = Arrangement.Center
                                            ) {
                                                Text(
                                                    text = "تعذر تحميل الصفحة حالياً. تحقق من اتصال الإنترنت ثم أعد المحاولة.",
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    color = MaterialTheme.colorScheme.error,
                                                    textAlign = TextAlign.Center
                                                )
                                                Spacer(modifier = Modifier.height(8.dp))
                                                Text(
                                                    text = errorMsg,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                                                    textAlign = TextAlign.Center
                                                )
                                                Spacer(modifier = Modifier.height(12.dp))
                                                Button(onClick = {
                                                    useFallback = false
                                                }) {
                                                    Icon(Icons.Default.Refresh, contentDescription = null)
                                                    Spacer(modifier = Modifier.width(8.dp))
                                                    Text("إعادة المحاولة")
                                                }
                                            }
                                        }
                                    }
                                )
                            }
                        }
                    }

                    val isEven = pageNum % 2 == 0
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .width(16.dp)
                            .align(if (isEven) Alignment.CenterEnd else Alignment.CenterStart)
                            .background(
                                brush = Brush.horizontalGradient(
                                    colors = if (isEven) {
                                        listOf(Color.Transparent, Color.Black.copy(alpha = 0.15f * pageOffset.absoluteValue.coerceIn(0f, 1f)))
                                    } else {
                                        listOf(Color.Black.copy(alpha = 0.15f * pageOffset.absoluteValue.coerceIn(0f, 1f)), Color.Transparent)
                                    }
                                )
                            )
                    )
                }
            }
        }

        // Top Overlay Bar wrapped in statusBarsPadding to avoid status bar overlap
        AnimatedVisibility(
            visible = uiVisible,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
        ) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                shadowElevation = 4.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = {
                            val nextTheme = when (themeStyle) {
                                "paper" -> "dark"
                                "dark" -> "light"
                                else -> "paper"
                            }
                            onThemeChanged(nextTheme)
                        }) {
                            Icon(Icons.Default.Brightness6, contentDescription = "تغيير المظهر")
                        }
                        IconButton(onClick = {
                            onToggleBookmark(
                                Bookmark(
                                    id = "page_$currentPageNum",
                                    title = "صفحة $currentPageNum",
                                    subtitle = "سورة ${currentSurah.nameArabic}",
                                    pageNumber = currentPageNum
                                )
                            )
                        }) {
                            Icon(
                                imageVector = if (isBookmarked(currentPageNum)) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                                contentDescription = "حفظ الصفحة",
                                tint = if (isBookmarked(currentPageNum)) MaterialTheme.colorScheme.primary else LocalContentColor.current
                            )
                        }
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "سورة ${currentSurah.nameArabic}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "الجزء $currentJuz • صفحة $currentPageNum",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    IconButton(onClick = { showJumpDialog = true }) {
                        Icon(Icons.Default.Search, contentDescription = "الانتقال السريع")
                    }
                }
            }
        }

        // Bottom Overlay Bar (Clean: Only "الفهرس" and "العلامات")
        AnimatedVisibility(
            visible = uiVisible,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.align(Alignment.BottomCenter)
        ) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                shadowElevation = 8.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
                        onClick = onOpenIndex,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 16.dp)
                    ) {
                        Icon(Icons.Default.List, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("الفهرس")
                    }
                    Button(
                        onClick = onOpenBookmarks,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 16.dp)
                    ) {
                        Icon(Icons.Default.Bookmark, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("العلامات")
                    }
                }
            }
        }
    }

    if (showJumpDialog) {
        var pageInput by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showJumpDialog = false },
            title = { Text("الانتقال إلى صفحة") },
            text = {
                OutlinedTextField(
                    value = pageInput,
                    onValueChange = { pageInput = it },
                    label = { Text("رقم الصفحة (1 - 604)") },
                    singleLine = true
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    val target = pageInput.toIntOrNull()
                    if (target != null && target in 1..604) {
                        coroutineScope.launch {
                            pagerState.scrollToPage(target - 1)
                        }
                        showJumpDialog = false
                    }
                }) {
                    Text("انتقال")
                }
            },
            dismissButton = {
                TextButton(onClick = { showJumpDialog = false }) {
                    Text("إلغاء")
                }
            }
        )
    }
}
