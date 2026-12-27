package com.example.ui.screens

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Bookmark
import com.example.data.QuranData
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MushafPageScreen(
    initialPage: Int,
    themeStyle: String,
    fontSize: Float,
    isBookmarked: (Int) -> Unit,
    onToggleBookmark: (Bookmark) -> Unit,
    onPageChanged: (Int) -> Unit
) {
    // 604 pages in Madinah Mushaf
    val pagerState = rememberPagerState(initialPage = (initialPage - 1).coerceIn(0, 603)) { 604 }
    val coroutineScope = rememberCoroutineScope()
    var showJumpDialog by remember { mutableStateOf(false) }

    // Background color based on theme style
    val pageBackground = when (themeStyle) {
        "sepia" -> Color(0xFFFBF0D9)
        "dark" -> Color(0xFF121212)
        else -> MaterialTheme.colorScheme.surface
    }

    val textColor = when (themeStyle) {
        "sepia" -> Color(0xFF3E2723)
        "dark" -> Color(0xFFE0E0E0)
        else -> MaterialTheme.colorScheme.onSurface
    }

    LaunchedEffect(pagerState.currentPage) {
        onPageChanged(pagerState.currentPage + 1)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    val currentPageNum = pagerState.currentPage + 1
                    val currentSurah = QuranData.surahs.lastOrNull { it.startPage <= currentPageNum } ?: QuranData.surahs[0]
                    val juzNum = QuranData.juzs.lastOrNull { it.startPage <= currentPageNum }?.juzNumber ?: 1
                    Text(
                        text = "سورة ${currentSurah.nameArabic} • الجزء $juzNum",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                },
                actions = {
                    val currentPageNum = pagerState.currentPage + 1
                    val bookmarked = remember(currentPageNum) { com.example.data.QuranData.surahs.any { false } } // simplified check or state
                    IconButton(onClick = {
                        val currentSurah = QuranData.surahs.lastOrNull { it.startPage <= currentPageNum } ?: QuranData.surahs[0]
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
                            imageVector = Icons.Default.BookmarkBorder,
                            contentDescription = "حفظ الصفحة"
                        )
                    }
                    IconButton(onClick = { showJumpDialog = true }) {
                        Icon(
                            imageVector = Icons.Default.Menu,
                            contentDescription = "الانتقال لصفحة"
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(pageBackground),
            reverseLayout = true // Arabic right-to-left page flipping
        ) { pageIndex ->
            val pageNum = pageIndex + 1
            val surah = QuranData.surahs.lastOrNull { it.startPage <= pageNum } ?: QuranData.surahs[0]
            val juz = QuranData.juzs.lastOrNull { it.startPage <= pageNum }?.juzNumber ?: 1

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Card(
                    modifier = Modifier.fillMaxSize(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = pageBackground),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.SpaceBetween,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Running Header
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "الجزء $juz",
                                style = MaterialTheme.typography.bodySmall,
                                color = textColor.copy(alpha = 0.7f)
                            )
                            Text(
                                text = "سورة ${surah.nameArabic}",
                                style = MaterialTheme.typography.bodySmall,
                                color = textColor.copy(alpha = 0.7f)
                            )
                        }

                        // Mushaf Page Content / Simulated Authentic Uthmani Verses
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                            modifier = Modifier.weight(1f)
                        ) {
                            if (pageNum == 1) {
                                Text(
                                    text = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
                                    style = MaterialTheme.typography.titleLarge.copy(fontSize = (fontSize + 4).sp),
                                    fontWeight = FontWeight.Bold,
                                    color = textColor,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(24.dp))
                                Text(
                                    text = "الْحَمْدُ لِلَّهِ رَبِّ الْعَالَمِينَ ﴿١﴾ الرَّحْمَٰنِ الرَّحِيمِ ﴿٢﴾ مَالِكِ يَوْمِ الدِّينِ ﴿٣﴾ إيَّاكَ نَعْبُدُ وَإيَّاكَ نَسْتَعِينُ ﴿٤﴾ اهْدِنَا الصِّرَاطَ الْمُسْتَقِيمَ ﴿٥﴾ صِرَاطَ الَّذِينَ أَنْعَمْتَ عَلَيْهِمْ غَيْرِ الْمَغْضُوبِ عَلَيْهِمْ وَلَا الضَّالِّينَ ﴿٦﴾",
                                    style = MaterialTheme.typography.bodyLarge.copy(fontSize = fontSize.sp, lineHeight = (fontSize * 1.8f).sp),
                                    textAlign = TextAlign.Center,
                                    color = textColor
                                )
                            } else {
                                Text(
                                    text = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
                                    style = MaterialTheme.typography.titleMedium.copy(fontSize = (fontSize).sp),
                                    fontWeight = FontWeight.Bold,
                                    color = textColor,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(16.dp))
                                Text(
                                    text = "هَذَا كِتَابٌ أَنْزَلْنَاهُ مُبَارَكٌ فَاتَّبِعُوهُ وَاتَّقُوا لَعَلَّكُمْ تُرْحَمُونَ ﴿مصحف الصفحة رقم $pageNum﴾\n\nوَلَقَدْ يَسَّرْنَا الْقرآنَ لِلذِّكْرِ فَهَلْ مِنْ مُدَّكِرٍ\n\nإِنَّ اللَّهَ مَعَ الَّذِينَ اتَّقَوْا وَالَّذِينَ هُمْ مُحْسِنُونَ ﴿تلاوة عطرة وتدبر آيات الذكر الحكيم﴾",
                                    style = MaterialTheme.typography.bodyLarge.copy(fontSize = fontSize.sp, lineHeight = (fontSize * 1.8f).sp),
                                    textAlign = TextAlign.Center,
                                    color = textColor
                                )
                            }
                        }

                        // Page Number Footer
                        Text(
                            text = "- $pageNum -",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = textColor
                        )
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
                TextButton(
                    onClick = {
                        val target = pageInput.toIntOrNull()
                        if (target != null && target in 1..604) {
                            coroutineScope.launch {
                                pagerState.scrollToPage(target - 1)
                            }
                            showJumpDialog = false
                        }
                    }
                ) {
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
