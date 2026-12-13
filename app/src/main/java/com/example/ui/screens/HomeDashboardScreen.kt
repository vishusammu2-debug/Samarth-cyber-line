package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material.icons.filled.ViewInAr
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CurriculumCatalog
import com.example.model.AppLanguage
import com.example.model.LearningLevel
import com.example.model.UserProfile
import com.example.ui.components.CircularProgressRing
import com.example.ui.components.CyberBeveledCard
import com.example.ui.components.IndiaFlagPill
import com.example.ui.components.SamarthBrandHeader
import com.example.ui.components.StudentAvatar
import com.example.ui.theme.CyberBorderBlue
import com.example.ui.theme.CyberDeepNavy
import com.example.ui.theme.CyberElectricBlue
import com.example.ui.theme.CyberEmerald
import com.example.ui.theme.CyberGlowCyan
import com.example.ui.theme.CyberGold
import com.example.ui.theme.CyberPanelDark
import com.example.ui.theme.CyberPanelElevated
import com.example.ui.theme.CyberSilver
import com.example.ui.theme.CyberVoid

@Composable
fun HomeDashboardScreen(
    profile: UserProfile,
    earnedCertificatesCount: Int,
    onEditProfileClick: () -> Unit,
    onAskAiClick: () -> Unit,
    onOpen4DTutors: () -> Unit,
    onOpenVideoTheory: () -> Unit,
    onOpenPracticalLabs: () -> Unit,
    onOpenChallenges: () -> Unit,
    onOpenQuizzes: () -> Unit,
    onOpenCertificates: () -> Unit,
    onLanguageSelected: (AppLanguage) -> Unit,
    onOfflineModeToggled: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    var showLevelDialog by remember { mutableStateOf(false) }
    var showNotificationsDialog by remember { mutableStateOf(false) }
    var languageMenuExpanded by remember { mutableStateOf(false) }

    val totalModules = CurriculumCatalog.modules.size
    val totalLabs = CurriculumCatalog.labs.size
    val totalChallenges = CurriculumCatalog.challenges.size

    val overallPercent = profile.overallProgressPercent(
        totalLessons = totalModules,
        totalVideos = totalModules,
        totalLabs = totalLabs,
        totalChallenges = totalChallenges,
    )
    val completedLessons = profile.completedLessonIds.distinct().size
    val watchedVideos = profile.watchedVideoIds.distinct().size
    val completedLabs = profile.completedLabIds.distinct().size
    val currentLanguage = profile.currentLanguage()
    val currentTier = profile.currentTier()

    val unreadAlerts = buildList {
        if (profile.resolvedStudentName().isEmpty()) {
            add("Complete your student name in Profile for personalized certificates.")
        }
        if (earnedCertificatesCount > 0) {
            add("You have $earnedCertificatesCount verified SAMARTH certificate(s) ready!")
        }
        add("New practical lab unlocked: Phishing & UPI Inspector.")
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        SamarthBrandHeader(
            unreadNotifications = unreadAlerts.size,
            onNotificationsClick = { showNotificationsDialog = true },
            onSettingsClick = onEditProfileClick,
        )

        Column(
            modifier = Modifier
                .widthIn(max = 760.dp)
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // 1. Dynamic Student Profile & Learning Level Card
            CyberBeveledCard(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(14.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .clickable(onClick = onEditProfileClick)
                            .testTag("edit_avatar_button"),
                    ) {
                        StudentAvatar(
                            avatarId = profile.avatarId,
                            photoUri = profile.photoUri,
                            displayName = profile.resolvedStudentName(),
                            size = 66.dp,
                        )
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(CyberDeepNavy)
                                .border(1.dp, CyberGlowCyan, CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Edit,
                                contentDescription = "Edit student profile",
                                tint = CyberGlowCyan,
                                modifier = Modifier.size(13.dp),
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        val studentName = profile.resolvedStudentName()
                        if (studentName.isNotEmpty()) {
                            Text(
                                text = stringResource(R.string.greeting_welcome_back),
                                style = MaterialTheme.typography.titleSmall,
                                color = CyberSilver,
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "$studentName!",
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = CyberGlowCyan,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false),
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Icon(
                                    imageVector = Icons.Filled.Verified,
                                    contentDescription = "Verified student profile",
                                    tint = CyberElectricBlue,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        } else {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = stringResource(R.string.greeting_fallback_student),
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = CyberGlowCyan,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        if (profile.email.isNotBlank()) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Filled.Email,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(13.dp),
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = profile.email,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = CyberSilver.copy(alpha = 0.88f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.clickable(onClick = onEditProfileClick),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Phone,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(13.dp),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = profile.phone.ifBlank { "Add phone in Profile" },
                                style = MaterialTheme.typography.bodySmall,
                                color = if (profile.phone.isBlank()) CyberGlowCyan else CyberSilver.copy(alpha = 0.88f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    // Learning Level Badge Column
                    Column(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(CyberVoid.copy(alpha = 0.6f))
                            .border(1.dp, CyberBorderBlue, RoundedCornerShape(12.dp))
                            .clickable { showLevelDialog = true }
                            .padding(horizontal = 10.dp, vertical = 8.dp)
                            .testTag("learning_level_button"),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            text = "Learning Level",
                            style = MaterialTheme.typography.bodySmall,
                            color = CyberSilver,
                            maxLines = 1,
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Icon(
                            imageVector = Icons.Filled.Security,
                            contentDescription = "Learning level crest",
                            tint = CyberGold,
                            modifier = Modifier.size(28.dp),
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = CyberPanelElevated,
                            border = BorderStroke(1.dp, CyberGlowCyan.copy(alpha = 0.65f)),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = currentTier.label,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = CyberSilver,
                                    maxLines = 1,
                                )
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                    contentDescription = null,
                                    tint = CyberGlowCyan,
                                    modifier = Modifier.size(14.dp),
                                )
                            }
                        }
                    }
                }
            }

            // 2. 4-Tile Progress Strip
            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val useFourColumns = maxWidth >= 340.dp
                if (useFourColumns) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        OverallProgressTile(overallPercent, Modifier.weight(1f))
                        LessonsVideosTile(completedLessons, totalModules, watchedVideos, totalModules, Modifier.weight(1f))
                        QuizScoreTile(profile.averageQuizScore, Modifier.weight(1f))
                        LabsProgressTile(completedLabs, totalLabs, Modifier.weight(1f))
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            OverallProgressTile(overallPercent, Modifier.weight(1f))
                            LessonsVideosTile(completedLessons, totalModules, watchedVideos, totalModules, Modifier.weight(1f))
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            QuizScoreTile(profile.averageQuizScore, Modifier.weight(1f))
                            LabsProgressTile(completedLabs, totalLabs, Modifier.weight(1f))
                        }
                    }
                }
            }

            // 3. AI Tutor Hero Banner ("Ask SAMARTH AI")
            CyberBeveledCard(
                modifier = Modifier.fillMaxWidth(),
                onClick = onAskAiClick,
                borderColor = CyberGlowCyan.copy(alpha = 0.7f),
                contentPadding = PaddingValues(12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_ai_mentor_avatar),
                        contentDescription = "SAMARTH AI Tutor",
                        modifier = Modifier
                            .size(92.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .border(1.dp, CyberGlowCyan.copy(alpha = 0.6f), RoundedCornerShape(14.dp)),
                        contentScale = ContentScale.Crop,
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        val helloLine = if (profile.resolvedStudentName().isNotEmpty()) {
                            "Hello ${profile.resolvedStudentName()}!"
                        } else {
                            "Hello Student!"
                        }
                        Text(
                            text = helloLine,
                            style = MaterialTheme.typography.titleLarge,
                            color = CyberSilver,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = "Ready to learn and become a cybersecurity expert?",
                            style = MaterialTheme.typography.bodyMedium,
                            color = CyberSilver.copy(alpha = 0.9f),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Button(
                            onClick = onAskAiClick,
                            modifier = Modifier
                                .height(40.dp)
                                .testTag("ask_samarth_ai_button"),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                            shape = RoundedCornerShape(22.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = CyberElectricBlue,
                                contentColor = Color.White,
                            ),
                            border = BorderStroke(1.dp, CyberGlowCyan),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Mic,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Ask SAMARTH AI",
                                style = MaterialTheme.typography.labelLarge,
                                maxLines = 1,
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    }
                }
            }

            // 4. 6-Card Learning Grid
            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val columns = if (maxWidth >= 340.dp) 3 else 2
                val tiles = listOf(
                    DashboardGridTileData(
                        title = "4D AI Tutors",
                        subtitle = "Learn with 3D Experts",
                        icon = Icons.Filled.ViewInAr,
                        accent = CyberGlowCyan,
                        testTag = "tile_4d_tutors",
                        onClick = onOpen4DTutors,
                    ),
                    DashboardGridTileData(
                        title = "Video Theory",
                        subtitle = "Watch & Learn",
                        icon = Icons.Filled.VideoLibrary,
                        accent = CyberSilver,
                        testTag = "tile_video_theory",
                        onClick = onOpenVideoTheory,
                    ),
                    DashboardGridTileData(
                        title = "Practical Labs",
                        subtitle = "Try & Practice",
                        icon = Icons.Filled.Science,
                        accent = CyberGlowCyan,
                        testTag = "tile_practical_labs",
                        onClick = onOpenPracticalLabs,
                    ),
                    DashboardGridTileData(
                        title = "Challenges",
                        subtitle = "Test Your Skills",
                        icon = Icons.Filled.SportsEsports,
                        accent = CyberElectricBlue,
                        testTag = "tile_challenges",
                        onClick = onOpenChallenges,
                    ),
                    DashboardGridTileData(
                        title = "Quizzes",
                        subtitle = "Check Knowledge",
                        icon = Icons.Filled.Quiz,
                        accent = CyberEmerald,
                        testTag = "tile_quizzes",
                        onClick = onOpenQuizzes,
                    ),
                    DashboardGridTileData(
                        title = "Certificates",
                        subtitle = "Earn Achievements",
                        icon = Icons.Filled.WorkspacePremium,
                        accent = CyberGold,
                        testTag = "tile_certificates",
                        onClick = onOpenCertificates,
                    ),
                )
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    tiles.chunked(columns).forEach { rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            rowItems.forEach { item ->
                                DashboardActionTile(
                                    data = item,
                                    modifier = Modifier.weight(1f),
                                )
                            }
                            repeat(columns - rowItems.size) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }

            // 5. Language Selector & Offline Mode Strip
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Box(modifier = Modifier.weight(1f)) {
                    CyberBeveledCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("language_selector_card"),
                        onClick = { languageMenuExpanded = true },
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Language,
                                contentDescription = "Language",
                                tint = CyberGlowCyan,
                                modifier = Modifier.size(24.dp),
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Language",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = currentLanguage.nativeLabel,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = CyberSilver,
                                        maxLines = 1,
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    IndiaFlagPill()
                                }
                            }
                            Icon(
                                imageVector = Icons.Filled.KeyboardArrowDown,
                                contentDescription = "Select language",
                                tint = CyberGlowCyan,
                            )
                        }
                    }
                    DropdownMenu(
                        expanded = languageMenuExpanded,
                        onDismissRequest = { languageMenuExpanded = false },
                    ) {
                        AppLanguage.entries.forEach { lang ->
                            DropdownMenuItem(
                                text = { Text("${lang.label} (${lang.nativeLabel})") },
                                onClick = {
                                    languageMenuExpanded = false
                                    onLanguageSelected(lang)
                                },
                            )
                        }
                    }
                }

                CyberBeveledCard(
                    modifier = Modifier
                        .weight(1f)
                        .testTag("offline_mode_card"),
                    onClick = { onOfflineModeToggled(!profile.offlineModeEnabled) },
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CloudDownload,
                            contentDescription = "Offline mode",
                            tint = CyberGlowCyan,
                            modifier = Modifier.size(22.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Offline Mode",
                                style = MaterialTheme.typography.bodySmall,
                                color = CyberSilver,
                                maxLines = 1,
                            )
                            Text(
                                text = if (profile.offlineModeEnabled) "Available" else "Paused",
                                style = MaterialTheme.typography.titleSmall,
                                color = if (profile.offlineModeEnabled) CyberEmerald else MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                            )
                        }
                        Switch(
                            checked = profile.offlineModeEnabled,
                            onCheckedChange = onOfflineModeToggled,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = CyberVoid,
                                checkedTrackColor = CyberEmerald,
                            ),
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
        }
    }

    if (showLevelDialog) {
        val nextXp = currentTier.nextLevelXp
        val progress = if (nextXp != null) {
            ((profile.xpPoints - currentTier.minXp).toFloat() / (nextXp - currentTier.minXp).toFloat())
                .coerceIn(0f, 1f)
        } else {
            1f
        }
        AlertDialog(
            onDismissRequest = { showLevelDialog = false },
            containerColor = CyberPanelDark,
            title = {
                Text(
                    text = "Learning Tier: ${currentTier.label}",
                    color = CyberGlowCyan,
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "${profile.xpPoints} XP earned across SAMARTH modules, labs, challenges, and quizzes.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = CyberSilver,
                    )
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                        color = CyberEmerald,
                        trackColor = CyberBorderBlue.copy(alpha = 0.4f),
                    )
                    if (nextXp != null) {
                        Text(
                            text = "${(nextXp - profile.xpPoints).coerceAtLeast(0)} XP needed for next tier",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    HorizontalDivider(color = CyberBorderBlue.copy(alpha = 0.4f))
                    LearningLevel.entries.forEach { tier ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = tier.label,
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (tier == currentTier) CyberGlowCyan else CyberSilver,
                                fontWeight = if (tier == currentTier) FontWeight.Bold else FontWeight.Normal,
                            )
                            Text(
                                text = "${tier.minXp}+ XP",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showLevelDialog = false }) {
                    Text("Close", color = CyberGlowCyan)
                }
            },
        )
    }

    if (showNotificationsDialog) {
        AlertDialog(
            onDismissRequest = { showNotificationsDialog = false },
            containerColor = CyberPanelDark,
            title = {
                Text("SAMARTH Alerts", color = CyberGlowCyan)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    unreadAlerts.forEach { alert ->
                        Row(verticalAlignment = Alignment.Top) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = null,
                                tint = CyberEmerald,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = alert,
                                style = MaterialTheme.typography.bodyMedium,
                                color = CyberSilver,
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showNotificationsDialog = false }) {
                    Text("Got it", color = CyberGlowCyan)
                }
            },
        )
    }
}

