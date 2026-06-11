package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.NoteAlt
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.models.*
import com.example.ui.EduViewModel
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassIconButton
import com.example.ui.components.GlassTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DocumentReaderScreen(
    viewModel: EduViewModel,
    category: ExamCategory,
    subject: Subject,
    textbook: Textbook,
    chapter: Chapter,
    onBack: () -> Unit
) {
    val progressList by viewModel.progressList.collectAsStateWithLifecycle()
    val isDoubtLoading by viewModel.isDoubtLoading.collectAsStateWithLifecycle()
    val doubtResponse by viewModel.doubtResponse.collectAsStateWithLifecycle()
    val doubtMessage by viewModel.doubtMessage.collectAsStateWithLifecycle()

    val currentProgress = progressList.find { it.chapterId == chapter.id }
    val isBookmarked = currentProgress?.isBookmarked == true

    var showNotesPanel by remember { mutableStateOf(false) }
    var noteInput by remember { mutableStateOf(currentProgress?.personalNotes ?: "") }

    var showAiDoubtPanel by remember { mutableStateOf(false) }
    var aiQuery by remember { mutableStateOf("") }

    val scrollState = rememberScrollState()
    val focusManager = LocalFocusManager.current

    // Sync input when db updates
    LaunchedEffect(currentProgress) {
        if (currentProgress != null && noteInput.isEmpty()) {
            noteInput = currentProgress.personalNotes
        }
    }

    // Auto update reading progress in local database when user rolls down the textbook
    LaunchedEffect(scrollState.value) {
        val totalLength = scrollState.maxValue
        if (totalLength > 0) {
            val ratio = (scrollState.value.toFloat() / totalLength.toFloat())
            val percent = (ratio * 100).toInt().coerceIn(0, 100)
            // Save if greater than existing progress
            val existingProgVal = currentProgress?.currentProgressPercent ?: 0
            if (percent > existingProgVal) {
                viewModel.updateReadingProgress(chapter.id, category.id, subject.id, chapter.title, percent)
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("document_reader_screen")
    ) {
        // App bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp, bottom = 8.dp, start = 16.dp, end = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.Default.ArrowBack, "Back", tint = GlassTheme.PrimaryText)
                }
                Spacer(modifier = Modifier.width(6.dp))
                Column {
                    Text(
                        text = chapter.title,
                        color = GlassTheme.PrimaryText,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        maxLines = 1
                    )
                    Text(
                        text = "${category.name} • ${subject.name}",
                        color = GlassTheme.SecondaryText,
                        fontSize = 11.sp
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                // Notes drawer icon
                IconButton(onClick = { showNotesPanel = !showNotesPanel }) {
                    Icon(
                        imageVector = if (showNotesPanel) Icons.Default.NoteAlt else Icons.Outlined.NoteAlt,
                        contentDescription = "Chapter Study Notes",
                        tint = if (showNotesPanel) GlassTheme.GlowColor else GlassTheme.PrimaryText
                    )
                }

                // Bookmark icon
                IconButton(
                    onClick = {
                        viewModel.toggleBookmark(chapter.id, category.id, subject.id, chapter.title)
                    }
                ) {
                    Icon(
                        imageVector = if (isBookmarked) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                        contentDescription = "Bookmark",
                        tint = if (isBookmarked) GlassTheme.CyberBlue else GlassTheme.PrimaryText
                    )
                }
            }
        }

        // Main body layout
        Row(modifier = Modifier.weight(1f).fillMaxWidth()) {
            // Left block (Textbook reading content)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .padding(horizontal = 16.dp)
                    .verticalScroll(scrollState)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp), modifier = Modifier.padding(bottom = 60.dp)) {
                    // Textbook Header
                    GlassCard(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Reference Book: " + textbook.title,
                            color = GlassTheme.CyberBlue,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                        Text(
                            text = "Author: " + textbook.author,
                            color = GlassTheme.SecondaryText,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Scroll downwards to automatically synchronize your class reading progress! Real-time progress is stashed in Room db.",
                            color = GlassTheme.SecondaryText,
                            fontSize = 10.sp,
                            lineHeight = 14.sp
                        )
                    }

                    // Simulated Textbook content rendered in clean typography (legible for dark texts)
                    val paras = chapter.docContent.split("\n\n")
                    paras.forEach { p ->
                        if (p.trim().startsWith("#")) {
                            // Subheader
                            val titleText = p.replace("#", "").trim()
                            Text(
                                text = titleText,
                                color = GlassTheme.PrimaryText,
                                fontWeight = FontWeight.Black,
                                fontSize = 18.sp,
                                modifier = Modifier.padding(top = 8.dp)
                            )
                        } else {
                            Text(
                                text = p.trim(),
                                color = GlassTheme.PrimaryText.copy(alpha = 0.9f),
                                fontSize = 14.sp,
                                lineHeight = 21.sp,
                                fontFamily = FontFamily.SansSerif
                            )
                        }
                    }

                    // Textbook Solutions Box
                    Text("Chapter Textbook Solutions & Key Notes", color = GlassTheme.PrimaryText, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    chapter.solutions.forEach { sol ->
                        GlassCard(
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Problem: " + sol.question,
                                color = GlassTheme.PrimaryText,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Stepwise Solution:\n" + sol.solution,
                                color = GlassTheme.SecondaryText,
                                fontSize = 12.sp,
                                lineHeight = 16.sp
                            )
                        }
                    }

                    // Doubt trigger shortcut banner
                    GlassCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showAiDoubtPanel = true }
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Outlined.AutoAwesome, "Ask doubt", tint = GlassTheme.CyberBlue, modifier = Modifier.size(28.dp))
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text("In Doubt? Double-Check with AI Tutor!", color = GlassTheme.PrimaryText, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                Text("Click to summon Gemini to resolve sums or explain formulas instantly.", color = GlassTheme.SecondaryText, fontSize = 10.sp)
                            }
                        }
                    }
                }
            }

            // Right block (Floating Notes panel for tablet / large screen canonical layout if toggled)
            if (showNotesPanel) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .width(300.dp)
                        .background(GlassTheme.GlassSurfaceDark)
                        .border(1.dp, GlassTheme.GlassBorderDark)
                        .padding(16.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Student Notes Vault", color = GlassTheme.PrimaryText, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            IconButton(onClick = { showNotesPanel = false }) {
                                Icon(Icons.Default.Close, "Close", tint = GlassTheme.PrimaryText)
                            }
                        }

                        Text(
                            "Type your summaries or derivations here. They save automatically to Room database for secure offline review.",
                            color = GlassTheme.SecondaryText,
                            fontSize = 11.sp,
                            lineHeight = 15.sp
                        )

                        OutlinedTextField(
                            value = noteInput,
                            onValueChange = {
                                noteInput = it
                                viewModel.setChapterNotes(chapter.id, category.id, subject.id, chapter.title, it)
                            },
                            placeholder = { Text("Start drafting your notes keys...", color = GlassTheme.SecondaryText.copy(alpha = 0.6f)) },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = GlassTheme.PrimaryText,
                                unfocusedTextColor = GlassTheme.PrimaryText,
                                focusedBorderColor = GlassTheme.CyberBlue,
                                unfocusedBorderColor = GlassTheme.GlassBorderDark,
                                focusedContainerColor = Color.White,
                                unfocusedContainerColor = Color.White.copy(alpha = 0.8f)
                            ),
                            textStyle = TextStyle(fontSize = 13.sp),
                            modifier = Modifier.weight(1f).fillMaxWidth()
                        )

                        Text(
                            text = "Auto-saving to Local Vault...",
                            color = GlassTheme.AccentColor,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // Absolute bottom button to show AI Zweifel/Doubts helper panel
        Button(
            onClick = { showAiDoubtPanel = true },
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
                .height(48.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = GlassTheme.GlowColor
            ),
            shape = RoundedCornerShape(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.AutoAwesome, "Doubt AI")
                Spacer(modifier = Modifier.width(8.dp))
                Text("Resolve Doubts With AI Coach", color = Color.White, fontWeight = FontWeight.Bold)
            }
        }
    }

    // AI Doubts bottom dialog overlay (powered by Gemini API in EduRepository)
    if (showAiDoubtPanel) {
        ModalBottomSheet(
            onDismissRequest = { showAiDoubtPanel = false },
            containerColor = Color.White,
            dragHandle = { BottomSheetDefaults.DragHandle(color = GlassTheme.GlassBorderDark) }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "EDU-FREE Doubts Assistant",
                            color = GlassTheme.PrimaryText,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        )
                        Text(
                            text = "Powered by Google Gemini",
                            color = GlassTheme.CyberBlue,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    IconButton(onClick = { showAiDoubtPanel = false }) {
                        Icon(Icons.Default.Close, "Dismiss", tint = GlassTheme.PrimaryText)
                    }
                }

                Text(
                    text = "Stuck in a complex equation or concept? Type your doubt below. EDU-FREE's Coach will generate instant stepwise board-style corrections.",
                    color = GlassTheme.SecondaryText,
                    fontSize = 11.sp,
                    lineHeight = 15.sp
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = aiQuery,
                        onValueChange = { aiQuery = it },
                        modifier = Modifier.weight(1f),
                        placeholder = { Text("E.g. Explain why HCF of composite equals...", color = GlassTheme.SecondaryText.copy(alpha = 0.6f)) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = GlassTheme.PrimaryText,
                            unfocusedTextColor = GlassTheme.PrimaryText,
                            focusedBorderColor = GlassTheme.CyberBlue,
                            unfocusedBorderColor = GlassTheme.GlassBorderDark,
                            focusedContainerColor = GlassTheme.GlassSurfaceDark,
                            unfocusedContainerColor = GlassTheme.GlassSurfaceDark.copy(alpha = 0.8f)
                        ),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        keyboardActions = KeyboardActions(onSearch = {
                            viewModel.askAiDoubt(subject.name, chapter.title, aiQuery)
                            focusManager.clearFocus()
                        })
                    )

                    Button(
                        onClick = {
                            viewModel.askAiDoubt(subject.name, chapter.title, aiQuery)
                            focusManager.clearFocus()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = GlassTheme.GlowColor),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Ask")
                    }
                }

                // Response feedback window
                if (isDoubtLoading) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(140.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator(color = GlassTheme.CyberBlue)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Doubt Coach drafting solutions...", color = GlassTheme.SecondaryText, fontSize = 11.sp)
                        }
                    }
                } else if (doubtResponse.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Response regarding: '$doubtMessage'",
                            color = GlassTheme.SecondaryText,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(GlassTheme.GlassSurfaceDark)
                                .border(1.dp, GlassTheme.GlassBorderDark, RoundedCornerShape(12.dp))
                                .padding(16.dp)
                        ) {
                            Text(
                                text = doubtResponse,
                                color = GlassTheme.PrimaryText.copy(alpha = 0.95f),
                                fontSize = 13.sp,
                                lineHeight = 18.sp
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(40.dp))
            }
        }
    }
}
