package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.SamarthAiRepository
import com.example.data.SamarthRepository
import com.example.firebase.authStateFlow
import com.example.firebase.configureAppCheck
import com.example.model.UiState
import com.example.model.UserProfile
import com.example.ui.components.CyberBackground
import com.example.ui.components.SamarthBottomBar
import com.example.ui.components.SamarthTab
import com.example.ui.screens.AiChatScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.CertificatesScreen
import com.example.ui.screens.FourDTutorsScreen
import com.example.ui.screens.HomeDashboardScreen
import com.example.ui.screens.LearnHubScreen
import com.example.ui.screens.LearnSubSection
import com.example.ui.screens.PracticalLabsScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.theme.CyberCoral
import com.example.ui.theme.CyberGlowCyan
import com.example.ui.theme.CyberSilver
import com.example.ui.theme.CyberVoid
import com.example.ui.theme.SamarthTheme
import com.example.viewmodel.SamarthViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.auth

private enum class SecondaryOverlay {
    NONE,
    FOUR_D_TUTORS,
    CERTIFICATES,
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Mandatory Step 1: Configure Firebase App Check with launch intent before Compose UI / ViewModels
        configureAppCheck(this, intent)

        enableEdgeToEdge()
        setContent {
            SamarthTheme {
                SamarthAppRoot()
            }
        }
    }
}

@Composable
fun SamarthAppRoot() {
    val auth = remember { Firebase.auth }
    val currentUser by auth.authStateFlow().collectAsStateWithLifecycle(initialValue = auth.currentUser)
    val user = currentUser

    if (user == null) {
        AuthScreen(onAuthSuccess = {})
    } else {
        key(user.uid) {
            AuthenticatedSamarthShell(currentUserId = user.uid)
        }
    }
}

