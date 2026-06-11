package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.models.*
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassTheme
import com.example.ui.components.VibrantGlassBackground
import com.example.ui.screens.*

sealed interface ActiveDestination {
    object Home : ActiveDestination
    object Library : ActiveDestination
    object QuizHub : ActiveDestination
    object Admin : ActiveDestination
    object Profile : ActiveDestination
    data class Reader(val category: ExamCategory, val subject: Subject, val textbook: Textbook, val chapter: Chapter) : ActiveDestination
}

@Composable
fun EDUFreeApp(
    viewModel: EduViewModel = viewModel()
) {
    val userProfile by viewModel.userProfile.collectAsStateWithLifecycle()
    val isLoggedIn = userProfile?.isLoggedIn ?: false

    var currentScreen by remember { mutableStateOf<ActiveDestination>(ActiveDestination.Home) }

    // Floating navigation filter for Library initial focus category
    var librarySelectedCategory by remember { mutableStateOf<ExamCategory?>(null) }

    // Intercept native Android physical back buttons
    BackHandler(enabled = currentScreen != ActiveDestination.Home) {
        currentScreen = when (currentScreen) {
            is ActiveDestination.Reader -> ActiveDestination.Library
            else -> ActiveDestination.Home
        }
    }

    VibrantGlassBackground {
        if (!isLoggedIn) {
            FullscreenLoginScreen(viewModel = viewModel)
        } else {
            Scaffold(
                containerColor = Color.Transparent,
            modifier = Modifier.fillMaxSize(),
            bottomBar = {
                // Hide BOTTOM Nave rails when student is actively reading textbooks
                if (currentScreen !is ActiveDestination.Reader) {
                    CustomGlassBottomNavigation(
                        currentSelection = currentScreen,
                        onNavigate = { route ->
                            currentScreen = route
                        }
                    )
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = if (currentScreen is ActiveDestination.Reader) 0.dp else innerPadding.calculateBottomPadding())
            ) {
                // Handle dynamic screen destinations
                when (val destination = currentScreen) {
                    ActiveDestination.Home -> HomeScreen(
                        viewModel = viewModel,
                        onCategorySelected = { category ->
                            librarySelectedCategory = category
                            currentScreen = ActiveDestination.Library
                        },
                        onSubjectSelected = { category, subject ->
                            librarySelectedCategory = category
                            currentScreen = ActiveDestination.Library
                        },
                        onReaderOpen = { cat, sub, tb, ch ->
                            currentScreen = ActiveDestination.Reader(cat, sub, tb, ch)
                        },
                        onPyqOpen = { cat, sub, pyq ->
                            // PYQs map solutions into text-reader directly if selected
                            val proxyTb = Textbook("pyq", pyq.examName, "Board", 1, emptyList())
                            val proxyCh = Chapter(
                                id = pyq.id,
                                number = pyq.year,
                                title = pyq.examName,
                                docContent = pyq.fullDocContent,
                                solutions = pyq.solutions
                            )
                            currentScreen = ActiveDestination.Reader(cat, sub, proxyTb, proxyCh)
                        },
                        onNavigateToQuizzes = {
                            currentScreen = ActiveDestination.QuizHub
                        }
                    )

                    ActiveDestination.Library -> LibraryScreen(
                        viewModel = viewModel,
                        initialCategory = librarySelectedCategory,
                        onReaderOpen = { cat, sub, tb, ch ->
                            currentScreen = ActiveDestination.Reader(cat, sub, tb, ch)
                        },
                        onPyqOpen = { cat, sub, pyq ->
                            val proxyTb = Textbook("pyq", pyq.examName, "Board", 1, emptyList())
                            val proxyCh = Chapter(
                                id = pyq.id,
                                number = pyq.year,
                                title = pyq.examName,
                                docContent = pyq.fullDocContent,
                                solutions = pyq.solutions
                            )
                            currentScreen = ActiveDestination.Reader(cat, sub, proxyTb, proxyCh)
                        }
                    )

                    ActiveDestination.QuizHub -> QuizScreen(
                        viewModel = viewModel
                    )

                    ActiveDestination.Admin -> AdminDashboardScreen(
                        viewModel = viewModel
                    )

                    ActiveDestination.Profile -> AuthProfileScreen(
                        viewModel = viewModel
                    )

                    is ActiveDestination.Reader -> AnimatedVisibility(
                        visible = true,
                        enter = fadeIn() + expandVertically(),
                        exit = fadeOut() + shrinkVertically()
                    ) {
                        DocumentReaderScreen(
                            viewModel = viewModel,
                            category = destination.category,
                            subject = destination.subject,
                            textbook = destination.textbook,
                            chapter = destination.chapter,
                            onBack = {
                                currentScreen = ActiveDestination.Library
                            }
                        )
                    }
                }
            }
        }
      }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FullscreenLoginScreen(
    viewModel: EduViewModel
) {
    val scrollState = rememberScrollState()
    
    // Login Form parameters
    var emailInput by remember { mutableStateOf("") }
    var nameInput by remember { mutableStateOf("") }
    var phoneInput by remember { mutableStateOf("") }
    var otpInput by remember { mutableStateOf("") }
    var showOtpForm by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    
    // Auto-prompt Google login on opening the app
    var showGooglePrompt by remember { mutableStateOf(true) }

    Box(
        modifier = Modifier
            .fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        // Base login content
        Column(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .verticalScroll(scrollState)
                .padding(vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Elegant Welcome Header
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .clip(CircleShape)
                    .background(GlassTheme.GlowColor.copy(alpha = 0.25f))
                    .border(2.dp, GlassTheme.CyberBlue, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.School,
                    contentDescription = "EduFree Academic Icon",
                    tint = GlassTheme.CyberBlue,
                    modifier = Modifier.size(40.dp)
                )
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "Welcome to EduFree",
                    color = GlassTheme.PrimaryText,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 28.sp,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Your digital library portal for TS SSC & CBSE preparation",
                    color = GlassTheme.SecondaryText,
                    fontSize = 13.sp,
                    textAlign = TextAlign.Center,
                    lineHeight = 18.sp
                )
            }

            // Glassmorphic Login Portal Card
            GlassCard(
                borderColor = GlassTheme.CyberBlue.copy(alpha = 0.35f),
                backgroundColor = GlassTheme.GlassSurfaceDark.copy(alpha = 0.75f)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = if (!showOtpForm) "Sign in to Study Seat" else "Verify Mobile OTP Token",
                        color = GlassTheme.PrimaryText,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                    
                    Text(
                        text = if (!showOtpForm) {
                            "Setup your offline-first profile to back up exam scores, doubt notes, and unlock customized exam prep syllabi."
                        } else {
                            "Sent a 6-digit verification code to +91 $phoneInput. Enter \"181818\" to authenticate instantly."
                        },
                        color = GlassTheme.SecondaryText,
                        fontSize = 11.sp,
                        lineHeight = 15.sp
                    )

                    val fbLoginState by viewModel.firebaseLoginState.collectAsStateWithLifecycle()
                    
                    when (val state = fbLoginState) {
                        is com.example.ui.LoginState.Loading -> {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                CircularProgressIndicator(modifier = Modifier.size(16.dp), color = GlassTheme.CyberBlue)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Contacting Firebase Auth server...", color = GlassTheme.CyberBlue, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                        is com.example.ui.LoginState.Error -> {
                            Text("Firebase Error: ${state.error}", color = Color.Red, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                        is com.example.ui.LoginState.Success -> {
                            Text(state.message, color = GlassTheme.AccentColor, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                        else -> {
                            errorMessage?.let { error ->
                                Text(
                                    text = error,
                                    color = GlassTheme.AccentColor,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }

                    if (!showOtpForm) {
                        // Setup basic form
                        OutlinedTextField(
                            value = nameInput,
                            onValueChange = { 
                                nameInput = it
                                errorMessage = null
                            },
                            label = { Text("Display Name", color = GlassTheme.SecondaryText, fontSize = 11.sp) },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = GlassTheme.PrimaryText,
                                unfocusedTextColor = GlassTheme.PrimaryText,
                                focusedBorderColor = GlassTheme.CyberBlue,
                                unfocusedBorderColor = GlassTheme.GlassBorderDark,
                                focusedContainerColor = Color.White,
                                unfocusedContainerColor = Color.White.copy(alpha = 0.82f)
                            ),
                            textStyle = TextStyle(fontSize = 12.sp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("login_name_input")
                        )

                        OutlinedTextField(
                            value = emailInput,
                            onValueChange = { 
                                emailInput = it
                                errorMessage = null
                            },
                            label = { Text("Email Address (Gmail / School Email)", color = GlassTheme.SecondaryText, fontSize = 11.sp) },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = GlassTheme.PrimaryText,
                                unfocusedTextColor = GlassTheme.PrimaryText,
                                focusedBorderColor = GlassTheme.CyberBlue,
                                unfocusedBorderColor = GlassTheme.GlassBorderDark,
                                focusedContainerColor = Color.White,
                                unfocusedContainerColor = Color.White.copy(alpha = 0.82f)
                            ),
                            textStyle = TextStyle(fontSize = 12.sp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("login_email_input")
                        )

                        OutlinedTextField(
                            value = phoneInput,
                            onValueChange = { 
                                phoneInput = it
                                errorMessage = null
                            },
                            label = { Text("Phone Number (+91 Mobile Number)", color = GlassTheme.SecondaryText, fontSize = 11.sp) },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = GlassTheme.PrimaryText,
                                unfocusedTextColor = GlassTheme.PrimaryText,
                                focusedBorderColor = GlassTheme.CyberBlue,
                                unfocusedBorderColor = GlassTheme.GlassBorderDark,
                                focusedContainerColor = Color.White,
                                unfocusedContainerColor = Color.White.copy(alpha = 0.82f)
                            ),
                            textStyle = TextStyle(fontSize = 12.sp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("login_phone_input")
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            // Google Simulation
                            Button(
                                onClick = {
                                    // Trigger Google account selector manual open
                                    showGooglePrompt = true
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = GlassTheme.GlassSurfaceDark,
                                    contentColor = GlassTheme.PrimaryText
                                ),
                                border = BorderStroke(1.dp, GlassTheme.GlassBorderDark),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("google_setup_btn"),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.School,
                                        contentDescription = "Google Simulation Setup",
                                        tint = GlassTheme.PrimaryText,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Google Sign-In", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }

                            // Trigger OTP Simulation
                            Button(
                                onClick = {
                                    if (phoneInput.isBlank()) {
                                        errorMessage = "Please enter a phone number to obtain OTP."
                                    } else {
                                        showOtpForm = true
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = GlassTheme.GlowColor,
                                    contentColor = Color.White
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("request_otp_btn"),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("Get Mobile OTP", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    } else {
                        // Verification OTP stage
                        OutlinedTextField(
                            value = otpInput,
                            onValueChange = { 
                                otpInput = it
                                errorMessage = null
                            },
                            label = { Text("6-Digit Verification Code", color = GlassTheme.SecondaryText, fontSize = 11.sp) },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = GlassTheme.PrimaryText,
                                unfocusedTextColor = GlassTheme.PrimaryText,
                                focusedBorderColor = GlassTheme.CyberBlue,
                                unfocusedBorderColor = GlassTheme.GlassBorderDark,
                                focusedContainerColor = Color.White,
                                unfocusedContainerColor = Color.White.copy(alpha = 0.82f)
                            ),
                            textStyle = TextStyle(fontSize = 12.sp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("login_otp_input")
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = { showOtpForm = false },
                                colors = ButtonDefaults.outlinedButtonColors(
                                    contentColor = GlassTheme.PrimaryText
                                ),
                                border = BorderStroke(1.dp, GlassTheme.GlassBorderDark),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("cancel_otp_btn"),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("Back", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }

                            Button(
                                onClick = {
                                    if (otpInput == "181818" || otpInput.length == 6) {
                                        viewModel.loginUser(
                                            email = if (emailInput.isEmpty()) "otpStudent@edufree.org" else emailInput,
                                            name = if (nameInput.isEmpty()) "TS Scholar" else nameInput,
                                            phoneOtp = otpInput
                                        )
                                    } else {
                                        errorMessage = "Invalid verification code! Hint: use '181818' or any 6 digits."
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = GlassTheme.AccentColor,
                                    contentColor = Color.White
                                ),
                                modifier = Modifier
                                    .weight(1.2f)
                                    .height(48.dp)
                                    .testTag("verify_otp_btn"),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("Verify & Enter", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            // Beautiful trust metrics / footer links
            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = "Secure lock indicator",
                        tint = GlassTheme.SecondaryText.copy(alpha = 0.6f),
                        modifier = Modifier.size(12.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Secure OTP Verification", color = GlassTheme.SecondaryText, fontSize = 10.sp)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Sync,
                        contentDescription = "Cloud backup sync indicator",
                        tint = GlassTheme.SecondaryText.copy(alpha = 0.6f),
                        modifier = Modifier.size(12.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Firebase Sync Active", color = GlassTheme.SecondaryText, fontSize = 10.sp)
                }
            }
        }

        // Native Google Sign-In Slide-Up overlay / Dialog (Asked when the user opens the app)
        AnimatedVisibility(
            visible = showGooglePrompt,
            enter = fadeIn() + slideInVertically(initialOffsetY = { it }),
            exit = fadeOut() + slideOutVertically(targetOffsetY = { it })
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.68f))
                    .clickable(enabled = true) { /* Block interactions behind scrim */ },
                contentAlignment = Alignment.BottomCenter
            ) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                        .navigationBarsPadding()
                        .testTag("google_one_tap_card"),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, Color(0xFFE5E5E5)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 16.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Header block
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                // G Badge
                                Box(
                                    modifier = Modifier
                                        .size(26.dp)
                                        .background(Color.White, CircleShape)
                                        .border(1.dp, Color(0xFFE5E5E5), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "G",
                                        color = Color(0xFF4285F4),
                                        fontWeight = FontWeight.Black,
                                        fontSize = 15.sp
                                    )
                                }
                                
                                Text(
                                    text = "Sign in to EduFree",
                                    color = Color(0xFF202124),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp
                                )
                            }
                            
                            IconButton(
                                onClick = { showGooglePrompt = false },
                                modifier = Modifier.size(28.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Close prompt",
                                    tint = Color(0xFF5F6368),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        Text(
                            text = "To unlock full digital books & progress backup, select your verified Google Account:",
                            color = Color(0xFF5F6368),
                            fontSize = 12.sp,
                            lineHeight = 16.sp,
                            modifier = Modifier.padding(bottom = 4.dp)
                        )

                        // Divider line
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(1.dp)
                                .background(Color(0xFFE5E5E5))
                        )

                        // Account Item Card (Personalized user profile)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFFF8F9FA))
                                .border(1.dp, Color(0xFFE5E5E5), RoundedCornerShape(12.dp))
                                .clickable {
                                    viewModel.signInWithGoogleIdToken("google_oauth_exchange_token_sandbox_dineshkarthik")
                                }
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF4285F4)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "D",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp
                                )
                            }

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Dinesh Karthik",
                                    color = Color(0xFF202124),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                                Text(
                                    text = "dineshkarthikgdk18@gmail.com",
                                    color = Color(0xFF5F6368),
                                    fontSize = 11.sp
                                )
                            }
                            
                            Icon(
                                imageVector = Icons.Default.NavigateNext,
                                contentDescription = "Select Dinesh Karthik account",
                                tint = Color(0xFF5F6368),
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        // Prominent Google Blue primary action button
                        Button(
                            onClick = {
                                viewModel.signInWithGoogleIdToken("google_oauth_exchange_token_sandbox_dineshkarthik")
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF1A73E8),
                                contentColor = Color.White
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp)
                                .testTag("google_prompt_continue_btn"),
                            shape = RoundedCornerShape(24.dp)
                        ) {
                            Text(
                                "Continue as Dinesh",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Text(
                            text = "By signing in, Google will share your profile name and email address with EduFree. Review the study community guidelines and privacy terms.",
                            color = Color(0xFF70757A),
                            fontSize = 10.sp,
                            lineHeight = 14.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}

// Custom Glassmorphic bottom navigation system matching the creative intent
@Composable
fun CustomGlassBottomNavigation(
    currentSelection: ActiveDestination,
    onNavigate: (ActiveDestination) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 16.dp, start = 12.dp, end = 12.dp)
            .windowInsetsPadding(WindowInsets.navigationBars) // Respect Android Safe gesture navigation spaces
            .clip(RoundedCornerShape(24.dp))
            .background(Color(0xE6121326))
            .border(1.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(24.dp))
            .padding(vertical = 10.dp, horizontal = 12.dp)
            .testTag("bottom_nav_bar")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            NavigationBarItem(
                label = "Home",
                isActive = currentSelection == ActiveDestination.Home,
                icon = { Icon(if (currentSelection == ActiveDestination.Home) Icons.Filled.Home else Icons.Outlined.Home, "Home", modifier = Modifier.size(24.dp)) },
                onClick = { onNavigate(ActiveDestination.Home) }
            )

            NavigationBarItem(
                label = "Library",
                isActive = currentSelection == ActiveDestination.Library,
                icon = { Icon(if (currentSelection == ActiveDestination.Library) Icons.Filled.MenuBook else Icons.Outlined.MenuBook, "Library", modifier = Modifier.size(24.dp)) },
                onClick = { onNavigate(ActiveDestination.Library) }
            )

            NavigationBarItem(
                label = "Exams",
                isActive = currentSelection == ActiveDestination.QuizHub,
                icon = { Icon(if (currentSelection == ActiveDestination.QuizHub) Icons.Filled.Quiz else Icons.Outlined.Quiz, "Exams", modifier = Modifier.size(24.dp)) },
                onClick = { onNavigate(ActiveDestination.QuizHub) }
            )

            NavigationBarItem(
                label = "Educator",
                isActive = currentSelection == ActiveDestination.Admin,
                icon = { Icon(if (currentSelection == ActiveDestination.Admin) Icons.Filled.AdminPanelSettings else Icons.Outlined.AdminPanelSettings, "Educator", modifier = Modifier.size(24.dp)) },
                onClick = { onNavigate(ActiveDestination.Admin) }
            )

            NavigationBarItem(
                label = "Profile",
                isActive = currentSelection == ActiveDestination.Profile,
                icon = { Icon(if (currentSelection == ActiveDestination.Profile) Icons.Filled.Person else Icons.Outlined.Person, "Profile", modifier = Modifier.size(24.dp)) },
                onClick = { onNavigate(ActiveDestination.Profile) }
            )
        }
    }
}

@Composable
fun NavigationBarItem(
    label: String,
    isActive: Boolean,
    icon: @Composable () -> Unit,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 6.dp, horizontal = 14.dp)
    ) {
        Box(
            modifier = Modifier
                .clip(CircleShape)
                .background(if (isActive) GlassTheme.GlowColor.copy(alpha = 0.25f) else Color.Transparent)
                .padding(6.dp),
            contentAlignment = Alignment.Center
        ) {
            CompositionLocalProvider(
                LocalContentColor provides (if (isActive) GlassTheme.CyberBlue else Color.White.copy(alpha = 0.5f))
            ) {
                icon()
            }
        }
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            color = if (isActive) Color.White else Color.White.copy(alpha = 0.4f),
            fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium,
            fontSize = 9.sp
        )
    }
}
