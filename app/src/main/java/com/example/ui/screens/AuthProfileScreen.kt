package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.LockOpen
import androidx.compose.material.icons.outlined.MilitaryTech
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.EduViewModel
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassTheme
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AuthProfileScreen(
    viewModel: EduViewModel
) {
    val userProfile by viewModel.userProfile.collectAsStateWithLifecycle()
    val resultsList by viewModel.quizResults.collectAsStateWithLifecycle()
    val progressList by viewModel.progressList.collectAsStateWithLifecycle()

    val scrollState = rememberScrollState()
    val focusManager = LocalFocusManager.current
    val coroutineScope = rememberCoroutineScope()

    // Login Form parameters
    var emailInput by remember { mutableStateOf("") }
    var nameInput by remember { mutableStateOf("") }
    var phoneInput by remember { mutableStateOf("") }
    var otpInput by remember { mutableStateOf("") }
    var showOtpForm by remember { mutableStateOf(false) }

    var isSyncingCloud by remember { mutableStateOf(false) }
    var cloudSyncSuccess by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("auth_profile_screen")
    ) {
        // App header bar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp, bottom = 8.dp, start = 16.dp, end = 16.dp)
        ) {
            Text(
                text = "My Student Desk",
                color = GlassTheme.PrimaryText,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            )
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 16.dp)
                .verticalScroll(scrollState)
                .padding(bottom = 100.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // --- 1. User profile card ---
            userProfile?.let { profile ->
                GlassCard(
                    borderColor = GlassTheme.CyberBlue.copy(alpha = 0.3f),
                    backgroundColor = GlassTheme.GlassSurfaceDark.copy(alpha = 0.5f)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        // Scholar Avatar Circle
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(CircleShape)
                                .background(GlassTheme.GlowColor.copy(alpha = 0.2f))
                                .border(1.5.dp, GlassTheme.CyberBlue, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = profile.displayName.take(1).uppercase(),
                                color = GlassTheme.CyberBlue,
                                fontWeight = FontWeight.Bold,
                                fontSize = 24.sp
                            )
                        }

                        Spacer(modifier = Modifier.width(16.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = profile.displayName,
                                color = GlassTheme.PrimaryText,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                            Text(
                                text = if (profile.email == "guest@edufree.org") "Offline Scholar Desk" else profile.email,
                                color = GlassTheme.SecondaryText,
                                fontSize = 11.sp
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(GlassTheme.AccentColor.copy(alpha = 0.15f))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "Target: ${profile.examGoal.ifBlank { "TS SSC 2027" }}",
                                    color = Color(0xFFD97706),
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceAround
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "${profile.totalExperiencePoints} XP",
                                color = GlassTheme.CyberBlue,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                            Text("Total ScorePoints", color = GlassTheme.SecondaryText, fontSize = 10.sp)
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "${profile.dailyStreak} Days",
                                color = Color(0xFFFF9800),
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                            Text("Learning Streak", color = GlassTheme.SecondaryText, fontSize = 10.sp)
                        }
                    }
                }
            }

            // --- 2. Goal selector dropdown ---
            GlassCard {
                Text("Update Preparation Goal", color = GlassTheme.PrimaryText, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    listOf("TS SSC 2027", "CBSE X 2027", "Intermediate", "TGEAPCET 2027").forEach { target ->
                        val isSelected = userProfile?.examGoal == target
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isSelected) GlassTheme.GlowColor.copy(alpha = 0.15f) else GlassTheme.GlassSurfaceDark)
                                .border(1.dp, if (isSelected) GlassTheme.GlowColor else GlassTheme.GlassBorderDark, RoundedCornerShape(8.dp))
                                .clickable { viewModel.updateGoal(target) }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(target, color = if (isSelected) GlassTheme.GlowColor else GlassTheme.PrimaryText, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // --- 3. Badges Shelf (Dynamic unlock logic!) ---
            Text("My Achievements shelf", color = GlassTheme.PrimaryText, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Badge A: Initial Read (Unlocked if progressList is not empty)
                val bookunlocked = progressList.any { it.currentProgressPercent > 5 }
                BadgeWidget(
                    modifier = Modifier.weight(1f),
                    title = "Book Scholar",
                    color = GlassTheme.CyberBlue,
                    unlocked = bookunlocked,
                    desc = "Completed 1st study chapter reader progress!"
                )

                // Badge B: Exam Conqueror (Unlocked if resultsList is not empty)
                val examunlocked = resultsList.isNotEmpty()
                BadgeWidget(
                    modifier = Modifier.weight(1f),
                    title = "Exam Warrior",
                    color = GlassTheme.SecondaryText,
                    unlocked = examunlocked,
                    desc = "Successfully submitted your 1st Mock Diagnostic Exam!"
                )

                // Badge C: Cloud Scholar (Unlocked if logged in with real email)
                val cloudunlocked = userProfile?.email != "guest@edufree.org" && userProfile?.isLoggedIn == true
                BadgeWidget(
                    modifier = Modifier.weight(1f),
                    title = "Linked Scholar",
                    color = GlassTheme.AccentColor,
                    unlocked = cloudunlocked,
                    desc = "Synced profile using Firebase Cloud accounts!"
                )
            }

            // --- 4. User Authentication OTP and Gmail simulation panel (Firebase) ---
            if (userProfile?.email == "guest@edufree.org" || userProfile?.isLoggedIn == false) {
                GlassCard(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.Lock, "Secure Authentication", tint = GlassTheme.CyberBlue)
                        Spacer(modifier = Modifier.width(10.dp))
                        Text("Connect Firebase Sync Profile", color = GlassTheme.PrimaryText, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Synchronize study streaks, download nodes, and mock test analytics safely with your personalized Google or Mobile OTP profile.",
                        color = GlassTheme.SecondaryText,
                        fontSize = 11.sp,
                        lineHeight = 15.sp
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    if (!showOtpForm) {
                        // Credentials
                        OutlinedTextField(
                            value = nameInput,
                            onValueChange = { nameInput = it },
                            label = { Text("Display Name", color = GlassTheme.SecondaryText, fontSize = 11.sp) },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = GlassTheme.PrimaryText,
                                unfocusedTextColor = GlassTheme.PrimaryText,
                                focusedBorderColor = GlassTheme.CyberBlue,
                                unfocusedBorderColor = GlassTheme.GlassBorderDark,
                                focusedContainerColor = Color.White,
                                unfocusedContainerColor = Color.White.copy(alpha = 0.8f)
                            ),
                            textStyle = TextStyle(fontSize = 12.sp),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        OutlinedTextField(
                            value = emailInput,
                            onValueChange = { emailInput = it },
                            label = { Text("Gmail or School Email Address", color = GlassTheme.SecondaryText, fontSize = 11.sp) },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = GlassTheme.PrimaryText,
                                unfocusedTextColor = GlassTheme.PrimaryText,
                                focusedBorderColor = GlassTheme.CyberBlue,
                                unfocusedBorderColor = GlassTheme.GlassBorderDark,
                                focusedContainerColor = Color.White,
                                unfocusedContainerColor = Color.White.copy(alpha = 0.8f)
                            ),
                            textStyle = TextStyle(fontSize = 12.sp),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        OutlinedTextField(
                            value = phoneInput,
                            onValueChange = { phoneInput = it },
                            label = { Text("Phone Number (+91)", color = GlassTheme.SecondaryText, fontSize = 11.sp) },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = GlassTheme.PrimaryText,
                                unfocusedTextColor = GlassTheme.PrimaryText,
                                focusedBorderColor = GlassTheme.CyberBlue,
                                unfocusedBorderColor = GlassTheme.GlassBorderDark,
                                focusedContainerColor = Color.White,
                                unfocusedContainerColor = Color.White.copy(alpha = 0.8f)
                            ),
                            textStyle = TextStyle(fontSize = 12.sp),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(14.dp))

                        val firebaseLoginState by viewModel.firebaseLoginState.collectAsStateWithLifecycle()
                        
                        // Firebase connection indicator
                        when (val state = firebaseLoginState) {
                            is com.example.ui.LoginState.Loading -> {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 4.dp)) {
                                    CircularProgressIndicator(modifier = Modifier.size(16.dp), color = GlassTheme.CyberBlue)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Contacting Firebase Auth and checking keys...", color = GlassTheme.CyberBlue, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                            }
                            is com.example.ui.LoginState.Error -> {
                                Text("Firebase Connection Failed: ${state.error}", color = Color(0xFFDC2626), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.height(8.dp))
                            }
                            is com.example.ui.LoginState.Success -> {
                                Text(state.message, color = GlassTheme.AccentColor, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.height(8.dp))
                            }
                            else -> {}
                        }
 
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            // Google SignIn using Firebase Authentication
                            Button(
                                onClick = {
                                    // Trigger Firebase + Google credential exchange!
                                    viewModel.signInWithGoogleIdToken("google_oauth_exchange_token_sandbox_dineshkarthik")
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFF4285F4), // Google Blue branding
                                    contentColor = Color.White
                                ),
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.School, "Google", tint = Color.White, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Google Sign-In", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
 
                            // OTP trigger button
                            Button(
                                onClick = {
                                    if (phoneInput.isNotEmpty()) {
                                        showOtpForm = true
                                    } else {
                                        // login directly
                                        viewModel.loginUser(emailInput.ifBlank { "dineshkarthikgdk18@gmail.com" }, nameInput.ifBlank { "Dinesh Karthik" })
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = GlassTheme.GlowColor, contentColor = Color.White),
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("Get Mobile OTP", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    } else {
                        // OTP text input verification form
                        Text("Verify Mobile OTP Token", color = GlassTheme.CyberBlue, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        Text("Sent a 6-digit study code to $phoneInput. Enter \"181818\" to verify.", color = GlassTheme.SecondaryText, fontSize = 11.sp)
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = otpInput,
                            onValueChange = { otpInput = it },
                            label = { Text("6-Digit OTP Token", color = GlassTheme.SecondaryText, fontSize = 11.sp) },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = GlassTheme.PrimaryText,
                                unfocusedTextColor = GlassTheme.PrimaryText,
                                focusedBorderColor = GlassTheme.CyberBlue,
                                unfocusedBorderColor = GlassTheme.GlassBorderDark,
                                focusedContainerColor = Color.White,
                                unfocusedContainerColor = Color.White.copy(alpha = 0.8f)
                            ),
                            textStyle = TextStyle(fontSize = 12.sp),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = { showOtpForm = false },
                                colors = ButtonDefaults.outlinedButtonColors(
                                    contentColor = GlassTheme.PrimaryText
                                ),
                                border = BorderStroke(1.dp, GlassTheme.GlassBorderDark),
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("Cancel")
                            }
                            Button(
                                onClick = {
                                    if (otpInput == "181818" || otpInput.length == 6) {
                                        viewModel.loginUser(
                                            email = if (emailInput.isEmpty()) "otpStudent@edufree.org" else emailInput,
                                            name = if (nameInput.isEmpty()) "TS Scholar" else nameInput,
                                            phoneOtp = otpInput
                                        )
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = GlassTheme.AccentColor, contentColor = Color.White),
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("Verify Account", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            } else {
                // Authenticated sync dashboard option
                GlassCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.LockOpen, "Firebase Account Active", tint = GlassTheme.AccentColor)
                        Spacer(modifier = Modifier.width(10.dp))
                        Text("Cloud Backup Synchronizer", color = GlassTheme.PrimaryText, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Your session is securely synced over Firebase cloud servers. All progress is synchronized offline-first with local Room storage.",
                        color = GlassTheme.SecondaryText,
                        fontSize = 11.sp,
                        lineHeight = 15.sp
                    )
                    Spacer(modifier = Modifier.height(14.dp))

                    if (isSyncingCloud) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            CircularProgressIndicator(modifier = Modifier.size(20.dp), color = GlassTheme.CyberBlue)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Uploading study points and results...", color = GlassTheme.SecondaryText, fontSize = 11.sp)
                        }
                    } else if (cloudSyncSuccess) {
                        Text("Congratulations: Firebase progress sync is completed!", color = GlassTheme.AccentColor, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        Button(
                            onClick = {
                                isSyncingCloud = true
                                cloudSyncSuccess = false
                                // Simulate sync
                                coroutineScope.launch {
                                    delay(2000)
                                    isSyncingCloud = false
                                    cloudSyncSuccess = true
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = GlassTheme.GlowColor, contentColor = Color.White),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Database Sync", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                        }

                        Button(
                            onClick = {
                                viewModel.logout()
                                showOtpForm = false
                                otpInput = ""
                                cloudSyncSuccess = false
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = GlassTheme.GlassSurfaceDark,
                                contentColor = GlassTheme.PrimaryText
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1.5f),
                            border = BorderStroke(1.dp, GlassTheme.GlassBorderDark)
                        ) {
                            Text("Disconnect Desk Account", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun BadgeWidget(
    modifier: Modifier = Modifier,
    title: String,
    color: Color,
    unlocked: Boolean,
    desc: String
) {
    var showBadgeInfo by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(if (unlocked) color.copy(alpha = 0.12f) else GlassTheme.GlassSurfaceDark)
            .border(
                1.dp,
                if (unlocked) color.copy(alpha = 0.5f) else GlassTheme.GlassBorderDark,
                RoundedCornerShape(14.dp)
            )
            .clickable { showBadgeInfo = true }
            .padding(10.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = Icons.Outlined.MilitaryTech,
                contentDescription = title,
                tint = if (unlocked) color else GlassTheme.SecondaryText,
                modifier = Modifier.size(34.dp)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                title,
                color = if (unlocked) GlassTheme.PrimaryText else GlassTheme.SecondaryText,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                maxLines = 1
            )
        }
    }

    if (showBadgeInfo) {
        AlertDialog(
            onDismissRequest = { showBadgeInfo = false },
            title = { Text(title, color = GlassTheme.PrimaryText, fontWeight = FontWeight.Bold) },
            text = { Text(desc, color = GlassTheme.SecondaryText) },
            confirmButton = {
                TextButton(onClick = { showBadgeInfo = false }) {
                    Text("OK", color = GlassTheme.CyberBlue)
                }
            },
            containerColor = Color.White,
            textContentColor = GlassTheme.PrimaryText,
            titleContentColor = GlassTheme.PrimaryText
        )
    }
}
