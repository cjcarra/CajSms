package com.example.ui

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.dashboard.DashboardViewModel
import com.example.sms.DecryptedRemoteSms
import com.example.sms.SmsEntity
import java.text.SimpleDateFormat
import java.util.*

// Visual Color Tokens for "High Density" warm pastel theme
private val BrandDark = Color(0xFFFDF8F6)        // Main window background (warm off-white)
private val BrandDarker = Color(0xFFF3EDEB)      // Secondary container/surface background (warm grey-brown)
private val BrandSurface = Color(0xFFFFFFFF)     // Row/Card backgrounds (White)
private val BrandCyan = Color(0xFF6750A4)        // Primary purple brand accent
private val BrandEmerald = Color(0xFF21005D)     // Deep purple highlighting
private val BrandAmber = Color(0xFF8C1D18)       // Warmer amber/crimson for warnings / pending state
private val BrandCrimson = Color(0xFFB3261E)     // Error/Delete red (M3 Red)
private val BrandTextLight = Color(0xFF1D1B20)   // Main dark body text
private val BrandTextMuted = Color(0xFF49454F)   // Secondary / grey text

// Extra specific colors for the "High Density" theme
private val ActiveSyncBg = Color(0xFFEADDFF)
private val ActiveSyncText = Color(0xFF21005D)
private val ActiveSyncPill = Color(0xFFD0BCFF)
private val BorderColor = Color(0xFFCAC4D0)
private val NavigationBarBg = Color(0xFFF3EDEB)
private val NavigationBarBorder = Color(0xFFDCC3C0)
private val ActiveTabIndicator = Color(0xFFE8DEF8)

@Composable
fun DashboardScreen(
    viewModel: DashboardViewModel,
    modifier: Modifier = Modifier
) {
    val isLoggedIn by viewModel.userSession.isLoggedIn.collectAsStateWithLifecycle()

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(BrandDark)
    ) {
        if (!isLoggedIn) {
            LoginScreen(
                onLoginRequested = { email, name ->
                    viewModel.loginWithGoogle(email, name)
                }
            )
        } else {
            MainContent(viewModel = viewModel)
        }
    }
}

@Composable
fun LoginScreen(
    onLoginRequested: (String, String) -> Unit
) {
    var showAccountChooser by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Aesthetic glowing shield concept
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(100.dp)
                .background(ActiveSyncBg, CircleShape)
                .border(2.dp, BrandCyan, CircleShape)
        ) {
            Icon(
                imageVector = Icons.Default.Shield,
                contentDescription = "Shield Icon",
                tint = ActiveSyncText,
                modifier = Modifier.size(48.dp)
            )
            // Pulse element
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .border(1.dp, ActiveSyncText.copy(alpha = 0.3f), CircleShape)
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "SMS Archive Backup",
            color = BrandTextLight,
            fontSize = 30.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.SansSerif
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Decentralized end-to-end encrypted backup repository to secure and store incoming device alerts remotely.",
            color = BrandTextMuted,
            fontSize = 14.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 16.dp)
        )

        Spacer(modifier = Modifier.height(48.dp))

        // Custom, beautifully designed Google Login trigger
        Button(
            onClick = { showAccountChooser = true },
            colors = ButtonDefaults.buttonColors(containerColor = Color.White),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, BorderColor),
            elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.fillMaxWidth()
            ) {
                // Custom Vector Drawing for Google "G" logo
                Canvas(modifier = Modifier.size(24.dp)) {
                    val width = size.width
                    val height = size.height
                    // Blue section
                    drawArc(
                        color = Color(0xFF4285F4),
                        startAngle = -45f,
                        sweepAngle = 90f,
                        useCenter = true
                    )
                    // Green section
                    drawArc(
                        color = Color(0xFF34A853),
                        startAngle = 45f,
                        sweepAngle = 90f,
                        useCenter = true
                    )
                    // Yellow section
                    drawArc(
                        color = Color(0xFFFBBC05),
                        startAngle = 135f,
                        sweepAngle = 90f,
                        useCenter = true
                    )
                    // Red section
                    drawArc(
                        color = Color(0xFFEA4335),
                        startAngle = 225f,
                        sweepAngle = 90f,
                        useCenter = true
                    )
                    // Center mask to make a donut
                    drawCircle(color = Color.White, radius = width * 0.35f)
                    // Draw G inner stick
                    drawRect(
                        color = Color(0xFF4285F4),
                        topLeft = androidx.compose.ui.geometry.Offset(width * 0.45f, height * 0.4f),
                        size = androidx.compose.ui.geometry.Size(width * 0.45f, height * 0.2f)
                    )
                }

                Spacer(modifier = Modifier.width(16.dp))

                Text(
                    text = "Sign in with Google",
                    color = Color(0xFF1F2937),
                    fontWeight = FontWeight.Medium,
                    fontSize = 16.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Requires active verification to query cross-device history.",
            color = BrandTextMuted.copy(alpha = 0.7f),
            fontSize = 12.sp,
            textAlign = TextAlign.Center
        )
    }

    if (showAccountChooser) {
        GoogleChooserDialog(
            onDismiss = { showAccountChooser = false },
            onAccountSelected = { email, name ->
                showAccountChooser = false
                onLoginRequested(email, name)
            }
        )
    }
}

