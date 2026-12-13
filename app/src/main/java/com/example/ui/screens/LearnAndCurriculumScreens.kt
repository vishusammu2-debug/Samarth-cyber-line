package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CurriculumCatalog
import com.example.data.CyberChallenge
import com.example.data.CyberModule
import com.example.data.QuizTopic
import com.example.model.CertificateRecord
import com.example.model.QuizAttempt
import com.example.model.UserProfile
import com.example.ui.components.CyberBeveledCard
import com.example.ui.components.IndiaFlagPill
import com.example.ui.theme.CyberBorderBlue
import com.example.ui.theme.CyberCoral
import com.example.ui.theme.CyberDeepNavy
import com.example.ui.theme.CyberElectricBlue
import com.example.ui.theme.CyberEmerald
import com.example.ui.theme.CyberGlowCyan
import com.example.ui.theme.CyberGold
import com.example.ui.theme.CyberPanelDark
import com.example.ui.theme.CyberPanelElevated
import com.example.ui.theme.CyberSilver
import com.example.ui.theme.CyberVoid

enum class LearnSubSection(val label: String) {
    VIDEO_THEORY("Video Theory"),
    CHALLENGES("Challenges"),
    QUIZZES("Quizzes"),
}

@Composable
fun LearnHubScreen(
    profile: UserProfile,
    initialSection: LearnSubSection,
    quizAttempts: List<QuizAttempt>,
    activeAiQuiz: QuizTopic?,
    isGeneratingQuiz: Boolean,
    quizErrorMessage: String?,
    onCompleteModule: (CyberModule) -> Unit,
    onCompleteChallenge: (CyberChallenge) -> Unit,
    onSubmitQuiz: (topicId: String, topicTitle: String, correctCount: Int, totalQuestions: Int, aiGenerated: Boolean) -> Unit,
    onGenerateAiQuiz: (String) -> Unit,
    onClearAiQuiz: () -> Unit,
    onOpenCertificates: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var selectedSection by rememberSaveable(initialSection) { mutableStateOf(initialSection) }
    var activeModule by remember { mutableStateOf<CyberModule?>(null) }
    var activeChallenge by remember { mutableStateOf<CyberChallenge?>(null) }
    var activeQuiz by remember { mutableStateOf<QuizTopic?>(null) }
    var activeQuizIsAi by remember { mutableStateOf(false) }

    val runningQuiz = activeAiQuiz ?: activeQuiz
    val runningIsAi = activeAiQuiz != null || activeQuizIsAi

    if (activeModule != null) {
        BackHandler { activeModule = null }
        ModuleDetailView(
            module = activeModule!!,
            isCompleted = activeModule!!.id in profile.completedLessonIds,
            onMarkCompleted = {
                onCompleteModule(activeModule!!)
                activeModule = null
            },
            onBack = { activeModule = null },
        )
        return
    }

    if (activeChallenge != null) {
        BackHandler { activeChallenge = null }
        ChallengeRunnerView(
            challenge = activeChallenge!!,
            onCompleted = {
                onCompleteChallenge(activeChallenge!!)
                activeChallenge = null
            },
            onBack = { activeChallenge = null },
        )
        return
    }

    if (runningQuiz != null) {
        BackHandler {
            activeQuiz = null
            onClearAiQuiz()
        }
        QuizRunnerView(
            topic = runningQuiz,
            aiGenerated = runningIsAi,
            onFinish = { correct, total ->
                onSubmitQuiz(runningQuiz.id, runningQuiz.title, correct, total, runningIsAi)
                activeQuiz = null
                activeQuizIsAi = false
                onClearAiQuiz()
            },
            onBack = {
                activeQuiz = null
                activeQuizIsAi = false
                onClearAiQuiz()
            },
        )
        return
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(
            modifier = Modifier.widthIn(max = 760.dp).fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Cyber Learning Hub",
                        style = MaterialTheme.typography.headlineMedium,
                        color = CyberGlowCyan,
                    )
                    Text(
                        text = "Personalized track for ${profile.tutorGreetingName()} • ${profile.learningLevel}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                OutlinedButton(
                    onClick = onOpenCertificates,
                    border = BorderStroke(1.dp, CyberGold.copy(alpha = 0.7f)),
                ) {
                    Icon(
                        imageVector = Icons.Filled.WorkspacePremium,
                        contentDescription = null,
                        tint = CyberGold,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Certificates", color = CyberGold)
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                LearnSubSection.entries.forEach { section ->
                    val selected = selectedSection == section
                    FilterChip(
                        selected = selected,
                        onClick = { selectedSection = section },
                        label = { Text(section.label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = CyberElectricBlue,
                            selectedLabelColor = Color.White,
                            containerColor = CyberPanelDark,
                            labelColor = CyberSilver,
                        ),
                    )
                }
            }

            when (selectedSection) {
                LearnSubSection.VIDEO_THEORY -> {
                    CurriculumCatalog.modules.forEach { module ->
                        val completed = module.id in profile.completedLessonIds
                        CyberBeveledCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("module_${module.id}"),
                            onClick = { activeModule = module },
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Filled.VideoLibrary,
                                        contentDescription = null,
                                        tint = if (completed) CyberEmerald else CyberGlowCyan,
                                        modifier = Modifier.size(26.dp),
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = module.title,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = CyberSilver,
                                        )
                                        Text(
                                            text = "${module.category} • ${module.difficulty} • ${module.durationMinutes} min • +${module.xpReward} XP",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = CyberGlowCyan,
                                        )
                                    }
                                    if (completed) {
                                        Icon(
                                            imageVector = Icons.Filled.CheckCircle,
                                            contentDescription = "Completed",
                                            tint = CyberEmerald,
                                        )
                                    }
                                }
                                Text(
                                    text = module.summary,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }

                LearnSubSection.CHALLENGES -> {
                    CurriculumCatalog.challenges.forEach { challenge ->
                        val completed = challenge.id in profile.completedChallengeIds
                        CyberBeveledCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("challenge_${challenge.id}"),
                            onClick = { activeChallenge = challenge },
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Filled.SportsEsports,
                                        contentDescription = null,
                                        tint = if (completed) CyberEmerald else CyberElectricBlue,
                                        modifier = Modifier.size(26.dp),
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = challenge.title,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = CyberSilver,
                                        )
                                        Text(
                                            text = "${challenge.category} • ${challenge.difficulty} • +${challenge.xpReward} XP",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = CyberGlowCyan,
                                        )
                                    }
                                    if (completed) {
                                        Icon(
                                            imageVector = Icons.Filled.CheckCircle,
                                            contentDescription = "Completed",
                                            tint = CyberEmerald,
                                        )
                                    }
                                }
                                Text(
                                    text = challenge.scenarioBrief,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }

                LearnSubSection.QUIZZES -> {
                    var customTopic by rememberSaveable { mutableStateOf("") }

                    CyberBeveledCard(
                        modifier = Modifier.fillMaxWidth(),
                        borderColor = CyberGlowCyan.copy(alpha = 0.75f),
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Filled.AutoAwesome,
                                    contentDescription = null,
                                    tint = CyberGlowCyan,
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "AI Adaptive Quiz Generator",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = CyberSilver,
                                )
                            }
                            Text(
                                text = "Generate a fresh cybersecurity quiz tailored to ${profile.tutorGreetingName()}'s ${profile.learningLevel} tier using Gemini AI.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            OutlinedTextField(
                                value = customTopic,
                                onValueChange = { customTopic = it },
                                modifier = Modifier.fillMaxWidth().testTag("ai_quiz_topic_input"),
                                label = { Text("Topic (e.g. UPI Safety, Zero Trust, Ransomware)") },
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = CyberGlowCyan,
                                    unfocusedBorderColor = CyberBorderBlue,
                                    focusedContainerColor = CyberDeepNavy,
                                    unfocusedContainerColor = CyberDeepNavy,
                                ),
                            )
                            if (quizErrorMessage != null) {
                                Text(
                                    text = quizErrorMessage,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = CyberCoral,
                                )
                            }
                            Button(
                                onClick = { onGenerateAiQuiz(customTopic) },
                                enabled = !isGeneratingQuiz,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("generate_ai_quiz_button"),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = CyberGlowCyan,
                                    contentColor = CyberVoid,
                                ),
                            ) {
                                if (isGeneratingQuiz) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(20.dp),
                                        color = CyberVoid,
                                        strokeWidth = 2.dp,
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Generating AI Quiz...")
                                } else {
                                    Icon(Icons.Filled.AutoAwesome, contentDescription = null)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Generate Quiz with SAMARTH AI")
                                }
                            }
                        }
                    }

                    CurriculumCatalog.quizTopics.forEach { topic ->
                        CyberBeveledCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("quiz_topic_${topic.id}"),
                            onClick = {
                                activeQuizIsAi = false
                                activeQuiz = topic
                            },
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Quiz,
                                    contentDescription = null,
                                    tint = CyberEmerald,
                                    modifier = Modifier.size(26.dp),
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = topic.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = CyberSilver,
                                    )
                                    Text(
                                        text = "${topic.subtitle} • ${topic.questions.size} questions",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                Icon(
                                    imageVector = Icons.Filled.PlayArrow,
                                    contentDescription = "Start quiz",
                                    tint = CyberGlowCyan,
                                )
                            }
                        }
                    }

                    if (quizAttempts.isNotEmpty()) {
                        Text(
                            text = "Recent Quiz History",
                            style = MaterialTheme.typography.titleMedium,
                            color = CyberSilver,
                            modifier = Modifier.padding(top = 6.dp),
                        )
                        quizAttempts.take(5).forEach { attempt ->
                            CyberBeveledCard(
                                modifier = Modifier.fillMaxWidth(),
                                contentPadding = PaddingValues(12.dp),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = attempt.topicTitle,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = CyberSilver,
                                        )
                                        Text(
                                            text = "${attempt.correctCount}/${attempt.totalQuestions} correct" +
                                                if (attempt.aiGenerated) " • AI Quiz" else "",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                    Text(
                                        text = "${attempt.scorePercent}%",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = if (attempt.scorePercent >= 70) CyberEmerald else CyberGold,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
        }
    }
}

@Composable
private fun ModuleDetailView(
    module: CyberModule,
    isCompleted: Boolean,
    onMarkCompleted: () -> Unit,
    onBack: () -> Unit,
) {
    var activeChapterIdx by rememberSaveable(module.id) { mutableIntStateOf(0) }
    val chapter = module.chapters[activeChapterIdx.coerceIn(0, module.chapters.lastIndex)]

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(
            modifier = Modifier.widthIn(max = 760.dp).fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack, modifier = Modifier.minimumInteractiveComponentSize()) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = CyberSilver)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = module.title,
                        style = MaterialTheme.typography.headlineSmall,
                        color = CyberGlowCyan,
                    )
                    Text(
                        text = "${module.category} • ${module.durationMinutes} min • +${module.xpReward} XP",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            // Interactive Video Theory Lesson Player Card
            CyberBeveledCard(
                modifier = Modifier.fillMaxWidth(),
                borderColor = CyberGlowCyan.copy(alpha = 0.7f),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "CHAPTER ${activeChapterIdx + 1} OF ${module.chapters.size}",
                            style = MaterialTheme.typography.labelMedium,
                            color = CyberGlowCyan,
                        )
                        Text(
                            text = chapter.durationLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = CyberSilver,
                        )
                    }
                    LinearProgressIndicator(
                        progress = { (activeChapterIdx + 1).toFloat() / module.chapters.size.toFloat() },
                        modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
                        color = CyberGlowCyan,
                        trackColor = CyberBorderBlue.copy(alpha = 0.4f),
                    )
                    Text(
                        text = chapter.title,
                        style = MaterialTheme.typography.titleLarge,
                        color = CyberSilver,
                    )
                    Text(
                        text = chapter.explanation,
                        style = MaterialTheme.typography.bodyLarge,
                        color = CyberSilver.copy(alpha = 0.92f),
                    )
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = CyberEmerald.copy(alpha = 0.12f),
                        border = BorderStroke(1.dp, CyberEmerald.copy(alpha = 0.5f)),
                    ) {
                        Text(
                            text = "Key Takeaway: ${chapter.keyTakeaway}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = CyberEmerald,
                            modifier = Modifier.padding(12.dp),
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        OutlinedButton(
                            onClick = { if (activeChapterIdx > 0) activeChapterIdx-- },
                            enabled = activeChapterIdx > 0,
                        ) {
                            Text("Previous")
                        }
                        if (activeChapterIdx < module.chapters.lastIndex) {
                            Button(
                                onClick = { activeChapterIdx++ },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = CyberElectricBlue,
                                    contentColor = Color.White,
                                ),
                            ) {
                                Text("Next Chapter")
                            }
                        }
                    }
                }
            }

            CyberBeveledCard(modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Defense Checklist",
                        style = MaterialTheme.typography.titleMedium,
                        color = CyberGlowCyan,
                    )
                    module.defenseChecklist.forEach { item ->
                        Row(verticalAlignment = Alignment.Top) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = null,
                                tint = CyberEmerald,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = item,
                                style = MaterialTheme.typography.bodyMedium,
                                color = CyberSilver,
                            )
                        }
                    }
                }
            }

            Button(
                onClick = onMarkCompleted,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("complete_module_button"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isCompleted) CyberEmerald else CyberGlowCyan,
                    contentColor = CyberVoid,
                ),
            ) {
                Icon(Icons.Filled.CheckCircle, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (isCompleted) "Completed (+${module.xpReward} XP Recorded)" else "Mark Lesson & Video Complete (+${module.xpReward} XP)",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}

@Composable
private fun ChallengeRunnerView(
    challenge: CyberChallenge,
    onCompleted: () -> Unit,
    onBack: () -> Unit,
) {
    var stageIndex by rememberSaveable(challenge.id) { mutableIntStateOf(0) }
    var selectedOption by rememberSaveable(challenge.id, stageIndex) { mutableStateOf<Int?>(null) }
    val stage = challenge.stages[stageIndex]
    val answeredCorrectly = selectedOption == stage.correctIndex

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(
            modifier = Modifier.widthIn(max = 760.dp).fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack, modifier = Modifier.minimumInteractiveComponentSize()) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = CyberSilver)
                }
                Text(
                    text = challenge.title,
                    style = MaterialTheme.typography.headlineSmall,
                    color = CyberGlowCyan,
                )
            }

            CyberBeveledCard(modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "INCIDENT BRIEF • STAGE ${stageIndex + 1}/${challenge.stages.size}",
                        style = MaterialTheme.typography.labelMedium,
                        color = CyberGold,
                    )
                    Text(
                        text = challenge.scenarioBrief,
                        style = MaterialTheme.typography.bodyMedium,
                        color = CyberSilver,
                    )
                    HorizontalDivider(color = CyberBorderBlue.copy(alpha = 0.5f))
                    Text(
                        text = stage.prompt,
                        style = MaterialTheme.typography.titleMedium,
                        color = CyberGlowCyan,
                    )
                }
            }

            stage.options.forEachIndexed { idx, option ->
                val isSelected = selectedOption == idx
                val border = when {
                    selectedOption == null -> CyberBorderBlue
                    idx == stage.correctIndex -> CyberEmerald
                    isSelected -> CyberCoral
                    else -> CyberBorderBlue.copy(alpha = 0.4f)
                }
                Surface(
                    onClick = { selectedOption = idx },
                    shape = RoundedCornerShape(12.dp),
                    color = if (isSelected) CyberPanelElevated else CyberPanelDark,
                    border = BorderStroke(1.5.dp, border),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = option,
                        style = MaterialTheme.typography.bodyMedium,
                        color = CyberSilver,
                        modifier = Modifier.padding(14.dp),
                    )
                }
            }

            if (selectedOption != null) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = (if (answeredCorrectly) CyberEmerald else CyberCoral).copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, if (answeredCorrectly) CyberEmerald else CyberCoral),
                ) {
                    Text(
                        text = stage.explanation,
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (answeredCorrectly) CyberEmerald else CyberCoral,
                        modifier = Modifier.padding(12.dp),
                    )
                }

                if (answeredCorrectly) {
                    Button(
                        onClick = {
                            if (stageIndex < challenge.stages.lastIndex) {
                                stageIndex++
                            } else {
                                onCompleted()
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(50.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CyberEmerald,
                            contentColor = CyberVoid,
                        ),
                    ) {
                        Text(
                            if (stageIndex < challenge.stages.lastIndex) "Next Stage"
                            else "Claim +${challenge.xpReward} XP"
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun QuizRunnerView(
    topic: QuizTopic,
    aiGenerated: Boolean,
    onFinish: (correctCount: Int, totalQuestions: Int) -> Unit,
    onBack: () -> Unit,
) {
    var qIndex by rememberSaveable(topic.id) { mutableIntStateOf(0) }
    var correctCount by rememberSaveable(topic.id) { mutableIntStateOf(0) }
    var selectedOpt by rememberSaveable(topic.id, qIndex) { mutableStateOf<Int?>(null) }
    var finished by rememberSaveable(topic.id) { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(
            modifier = Modifier.widthIn(max = 760.dp).fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack, modifier = Modifier.minimumInteractiveComponentSize()) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = CyberSilver)
                }
                Column {
                    Text(
                        text = topic.title,
                        style = MaterialTheme.typography.headlineSmall,
                        color = CyberGlowCyan,
                    )
                    Text(
                        text = if (aiGenerated) "AI-Generated Quiz" else topic.subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            if (finished) {
                val pct = ((correctCount.toFloat() / topic.questions.size.toFloat()) * 100).toInt()
                CyberBeveledCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.EmojiEvents,
                            contentDescription = null,
                            tint = CyberGold,
                            modifier = Modifier.size(52.dp),
                        )
                        Text(
                            text = "$pct% Score",
                            style = MaterialTheme.typography.displaySmall,
                            color = CyberGlowCyan,
                        )
                        Text(
                            text = "You answered $correctCount out of ${topic.questions.size} questions correctly.",
                            style = MaterialTheme.typography.bodyLarge,
                            color = CyberSilver,
                            textAlign = TextAlign.Center,
                        )
                        Button(
                            onClick = { onFinish(correctCount, topic.questions.size) },
                            modifier = Modifier.fillMaxWidth().height(50.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = CyberEmerald,
                                contentColor = CyberVoid,
                            ),
                        ) {
                            Text("Save Quiz Score & Claim XP", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            } else {
                val q = topic.questions[qIndex]
                LinearProgressIndicator(
                    progress = { (qIndex + 1).toFloat() / topic.questions.size.toFloat() },
                    modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
                    color = CyberGlowCyan,
                    trackColor = CyberBorderBlue.copy(alpha = 0.4f),
                )
                CyberBeveledCard(modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "QUESTION ${qIndex + 1} OF ${topic.questions.size}",
                            style = MaterialTheme.typography.labelMedium,
                            color = CyberGlowCyan,
                        )
                        Text(
                            text = q.question,
                            style = MaterialTheme.typography.titleMedium,
                            color = CyberSilver,
                        )
                    }
                }

                q.options.forEachIndexed { idx, opt ->
                    val chosen = selectedOpt == idx
                    val border = when {
                        selectedOpt == null -> CyberBorderBlue
                        idx == q.correctIndex -> CyberEmerald
                        chosen -> CyberCoral
                        else -> CyberBorderBlue.copy(alpha = 0.4f)
                    }
                    Surface(
                        onClick = {
                            if (selectedOpt == null) {
                                selectedOpt = idx
                                if (idx == q.correctIndex) correctCount++
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        color = if (chosen) CyberPanelElevated else CyberPanelDark,
                        border = BorderStroke(1.5.dp, border),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = opt,
                            style = MaterialTheme.typography.bodyMedium,
                            color = CyberSilver,
                            modifier = Modifier.padding(14.dp),
                        )
                    }
                }

                if (selectedOpt != null) {
                    val isRight = selectedOpt == q.correctIndex
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = (if (isRight) CyberEmerald else CyberCoral).copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, if (isRight) CyberEmerald else CyberCoral),
                    ) {
                        Text(
                            text = q.explanation,
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (isRight) CyberEmerald else CyberCoral,
                            modifier = Modifier.padding(12.dp),
                        )
                    }
                    Button(
                        onClick = {
                            if (qIndex < topic.questions.lastIndex) {
                                qIndex++
                                selectedOpt = null
                            } else {
                                finished = true
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CyberGlowCyan,
                            contentColor = CyberVoid,
                        ),
                    ) {
                        Text(if (qIndex < topic.questions.lastIndex) "Next Question" else "View Score")
                    }
                }
            }
        }
    }
}

@Composable
fun CertificatesScreen(
    profile: UserProfile,
    earnedCertificates: List<CertificateRecord>,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val verifiedStudentName = profile.certificateDisplayName()
    val completedActivityCount = profile.completedLessonIds.distinct().size +
        profile.completedLabIds.distinct().size +
        profile.completedChallengeIds.distinct().size +
        (if (profile.totalQuizzesTaken > 0) 1 else 0)

    Column(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(
            modifier = Modifier.widthIn(max = 760.dp).fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack, modifier = Modifier.minimumInteractiveComponentSize()) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = CyberSilver)
                }
                Column {
                    Text(
                        text = "SAMARTH Certificates",
                        style = MaterialTheme.typography.headlineMedium,
                        color = CyberGold,
                    )
                    Text(
                        text = "Issued strictly under verified student identity: $verifiedStudentName",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            CurriculumCatalog.certificateTracks.forEach { track ->
                val earned = earnedCertificates.firstOrNull { it.trackId == track.id }
                val unlocked = earned != null || completedActivityCount >= track.requiredCompletedCount

                if (unlocked) {
                    val displayRecipient = verifiedStudentName
                    val credentialCode = earned?.credentialCode
                        ?: "SAM-${profile.userId.take(4).uppercase()}-${track.id.takeLast(4).uppercase()}"
                    val scorePct = earned?.scorePercent ?: maxOf(profile.averageQuizScore, 80)

                    CyberBeveledCard(
                        modifier = Modifier.fillMaxWidth().testTag("certificate_${track.id}"),
                        borderColor = CyberGold,
                        containerBrush = Brush.verticalGradient(
                            listOf(CyberPanelElevated, CyberDeepNavy)
                        ),
                        contentPadding = PaddingValues(18.dp),
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Image(
                                        painter = painterResource(id = R.drawable.img_samarth_logo),
                                        contentDescription = stringResource(R.string.app_name),
                                        modifier = Modifier.size(36.dp).clip(RoundedCornerShape(8.dp)),
                                        contentScale = ContentScale.Crop,
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column {
                                        Text(
                                            text = stringResource(R.string.app_name),
                                            style = MaterialTheme.typography.titleMedium,
                                            color = CyberSilver,
                                        )
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                text = "MADE IN INDIA",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            IndiaFlagPill()
                                        }
                                    }
                                }
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = CyberGold.copy(alpha = 0.16f),
                                    border = BorderStroke(1.dp, CyberGold.copy(alpha = 0.7f)),
                                ) {
                                    Text(
                                        text = track.badgeLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = CyberGold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    )
                                }
                            }

                            HorizontalDivider(color = CyberGold.copy(alpha = 0.35f))

                            Text(
                                text = "CERTIFICATE OF CYBERSECURITY ACHIEVEMENT",
                                style = MaterialTheme.typography.labelMedium,
                                color = CyberGlowCyan,
                                textAlign = TextAlign.Center,
                            )
                            Text(
                                text = "This certifies that",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = displayRecipient,
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = CyberGold,
                                    textAlign = TextAlign.Center,
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Icon(
                                    imageVector = Icons.Filled.Verified,
                                    contentDescription = "Verified recipient",
                                    tint = CyberGlowCyan,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                            Text(
                                text = "has successfully completed",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Text(
                                text = track.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = CyberSilver,
                                textAlign = TextAlign.Center,
                            )
                            Text(
                                text = "Credential ID: $credentialCode • Mastery Score: $scorePct%",
                                style = MaterialTheme.typography.labelSmall,
                                color = CyberEmerald,
                            )
                            Text(
                                text = stringResource(R.string.brand_tagline),
                                style = MaterialTheme.typography.labelSmall,
                                color = CyberGlowCyan,
                            )

                            OutlinedButton(
                                onClick = {
                                    val shareText = "SAMARTH Cybersecurity Certificate\n" +
                                        "Recipient: $displayRecipient\n" +
                                        "Track: ${track.title}\n" +
                                        "Score: $scorePct%\n" +
                                        "Credential ID: $credentialCode\n" +
                                        "SAMARTH — Made in India | Learn. Defend. Protect."
                                    val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(Intent.EXTRA_TEXT, shareText)
                                    }
                                    context.startActivity(Intent.createChooser(sendIntent, "Share Certificate"))
                                },
                                border = BorderStroke(1.dp, CyberGlowCyan),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Icon(Icons.Filled.Share, contentDescription = null, tint = CyberGlowCyan)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Share Verified Certificate", color = CyberGlowCyan)
                            }
                        }
                    }
                } else {
                    val remaining = (track.requiredCompletedCount - completedActivityCount).coerceAtLeast(1)
                    CyberBeveledCard(
                        modifier = Modifier.fillMaxWidth(),
                        borderColor = CyberBorderBlue.copy(alpha = 0.5f),
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.Lock,
                                contentDescription = "Locked certificate",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(28.dp),
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = track.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = CyberSilver,
                                )
                                Text(
                                    text = track.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Complete $remaining more activity/activities to unlock",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = CyberGlowCyan,
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
