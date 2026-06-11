package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.*

// Dynamic palette constants for premium Bento Grid styling of EDU-FREE app
object GlassTheme {
    val BackgroundDark = Color(0xFFF3F4F9) // Light greyish-indigo canvas
    val GlassSurfaceDark = Color(0xEBFFFFFF) // Premium white semi-transparent card background
    val GlassBorderDark = Color(0xFFE2E8F0) // Clean slate border color
    val GlowColor = Color(0xFF6366F1) // Indigo 500
    val AccentColor = Color(0xFFF97316) // Orange 500
    val CyberBlue = Color(0xFF4F46E5) // Indigo 600
    val PrimaryText = Color(0xFF1E1B4B) // Indigo 950 (perfect readability)
    val SecondaryText = Color(0xFF475569) // Slate 600
    val TertiaryText = Color(0xFF94A3B8) // Slate 400
}

@Composable
fun VibrantGlassBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(GlassTheme.BackgroundDark)
    ) {
        // Subtle decorative Bento-style light glowing ambient shapes to add modern visual interest
        Box(
            modifier = Modifier
                .size(320.dp)
                .offset(x = (-80).dp, y = (-20).dp)
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            Color(0x1F6366F1), // Soft Indigo Glow
                            Color.Transparent
                        )
                    )
                )
        )
        Box(
            modifier = Modifier
                .size(360.dp)
                .align(Alignment.BottomEnd)
                .offset(x = 100.dp, y = 60.dp)
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            Color(0x1A8B5CF6), // Soft Purple / Pink Glow
                            Color.Transparent
                        )
                    )
                )
        )

        content()
    }
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 16.dp,
    borderWidth: Dp = 1.dp,
    borderColor: Color = GlassTheme.GlassBorderDark,
    backgroundColor: Color = GlassTheme.GlassSurfaceDark,
    content: @Composable ColumnScope.() -> Unit
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(cornerRadius))
            .background(backgroundColor)
            .border(borderWidth, borderColor, RoundedCornerShape(cornerRadius))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            content()
        }
    }
}

@Composable
fun GlassIconButton(
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    enabled: Boolean = true,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(48.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(if (enabled) Color.White.copy(alpha = 0.08f) else Color.White.copy(alpha = 0.02f))
            .border(
                1.dp,
                if (enabled) Color.White.copy(alpha = 0.15f) else Color.White.copy(alpha = 0.05f),
                RoundedCornerShape(12.dp)
            )
            .clickable(enabled = enabled, onClick = onClick)
    ) {
        content()
    }
}

@Composable
fun ExamCountdownTimer(
    modifier: Modifier = Modifier,
    examTitle: String,
    examDateString: String // format "yyyy-MM-dd"
) {
    var daysLeft by remember { mutableLongStateOf(0) }
    var hoursLeft by remember { mutableStateOf("00") }
    var minutesLeft by remember { mutableStateOf("00") }
    var secondsLeft by remember { mutableStateOf("00") }

    val formatter = remember { SimpleDateFormat("yyyy-MM-dd", Locale.US) }
    val examDate = remember {
        try {
            formatter.parse(examDateString)
        } catch (e: Exception) {
            Date(System.currentTimeMillis() + 8640000000L) // 100 days default
        } ?: Date()
    }

    LaunchedEffect(key1 = examDateString) {
        while (true) {
            val diff = examDate.time - System.currentTimeMillis()
            if (diff > 0) {
                daysLeft = diff / (1000 * 60 * 60 * 24)
                val hours = (diff / (1000 * 60 * 60)) % 24
                val mins = (diff / (1000 * 60)) % 60
                val secs = (diff / 1000) % 60

                hoursLeft = String.format("%02d", hours)
                minutesLeft = String.format("%02d", mins)
                secondsLeft = String.format("%02d", secs)
            } else {
                daysLeft = 0
                hoursLeft = "00"
                minutesLeft = "00"
                secondsLeft = "00"
            }
            delay(1000)
        }
    }

    // Styled as a gorgeous Bento Hero gradient-to-br card (deep indigo to vibrant purple)
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(24.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        Color(0xFF6366F1), // Indigo 500
                        Color(0xFF8B5CF6)  // Purple 600
                    )
                )
            )
            .border(1.dp, Color.White.copy(alpha = 0.2f), RoundedCornerShape(24.dp))
            .padding(16.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier
                        .padding(bottom = 6.dp)
                        .clip(RoundedCornerShape(100.dp))
                        .background(Color.White.copy(alpha = 0.2f))
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "🔥 STUDY GOAL ACTIVE",
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 9.sp
                    )
                }
                Text(
                    text = examTitle,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
                Text(
                    text = "Gain Knowledge, Score Better.",
                    color = Color.White.copy(alpha = 0.85f),
                    fontSize = 11.sp,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                CountdownUnit(value = daysLeft.toString(), label = "Days")
                CountdownUnit(value = hoursLeft, label = "Hrs")
                CountdownUnit(value = minutesLeft, label = "Mins")
            }
        }
    }
}

@Composable
private fun CountdownUnit(value: String, label: String) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .width(50.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(Color.White.copy(alpha = 0.15f))
            .padding(vertical = 4.dp, horizontal = 2.dp)
    ) {
        Text(
            text = value,
            color = Color(0xFFFACC15), // Golden yellow for highest contrast on dark background
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp,
            textAlign = TextAlign.Center
        )
        Text(
            text = label,
            color = Color.White.copy(alpha = 0.8f),
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
    }
}
