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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.models.*
import com.example.ui.EduViewModel
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassIconButton
import com.example.ui.components.GlassTheme

@Composable
fun LibraryScreen(
    viewModel: EduViewModel,
    initialCategory: ExamCategory? = null,
    onReaderOpen: (ExamCategory, Subject, Textbook, Chapter) -> Unit,
    onPyqOpen: (ExamCategory, Subject, PyqPaper) -> Unit
) {
    val categories by viewModel.categories.collectAsStateWithLifecycle()
    val progressList by viewModel.progressList.collectAsStateWithLifecycle()
    val offlineChapters by viewModel.offlineChapters.collectAsStateWithLifecycle()
    val isDownloadingMap by viewModel.isDownloading.collectAsStateWithLifecycle()

    var activeCategory by remember { mutableStateOf(initialCategory ?: categories.firstOrNull()) }
    var activeSubject by remember { mutableStateOf(activeCategory?.subjects?.firstOrNull()) }
    var selectedTab by remember { mutableStateOf(0) } // 0 = Textbooks, 1 = PYQs, 2 = Key Questions

    var tsMedium by remember { mutableStateOf("English") }
    var tsClass by remember { mutableStateOf("Class 10") }
    var tsSubjectName by remember { mutableStateOf("Maths") }

    val localPdfBooks by viewModel.localPdfBooks.collectAsStateWithLifecycle()
    var selectedLocalPdfBook by remember { mutableStateOf<LocalPdfBook?>(null) }
    var inputBookTitle by remember { mutableStateOf("") }
    var inputBookAuthor by remember { mutableStateOf("") }
    var showImportDialog by remember { mutableStateOf(false) }
    
    val context = androidx.compose.ui.platform.LocalContext.current
    
    val pdfPickerLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        contract = androidx.activity.result.contract.ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let {
            viewModel.importLocalPdfBook(
                context = context,
                uri = it,
                title = inputBookTitle,
                subject = activeSubject?.name ?: "General Self Study",
                category = activeCategory?.name ?: "Local Vault",
                author = inputBookAuthor
            )
            inputBookTitle = ""
            inputBookAuthor = ""
        }
    }

    // Re-bind when categories state updates (e.g. from admin additions)
    LaunchedEffect(categories, activeCategory) {
        val foundCategory = categories.find { it.id == activeCategory?.id }
        if (foundCategory != null) {
            activeCategory = foundCategory
            if (activeSubject != null) {
                activeSubject = foundCategory.subjects.find { it.id == activeSubject?.id } ?: foundCategory.subjects.firstOrNull()
            } else {
                activeSubject = foundCategory.subjects.firstOrNull()
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("library_screen")
    ) {
        // Categories horizontal filters
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp, start = 16.dp, end = 16.dp)
        ) {
            Text(
                text = "Academic Vaults",
                color = GlassTheme.PrimaryText,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            )
        }

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxWidth().testTag("library_categories")
        ) {
            items(categories) { category ->
                val isActive = activeCategory?.id == category.id
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(if (isActive) GlassTheme.GlowColor else GlassTheme.GlassSurfaceDark)
                        .border(
                            1.dp,
                            if (isActive) Color.Transparent else GlassTheme.GlassBorderDark,
                            RoundedCornerShape(20.dp)
                        )
                        .clickable {
                            activeCategory = category
                            activeSubject = category.subjects.firstOrNull()
                            selectedTab = 0
                        }
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = category.name,
                        color = if (isActive) Color.White else GlassTheme.SecondaryText,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }
            }
        }

        // Selected Portal details
        activeCategory?.let { category ->
            val isTsSsc = category.id == "ts_ssc"

            val (resolvedCategory, resolvedSubject) = remember(category, tsMedium, tsClass, tsSubjectName, categories, activeSubject) {
                if (isTsSsc) {
                    val categoryInList = categories.find { it.id == "ts_ssc" }
                    val targetSubjectId = when {
                        tsMedium == "English" && tsClass == "Class 10" && tsSubjectName == "Maths" -> "ts_ssc_maths"
                        tsMedium == "English" && tsClass == "Class 10" && tsSubjectName == "Science" -> "ts_ssc_science"
                        else -> "ts_ssc_${tsMedium.lowercase()}_${tsClass.replace(" ", "").lowercase()}_${tsSubjectName.lowercase()}"
                    }

                    val foundSubject = categoryInList?.subjects?.find { it.id == targetSubjectId }

                    val subject = foundSubject ?: run {
                        val subjectId = targetSubjectId
                        val icon = when (tsSubjectName) {
                            "Maths" -> "calculate"
                            "Science" -> "science"
                            "Social" -> "analytics"
                            else -> "menu_book"
                        }

                        val docContentCh1 = when (tsSubjectName) {
                            "Maths" -> """
                                # Chapter 1: Foundations of Mathematics ($tsClass • $tsMedium Medium)

                                Welcome to standard Telangana Board curriculum mathematics. This course of study is structured around building strong numeric foundations and analytical reasoning.

                                ## 1. Real-World Applications of Mathematics
                                - **Aviation & Space**: Route plotting and structural vectors.
                                - **Finance**: Exponential curves and compounding algebra.
                                - **Design & Engineering**: Geometry, physics, and load-bearing structures.

                                ## 2. System of Calculations
                                Always write your operations and formulas clearly, including bounds. Ensure to verify proofs step-by-step.
                            """.trimIndent()
                            "Science" -> """
                                # Chapter 1: Fundamental Sciences ($tsClass • $tsMedium Medium)

                                Study of the natural world, biological functions, and chemical reactions defining chemical change.

                                ## 1. Core Branches
                                - **Physical Science**: Matter, light propagation, energy transfer.
                                - **Biological Science**: Cells, genetic codes, evolution foundations.

                                ## 2. Lab Experiments
                                Ensure to note observations accurately during interactive scientific assays.
                            """.trimIndent()
                            "Social" -> """
                                # Chapter 1: Democratic Institutions & History ($tsClass • $tsMedium Medium)

                                Social Studies covers historical events, geographic terrains, and constitutional civics.

                                ## 1. Democratic Civics
                                The Constitution provides pillars of fundamental human rights, equality, and civic responsibilities.

                                ## 2. Historical Civilizations
                                Mapping trade pathways, trade links, and heritage monuments.
                            """.trimIndent()
                            else -> """
                                # Chapter 1: Language and Comprehension ($tsSubjectName • $tsClass • $tsMedium Medium)

                                Eloquent language skills develop analytical, conversational, and writing speed.

                                ## 1. Literary Appreciation
                                Critical analysis of poetry, modern prose, and grammatical syntax modules.

                                ## 2. Composition Techniques
                                Frame short essays and answers carefully using proper structural grammar rules.
                            """.trimIndent()
                        }

                        val docContentCh2 = when (tsSubjectName) {
                            "Maths" -> """
                                # Chapter 2: System Equations & Trigonometry ($tsClass • $tsMedium Medium)

                                Formulating relations, equations of lines, and trigonometric ratios to solve triangle geometries.

                                ## 1. Formulas list
                                Make sure to memorize important formulas and state-wise reference algorithms.

                                ## 2. Solutions Walkthroughs
                                Practice standard questions from board papers to boost preparation speed.
                            """.trimIndent()
                            else -> """
                                # Chapter 2: Key Concepts Synthesis ($tsSubjectName • $tsClass • $tsMedium Medium)

                                Advancing through structural definitions, board exercises, and diagnostic self-tests.

                                ## 1. Revision Guidance
                                Dedicate time regularly to scan summaries and verify question tags.
                            """.trimIndent()
                        }

                        val q1 = when (tsSubjectName) {
                            "Maths" -> "Solve the linear equation 2x + 7 = 19."
                            "Science" -> "What is the formulation for the mirror equation?"
                            "Social" -> "State any two fundamental pillars of active democracy."
                            else -> "Define the root purpose of paragraph grammar structure."
                        }
                        val s1 = when (tsSubjectName) {
                            "Maths" -> "2x = 19 - 7 => 2x = 12 => x = 6. Perfect HCF approach."
                            "Science" -> "1/f = 1/v + 1/u, representing the relationships of image representation."
                            "Social" -> "1. Freedom of speech and media, 2. Equality under the law of justice."
                            else -> "Syntactically ordering nouns, action verbs, and objective clauses properly."
                        }

                        Subject(
                            id = subjectId,
                            name = tsSubjectName,
                            icon = icon,
                            textbooks = listOf(
                                Textbook(
                                    id = "${subjectId}_tb",
                                    title = "TS Board $tsSubjectName ($tsMedium Medium) - $tsClass",
                                    author = "Telangana Council of Educational Research & Training",
                                    totalChapters = 2,
                                    chapters = listOf(
                                        Chapter(
                                            id = "${subjectId}_ch1",
                                            number = 1,
                                            title = "Syllabus Fundamentals",
                                            docContent = docContentCh1,
                                            solutions = listOf(
                                                QuestionSolution(
                                                    question = q1,
                                                    solution = s1,
                                                    tags = listOf("Board Syllabus", "Important")
                                                )
                                            )
                                        ),
                                        Chapter(
                                            id = "${subjectId}_ch2",
                                            number = 2,
                                            title = "Key Concept Synthesis",
                                            docContent = docContentCh2,
                                            solutions = listOf(
                                                QuestionSolution(
                                                    question = "Explain the revision metrics for Chapter 2.",
                                                    solution = "Concentrate on standard practice patterns and previous board exam sheets.",
                                                    tags = listOf("Revision", "Highly Expected")
                                                )
                                            )
                                        )
                                    )
                                )
                            ),
                            pyqs = listOf(
                                PyqPaper(
                                    id = "${subjectId}_pyq1",
                                    year = 2026,
                                    examName = "TS Board $tsSubjectName Exam - $tsClass ($tsMedium Medium)",
                                    type = "Previous Year Paper",
                                    fullDocContent = "# Previous Year Question Paper ($tsMedium Medium)\n\nAnswer all sections carefully. Good luck!"
                                )
                            ),
                            importantQuestions = listOf(
                                ImportantQuestionGroup(
                                    id = "${subjectId}_imp1",
                                    chapterName = "Syllabus Fundamentals",
                                    weightage = "8 Marks Major",
                                    questions = listOf(
                                        QuestionSolution(
                                            question = q1,
                                            solution = s1,
                                            tags = listOf("Expected")
                                        )
                                    )
                                )
                            )
                        )
                    }
                    val updatedCategory = categoryInList?.copy(subjects = listOf(subject)) ?: category
                    updatedCategory to subject
                } else {
                    category to activeSubject
                }
            }

            // Subjects Row or Custom Telangana Medium/Class/Subject Selector
            if (isTsSsc) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Medium Selector Row
                    Text(
                        text = "Medium of Instruction",
                        color = GlassTheme.PrimaryText,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        listOf("Hindi", "English", "Telugu").forEach { med ->
                            val isSelected = tsMedium == med
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isSelected) GlassTheme.GlowColor.copy(alpha = 0.15f) else Color.White.copy(alpha = 0.5f))
                                    .border(
                                        1.dp,
                                        if (isSelected) GlassTheme.GlowColor else GlassTheme.GlassBorderDark,
                                        RoundedCornerShape(8.dp)
                                    )
                                    .clickable { tsMedium = med }
                                    .padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "$med Medium",
                                    color = if (isSelected) GlassTheme.GlowColor else GlassTheme.SecondaryText,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }

                    // Class Selector Row
                    Text(
                        text = "Select Class / Grade",
                        color = GlassTheme.PrimaryText,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp
                    )
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items((1..10).toList()) { num ->
                            val className = "Class $num"
                            val isSelected = tsClass == className
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isSelected) GlassTheme.CyberBlue.copy(alpha = 0.15f) else Color.White.copy(alpha = 0.5f))
                                    .border(
                                        1.dp,
                                        if (isSelected) GlassTheme.CyberBlue else GlassTheme.GlassBorderDark,
                                        RoundedCornerShape(8.dp)
                                    )
                                    .clickable { tsClass = className }
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = className,
                                    color = if (isSelected) GlassTheme.CyberBlue else GlassTheme.SecondaryText,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }

                    // Subject Selector Row
                    Text(
                        text = "Subject / Course Topic",
                        color = GlassTheme.PrimaryText,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp
                    )
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(listOf("Hindi", "Telugu", "English", "Maths", "Science", "Social")) { subj ->
                            val isSelected = tsSubjectName == subj
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isSelected) GlassTheme.AccentColor.copy(alpha = 0.15f) else Color.White.copy(alpha = 0.5f))
                                    .border(
                                        1.dp,
                                        if (isSelected) GlassTheme.AccentColor else GlassTheme.GlassBorderDark,
                                        RoundedCornerShape(8.dp)
                                    )
                                    .clickable { tsSubjectName = subj }
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = subj,
                                    color = if (isSelected) GlassTheme.AccentColor else GlassTheme.SecondaryText,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }
                }
            } else {
                if (category.subjects.isNotEmpty()) {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth().testTag("library_subjects")
                    ) {
                        items(category.subjects) { subject ->
                            val isActive = activeSubject?.id == subject.id
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(
                                        if (isActive) GlassTheme.CyberBlue.copy(alpha = 0.15f) else Color.Transparent
                                    )
                                    .border(
                                        1.dp,
                                        if (isActive) GlassTheme.CyberBlue.copy(alpha = 0.6f) else Color.Transparent,
                                        RoundedCornerShape(12.dp)
                                    )
                                    .clickable {
                                        activeSubject = subject
                                        selectedTab = 0
                                    }
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    val subjectIcon = when (subject.icon) {
                                        "calculate" -> Icons.Default.Calculate
                                        "science" -> Icons.Default.Science
                                        "menu_book" -> Icons.Default.Book
                                        "analytics" -> Icons.Default.Analytics
                                        else -> Icons.Default.MenuBook
                                    }
                                    Icon(
                                        imageVector = subjectIcon,
                                        contentDescription = subject.name,
                                        tint = if (isActive) GlassTheme.CyberBlue else GlassTheme.SecondaryText,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = subject.name,
                                        color = if (isActive) GlassTheme.CyberBlue else GlassTheme.SecondaryText,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp
                                    )
                                }
                            }
                        }
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("No Subjects added for ${category.name}.", color = GlassTheme.SecondaryText)
                    }
                }
            }

            resolvedSubject?.let { subject ->
                // Tabs for textbooks, pyqs, imp questions (Styled beautifully for Bento look)
                TabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = Color.Transparent,
                    contentColor = GlassTheme.PrimaryText,
                    indicator = { tabPositions ->
                        TabRowDefaults.SecondaryIndicator(
                            modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                            color = GlassTheme.CyberBlue
                        )
                    },
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                ) {
                    Tab(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        text = { Text("Textbooks", fontWeight = FontWeight.Bold, color = if (selectedTab == 0) GlassTheme.CyberBlue else GlassTheme.SecondaryText, fontSize = 11.sp) }
                    )
                    Tab(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        text = { Text("PYQs", fontWeight = FontWeight.Bold, color = if (selectedTab == 1) GlassTheme.CyberBlue else GlassTheme.SecondaryText, fontSize = 11.sp) }
                    )
                    Tab(
                        selected = selectedTab == 2,
                        onClick = { selectedTab = 2 },
                        text = { Text("Important Qs", fontWeight = FontWeight.Bold, color = if (selectedTab == 2) GlassTheme.CyberBlue else GlassTheme.SecondaryText, fontSize = 11.sp) }
                    )
                    Tab(
                        selected = selectedTab == 3,
                        onClick = { selectedTab = 3 },
                        text = { Text("Local PDFs", fontWeight = FontWeight.Bold, color = if (selectedTab == 3) GlassTheme.CyberBlue else GlassTheme.SecondaryText, fontSize = 11.sp) }
                    )
                }

                // Inner content
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 90.dp, top = 8.dp)
                ) {
                    when (selectedTab) {
                        0 -> { // Textbooks & Chapters
                            if (subject.textbooks.isEmpty()) {
                                item {
                                    EmptyStateWidget(title = "No textbooks uploaded yet for ${subject.name}", hint = "Check under CBSE or EAMCET parameters, or use Admin console to upload textbooks!")
                                }
                            } else {
                                subject.textbooks.forEach { book ->
                                    item {
                                        Text(
                                            book.title,
                                            color = GlassTheme.PrimaryText,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp,
                                            modifier = Modifier.padding(vertical = 4.dp)
                                        )
                                    }
                                    items(book.chapters) { chapter ->
                                        val isDownloaded = offlineChapters.any { it.chapterId == chapter.id }
                                        val isDownInProg = isDownloadingMap[chapter.id] == true
                                        val progress = progressList.find { it.chapterId == chapter.id }

                                        GlassCard(
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(
                                                        text = "Chapter ${chapter.number}: ${chapter.title}",
                                                        color = GlassTheme.PrimaryText,
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 13.sp
                                                    )
                                                    Row(
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                    ) {
                                                        Text(
                                                            text = "NCERT Solutions Included",
                                                            color = GlassTheme.SecondaryText,
                                                            fontSize = 11.sp
                                                        )
                                                        if (isDownloaded) {
                                                            Box(
                                                                modifier = Modifier
                                                                    .clip(RoundedCornerShape(4.dp))
                                                                    .background(GlassTheme.AccentColor.copy(alpha = 0.15f))
                                                                    .padding(horizontal = 4.dp, vertical = 1.dp)
                                                            ) {
                                                                Text("Offline Ready", color = GlassTheme.AccentColor, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                                            }
                                                        }
                                                    }
                                                    if (progress != null) {
                                                        Spacer(modifier = Modifier.height(4.dp))
                                                        Text(
                                                            text = "My Progress: ${progress.currentProgressPercent}%",
                                                            color = GlassTheme.CyberBlue,
                                                            fontSize = 11.sp,
                                                            fontWeight = FontWeight.SemiBold
                                                        )
                                                    }
                                                }

                                                Spacer(modifier = Modifier.width(8.dp))

                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                ) {
                                                    // Download icon button (simulated download saving to database)
                                                    if (isDownInProg) {
                                                        CircularProgressIndicator(
                                                            modifier = Modifier.size(24.dp),
                                                            color = GlassTheme.CyberBlue,
                                                            strokeWidth = 2.dp
                                                        )
                                                    } else {
                                                        IconButton(
                                                            onClick = {
                                                                if (isDownloaded) {
                                                                    viewModel.deleteDownloadedChapter(chapter.id)
                                                                } else {
                                                                    viewModel.downloadChapter(chapter, resolvedSubject.id, resolvedCategory.id)
                                                                }
                                                            }
                                                        ) {
                                                            Icon(
                                                                imageVector = if (isDownloaded) Icons.Default.CloudDone else Icons.Default.GetApp,
                                                                contentDescription = "Download Chapter Offline",
                                                                tint = if (isDownloaded) GlassTheme.AccentColor else GlassTheme.SecondaryText
                                                            )
                                                        }
                                                    }

                                                    // Reading button
                                                    Button(
                                                        onClick = { onReaderOpen(resolvedCategory, resolvedSubject, book, chapter) },
                                                        colors = ButtonDefaults.buttonColors(
                                                            containerColor = GlassTheme.GlowColor
                                                        ),
                                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                                        shape = RoundedCornerShape(8.dp),
                                                        modifier = Modifier.height(34.dp)
                                                    ) {
                                                        Text("Read", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        1 -> { // PYQs
                            if (subject.pyqs.isEmpty()) {
                                item {
                                    EmptyStateWidget(title = "No Board PYQ papers available yet", hint = "Check under Telangana class 10 math folder where real 2025 board exam sheets are seeded!")
                                }
                            } else {
                                items(subject.pyqs) { pyq ->
                                    GlassCard(
                                        modifier = Modifier.fillMaxWidth()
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
                                                Icon(
                                                    Icons.Default.HistoryEdu,
                                                    "PYQ",
                                                    tint = GlassTheme.CyberBlue,
                                                    modifier = Modifier.size(24.dp)
                                                )
                                                Spacer(modifier = Modifier.width(12.dp))
                                                Column {
                                                    Text(
                                                        text = pyq.examName,
                                                        color = GlassTheme.PrimaryText,
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 13.sp
                                                    )
                                                    Text(
                                                        text = "Year ${pyq.year} • ${pyq.type}",
                                                        color = GlassTheme.SecondaryText,
                                                        fontSize = 11.sp
                                                    )
                                                }
                                            }
                                            Button(
                                                onClick = { onPyqOpen(resolvedCategory, resolvedSubject, pyq) },
                                                colors = ButtonDefaults.buttonColors(
                                                    containerColor = GlassTheme.GlowColor.copy(alpha = 0.12f)
                                                ),
                                                shape = RoundedCornerShape(8.dp)
                                            ) {
                                                Text("View Solutions", color = GlassTheme.CyberBlue, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        2 -> { // Key Questions
                            if (subject.importantQuestions.isEmpty()) {
                                item {
                                    EmptyStateWidget(title = "No predicted important questions listed", hint = "Real-time state council prediction arrays will populate close to exams. See TS SSC Class 10 maths where active lists exist.")
                                }
                            } else {
                                items(subject.importantQuestions) { impGroup ->
                                    Text(
                                        "Chapter: ${impGroup.chapterName}",
                                        color = GlassTheme.PrimaryText,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp
                                    )
                                    impGroup.questions.forEach { question ->
                                        GlassCard(
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Column {
                                                Row(
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    modifier = Modifier.fillMaxWidth()
                                                ) {
                                                    Box(
                                                        modifier = Modifier
                                                            .clip(RoundedCornerShape(6.dp))
                                                            .background(Color(0xFFE11D48).copy(alpha = 0.15f))
                                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                                    ) {
                                                        Text(
                                                            text = impGroup.weightage,
                                                            color = Color(0xFFF43F5E),
                                                            fontWeight = FontWeight.Bold,
                                                            fontSize = 9.sp
                                                        )
                                                    }
                                                }
                                                Spacer(modifier = Modifier.height(6.dp))
                                                Text(
                                                    text = question.question,
                                                    color = GlassTheme.PrimaryText,
                                                    fontWeight = FontWeight.SemiBold,
                                                    fontSize = 13.sp
                                                )
                                                Spacer(modifier = Modifier.height(6.dp))
                                                Text(
                                                    text = "Solution: " + question.solution,
                                                    color = GlassTheme.SecondaryText,
                                                    fontSize = 12.sp,
                                                    lineHeight = 16.sp
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        3 -> { // Local PDFs (Syllabus uploads)
                            item {
                                GlassCard(
                                    borderColor = GlassTheme.CyberBlue.copy(alpha = 0.4f)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                "Syllabus PDF Repository",
                                                color = GlassTheme.PrimaryText,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 14.sp
                                            )
                                            Text(
                                                "Upload your local school textbooks and worksheets to read offline with interactive progress tags.",
                                                color = GlassTheme.SecondaryText,
                                                fontSize = 11.sp,
                                                lineHeight = 15.sp
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Button(
                                            onClick = { showImportDialog = true },
                                            colors = ButtonDefaults.buttonColors(containerColor = GlassTheme.GlowColor),
                                            shape = RoundedCornerShape(10.dp)
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(Icons.Default.UploadFile, "Upload", modifier = Modifier.size(16.dp))
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text("Import", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                }
                            }

                            if (localPdfBooks.isEmpty()) {
                                item {
                                    Column(
                                        modifier = Modifier.fillMaxWidth().padding(32.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Icon(Icons.Default.FolderOpen, "No local PDFs", tint = GlassTheme.TertiaryText, modifier = Modifier.size(48.dp))
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text("No school books uploaded yet.", color = GlassTheme.PrimaryText, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                        Text("Click Import above to store your textbook PDFs locally.", color = GlassTheme.SecondaryText, fontSize = 11.sp)
                                    }
                                }
                            } else {
                                items(localPdfBooks) { book ->
                                    GlassCard(
                                        modifier = Modifier.fillMaxWidth()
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
                                                Icon(
                                                    Icons.Default.PictureAsPdf,
                                                    "PDF eBook",
                                                    tint = Color(0xFFEF4444),
                                                    modifier = Modifier.size(28.dp)
                                                )
                                                Spacer(modifier = Modifier.width(12.dp))
                                                Column {
                                                    Text(
                                                        text = book.title,
                                                        color = GlassTheme.PrimaryText,
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 13.sp,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                    Text(
                                                        text = "${book.totalPages} Pages • ${(book.fileSize / 1024)} KB",
                                                        color = GlassTheme.SecondaryText,
                                                        fontSize = 11.sp
                                                    )
                                                }
                                            }

                                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                IconButton(onClick = { viewModel.deleteLocalPdfBook(book) }) {
                                                    Icon(Icons.Default.Delete, "Delete", tint = Color.Gray.copy(alpha = 0.8f))
                                                }
                                                Button(
                                                    onClick = { selectedLocalPdfBook = book },
                                                    colors = ButtonDefaults.buttonColors(containerColor = GlassTheme.CyberBlue),
                                                    shape = RoundedCornerShape(8.dp),
                                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                                    modifier = Modifier.height(34.dp)
                                                ) {
                                                    Text("Read", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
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

    // PDF Import Prompt Dialog
    if (showImportDialog) {
        AlertDialog(
            onDismissRequest = { showImportDialog = false },
            title = { Text("Import PDF Textbook", color = GlassTheme.PrimaryText, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Select a PDF file from your device files and store it securely in the local Room Database system.", color = GlassTheme.SecondaryText, fontSize = 12.sp)
                    OutlinedTextField(
                        value = inputBookTitle,
                        onValueChange = { inputBookTitle = it },
                        label = { Text("Book Custom Title (Optional)") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = GlassTheme.PrimaryText, unfocusedTextColor = GlassTheme.PrimaryText),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = inputBookAuthor,
                        onValueChange = { inputBookAuthor = it },
                        label = { Text("Publisher/Author (Optional)") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = GlassTheme.PrimaryText, unfocusedTextColor = GlassTheme.PrimaryText),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        pdfPickerLauncher.launch("application/pdf")
                        showImportDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = GlassTheme.GlowColor)
                ) {
                    Text("Browse PDF File", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showImportDialog = false }) {
                    Text("Cancel", color = GlassTheme.SecondaryText)
                }
            },
            containerColor = Color.White,
            titleContentColor = GlassTheme.PrimaryText,
            textContentColor = GlassTheme.SecondaryText
        )
    }

    // PDF Immersive Viewer Dialog Overlay
    selectedLocalPdfBook?.let { b ->
        LocalPdfViewerDialog(
            book = b,
            onClose = { selectedLocalPdfBook = null },
            onPageChanged = { page -> viewModel.updatePdfLastPageRead(b.id, page) }
        )
    }
}

@Composable
fun LocalPdfViewerDialog(
    book: LocalPdfBook,
    onClose: () -> Unit,
    onPageChanged: (Int) -> Unit
) {
    val pageBitmaps = remember(book) { mutableStateListOf<android.graphics.Bitmap>() }
    var isLoadingPages by remember { mutableStateOf(true) }
    var loadError by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(book) {
        isLoadingPages = true
        loadError = null
        try {
            val file = java.io.File(book.filePath)
            if (!file.exists()) {
                loadError = "PDF file not found in local storage container."
                isLoadingPages = false
                return@LaunchedEffect
            }
            val pfd = android.os.ParcelFileDescriptor.open(file, android.os.ParcelFileDescriptor.MODE_READ_ONLY)
            val renderer = android.graphics.pdf.PdfRenderer(pfd)
            val count = renderer.pageCount
            
            // Render up to first 35 pages dynamically to avoid memory overhead
            val maxPagesToLoad = minOf(count, 35) 
            for (i in 0 until maxPagesToLoad) {
                val page = renderer.openPage(i)
                val width = (page.width * 1.5).toInt()
                val height = (page.height * 1.5).toInt()
                val bitmap = android.graphics.Bitmap.createBitmap(width, height, android.graphics.Bitmap.Config.ARGB_8888)
                page.render(bitmap, null, null, android.graphics.pdf.PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                pageBitmaps.add(bitmap)
                page.close()
            }
            renderer.close()
            pfd.close()
        } catch (e: Exception) {
            e.printStackTrace()
            loadError = "Failed to render PDF pages: ${e.localizedMessage}"
        } finally {
            isLoadingPages = false
        }
    }

    AlertDialog(
        onDismissRequest = onClose,
        properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false),
        modifier = Modifier.fillMaxSize(),
        confirmButton = {},
        title = null,
        text = {
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = Color(0xFF1E293B) // Dark Cosmic background
            ) {
                Column(modifier = Modifier.fillMaxSize()) {
                    // Header Status bar
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFF0F172A))
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(book.title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text("Author: ${book.author} • Local PDF Vault", color = Color.White.copy(alpha = 0.6f), fontSize = 11.sp)
                        }
                        IconButton(onClick = onClose) {
                            Icon(Icons.Default.Close, "Close Reader", tint = Color.White)
                        }
                    }

                    // Content Canvas
                    Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                        if (isLoadingPages) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                CircularProgressIndicator(color = GlassTheme.CyberBlue)
                                Spacer(modifier = Modifier.height(10.dp))
                                Text("Converting local PDF layouts...", color = Color.White.copy(alpha = 0.7f), fontSize = 12.sp)
                            }
                        } else if (loadError != null) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.padding(24.dp)
                            ) {
                                Icon(Icons.Default.ErrorOutline, "Error", tint = Color.Red, modifier = Modifier.size(48.dp))
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(loadError ?: "Error reading textbook", color = Color.White, textAlign = TextAlign.Center, fontSize = 12.sp)
                            }
                        } else {
                            // Render page-by-page as images
                            LazyColumn(
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(16.dp),
                                verticalArrangement = Arrangement.spacedBy(16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                items(pageBitmaps.size) { index ->
                                    val bitmap = pageBitmaps[index]
                                    Card(
                                        shape = RoundedCornerShape(8.dp),
                                        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
                                        colors = CardDefaults.cardColors(containerColor = Color.White)
                                    ) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            androidx.compose.foundation.Image(
                                                bitmap = bitmap.asImageBitmap(),
                                                contentDescription = "Page ${index + 1}",
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .aspectRatio(bitmap.width.toFloat() / bitmap.height.toFloat())
                                            )
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .background(Color(0xFFF1F5F9))
                                                    .padding(8.dp),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = "Page ${index + 1} of ${if (book.totalPages == 0) pageBitmaps.size else book.totalPages}",
                                                    color = Color(0xFF64748B),
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold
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
    )
}

@Composable
fun EmptyStateWidget(title: String, hint: String) {
    GlassCard {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                Icons.Default.MenuBook,
                "Empty Material",
                tint = GlassTheme.TertiaryText,
                modifier = Modifier.size(54.dp)
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                title,
                color = GlassTheme.PrimaryText,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                hint,
                color = GlassTheme.SecondaryText,
                fontSize = 11.sp,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                lineHeight = 15.sp
            )
        }
    }
}
