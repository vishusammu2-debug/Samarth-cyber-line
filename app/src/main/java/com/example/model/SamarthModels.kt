package com.example.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import kotlin.math.roundToInt

enum class AppLanguage(val label: String, val nativeLabel: String) {
    English("English", "English"),
    Hindi("Hindi", "हिन्दी"),
    Hinglish("Hinglish", "Hinglish");

    companion object {
        fun fromStored(raw: String?): AppLanguage =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: English
    }
}

enum class LearningLevel(val label: String, val minXp: Int, val nextLevelXp: Int?) {
    Beginner("Beginner", 0, 300),
    Defender("Defender", 300, 700),
    Analyst("Analyst", 700, 1200),
    CyberExpert("Cyber Expert", 1200, null);

    companion object {
        fun fromXp(xp: Int): LearningLevel = when {
            xp >= 1200 -> CyberExpert
            xp >= 700 -> Analyst
            xp >= 300 -> Defender
            else -> Beginner
        }

        fun fromStored(raw: String?): LearningLevel =
            entries.firstOrNull { it.label.equals(raw, ignoreCase = true) || it.name.equals(raw, ignoreCase = true) }
                ?: Beginner
    }
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    val userId: String = "",
    val displayName: String = "",
    val email: String = "",
    val phone: String = "",
    val avatarId: String = "cyber_shield",
    val photoUri: String? = null,
    val language: String = AppLanguage.English.name,
    val offlineModeEnabled: Boolean = true,
    val xpPoints: Int = 0,
    val learningLevel: String = LearningLevel.Beginner.label,
    val completedLessonIds: List<String> = emptyList(),
    val watchedVideoIds: List<String> = emptyList(),
    val completedLabIds: List<String> = emptyList(),
    val completedChallengeIds: List<String> = emptyList(),
    val totalQuizzesTaken: Int = 0,
    val averageQuizScore: Int = 0,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    fun resolvedStudentName(): String = displayName.trim()

    fun greetingHeadline(): String {
        val name = resolvedStudentName()
        return if (name.isNotEmpty()) {
            "Welcome Back, $name!"
        } else {
            "Welcome, Student!"
        }
    }

    fun tutorGreetingName(): String {
        val name = resolvedStudentName()
        return if (name.isNotEmpty()) name else "Student"
    }

    fun certificateDisplayName(): String {
        val name = resolvedStudentName()
        return if (name.isNotEmpty()) name else "Student"
    }

    fun currentLanguage(): AppLanguage = AppLanguage.fromStored(language)

    fun currentTier(): LearningLevel = LearningLevel.fromXp(xpPoints)

    fun overallProgressPercent(
        totalLessons: Int,
        totalVideos: Int,
        totalLabs: Int,
        totalChallenges: Int,
    ): Int {
        val totalItems = (totalLessons + totalVideos + totalLabs + totalChallenges).coerceAtLeast(1)
        val completed = completedLessonIds.distinct().size +
            watchedVideoIds.distinct().size +
            completedLabIds.distinct().size +
            completedChallengeIds.distinct().size
        return ((completed.toFloat() / totalItems.toFloat()) * 100f)
            .roundToInt()
            .coerceIn(0, 100)
    }
}

@Keep
@IgnoreExtraProperties
data class QuizAttempt(
    @DocumentId val id: String = "",
    val userId: String = "",
    val topicId: String = "",
    val topicTitle: String = "",
    val scorePercent: Int = 0,
    val correctCount: Int = 0,
    val totalQuestions: Int = 1,
    val aiGenerated: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class CertificateRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val trackId: String = "",
    val trackTitle: String = "",
    val recipientName: String = "",
    val scorePercent: Int = 0,
    val credentialCode: String = "",
    @ServerTimestamp val issuedAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class AiChatMessage(
    @DocumentId val id: String = "",
    val userId: String = "",
    val role: String = "user",
    val tutorId: String = "samarth_ai",
    val content: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
)

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}
