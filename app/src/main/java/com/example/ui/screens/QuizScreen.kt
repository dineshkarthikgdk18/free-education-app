package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.models.Quiz
import com.example.data.models.QuizQuestion
import com.example.data.models.QuizResult
import com.example.ui.EduViewModel
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassTheme
import kotlinx.coroutines.delay

@Composable
fun QuizScreen(
    viewModel: EduViewModel
) {
    val quizList by viewModel.quizzes.collectAsStateWithLifecycle()
    val resultsList by viewModel.quizResults.collectAsStateWithLifecycle()

    var activeQuiz by remember { mutableStateOf<Quiz?>(null) }
    var currentQuestionIndex by remember { mutableStateOf(0) }
    var selectedOptionIndex by remember { mutableStateOf<Int?>(null) }
    val userAnswers = remember { mutableStateListOf<Int>() }

    var timerSecondsRemaining by remember { mutableStateOf(0) }
    var scoreValue by remember { mutableStateOf(0) }
    var showResultsScreen by remember { mutableStateOf(false) }
    var isQuizRunning by remember { mutableStateOf(false) }
    var timeSpentValueSeconds by remember { mutableStateOf(0) }

    // Timer trigger effect
    LaunchedEffect(isQuizRunning, timerSecondsRemaining) {
        if (isQuizRunning && timerSecondsRemaining > 0) {
            delay(1000)
            timerSecondsRemaining--
            timeSpentValueSeconds++
        } else if (isQuizRunning && timerSecondsRemaining == 0) {
            // Auto submit when time runs out
            isQuizRunning = false
            activeQuiz?.let { quiz ->
                // pad remaining answers with -1 (unanswered)
                while (userAnswers.size < quiz.questions.size) {
                    userAnswers.add(-1)
                }
                var finalScore = 0
                quiz.questions.forEachIndexed { idx, q ->
                    if (idx < userAnswers.size && userAnswers[idx] == q.correctAnswerIndex) {
                        finalScore++
                    }
                }
                scoreValue = finalScore
                viewModel.submitQuizScore(quiz, finalScore, timeSpentValueSeconds)
                showResultsScreen = true
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("quiz_hub_screen")
    ) {
        // App header bar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp, bottom = 8.dp, start = 16.dp, end = 16.dp)
        ) {
            Text(
                text = "Quizzes & Mock Tests",
                color = GlassTheme.PrimaryText,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            )
        }

        if (showResultsScreen && activeQuiz != null) {
            // --- 1. Results and Performance Analytics screen ---
            val quiz = activeQuiz!!
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                GlassCard(
                    borderColor = GlassTheme.CyberBlue.copy(alpha = 0.5f),
                    backgroundColor = GlassTheme.GlassSurfaceDark.copy(alpha = 0.6f)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(
                            modifier = Modifier
                                .size(72.dp)
                                .clip(CircleShape)
                                .background(GlassTheme.AccentColor.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Celebration, "Complete", tint = GlassTheme.AccentColor, modifier = Modifier.size(36.dp))
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text("Exam Session Completed!", color = GlassTheme.PrimaryText, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Text(quiz.title, color = GlassTheme.SecondaryText, fontSize = 11.sp)
                        Spacer(modifier = Modifier.height(16.dp))

                        Row(
                            horizontalArrangement = Arrangement.SpaceAround,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "$scoreValue / ${quiz.questions.size}",
                                    color = GlassTheme.CyberBlue,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 20.sp
                                )
                                Text("Your Score", color = GlassTheme.SecondaryText, fontSize = 11.sp)
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                val speed = String.format("%02d:%02d", timeSpentValueSeconds / 60, timeSpentValueSeconds % 60)
                                Text(
                                    text = speed,
                                    color = GlassTheme.PrimaryText,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 20.sp
                                )
                                Text("Time Taken", color = GlassTheme.SecondaryText, fontSize = 11.sp)
                            }
                        }
                    }
                }

                // Detailed stepwise report review
                Text("Scientific Solutions Review", color = GlassTheme.PrimaryText, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                quiz.questions.forEachIndexed { idx, q ->
                    val userAns = if (idx < userAnswers.size) userAnswers[idx] else -1
                    val isCorrect = userAns == q.correctAnswerIndex

                    GlassCard(
                        borderColor = if (isCorrect) GlassTheme.AccentColor.copy(alpha = 0.3f) else Color(0xFFEF4444).copy(alpha = 0.3f),
                        backgroundColor = Color.White.copy(alpha = 0.02f)
                    ) {
                        Row(verticalAlignment = Alignment.Top) {
                            Icon(
                                imageVector = if (isCorrect) Icons.Default.CheckCircle else Icons.Default.Cancel,
                                contentDescription = if (isCorrect) "Correct" else "Incorrect",
                                tint = if (isCorrect) GlassTheme.AccentColor else Color(0xFFEF4444),
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text("Question ${idx + 1}: ${q.questionText}", color = GlassTheme.PrimaryText, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Your Answer: " + (if (userAns >= 0) q.options[userAns] else "Skipped/Timed Out"),
                                    color = if (isCorrect) GlassTheme.AccentColor else Color(0xFFEF4444),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                if (!isCorrect) {
                                    Text(
                                        text = "Correction: " + q.options[q.correctAnswerIndex],
                                        color = GlassTheme.AccentColor,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "Explanation: " + q.explanation,
                                    color = GlassTheme.SecondaryText,
                                    fontSize = 11.sp,
                                    lineHeight = 15.sp
                                )
                            }
                        }
                    }
                }

                Button(
                    onClick = {
                        activeQuiz = null
                        showResultsScreen = false
                    },
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = GlassTheme.GlowColor)
                ) {
                    Text("Return to Hub", color = Color.White, fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.height(100.dp))
            }
        } else if (activeQuiz != null && isQuizRunning) {
            // --- 2. Live Quiz Execution Interface ---
            val quiz = activeQuiz!!
            val question = quiz.questions[currentQuestionIndex]

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Header progress and clock
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Question ${currentQuestionIndex + 1} of ${quiz.questions.size}",
                        color = GlassTheme.CyberBlue,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )

                    // Ticker countdown timer (Clean Glassmorphic dark bento clock widget)
                    val formattedTime = String.format("%02d:%02d", timerSecondsRemaining / 60, timerSecondsRemaining % 60)
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(GlassTheme.GlassSurfaceDark)
                            .border(1.dp, GlassTheme.GlassBorderDark, RoundedCornerShape(8.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Timer, "Timer", tint = GlassTheme.PrimaryText, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = formattedTime,
                            color = GlassTheme.PrimaryText,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }
                }

                // Question card
                GlassCard(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = question.questionText,
                        color = GlassTheme.PrimaryText,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        lineHeight = 22.sp
                    )
                }

                // Option chips
                question.options.forEachIndexed { opIdx, option ->
                    val isSelected = selectedOptionIndex == opIdx
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (isSelected) GlassTheme.GlowColor.copy(alpha = 0.12f) else GlassTheme.GlassSurfaceDark)
                            .border(
                                1.5.dp,
                                if (isSelected) GlassTheme.GlowColor else GlassTheme.GlassBorderDark,
                                RoundedCornerShape(14.dp)
                            )
                            .clickable { selectedOptionIndex = opIdx }
                            .padding(16.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .clip(CircleShape)
                                    .background(if (isSelected) GlassTheme.GlowColor else GlassTheme.GlassBorderDark),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = ('A'.code + opIdx).toChar().toString(),
                                    color = if (isSelected) Color.White else GlassTheme.PrimaryText,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = option,
                                color = GlassTheme.PrimaryText,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.weight(1f))

                // Bottom actions
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
                        onClick = {
                            if (currentQuestionIndex > 0) {
                                currentQuestionIndex--
                                // Load previous answer if available
                                selectedOptionIndex = if (currentQuestionIndex < userAnswers.size) userAnswers[currentQuestionIndex] else null
                            }
                        },
                        enabled = currentQuestionIndex > 0,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = GlassTheme.GlassSurfaceDark,
                            contentColor = GlassTheme.PrimaryText,
                            disabledContainerColor = GlassTheme.GlassSurfaceDark.copy(alpha = 0.5f),
                            disabledContentColor = GlassTheme.SecondaryText.copy(alpha = 0.5f)
                        ),
                        border = androidx.compose.foundation.BorderStroke(1.dp, GlassTheme.GlassBorderDark),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Prev")
                    }

                    Button(
                        onClick = {
                            val pick = selectedOptionIndex ?: -1
                            if (currentQuestionIndex < userAnswers.size) {
                                userAnswers[currentQuestionIndex] = pick
                            } else {
                                userAnswers.add(pick)
                            }

                            if (currentQuestionIndex == quiz.questions.size - 1) {
                                // Final Answer Submission
                                isQuizRunning = false
                                var finalScore = 0
                                quiz.questions.forEachIndexed { idx, q ->
                                    if (idx < userAnswers.size && userAnswers[idx] == q.correctAnswerIndex) {
                                        finalScore++
                                    }
                                }
                                scoreValue = finalScore
                                viewModel.submitQuizScore(quiz, finalScore, timeSpentValueSeconds)
                                showResultsScreen = true
                            } else {
                                currentQuestionIndex++
                                selectedOptionIndex = if (currentQuestionIndex < userAnswers.size) userAnswers[currentQuestionIndex] else null
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = GlassTheme.CyberBlue, contentColor = Color.White),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        val text = if (currentQuestionIndex == quiz.questions.size - 1) "Finish Exam" else "Next"
                        Text(text, fontWeight = FontWeight.Bold)
                    }
                }
                Spacer(modifier = Modifier.height(100.dp))
            }
        } else {
            // --- 3. Normal Quizzes Hub Listing ---
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                contentPadding = PaddingValues(bottom = 100.dp)
            ) {
                // Historical Performance bar Chart (Custom Canvas!)
                item {
                    Text("Historical Performance Analytics", color = GlassTheme.PrimaryText, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Spacer(modifier = Modifier.height(6.dp))
                    GlassCard(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Last 5 Tests Scores Progression", color = GlassTheme.SecondaryText, fontSize = 11.sp)
                                val avg = if (resultsList.isNotEmpty()) String.format("%.1f%%", resultsList.map { (it.score.toFloat() / it.totalQuestions) * 100 }.average()) else "0.0%"
                                Text("Avg Accuracy: $avg", color = GlassTheme.AccentColor, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                            Spacer(modifier = Modifier.height(12.dp))

                            // Custom draw bar graph using canvas API
                            Canvas(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(100.dp)
                            ) {
                                // Draw horizontal target lines
                                val hLineY1 = size.height * 0.25f
                                val hLineY2 = size.height * 0.5f
                                val hLineY3 = size.height * 0.75f
                                drawLine(GlassTheme.GlassBorderDark, Offset(0f, hLineY1), Offset(size.width, hLineY1))
                                drawLine(GlassTheme.GlassBorderDark, Offset(0f, hLineY2), Offset(size.width, hLineY2))
                                drawLine(GlassTheme.GlassBorderDark, Offset(0f, hLineY3), Offset(size.width, hLineY3))

                                val maxBars = 5
                                val spacing = 35.dp.toPx()
                                val barWidth = 24.dp.toPx()
                                val recentResults = resultsList.take(maxBars).reversed()

                                if (recentResults.isEmpty()) {
                                    // Empty state line
                                    drawLine(GlassTheme.GlassBorderDark, Offset(0f, size.height), Offset(size.width, size.height))
                                } else {
                                    recentResults.forEachIndexed { idx, res ->
                                        val percent = res.score.toFloat() / res.totalQuestions
                                        val barHeight = size.height * percent
                                        val x = idx * (barWidth + spacing) + 30.dp.toPx()
                                        val y = size.height - barHeight

                                        // Draw rounded card bars
                                        drawRoundRect(
                                            brush = Brush.verticalGradient(
                                                colors = listOf(
                                                    GlassTheme.CyberBlue,
                                                    GlassTheme.GlowColor
                                                )
                                            ),
                                            topLeft = Offset(x, y),
                                            size = Size(barWidth, barHeight.coerceAtLeast(10f)),
                                            cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Quiz list entries
                item {
                    Text("Interactive Quizzes Offered", color = GlassTheme.PrimaryText, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                }

                items(quizList) { quiz ->
                    GlassCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("quiz_card_${quiz.id}")
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(
                                                if (quiz.type == "mock") Color(0xFFF59E0B).copy(alpha = 0.15f) else GlassTheme.CyberBlue.copy(
                                                    alpha = 0.15f
                                                )
                                            )
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = if (quiz.type == "mock") "EAMCET Mock" else "Quiz",
                                            color = if (quiz.type == "mock") Color(0xFFD97706) else GlassTheme.CyberBlue,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 9.sp
                                        )
                                    }
                                    Text(
                                        text = "${quiz.durationMinutes} Mins",
                                        color = GlassTheme.SecondaryText,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = quiz.title,
                                    color = GlassTheme.PrimaryText,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                                Text(
                                    text = "${quiz.examCategory} • ${quiz.subject} (${quiz.questions.size} Questions)",
                                    color = GlassTheme.SecondaryText,
                                    fontSize = 11.sp
                                )
                            }
                            Spacer(modifier = Modifier.width(16.dp))
                            Button(
                                onClick = {
                                    activeQuiz = quiz
                                    currentQuestionIndex = 0
                                    selectedOptionIndex = null
                                    userAnswers.clear()
                                    timerSecondsRemaining = quiz.durationMinutes * 60
                                    timeSpentValueSeconds = 0
                                    isQuizRunning = true
                                    showResultsScreen = false
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = GlassTheme.GlowColor),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text("Start", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}