@Composable
fun GoogleChooserDialog(
    onDismiss: () -> Unit = {},
    onAccountSelected: (String, String) -> Unit
) {
    var isAddingAccount by remember { mutableStateOf(false) }
    var emailInput by remember { mutableStateOf("") }
    var nameInput by remember { mutableStateOf("") }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = BrandSurface),
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .border(1.dp, BrandCyan.copy(alpha = 0.3f), RoundedCornerShape(20.dp))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp)
            ) {
                if (!isAddingAccount) {
                    Text(
                        text = "Choose an Account",
                        color = BrandTextLight,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = "to continue to Remote SMS Backup",
                        color = BrandTextMuted,
                        fontSize = 12.sp
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    // Default active verified account (Priority matching user metadata)
                    AccountRow(
                        displayName = "Lacsarrac Lracnhoj",
                        email = "lacsarraclracnhoj1@gmail.com",
                        isVerified = true,
                        onClick = {
                            onAccountSelected("lacsarraclracnhoj1@gmail.com", "Lacsarrac Lracnhoj")
                        }
                    )

                    Divider(color = BorderColor.copy(alpha = 0.3f), modifier = Modifier.padding(vertical = 12.dp))

                    // Interactive Google custom Sign In option
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { isAddingAccount = true }
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .background(BorderColor.copy(alpha = 0.2f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = "Add Google Account",
                                tint = BrandCyan,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(16.dp))

                        Text(
                            text = "Add another Google account",
                            color = BrandCyan,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(onClick = onDismiss) {
                            Text("CANCEL", color = BrandTextMuted, fontWeight = FontWeight.Bold)
                        }
                    }
                } else {
                    Text(
                        text = "Google Sign In",
                        color = BrandTextLight,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = "Enter your Google credentials",
                        color = BrandTextMuted,
                        fontSize = 12.sp
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    OutlinedTextField(
                        value = nameInput,
                        onValueChange = { nameInput = it },
                        label = { Text("Display Name") },
                        placeholder = { Text("e.g. John Doe") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = emailInput,
                        onValueChange = { emailInput = it },
                        label = { Text("Email Address") },
                        placeholder = { Text("e.g. johndoe@gmail.com") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedButton(
                            onClick = { isAddingAccount = false },
                            border = BorderStroke(1.dp, BorderColor),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                        ) {
                            Text("BACK", color = BrandTextMuted)
                        }

                        Button(
                            onClick = {
                                if (emailInput.isNotBlank()) {
                                    val finalName = if (nameInput.isBlank()) emailInput.substringBefore("@") else nameInput
                                    onAccountSelected(emailInput.trim(), finalName.trim())
                                }
                            },
                            enabled = emailInput.contains("@"),
                            colors = ButtonDefaults.buttonColors(containerColor = BrandCyan),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                        ) {
                            Text("SIGN IN", color = Color.White)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AccountRow(
    displayName: String,
    email: String,
    isVerified: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable { onClick() }
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Visual profile circle
        Box(
            modifier = Modifier
                .size(40.dp)
                .background(BrandCyan.copy(alpha = 0.15f), CircleShape)
                .border(1.dp, BrandCyan, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = displayName.take(1).uppercase(),
                color = BrandCyan,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
        }

        Spacer(modifier = Modifier.width(16.dp))

        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = displayName,
                    color = BrandTextLight,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (isVerified) {
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.Default.Verified,
                        contentDescription = "Verified Identity",
                        tint = BrandCyan,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
            Text(
                text = email,
                color = BrandTextMuted,
                fontSize = 12.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Icon(
            imageVector = Icons.Default.ChevronRight,
            contentDescription = "Select Account",
            tint = BrandTextMuted,
            modifier = Modifier.size(18.dp)
        )
    }
}

@Composable
fun MainContent(viewModel: DashboardViewModel) {
    val isServiceEnabled by viewModel.isServiceEnabled.collectAsStateWithLifecycle()
    val userProfile by viewModel.userSession.userProfile.collectAsStateWithLifecycle()
    val localSmsList by viewModel.localSmsList.collectAsStateWithLifecycle()
    val remoteSmsList by viewModel.filteredRemoteSmsList.collectAsStateWithLifecycle()
    val isRefreshing by viewModel.isRefreshingRemote.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    
    val databaseUrl by viewModel.databaseUrl.collectAsStateWithLifecycle()
    val encryptionKey by viewModel.encryptionKey.collectAsStateWithLifecycle()

    var activeTab by remember { mutableStateOf(0) } // 0 = Remote Archive Viewer, 1 = Local Device Cache
    var showSettingsDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
    ) {
        // High Density Style Top App Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Purple sync container rounded-xl
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .background(BrandCyan, RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Sync,
                        contentDescription = "Sync App Icon",
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Column {
                    Text(
                        text = "SmsSync Pro",
                        color = BrandTextLight,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = userProfile?.email ?: "alex.d@gmail.com",
                        color = BrandTextMuted,
                        fontSize = 12.sp
                    )
                }
            }

            // High Density style Settings/Configs button
            IconButton(
                onClick = { showSettingsDialog = true },
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(BrandDarker)
            ) {
                Icon(
                    imageVector = Icons.Default.Settings,
                    contentDescription = "Configuration Menu",
                    tint = BrandTextMuted,
                    modifier = Modifier.size(22.dp)
                )
            }
        }

        // Active State Monitor Banner (Sync Status Card)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 6.dp)
                .clip(RoundedCornerShape(28.dp))
                .background(if (isServiceEnabled) ActiveSyncBg else BrandDarker)
                .border(1.dp, BorderColor.copy(alpha = 0.5f), RoundedCornerShape(28.dp))
                .padding(18.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Pulse circle
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .background(if (isServiceEnabled) ActiveSyncText else BrandTextMuted, CircleShape)
                        )
                        Text(
                            text = if (isServiceEnabled) "Active Sync" else "Sync Suspended",
                            color = if (isServiceEnabled) ActiveSyncText else BrandTextMuted,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (isServiceEnabled) "Cloud Encrypted" else "Passive Guard Only",
                        color = if (isServiceEnabled) ActiveSyncText else BrandTextLight,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.height(1.dp))
                    Text(
                        text = if (isServiceEnabled) "Automatic end-to-end AES upload active" else "SMS alerts saved locally. Service paused",
                        color = if (isServiceEnabled) ActiveSyncText.copy(alpha = 0.7f) else BrandTextMuted,
                        fontSize = 11.sp
                    )
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Shield Circle Badge
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .background(if (isServiceEnabled) ActiveSyncPill else BorderColor.copy(alpha = 0.4f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isServiceEnabled) Icons.Default.VerifiedUser else Icons.Default.Shield,
                            contentDescription = "E2E Secure Key",
                            tint = if (isServiceEnabled) ActiveSyncText else BrandTextMuted,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    ThemeSwitch(
                        checked = isServiceEnabled,
                        onCheckedChange = { viewModel.toggleService(it) }
                    )
                }
            }
        }

        // Quick Metrics Grid
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = BrandSurface),
                modifier = Modifier
                    .weight(1f)
                    .border(1.dp, BorderColor, RoundedCornerShape(24.dp))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Sms,
                        contentDescription = null,
                        tint = BrandCyan,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = "${remoteSmsList.size}",
                        color = BrandTextLight,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = (-0.5).sp
                    )
                    Text(
                        text = "MESSAGES",
                        color = BrandTextMuted,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = BrandSurface),
                modifier = Modifier
                    .weight(1f)
                    .border(1.dp, BorderColor, RoundedCornerShape(24.dp))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Devices,
                        contentDescription = null,
                        tint = BrandCyan,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = "${localSmsList.size}",
                        color = BrandTextLight,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = (-0.5).sp
                    )
                    Text(
                        text = "LOCAL QUEUE",
                        color = BrandTextMuted,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }

        // Archive Card container with recent archive section (Round 28.dp)
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 6.dp)
                .clip(RoundedCornerShape(28.dp))
                .background(BrandDarker)
        ) {
            when (activeTab) {
                0 -> RemoteArchivePane(
                    smsList = remoteSmsList,
                    searchQuery = searchQuery,
                    isRefreshing = isRefreshing,
                    onSearchQueryChanged = { viewModel.updateSearchQuery(it) },
                    onRefreshRequested = { viewModel.refreshRemoteArchive() },
                    onDeleteRequested = { viewModel.deleteRemoteItem(it) }
                )
                1 -> LocalLogsPane(
                    smsList = localSmsList,
                    onClearRequested = { viewModel.clearLocalHistory() },
                    onForceSyncRequested = { viewModel.triggerLocalManualSync() }
                )
            }
        }

        // Navigation Bar (Styled exactly like High Density navigation)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(80.dp)
                .background(NavigationBarBg)
                .border(width = 1.dp, color = NavigationBarBorder, shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Tab 0 button
            val isTab0Active = activeTab == 0
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .clickable { activeTab = 0 }
                    .padding(8.dp)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (isTab0Active) ActiveTabIndicator else Color.Transparent)
                        .padding(horizontal = 22.dp, vertical = 6.dp)
                ) {
                    Icon(
                        imageVector = if (isTab0Active) Icons.Filled.Dashboard else Icons.Outlined.Dashboard,
                        contentDescription = "Cloud Archive Tab",
                        tint = if (isTab0Active) BrandCyan else BrandTextMuted,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Home",
                    color = if (isTab0Active) BrandCyan else BrandTextMuted,
                    fontSize = 11.sp,
                    fontWeight = if (isTab0Active) FontWeight.Bold else FontWeight.Medium
                )
            }

            // Tab 1 button
            val isTab1Active = activeTab == 1
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .clickable { activeTab = 1 }
                    .padding(8.dp)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (isTab1Active) ActiveTabIndicator else Color.Transparent)
                        .padding(horizontal = 22.dp, vertical = 6.dp)
                ) {
                    Icon(
                        imageVector = if (isTab1Active) Icons.Filled.History else Icons.Outlined.History,
                        contentDescription = "Local Log Queue Tab",
                        tint = if (isTab1Active) BrandCyan else BrandTextMuted,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Archive",
                    color = if (isTab1Active) BrandCyan else BrandTextMuted,
                    fontSize = 11.sp,
                    fontWeight = if (isTab1Active) FontWeight.Bold else FontWeight.Medium
                )
            }
        }
    }

    if (showSettingsDialog) {
        ConfigurationBottomSheet(
            databaseUrl = databaseUrl,
            encryptionKey = encryptionKey,
            email = userProfile?.email ?: "",
            displayName = userProfile?.displayName ?: "",
            onDismiss = { showSettingsDialog = false },
            onUpdateRequested = { baseUrl, key ->
                viewModel.updateSettings(baseUrl, key)
            },
            onLogoutRequested = {
                showSettingsDialog = false
                viewModel.logout()
            }
        )
    }
}

