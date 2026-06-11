package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.SearchResult
import com.example.data.models.*
import com.example.ui.EduViewModel
import com.example.ui.components.ExamCountdownTimer
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassIconButton
import com.example.ui.components.GlassTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: EduViewModel,
    onCategorySelected: (ExamCategory) -> Unit,
    onSubjectSelected: (ExamCategory, Subject) -> Unit,
    onReaderOpen: (ExamCategory, Subject, Textbook, Chapter) -> Unit,
    onPyqOpen: (ExamCategory, Subject, PyqPaper) -> Unit,
    onNavigateToQuizzes: () -> Unit
) {
    val query by viewModel.searchQuery.collectAsStateWithLifecycle()
    val searchResults by viewModel.searchResults.collectAsStateWithLifecycle()
    val userProfile by viewModel.userProfile.collectAsStateWithLifecycle()
    val progressList by viewModel.progressList.collectAsStateWithLifecycle()
    val bookmarkedList by viewModel.bookmarkedProgressList.collectAsStateWithLifecycle()
    val categories by viewModel.categories.collectAsStateWithLifecycle()

    val focusManager = LocalFocusManager.current

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("home_screen"),
        contentPadding = PaddingValues(top = 16.dp, bottom = 90.dp, start = 16.dp, end = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. App Logo & Profile Header Ticker
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "EDU-FREE",
                        color = GlassTheme.PrimaryText,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.ExtraBold,
                    )
                    Text(
                        text = "Gain Knowledge, Score Better.",
                        color = GlassTheme.CyberBlue,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 0.5.sp
                    )
                }

                // Streak & Points Widget (Clean Bento alignment)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(GlassTheme.GlassSurfaceDark)
                        .border(1.dp, GlassTheme.GlassBorderDark, RoundedCornerShape(12.dp))
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.LocalFireDepartment,
                        contentDescription = "Streak",
                        tint = GlassTheme.AccentColor,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = "${userProfile?.dailyStreak ?: 0} Days",
                        color = GlassTheme.PrimaryText,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "${userProfile?.totalExperiencePoints ?: 0} XP",
                        color = GlassTheme.SecondaryText,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                }
            }
        }

        // 2. Beautiful Search Engine bar
        item {
            OutlinedTextField(
                value = query,
                onValueChange = { viewModel.onSearchQueryChanged(it) },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("search_input"),
                placeholder = { Text("Search textbooks, solutions, PYQs...", color = GlassTheme.SecondaryText.copy(alpha = 0.6f)) },
                leadingIcon = { Icon(Icons.Outlined.Search, "Search", tint = GlassTheme.SecondaryText) },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { viewModel.onSearchQueryChanged("") }) {
                            Icon(Icons.Default.Clear, "Clear", tint = GlassTheme.SecondaryText)
                        }
                    }
                },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = GlassTheme.PrimaryText,
                    unfocusedTextColor = GlassTheme.PrimaryText,
                    focusedBorderColor = GlassTheme.GlowColor,
                    unfocusedBorderColor = GlassTheme.GlassBorderDark,
                    focusedContainerColor = GlassTheme.GlassSurfaceDark,
                    unfocusedContainerColor = GlassTheme.GlassSurfaceDark.copy(alpha = 0.85f)
                ),
                shape = RoundedCornerShape(16.dp)
            )
        }

        // Search Results Overlay
        if (query.isNotEmpty()) {
            if (searchResults.isEmpty()) {
                item {
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "No material matches '$query'. Try another topic!",
                            color = GlassTheme.SecondaryText,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            } else {
                item {
                    Text(
                        text = "Search Matches (${searchResults.size})",
                        color = GlassTheme.PrimaryText,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }
                items(searchResults) { result ->
                    GlassCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                when (result) {
                                    is SearchResult.TextbookResult -> onSubjectSelected(result.category, result.subject)
                                    is SearchResult.ChapterResult -> onReaderOpen(result.category, result.subject, result.textbook, result.chapter)
                                    is SearchResult.PyqResult -> onPyqOpen(result.category, result.subject, result.pyq)
                                }
                            },
                        borderColor = GlassTheme.GlassBorderDark,
                        backgroundColor = GlassTheme.GlassSurfaceDark
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            val icon = when (result) {
                                is SearchResult.TextbookResult -> Icons.Default.MenuBook
                                is SearchResult.ChapterResult -> Icons.Default.AutoStories
                                is SearchResult.PyqResult -> Icons.Default.HistoryEdu
                            }
                            val tag = when (result) {
                                is SearchResult.TextbookResult -> "Book"
                                is SearchResult.ChapterResult -> "Chapter"
                                is SearchResult.PyqResult -> "PYQ"
                            }
                            Icon(icon, tag, tint = GlassTheme.CyberBlue, modifier = Modifier.size(24.dp))
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                val name = when (result) {
                                    is SearchResult.TextbookResult -> result.textbook.title
                                    is SearchResult.ChapterResult -> "${result.chapter.number}. ${result.chapter.title}"
                                    is SearchResult.PyqResult -> result.pyq.examName
                                }
                                val sub = when (result) {
                                    is SearchResult.TextbookResult -> "${result.category.name} - ${result.subject.name}"
                                    is SearchResult.ChapterResult -> "${result.category.name} - ${result.subject.name} (Textbook: ${result.textbook.title})"
                                    is SearchResult.PyqResult -> "${result.category.name} - ${result.subject.name} (${result.pyq.year})"
                                }
                                Text(name, color = GlassTheme.PrimaryText, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Text(sub, color = GlassTheme.SecondaryText, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                }
            }
        }

        // Always show original dashboard components when query is empty
        if (query.isEmpty()) {
            // 3. Main Countdown Ticker
            item {
                val goal = userProfile?.examGoal ?: "TS SSC 2027"
                val (examTitle, examDateString) = when {
                    goal.contains("EAMCET") -> "TGEAPCET/EAMCET Countdown" to "2027-05-12"
                    goal.contains("CBSE") -> "CBSE Class 10 Boards Day" to "2027-02-18"
                    goal.contains("Intermediate") -> "TS Inter Board Exams Day" to "2027-03-01"
                    else -> "Telangana SSC Board Countdown" to "2027-03-15"
                }
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Exam Milestone Timer",
                        color = GlassTheme.PrimaryText,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                    ExamCountdownTimer(
                        examTitle = examTitle,
                        examDateString = examDateString,
                        modifier = Modifier.testTag("exam_timer_card")
                    )
                }
            }

            // 4. Horizontal Categories
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Preparation Portals",
                        color = GlassTheme.PrimaryText,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxWidth().testTag("category_row")
                    ) {
                        items(categories) { category ->
                            Box(
                                modifier = Modifier
                                    .width(135.dp)
                                    .height(130.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(GlassTheme.GlassSurfaceDark)
                                    .border(1.dp, GlassTheme.GlassBorderDark, RoundedCornerShape(16.dp))
                                    .clickable { onCategorySelected(category) }
                                    .padding(12.dp)
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxSize(),
                                    verticalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(CircleShape)
                                            .background(GlassTheme.GlowColor.copy(alpha = 0.12f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        val icon = when (category.id) {
                                            "ts_ssc" -> Icons.Default.School
                                            "cbse_10" -> Icons.Default.WorkspacePremium
                                            "intermediate" -> Icons.Default.MenuBook
                                            else -> Icons.Default.Psychology
                                        }
                                        Icon(icon, category.name, tint = GlassTheme.CyberBlue, modifier = Modifier.size(20.dp))
                                    }

                                    Column {
                                        Text(
                                            text = category.name,
                                            color = GlassTheme.PrimaryText,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 15.sp
                                        )
                                        Text(
                                            text = "Go to Library",
                                            color = GlassTheme.CyberBlue,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 5. Active Recent Learning Progress (From Room Database!)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Recent Learning Progress",
                        color = GlassTheme.PrimaryText,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )

                    if (progressList.isEmpty()) {
                        GlassCard(
                            modifier = Modifier.fillMaxWidth().testTag("empty_progress_card")
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(
                                    imageVector = Icons.Default.HistoryEdu,
                                    contentDescription = "Empty",
                                    tint = GlassTheme.TertiaryText,
                                    modifier = Modifier.size(36.dp)
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "No study progress logged yet.",
                                    color = GlassTheme.SecondaryText,
                                    fontSize = 13.sp
                                )
                                Text(
                                    text = "Start reading chapters in the library portal!",
                                    color = GlassTheme.CyberBlue,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            progressList.take(3).forEach { progress ->
                                // Look up subject & chapter inside category structure
                                val category = categories.find { it.id == progress.categoryId }
                                val subject = category?.subjects?.find { it.id == progress.subjectId }
                                val textbook = subject?.textbooks?.firstOrNull()
                                val chapter = textbook?.chapters?.find { it.id == progress.chapterId }

                                GlassCard(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            if (category != null && subject != null && textbook != null && chapter != null) {
                                                onReaderOpen(category, subject, textbook, chapter)
                                            } else if (category != null && subject != null) {
                                                onSubjectSelected(category, subject)
                                            }
                                        }
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = progress.chapterTitle,
                                                color = GlassTheme.PrimaryText,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 14.sp
                                            )
                                            Text(
                                                text = "${category?.name ?: "Board"} - ${subject?.name ?: "Subject"}",
                                                color = GlassTheme.SecondaryText,
                                                fontSize = 11.sp
                                            )
                                            Spacer(modifier = Modifier.height(6.dp))
                                            // Progress Bar
                                            LinearProgressIndicator(
                                                progress = { progress.currentProgressPercent / 100f },
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(6.dp)
                                                    .clip(CircleShape),
                                                color = GlassTheme.GlowColor,
                                                trackColor = GlassTheme.GlassBorderDark
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(16.dp))
                                        Text(
                                            text = "${progress.currentProgressPercent}%",
                                            color = GlassTheme.CyberBlue,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 6. Bookmarked Portions Column
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Stashed Study Bookmarks",
                        color = GlassTheme.PrimaryText,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )

                    val bookmarkedProgress = progressList.filter { it.isBookmarked }
                    if (bookmarkedProgress.isEmpty()) {
                        GlassCard {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Outlined.BookmarkBorder, "Bookmark", tint = GlassTheme.TertiaryText)
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = "Your stashed bookmarks appear here.",
                                        color = GlassTheme.SecondaryText,
                                        fontSize = 12.sp
                                    )
                                    Text(
                                        text = "Bookmark pages inside documents to read offline.",
                                        color = GlassTheme.CyberBlue,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            bookmarkedProgress.forEach { bookmark ->
                                val category = categories.find { it.id == bookmark.categoryId }
                                val subject = category?.subjects?.find { it.id == bookmark.subjectId }
                                val textbook = subject?.textbooks?.firstOrNull()
                                val chapter = textbook?.chapters?.find { it.id == bookmark.chapterId }

                                GlassCard(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            if (category != null && subject != null && textbook != null && chapter != null) {
                                                onReaderOpen(category, subject, textbook, chapter)
                                            }
                                        }
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Icon(Icons.Filled.Bookmark, "Bookmarked", tint = GlassTheme.GlowColor)
                                            Spacer(modifier = Modifier.width(10.dp))
                                            Column {
                                                Text(
                                                    text = bookmark.chapterTitle,
                                                    color = GlassTheme.PrimaryText,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 14.sp
                                                )
                                                Text(
                                                    text = "${category?.name} • ${subject?.name}",
                                                    color = GlassTheme.SecondaryText,
                                                    fontSize = 11.sp
                                                )
                                            }
                                        }
                                        Icon(Icons.Default.ChevronRight, "Open", tint = GlassTheme.SecondaryText)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 7. Mini Quick-Access Panel to Mock Tests & Important Questions
            item {
                GlassCard(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Mock Test & Quizzes Hub",
                                color = GlassTheme.PrimaryText,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            )
                            Text(
                                text = "Take real-time timed mock tests customized for TGEAPCET/EAMCET and SSC boards formulas.",
                                color = GlassTheme.SecondaryText,
                                fontSize = 11.sp
                            )
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        Button(
                            onClick = onNavigateToQuizzes,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = GlassTheme.GlowColor
                            ),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Launch Hub", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                        }
                    }
                }
            }
        }
    }
}
