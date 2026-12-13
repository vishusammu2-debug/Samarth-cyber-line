package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.CurriculumCatalog
import com.example.data.CyberChallenge
import com.example.data.CyberLab
import com.example.data.CyberModule
import com.example.data.QuizTopic
import com.example.data.SamarthAiRepository
import com.example.data.SamarthRepository
import com.example.data.TutorPersonaId
import com.example.model.AiChatMessage
import com.example.model.AppLanguage
import com.example.model.CertificateRecord
import com.example.model.QuizAttempt
import com.example.model.UiState
import com.example.model.UserProfile
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SamarthViewModel(
    private val repository: SamarthRepository,
    private val aiRepository: SamarthAiRepository,
    private val currentUserId: String,
) : ViewModel() {

    companion object {
        private const val TAG = "SamarthVM"
        private const val STOP_TIMEOUT_MS = 5000L
    }

    private val _initError = MutableStateFlow<String?>(null)
    val initError: StateFlow<String?> = _initError.asStateFlow()

    val profileState: StateFlow<UiState<UserProfile>> = repository.observeProfile(currentUserId)
        .map<UserProfile?, UiState<UserProfile>> { profile ->
            if (profile != null) {
                UiState.Success(profile)
            } else {
                UiState.Loading
            }
        }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val root = firestoreError ?: error
            Log.w(TAG, "Profile stream error", root)
            emit(UiState.Error(root.message ?: "Unable to load student profile"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
            initialValue = UiState.Loading,
        )

    val quizAttemptsState: StateFlow<UiState<List<QuizAttempt>>> = repository.observeQuizAttempts(currentUserId)
        .map<List<QuizAttempt>, UiState<List<QuizAttempt>>> { UiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val root = firestoreError ?: error
            emit(UiState.Error(root.message ?: "Unable to load quiz history"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
            initialValue = UiState.Loading,
        )

    val certificatesState: StateFlow<UiState<List<CertificateRecord>>> = repository.observeCertificates(currentUserId)
        .map<List<CertificateRecord>, UiState<List<CertificateRecord>>> { UiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val root = firestoreError ?: error
            emit(UiState.Error(root.message ?: "Unable to load certificates"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
            initialValue = UiState.Loading,
        )

    val chatMessagesState: StateFlow<UiState<List<AiChatMessage>>> = repository.observeChatMessages(currentUserId)
        .map<List<AiChatMessage>, UiState<List<AiChatMessage>>> { UiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val root = firestoreError ?: error
            emit(UiState.Error(root.message ?: "Unable to load AI chat history"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
            initialValue = UiState.Loading,
        )

    private val _activeTutorId = MutableStateFlow(TutorPersonaId.SAMARTH_AI.id)
    val activeTutorId: StateFlow<String> = _activeTutorId.asStateFlow()

    private val _streamingReply = MutableStateFlow<String?>(null)
    val streamingReply: StateFlow<String?> = _streamingReply.asStateFlow()

    private val _isAiGenerating = MutableStateFlow(false)
    val isAiGenerating: StateFlow<Boolean> = _isAiGenerating.asStateFlow()

    private val _aiErrorMessage = MutableStateFlow<String?>(null)
    val aiErrorMessage: StateFlow<String?> = _aiErrorMessage.asStateFlow()

    private val _activeAiQuiz = MutableStateFlow<QuizTopic?>(null)
    val activeAiQuiz: StateFlow<QuizTopic?> = _activeAiQuiz.asStateFlow()

    private val _isGeneratingQuiz = MutableStateFlow(false)
    val isGeneratingQuiz: StateFlow<Boolean> = _isGeneratingQuiz.asStateFlow()

    private val _quizErrorMessage = MutableStateFlow<String?>(null)
    val quizErrorMessage: StateFlow<String?> = _quizErrorMessage.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    init {
        ensureProfile()
    }

    fun ensureProfile() {
        viewModelScope.launch {
            _initError.value = null
            val res = repository.ensureProfileInitialized(currentUserId)
            res.onFailure { err ->
                _initError.value = err.localizedMessage ?: "Failed to initialize student profile"
            }
        }
    }

    fun consumeToast() {
        _toastMessage.value = null
    }

    fun selectTutor(tutorId: String) {
        _activeTutorId.value = tutorId
        _aiErrorMessage.value = null
    }

    fun saveProfileIdentity(
        displayName: String,
        phone: String,
        avatarId: String,
        photoUri: String?,
    ) {
        viewModelScope.launch {
            val res = repository.updateProfileIdentity(
                userId = currentUserId,
                displayName = displayName,
                phone = phone,
                avatarId = avatarId,
                photoUri = photoUri,
            )
            _toastMessage.value = if (res.isSuccess) {
                "Profile updated"
            } else {
                res.exceptionOrNull()?.localizedMessage ?: "Could not save profile"
            }
        }
    }

    fun setLanguage(language: AppLanguage) {
        viewModelScope.launch {
            val res = repository.updateLanguage(currentUserId, language)
            if (res.isFailure) {
                _toastMessage.value = res.exceptionOrNull()?.localizedMessage ?: "Failed to update language"
            }
        }
    }

    fun setOfflineMode(enabled: Boolean) {
        viewModelScope.launch {
            val res = repository.updateOfflineMode(currentUserId, enabled)
            _toastMessage.value = if (res.isSuccess) {
                if (enabled) "Offline cache enabled for lessons & profile"
                else "Offline cache paused"
            } else {
                res.exceptionOrNull()?.localizedMessage ?: "Failed to update offline mode"
            }
        }
    }

    fun completeModule(module: CyberModule, watchedVideo: Boolean = true) {
        val currentProfile = (profileState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            val res = repository.recordModuleProgress(
                userId = currentUserId,
                profile = currentProfile,
                lessonId = module.id,
                videoId = if (watchedVideo) module.id else null,
                xpEarned = module.xpReward,
            )
            _toastMessage.value = if (res.isSuccess) {
                "+${module.xpReward} XP • ${module.title} completed!"
            } else {
                res.exceptionOrNull()?.localizedMessage ?: "Failed to save progress"
            }
        }
    }

    fun completeLab(lab: CyberLab) {
        val currentProfile = (profileState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            val res = repository.recordModuleProgress(
                userId = currentUserId,
                profile = currentProfile,
                labId = lab.id,
                xpEarned = lab.xpReward,
            )
            _toastMessage.value = if (res.isSuccess) {
                "+${lab.xpReward} XP • ${lab.title} passed!"
            } else {
                res.exceptionOrNull()?.localizedMessage ?: "Failed to record lab completion"
            }
        }
    }

    fun completeChallenge(challenge: CyberChallenge) {
        val currentProfile = (profileState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            val res = repository.recordModuleProgress(
                userId = currentUserId,
                profile = currentProfile,
                challengeId = challenge.id,
                xpEarned = challenge.xpReward,
            )
            _toastMessage.value = if (res.isSuccess) {
                "+${challenge.xpReward} XP • Challenge cleared!"
            } else {
                res.exceptionOrNull()?.localizedMessage ?: "Failed to save challenge"
            }
        }
    }

    fun submitQuizResult(
        topicId: String,
        topicTitle: String,
        correctCount: Int,
        totalQuestions: Int,
        aiGenerated: Boolean,
    ) {
        val currentProfile = (profileState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            val res = repository.recordQuizAttempt(
                userId = currentUserId,
                profile = currentProfile,
                topicId = topicId,
                topicTitle = topicTitle,
                correctCount = correctCount,
                totalQuestions = totalQuestions,
                aiGenerated = aiGenerated,
            )
            _toastMessage.value = if (res.isSuccess) {
                "Quiz saved ($correctCount/$totalQuestions)"
            } else {
                res.exceptionOrNull()?.localizedMessage ?: "Failed to save quiz score"
            }
        }
    }

    fun sendChatMessage(rawPrompt: String) {
        val prompt = rawPrompt.trim()
        if (prompt.isEmpty() || _isAiGenerating.value) return
        val profile = (profileState.value as? UiState.Success)?.data
        val studentName = profile?.tutorGreetingName() ?: "Student"
        val learningLevel = profile?.learningLevel ?: "Beginner"
        val language = profile?.currentLanguage() ?: AppLanguage.English
        val tutorId = _activeTutorId.value
        val persona = CurriculumCatalog.tutors.firstOrNull { it.id == tutorId }
            ?: CurriculumCatalog.tutors.first()
        val history = (chatMessagesState.value as? UiState.Success)?.data.orEmpty()

        viewModelScope.launch {
            _isAiGenerating.value = true
            _aiErrorMessage.value = null
            _streamingReply.value = ""

            repository.saveChatMessage(
                userId = currentUserId,
                role = "user",
                tutorId = tutorId,
                content = prompt,
            )

            try {
                val finalReply = aiRepository.streamTutorReply(
                    studentName = studentName,
                    learningLevel = learningLevel,
                    language = language,
                    persona = persona,
                    history = history,
                    userMessage = prompt,
                    onPartialText = { partial ->
                        _streamingReply.value = partial
                    },
                )
                repository.saveChatMessage(
                    userId = currentUserId,
                    role = "model",
                    tutorId = tutorId,
                    content = finalReply,
                )
                _streamingReply.value = null
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "AI tutor timed out", e)
                _streamingReply.value = null
                _aiErrorMessage.value = "SAMARTH AI timed out. Check your connection and try again."
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI tutor failed", e)
                _streamingReply.value = null
                _aiErrorMessage.value = e.localizedMessage ?: "SAMARTH AI request failed."
            } finally {
                _isAiGenerating.value = false
            }
        }
    }

    fun clearChatHistory() {
        viewModelScope.launch {
            val res = repository.clearChatHistory(currentUserId)
            _toastMessage.value = if (res.isSuccess) {
                "Conversation cleared"
            } else {
                res.exceptionOrNull()?.localizedMessage ?: "Unable to clear history"
            }
        }
    }

    fun generateAiQuiz(topic: String) {
        val cleanTopic = topic.trim().ifBlank { "UPI & Phishing Safety" }
        if (_isGeneratingQuiz.value) return
        val profile = (profileState.value as? UiState.Success)?.data
        val level = profile?.learningLevel ?: "Beginner"
        val language = profile?.currentLanguage() ?: AppLanguage.English

        viewModelScope.launch {
            _isGeneratingQuiz.value = true
            _quizErrorMessage.value = null
            try {
                val generated = aiRepository.generateCustomQuiz(
                    topicName = cleanTopic,
                    learningLevel = level,
                    language = language,
                )
                _activeAiQuiz.value = generated
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Quiz generation timed out", e)
                _quizErrorMessage.value = "Quiz generation timed out. Please try again."
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Quiz generation failed", e)
                _quizErrorMessage.value = e.localizedMessage ?: "Failed to generate AI quiz."
            } finally {
                _isGeneratingQuiz.value = false
            }
        }
    }

    fun clearAiQuiz() {
        _activeAiQuiz.value = null
        _quizErrorMessage.value = null
    }
}