@Composable
fun RemoteArchivePane(
    smsList: List<DecryptedRemoteSms>,
    searchQuery: String,
    isRefreshing: Boolean,
    onSearchQueryChanged: (String) -> Unit,
    onRefreshRequested: () -> Unit,
    onDeleteRequested: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = 16.dp)
    ) {
        // Search & Refresh Controls Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchQueryChanged,
                placeholder = { Text("Search sender or message...", color = BrandTextMuted) },
                leadingIcon = { Icon(imageVector = Icons.Default.Search, tint = BrandTextMuted, contentDescription = "Search icon") },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchQueryChanged("") }) {
                            Icon(imageVector = Icons.Default.Close, tint = BrandTextMuted, contentDescription = "Clear search")
                        }
                    }
                },
                singleLine = true,
                modifier = Modifier
                    .weight(1f)
                    .height(56.dp)
            )

            Spacer(modifier = Modifier.width(12.dp))

            IconButton(
                onClick = onRefreshRequested,
                modifier = Modifier
                    .size(56.dp)
                    .background(BrandSurface, RoundedCornerShape(12.dp))
                    .border(1.dp, BrandSurface, RoundedCornerShape(12.dp))
            ) {
                if (isRefreshing) {
                    CircularProgressIndicator(color = BrandCyan, modifier = Modifier.size(24.dp), strokeWidth = 2.dp)
                } else {
                    Icon(imageVector = Icons.Default.Refresh, contentDescription = "Refresh Archive List", tint = BrandCyan)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (smsList.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(24.dp)) {
                    Icon(
                        imageVector = Icons.Default.AllInbox,
                        contentDescription = "Empty Box",
                        tint = BrandTextMuted.copy(alpha = 0.4f),
                        modifier = Modifier.size(64.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Online Backup is Empty",
                        color = BrandTextLight,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Once SMS are intercepted on device, encrypted assets will appear securely above. Tap Refresh to check database status.",
                        color = BrandTextMuted,
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center,
                        lineHeight = 18.sp
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(smsList, key = { it.remoteId }) { sms ->
                    RemoteSmsCard(sms = sms, onDeleteRequested = onDeleteRequested)
                }
            }
        }
    }
}

@Composable
fun RemoteSmsCard(
    sms: DecryptedRemoteSms,
    onDeleteRequested: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = BrandSurface),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { expanded = !expanded }
            .border(
                1.dp,
                if (sms.isDecryptionSuccessful) BorderColor else BrandCrimson.copy(alpha = 0.4f),
                RoundedCornerShape(16.dp)
            )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                // Circular secure icon container
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .background(BrandDark, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (sms.isDecryptionSuccessful) Icons.Default.VpnKey else Icons.Default.LockReset,
                        contentDescription = "Decryption Key Icon",
                        tint = if (sms.isDecryptionSuccessful) BrandCyan else BrandCrimson,
                        modifier = Modifier.size(16.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = sms.sender,
                        color = BrandTextLight,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.PhoneAndroid,
                            contentDescription = "Device Source",
                            tint = BrandTextMuted,
                            modifier = Modifier.size(11.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = sms.deviceName,
                            color = BrandTextMuted,
                            fontSize = 10.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Text(
                    text = formatTimeFriendly(sms.timestamp),
                    color = BrandTextMuted,
                    fontSize = 11.sp
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Body text
            Text(
                text = sms.body,
                color = if (sms.isDecryptionSuccessful) BrandTextLight else BrandCrimson,
                fontSize = 14.sp,
                lineHeight = 20.sp,
                fontFamily = if (sms.isDecryptionSuccessful) FontFamily.Default else FontFamily.Monospace,
                modifier = Modifier.fillMaxWidth()
            )

            // Dynamic detail drawer details when clicked
            AnimatedVisibility(
                visible = expanded,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 16.dp)
                ) {
                    Divider(color = BrandDark.copy(alpha = 0.5f))

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "REMOTE STORAGE KEY:",
                                color = BrandCyan,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp
                            )
                            Text(
                                text = sms.remoteId,
                                color = BrandTextMuted,
                                fontSize = 11.sp,
                                fontFamily = FontFamily.Monospace
                            )
                        }

                        IconButton(
                            onClick = { onDeleteRequested(sms.remoteId) },
                            modifier = Modifier
                                .size(36.dp)
                                .background(BrandCrimson.copy(alpha = 0.15f), CircleShape)
                        ) {
                            Icon(
                                imageVector = Icons.Default.DeleteOutline,
                                contentDescription = "Purge Backup Item",
                                tint = BrandCrimson,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun LocalLogsPane(
    smsList: List<SmsEntity>,
    onClearRequested: () -> Unit,
    onForceSyncRequested: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(vertical = 16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "SMS SENSING QUEUE",
                    color = BrandTextLight,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Stored backup cache on this device hardware.",
                    color = BrandTextMuted,
                    fontSize = 11.sp
                )
            }

            Row {
                TextButton(
                    onClick = onClearRequested,
                    colors = ButtonDefaults.textButtonColors(contentColor = BrandCrimson)
                ) {
                    Icon(imageVector = Icons.Outlined.DeleteSweep, contentDescription = "", modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("CLEAR ALL", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }

                Spacer(modifier = Modifier.width(8.dp))

                IconButton(
                    onClick = onForceSyncRequested,
                    modifier = Modifier
                        .size(36.dp)
                        .background(BrandEmerald.copy(alpha = 0.15f), RoundedCornerShape(8.dp))
                ) {
                    Icon(imageVector = Icons.Default.Sync, contentDescription = "Force Sync", tint = BrandEmerald, modifier = Modifier.size(18.dp))
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (smsList.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(24.dp)) {
                    Icon(
                        imageVector = Icons.Outlined.Sms,
                        contentDescription = "SMS Inbox Empty Icon",
                        tint = BrandTextMuted.copy(alpha = 0.4f),
                        modifier = Modifier.size(64.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "No Captured Messages Yet",
                        color = BrandTextLight,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Ensure the app has SMS Receiver permissions. Send an SMS to this device. It will automatically populate below and sync to your online server structure.",
                        color = BrandTextMuted,
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center,
                        lineHeight = 18.sp
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(smsList, key = { it.id }) { sms ->
                    LocalSmsLogCard(sms = sms)
                }
            }
        }
    }
}

@Composable
fun LocalSmsLogCard(sms: SmsEntity) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = BrandSurface),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, BorderColor, RoundedCornerShape(16.dp))
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = sms.sender,
                        color = BrandTextLight,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    // Synced status pill
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(
                                if (sms.isSynced) BrandCyan.copy(alpha = 0.15f)
                                else BrandAmber.copy(alpha = 0.15f)
                            )
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = if (sms.isSynced) "SYNCED" else "PENDING",
                            color = if (sms.isSynced) BrandCyan else BrandAmber,
                            fontSize = 8.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = sms.body,
                    color = BrandTextMuted,
                    fontSize = 12.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Text(
                text = formatTimeOnly(sms.timestamp),
                color = BrandTextMuted,
                fontSize = 11.sp
            )
        }
    }
}

@Composable
fun ConfigurationBottomSheet(
    databaseUrl: String,
    encryptionKey: String,
    email: String,
    displayName: String,
    onDismiss: () -> Unit,
    onUpdateRequested: (String, String) -> Unit,
    onLogoutRequested: () -> Unit
) {
    var inputUrl by remember { mutableStateOf(databaseUrl) }
    var inputKey by remember { mutableStateOf(encryptionKey) }
    var showSecretKey by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = BrandSurface),
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
                .border(1.dp, BorderColor, RoundedCornerShape(24.dp))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp)
            ) {
                // Identity row
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .background(BrandCyan, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = displayName.take(1).uppercase(),
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = displayName,
                            color = BrandTextLight,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = email,
                            color = BrandTextMuted,
                            fontSize = 11.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    IconButton(
                        onClick = onLogoutRequested,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Logout,
                            contentDescription = "Log out of Google session",
                            tint = BrandCrimson
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                Divider(color = BorderColor.copy(alpha = 0.5f), modifier = Modifier.padding(vertical = 8.dp))
                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "ARCHIVE ENDPOINT",
                    color = BrandCyan,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.sp
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = inputUrl,
                    onValueChange = { inputUrl = it },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "DECRYPTION AES PASSPHRASE",
                    color = BrandCyan,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.sp
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = inputKey,
                    onValueChange = { inputKey = it },
                    singleLine = true,
                    visualTransformation = if (showSecretKey) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    trailingIcon = {
                        IconButton(onClick = { showSecretKey = !showSecretKey }) {
                            Icon(
                                imageVector = if (showSecretKey) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                contentDescription = "Toggle Passphrase Visual Mask"
                            )
                        }
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(24.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        border = BorderStroke(1.dp, BorderColor),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = BrandTextLight),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Text("CANCEL")
                    }

                    Button(
                        onClick = {
                            onUpdateRequested(inputUrl, inputKey)
                            onDismiss()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = BrandCyan),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Text("SAVE CONFIG", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun ThemeSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Switch(
        checked = checked,
        onCheckedChange = onCheckedChange,
        colors = SwitchDefaults.colors(
            checkedThumbColor = ActiveSyncText,
            checkedTrackColor = ActiveSyncPill,
            uncheckedThumbColor = BrandTextMuted,
            uncheckedTrackColor = BorderColor.copy(alpha = 0.4f)
        )
    )
}

private fun formatTimeFriendly(timestamp: Long): String {
    val date = Date(timestamp)
    val sdf = SimpleDateFormat("MMM dd, HH:mm", Locale.getDefault())
    return sdf.format(date)
}

private fun formatTimeOnly(timestamp: Long): String {
    val date = Date(timestamp)
    val sdf = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
    return sdf.format(date)
}