@Composable
private fun OverallProgressTile(percent: Int, modifier: Modifier = Modifier) {
    CyberBeveledCard(
        modifier = modifier.height(106.dp),
        contentPadding = PaddingValues(8.dp),
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            CircularProgressRing(percent = percent, size = 54.dp)
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Overall",
                style = MaterialTheme.typography.bodySmall,
                color = CyberSilver,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun LessonsVideosTile(
    completedLessons: Int,
    totalLessons: Int,
    watchedVideos: Int,
    totalVideos: Int,
    modifier: Modifier = Modifier,
) {
    CyberBeveledCard(
        modifier = modifier.height(106.dp),
        contentPadding = PaddingValues(8.dp),
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceEvenly,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.CheckCircle,
                    contentDescription = null,
                    tint = CyberEmerald,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.width(4.dp))
                Column {
                    Text(
                        text = "$completedLessons / $totalLessons",
                        style = MaterialTheme.typography.labelLarge,
                        color = CyberSilver,
                        maxLines = 1,
                    )
                    Text(
                        text = "Lessons",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                    )
                }
            }
            HorizontalDivider(color = CyberBorderBlue.copy(alpha = 0.5f))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.PlayCircle,
                    contentDescription = null,
                    tint = CyberElectricBlue,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.width(4.dp))
                Column {
                    Text(
                        text = "$watchedVideos / $totalVideos",
                        style = MaterialTheme.typography.labelLarge,
                        color = CyberSilver,
                        maxLines = 1,
                    )
                    Text(
                        text = "Videos",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

@Composable
private fun QuizScoreTile(scorePercent: Int, modifier: Modifier = Modifier) {
    CyberBeveledCard(
        modifier = modifier.height(106.dp),
        contentPadding = PaddingValues(8.dp),
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Icon(
                imageVector = Icons.Filled.EmojiEvents,
                contentDescription = "Quiz score",
                tint = CyberGold,
                modifier = Modifier.size(28.dp),
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "$scorePercent%",
                style = MaterialTheme.typography.titleLarge,
                color = CyberSilver,
                maxLines = 1,
            )
            Text(
                text = "Quiz Score",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun LabsProgressTile(completedLabs: Int, totalLabs: Int, modifier: Modifier = Modifier) {
    CyberBeveledCard(
        modifier = modifier.height(106.dp),
        contentPadding = PaddingValues(8.dp),
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Icon(
                imageVector = Icons.Filled.Science,
                contentDescription = "Practical labs",
                tint = CyberGlowCyan,
                modifier = Modifier.size(28.dp),
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "$completedLabs / $totalLabs",
                style = MaterialTheme.typography.titleLarge,
                color = CyberSilver,
                maxLines = 1,
            )
            Text(
                text = "Labs",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
            )
        }
    }
}

private data class DashboardGridTileData(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val accent: Color,
    val testTag: String,
    val onClick: () -> Unit,
)

@Composable
private fun DashboardActionTile(
    data: DashboardGridTileData,
    modifier: Modifier = Modifier,
) {
    CyberBeveledCard(
        modifier = modifier
            .height(122.dp)
            .minimumInteractiveComponentSize()
            .testTag(data.testTag),
        onClick = data.onClick,
        contentPadding = PaddingValues(10.dp),
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(
                        Brush.radialGradient(
                            colors = listOf(data.accent.copy(alpha = 0.22f), CyberVoid.copy(alpha = 0.6f))
                        )
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = data.icon,
                    contentDescription = data.title,
                    tint = data.accent,
                    modifier = Modifier.size(30.dp),
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = data.title,
                        style = MaterialTheme.typography.titleSmall,
                        color = CyberSilver,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = data.subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    tint = CyberGlowCyan,
                    modifier = Modifier.size(16.dp),
                )
            }
        }
    }
}
