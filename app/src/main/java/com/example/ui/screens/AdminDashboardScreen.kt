package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.LibraryAdd
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.EduViewModel
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminDashboardScreen(
    viewModel: EduViewModel
) {
    val categories by viewModel.categories.collectAsStateWithLifecycle()
    val quizzes by viewModel.quizzes.collectAsStateWithLifecycle()
    val progressList by viewModel.progressList.collectAsStateWithLifecycle()
    val adminMessage by viewModel.adminMessage.collectAsStateWithLifecycle()

    val scrollState = rememberScrollState()

    // Form 1 Textbook Upload states
    var selectedCategoryForTb by remember { mutableStateOf(categories.firstOrNull()?.id ?: "ts_ssc") }
    var selectedSubjectForTb by remember { mutableStateOf("ts_ssc_maths") }

    var adminMedium by remember { mutableStateOf("English") }
    var adminClass by remember { mutableStateOf("Class 10") }
    var adminSubjectName by remember { mutableStateOf("Maths") }

    var textbookTitle by remember { mutableStateOf("") }
    var textbookAuthor by remember { mutableStateOf("") }
    var chapterTitle by remember { mutableStateOf("") }
    var chapterDocContent by remember { mutableStateOf("") }

    // Form 2 Quiz Upload states
    var selectedCategoryForQz by remember { mutableStateOf(categories.firstOrNull()?.name ?: "TS SSC") }
    var selectedSubjectForQz by remember { mutableStateOf("Mathematics") }
    var quizTitle by remember { mutableStateOf("") }
    var quizDurationString by remember { mutableStateOf("5") }
    var questionText by remember { mutableStateOf("") }

    var opA by remember { mutableStateOf("") }
    var opB by remember { mutableStateOf("") }
    var opC by remember { mutableStateOf("") }
    var opD by remember { mutableStateOf("") }
    var correctIndex by remember { mutableStateOf(0) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("admin_dashboard_screen")
    ) {
        // App header bar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp, bottom = 8.dp, start = 16.dp, end = 16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.AdminPanelSettings, "Admin Console", tint = GlassTheme.CyberBlue, modifier = Modifier.size(24.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = "Educator Controls",
                        color = GlassTheme.PrimaryText,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                    Text(
                        text = "Upload, update, and manage local study repositories.",
                        color = GlassTheme.SecondaryText,
                        fontSize = 11.sp
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 16.dp)
                .verticalScroll(scrollState)
                .padding(bottom = 100.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Status/Success notification popovers
            if (adminMessage.isNotEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (adminMessage.contains("Success")) Color(0xFFD1FAE5) else Color(0xFFFEE2E2))
                        .border(1.dp, if (adminMessage.contains("Success")) Color(0xFF10B981) else Color(0xFFEF4444), RoundedCornerShape(12.dp))
                        .padding(12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (adminMessage.contains("Success")) Icons.Outlined.CheckCircle else Icons.Default.Error,
                            contentDescription = "Status",
                            tint = if (adminMessage.contains("Success")) Color(0xFF047857) else Color(0xFFB91C1C)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(adminMessage, color = if (adminMessage.contains("Success")) Color(0xFF047857) else Color(0xFFB91C1C), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            }

            // --- 1. Audit Dashboard Summary card ---
            GlassCard {
                Text("Repository Audit Overview", color = GlassTheme.PrimaryText, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        val totalBooks = categories.sumOf { cat -> cat.subjects.sumOf { sub -> sub.textbooks.size } }
                        Text(totalBooks.toString(), color = GlassTheme.CyberBlue, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        Text("Active Books", color = GlassTheme.SecondaryText, fontSize = 10.sp)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        val totalChs = categories.sumOf { cat -> cat.subjects.sumOf { sub -> sub.textbooks.sumOf { bk -> bk.chapters.size } } }
                        Text(totalChs.toString(), color = GlassTheme.SecondaryText, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        Text("Active Chapters", color = GlassTheme.SecondaryText, fontSize = 10.sp)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(quizzes.size.toString(), color = GlassTheme.AccentColor, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        Text("Active Exams", color = GlassTheme.SecondaryText, fontSize = 10.sp)
                    }
                }
            }

            // --- 2. Textbook/Chapter Publisher Form ---
            GlassCard(
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.LibraryAdd, "Add book", tint = GlassTheme.CyberBlue)
                    Spacer(modifier = Modifier.width(10.dp))
                    Text("Publish Academic Textbook & Chapter", color = GlassTheme.PrimaryText, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
                Spacer(modifier = Modifier.height(12.dp))

                // Select category drop list
                Text("Select Board Category", color = GlassTheme.SecondaryText, fontSize = 10.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.fillMaxWidth()) {
                    categories.forEach { cat ->
                        val active = selectedCategoryForTb == cat.id
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (active) GlassTheme.CyberBlue.copy(alpha = 0.15f) else GlassTheme.GlassSurfaceDark)
                                .border(1.dp, if (active) GlassTheme.CyberBlue else GlassTheme.GlassBorderDark, RoundedCornerShape(8.dp))
                                .clickable {
                                    selectedCategoryForTb = cat.id
                                    selectedSubjectForTb = cat.subjects.firstOrNull()?.id ?: ""
                                }
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(cat.name, color = if (active) GlassTheme.CyberBlue else GlassTheme.PrimaryText, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))

                // Select subject drop list
                if (selectedCategoryForTb == "ts_ssc") {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        // 1. Medium selection
                        Text("Select Medium", color = GlassTheme.SecondaryText, fontSize = 10.sp)
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.fillMaxWidth()) {
                            listOf("Hindi", "English", "Telugu").forEach { med ->
                                val active = adminMedium == med
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (active) GlassTheme.GlowColor.copy(alpha = 0.15f) else GlassTheme.GlassSurfaceDark)
                                        .border(1.dp, if (active) GlassTheme.GlowColor else GlassTheme.GlassBorderDark, RoundedCornerShape(8.dp))
                                        .clickable { adminMedium = med }
                                        .padding(vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(med, color = if (active) GlassTheme.GlowColor else GlassTheme.PrimaryText, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        // 2. Class Selection
                        Text("Select Class / Grade", color = GlassTheme.SecondaryText, fontSize = 10.sp)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.fillMaxWidth()) {
                            items((1..10).toList()) { num ->
                                val className = "Class $num"
                                val active = adminClass == className
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (active) GlassTheme.CyberBlue.copy(alpha = 0.15f) else GlassTheme.GlassSurfaceDark)
                                        .border(1.dp, if (active) GlassTheme.CyberBlue else GlassTheme.GlassBorderDark, RoundedCornerShape(8.dp))
                                        .clickable { adminClass = className }
                                        .padding(horizontal = 10.dp, vertical = 6.dp)
                                ) {
                                    Text(className, color = if (active) GlassTheme.CyberBlue else GlassTheme.PrimaryText, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        // 3. Subject selection
                        Text("Select Subject / Course Topic", color = GlassTheme.SecondaryText, fontSize = 10.sp)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.fillMaxWidth()) {
                            items(listOf("Hindi", "Telugu", "English", "Maths", "Science", "Social")) { subj ->
                                val active = adminSubjectName == subj
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (active) GlassTheme.AccentColor.copy(alpha = 0.15f) else GlassTheme.GlassSurfaceDark)
                                        .border(1.dp, if (active) GlassTheme.AccentColor else GlassTheme.GlassBorderDark, RoundedCornerShape(8.dp))
                                        .clickable { adminSubjectName = subj }
                                        .padding(horizontal = 10.dp, vertical = 6.dp)
                                ) {
                                    Text(subj, color = if (active) GlassTheme.AccentColor else GlassTheme.PrimaryText, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                } else {
                    Text("Select Topic Subject", color = GlassTheme.SecondaryText, fontSize = 10.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.fillMaxWidth()) {
                        val category = categories.find { it.id == selectedCategoryForTb }
                        category?.subjects?.forEach { sub ->
                            val active = selectedSubjectForTb == sub.id
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (active) GlassTheme.SecondaryText.copy(alpha = 0.15f) else GlassTheme.GlassSurfaceDark)
                                    .border(1.dp, if (active) GlassTheme.SecondaryText else GlassTheme.GlassBorderDark, RoundedCornerShape(8.dp))
                                    .clickable { selectedSubjectForTb = sub.id }
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                val cleanSubjectName = when (sub.name) {
                                    "Physical Science" -> "Science"
                                    "Mathematics" -> "Maths"
                                    else -> sub.name
                                }
                                Text(cleanSubjectName, color = if (active) GlassTheme.SecondaryText else GlassTheme.PrimaryText, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))

                // Input fields
                AdminInputField(value = textbookTitle, onValueChange = { textbookTitle = it }, label = "Syllabus Textbook Title")
                Spacer(modifier = Modifier.height(8.dp))
                AdminInputField(value = textbookAuthor, onValueChange = { textbookAuthor = it }, label = "Publisher / Educational Authority Author")
                Spacer(modifier = Modifier.height(8.dp))
                AdminInputField(value = chapterTitle, onValueChange = { chapterTitle = it }, label = "Chapter Title (E.g Sets & Unions)")
                Spacer(modifier = Modifier.height(8.dp))
                AdminInputField(
                    value = chapterDocContent,
                    onValueChange = { chapterDocContent = it },
                    label = "Syllabus Reading Chapter Content (Support Markups)",
                    singleLine = false,
                    modifier = Modifier.height(110.dp)
                )

                Spacer(modifier = Modifier.height(14.dp))
                Button(
                    onClick = {
                        val computedSubjectId = if (selectedCategoryForTb == "ts_ssc") {
                            when {
                                adminMedium == "English" && adminClass == "Class 10" && adminSubjectName == "Maths" -> "ts_ssc_maths"
                                adminMedium == "English" && adminClass == "Class 10" && adminSubjectName == "Science" -> "ts_ssc_science"
                                else -> "ts_ssc_${adminMedium.lowercase()}_${adminClass.replace(" ", "").lowercase()}_${adminSubjectName.lowercase()}"
                            }
                        } else {
                            if (selectedSubjectForTb.isBlank() && selectedCategoryForTb != "ts_ssc") {
                                categories.find { it.id == selectedCategoryForTb }?.subjects?.firstOrNull()?.id ?: ""
                            } else {
                                selectedSubjectForTb
                            }
                        }
                        
                        viewModel.adminAddTextbook(selectedCategoryForTb, computedSubjectId, textbookTitle, textbookAuthor, chapterTitle, chapterDocContent)
                        // Reset forms
                        textbookTitle = ""
                        chapterTitle = ""
                        chapterDocContent = ""
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = GlassTheme.GlowColor, contentColor = Color.White),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Publish Material Node", fontWeight = FontWeight.Bold)
                }
            }

            // --- 3. Interactive Quiz / Mock Publisher Form ---
            GlassCard(
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.Quiz, "Add quiz", tint = GlassTheme.SecondaryText)
                    Spacer(modifier = Modifier.width(10.dp))
                    Text("Publish Interactive Practice Quiz", color = GlassTheme.PrimaryText, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
                Spacer(modifier = Modifier.height(12.dp))

                AdminInputField(value = quizTitle, onValueChange = { quizTitle = it }, label = "Quiz Practice Exam Title")
                Spacer(modifier = Modifier.height(8.dp))
                AdminInputField(value = quizDurationString, onValueChange = { quizDurationString = it }, label = "Examination Duration (Minutes)")
                Spacer(modifier = Modifier.height(8.dp))
                AdminInputField(value = questionText, onValueChange = { questionText = it }, label = "Quiz Diagnostic Question Prompt")

                Spacer(modifier = Modifier.height(8.dp))
                Text("Answer Options Configuration", color = GlassTheme.PrimaryText, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                Spacer(modifier = Modifier.height(4.dp))
                AdminInputField(value = opA, onValueChange = { opA = it }, label = "Option A")
                Spacer(modifier = Modifier.height(4.dp))
                AdminInputField(value = opB, onValueChange = { opB = it }, label = "Option B")
                Spacer(modifier = Modifier.height(4.dp))
                AdminInputField(value = opC, onValueChange = { opC = it }, label = "Option C")
                Spacer(modifier = Modifier.height(4.dp))
                AdminInputField(value = opD, onValueChange = { opD = it }, label = "Option D")

                Spacer(modifier = Modifier.height(8.dp))
                Text("Select Verified Option Correct Index", color = GlassTheme.SecondaryText, fontSize = 10.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("A", "B", "C", "D").forEachIndexed { index, title ->
                        val active = correctIndex == index
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (active) GlassTheme.SecondaryText.copy(alpha = 0.15f) else GlassTheme.GlassSurfaceDark)
                                .border(1.dp, if (active) GlassTheme.SecondaryText else GlassTheme.GlassBorderDark, RoundedCornerShape(8.dp))
                                .clickable { correctIndex = index }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(title, color = if (active) GlassTheme.SecondaryText else GlassTheme.PrimaryText, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
                Button(
                    onClick = {
                        val options = listOf(opA.ifBlank { "Option A" }, opB.ifBlank { "Option B" }, opC.ifBlank { "Option C" }, opD.ifBlank { "Option D" })
                        viewModel.adminAddQuiz(quizTitle, "TS SSC", "Mathematics", quizDurationString.toIntOrNull() ?: 5, questionText, options, correctIndex)
                        // Reset form
                        quizTitle = ""
                        questionText = ""
                        opA = ""
                        opB = ""
                        opC = ""
                        opD = ""
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = GlassTheme.CyberBlue, contentColor = Color.White),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Publish Practice Exam", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun AdminInputField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    singleLine: Boolean = true,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, fontSize = 11.sp, color = GlassTheme.SecondaryText) },
        singleLine = singleLine,
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = GlassTheme.PrimaryText,
            unfocusedTextColor = GlassTheme.PrimaryText,
            focusedBorderColor = GlassTheme.CyberBlue,
            unfocusedBorderColor = GlassTheme.GlassBorderDark,
            focusedContainerColor = Color.White,
            unfocusedContainerColor = Color.White.copy(alpha = 0.8f)
        ),
        textStyle = TextStyle(fontSize = 12.sp),
        modifier = modifier.fillMaxWidth()
    )
}