@Composable
private fun AuthenticatedSamarthShell(currentUserId: String) {
    val vm: SamarthViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                SamarthViewModel(
                    repository = SamarthRepository(app.applicationContext),
                    aiRepository = SamarthAiRepository(),
                    currentUserId = currentUserId,
                )
            }
        },
    )

    val profileState by vm.profileState.collectAsStateWithLifecycle()
    val initError by vm.initError.collectAsStateWithLifecycle()
    val quizAttemptsState by vm.quizAttemptsState.collectAsStateWithLifecycle()
    val certificatesState by vm.certificatesState.collectAsStateWithLifecycle()
    val chatMessagesState by vm.chatMessagesState.collectAsStateWithLifecycle()

    val activeTutorId by vm.activeTutorId.collectAsStateWithLifecycle()
    val streamingReply by vm.streamingReply.collectAsStateWithLifecycle()
    val isAiGenerating by vm.isAiGenerating.collectAsStateWithLifecycle()
    val aiErrorMessage by vm.aiErrorMessage.collectAsStateWithLifecycle()

    val activeAiQuiz by vm.activeAiQuiz.collectAsStateWithLifecycle()
    val isGeneratingQuiz by vm.isGeneratingQuiz.collectAsStateWithLifecycle()
    val quizErrorMessage by vm.quizErrorMessage.collectAsStateWithLifecycle()
    val toastMessage by vm.toastMessage.collectAsStateWithLifecycle()

    var currentTab by rememberSaveable(currentUserId) { mutableStateOf(SamarthTab.HOME) }
    var learnSubSection by rememberSaveable(currentUserId) { mutableStateOf(LearnSubSection.VIDEO_THEORY) }
    var overlay by rememberSaveable(currentUserId) { mutableStateOf(SecondaryOverlay.NONE) }

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(toastMessage) {
        val msg = toastMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            vm.consumeToast()
        }
    }

    CyberBackground {
        Scaffold(
            containerColor = Color.Transparent,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (overlay == SecondaryOverlay.NONE) {
                    SamarthBottomBar(
                        currentTab = currentTab,
                        onSelectTab = { tab ->
                            overlay = SecondaryOverlay.NONE
                            currentTab = tab
                        },
                    )
                }
            },
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = innerPadding.calculateBottomPadding()),
            ) {
                when (val pState = profileState) {
                    is UiState.Loading -> {
                        if (initError != null) {
                            ErrorFallbackView(
                                message = initError.orEmpty(),
                                onRetry = { vm.ensureProfile() },
                            )
                        } else {
                            LoadingProfileView()
                        }
                    }

                    is UiState.Error -> {
                        ErrorFallbackView(
                            message = pState.message,
                            onRetry = { vm.ensureProfile() },
                        )
                    }

                    is UiState.Success -> {
                        val profile: UserProfile = pState.data
                        val earnedCertificates = (certificatesState as? UiState.Success)?.data.orEmpty()
                        val quizAttempts = (quizAttemptsState as? UiState.Success)?.data.orEmpty()
                        val chatMessages = (chatMessagesState as? UiState.Success)?.data.orEmpty()

                        when (overlay) {
                            SecondaryOverlay.FOUR_D_TUTORS -> {
                                FourDTutorsScreen(
                                    profile = profile,
                                    onStartTutorSession = { tutorId ->
                                        vm.selectTutor(tutorId)
                                        overlay = SecondaryOverlay.NONE
                                        currentTab = SamarthTab.AI_CHAT
                                    },
                                    onBack = { overlay = SecondaryOverlay.NONE },
                                )
                            }

                            SecondaryOverlay.CERTIFICATES -> {
                                CertificatesScreen(
                                    profile = profile,
                                    earnedCertificates = earnedCertificates,
                                    onBack = { overlay = SecondaryOverlay.NONE },
                                )
                            }

                            SecondaryOverlay.NONE -> {
                                when (currentTab) {
                                    SamarthTab.HOME -> {
                                        HomeDashboardScreen(
                                            profile = profile,
                                            earnedCertificatesCount = earnedCertificates.size,
                                            onEditProfileClick = { currentTab = SamarthTab.PROFILE },
                                            onAskAiClick = {
                                                vm.selectTutor("samarth_ai")
                                                currentTab = SamarthTab.AI_CHAT
                                            },
                                            onOpen4DTutors = { overlay = SecondaryOverlay.FOUR_D_TUTORS },
                                            onOpenVideoTheory = {
                                                learnSubSection = LearnSubSection.VIDEO_THEORY
                                                currentTab = SamarthTab.LEARN
                                            },
                                            onOpenPracticalLabs = { currentTab = SamarthTab.LABS },
                                            onOpenChallenges = {
                                                learnSubSection = LearnSubSection.CHALLENGES
                                                currentTab = SamarthTab.LEARN
                                            },
                                            onOpenQuizzes = {
                                                learnSubSection = LearnSubSection.QUIZZES
                                                currentTab = SamarthTab.LEARN
                                            },
                                            onOpenCertificates = { overlay = SecondaryOverlay.CERTIFICATES },
                                            onLanguageSelected = { vm.setLanguage(it) },
                                            onOfflineModeToggled = { vm.setOfflineMode(it) },
                                        )
                                    }

                                    SamarthTab.AI_CHAT -> {
                                        AiChatScreen(
                                            profile = profile,
                                            activeTutorId = activeTutorId,
                                            messages = chatMessages,
                                            streamingReply = streamingReply,
                                            isGenerating = isAiGenerating,
                                            errorMessage = aiErrorMessage,
                                            onSelectTutor = { vm.selectTutor(it) },
                                            onSendMessage = { vm.sendChatMessage(it) },
                                            onClearHistory = { vm.clearChatHistory() },
                                        )
                                    }

                                    SamarthTab.LEARN -> {
                                        LearnHubScreen(
                                            profile = profile,
                                            initialSection = learnSubSection,
                                            quizAttempts = quizAttempts,
                                            activeAiQuiz = activeAiQuiz,
                                            isGeneratingQuiz = isGeneratingQuiz,
                                            quizErrorMessage = quizErrorMessage,
                                            onCompleteModule = { vm.completeModule(it) },
                                            onCompleteChallenge = { vm.completeChallenge(it) },
                                            onSubmitQuiz = { id, title, correct, total, ai ->
                                                vm.submitQuizResult(id, title, correct, total, ai)
                                            },
                                            onGenerateAiQuiz = { vm.generateAiQuiz(it) },
                                            onClearAiQuiz = { vm.clearAiQuiz() },
                                            onOpenCertificates = { overlay = SecondaryOverlay.CERTIFICATES },
                                        )
                                    }

                                    SamarthTab.LABS -> {
                                        PracticalLabsScreen(
                                            profile = profile,
                                            onLabPassed = { vm.completeLab(it) },
                                        )
                                    }

                                    SamarthTab.PROFILE -> {
                                        ProfileScreen(
                                            profile = profile,
                                            earnedCertificatesCount = earnedCertificates.size,
                                            onSaveIdentity = { name, phone, avatarId, photoUri ->
                                                vm.saveProfileIdentity(name, phone, avatarId, photoUri)
                                            },
                                            onLanguageSelected = { vm.setLanguage(it) },
                                            onOfflineModeToggled = { vm.setOfflineMode(it) },
                                            onOpenCertificates = { overlay = SecondaryOverlay.CERTIFICATES },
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

@Composable
private fun LoadingProfileView() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            CircularProgressIndicator(color = CyberGlowCyan)
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = "Loading student profile...",
                style = MaterialTheme.typography.bodyLarge,
                color = CyberSilver,
            )
        }
    }
}

@Composable
private fun ErrorFallbackView(
    message: String,
    onRetry: () -> Unit,
) {
    Box(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            shape = MaterialTheme.shapes.large,
            color = CyberCoral.copy(alpha = 0.14f),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = "Unable to sync SAMARTH profile",
                    style = MaterialTheme.typography.titleLarge,
                    color = CyberCoral,
                )
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = CyberSilver,
                )
                Row {
                    Button(
                        onClick = onRetry,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CyberGlowCyan,
                            contentColor = CyberVoid,
                        ),
                    ) {
                        Text("Retry")
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                }
            }
        }
    }
}
