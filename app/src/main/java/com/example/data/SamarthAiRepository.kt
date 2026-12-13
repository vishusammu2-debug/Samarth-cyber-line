package com.example.data

import android.util.Log
import com.example.model.AiChatMessage
import com.example.model.AppLanguage
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

class SamarthAiRepository {

    companion object {
        private const val TAG = "SamarthAiRepo"
        private const val PRIMARY_MODEL = "gemini-4-hydrogen"
        private const val FALLBACK_MODEL = "gemini-3.5-flash-lite"
        private const val PRIMARY_TIMEOUT_MS = 25_000L
        private const val FALLBACK_TIMEOUT_MS = 35_000L

        private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
        private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
        private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
            "unavailable",
            "overloaded",
            "high demand",
            "resource exhausted",
            "resource_exhausted",
            "quota",
            "rate limit",
            "too many requests",
            "deadline exceeded",
        )
    }

    private val quizSchema = Schema.obj(
        properties = mapOf(
            "topicTitle" to Schema.string(description = "Title of the generated cybersecurity quiz"),
            "questions" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "question" to Schema.string(description = "Clear cybersecurity multiple-choice question"),
                        "options" to Schema.array(
                            items = Schema.string(),
                            description = "Exactly 4 concise answer choices",
                        ),
                        "correctIndex" to Schema.integer(description = "Zero-based index (0 to 3) of the correct option"),
                        "explanation" to Schema.string(description = "Brief defensive explanation of why the answer is correct"),
                    )
                ),
                description = "List of 4 cybersecurity quiz questions",
            ),
        ),
    )

    private fun buildChatModel(
        modelName: String,
        level: ThinkingLevel,
        systemPrompt: String,
    ): GenerativeModel = Firebase.ai.generativeModel(
        modelName = modelName,
        generationConfig = generationConfig {
            thinkingConfig = thinkingConfig {
                thinkingLevel = level
            }
        },
        systemInstruction = content { text(systemPrompt) },
    )

    private fun quizConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = quizSchema
        maxOutputTokens = 4096
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private val primaryQuizModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = PRIMARY_MODEL,
            generationConfig = quizConfig(ThinkingLevel.LOW),
            systemInstruction = content {
                text("You are an educator creating safe, defensive cybersecurity multiple-choice quizzes for students in the SAMARTH learning app.")
            },
        )
    }

    private val fallbackQuizModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = FALLBACK_MODEL,
            generationConfig = quizConfig(ThinkingLevel.MINIMAL),
            systemInstruction = content {
                text("You are an educator creating safe, defensive cybersecurity multiple-choice quizzes for students in the SAMARTH learning app.")
            },
        )
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T,
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient failure; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    suspend fun streamTutorReply(
        studentName: String,
        learningLevel: String,
        language: AppLanguage,
        persona: TutorPersona,
        history: List<AiChatMessage>,
        userMessage: String,
        onPartialText: (String) -> Unit,
    ): String {
        val safeStudentName = studentName.trim().ifBlank { "Student" }
        val langInstruction = when (language) {
            AppLanguage.English -> "Respond in clear, friendly English."
            AppLanguage.Hindi -> "Respond in clear, simple Hindi (Devanagari script), keeping technical cyber terms readable."
            AppLanguage.Hinglish -> "Respond in natural, beginner-friendly Hinglish (Roman Hindi + English technical terms)."
        }
        val systemInstruction = """
            ${persona.systemPrompt}
            The registered student's name is "$safeStudentName" and their current learning level is "$learningLevel".
            App branding is SAMARTH (never confuse SAMARTH with the student's personal name).
            Address the student respectfully as $safeStudentName when natural.
            $langInstruction
            Keep explanations structured, practical, concise, and strictly defensive/educational.
        """.trimIndent()

        val primary = buildChatModel(PRIMARY_MODEL, ThinkingLevel.LOW, systemInstruction)
        val fallback = buildChatModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL, systemInstruction)

        val chatHistory: List<Content> = history
            .filter { it.tutorId == persona.id }
            .takeLast(12)
            .map { msg ->
                val role = if (msg.role == "model") "model" else "user"
                content(role) { text(msg.content) }
            }

        return runWithFallback(primary, fallback) { model ->
            val chat = model.startChat(history = chatHistory)
            val buffer = StringBuilder()
            chat.sendMessageStream(userMessage).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                    onPartialText(buffer.toString())
                }
            }
            val result = buffer.toString().trim()
            if (result.isEmpty()) {
                throw IllegalStateException("AI tutor returned an empty response.")
            }
            result
        }
    }

    suspend fun generateCustomQuiz(
        topicName: String,
        learningLevel: String,
        language: AppLanguage,
    ): QuizTopic {
        val langNote = when (language) {
            AppLanguage.English -> "Write questions and explanations in English."
            AppLanguage.Hindi -> "Write questions and explanations in simple Hindi (Devanagari)."
            AppLanguage.Hinglish -> "Write questions and explanations in simple Hinglish."
        }
        val prompt = """
            Generate a 4-question multiple-choice cybersecurity quiz on the topic: "$topicName".
            Target difficulty level: $learningLevel.
            Include practical digital defense scenarios (such as phishing, UPI/payment safety, passwords, network security, or secure apps).
            Each question must have exactly 4 options and a valid correctIndex (0..3).
            $langNote
        """.trimIndent()

        val jsonString = runWithFallback(primaryQuizModel, fallbackQuizModel) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString()
        }

        if (jsonString.isBlank()) {
            throw IllegalStateException("AI returned empty quiz JSON.")
        }

        val root = JSONObject(jsonString)
        val title = root.optString("topicTitle", topicName).ifBlank { topicName }
        val qArr = root.getJSONArray("questions")
        val questions = (0 until qArr.length()).mapNotNull { idx ->
            val qObj = qArr.getJSONObject(idx)
            val questionText = qObj.optString("question").trim()
            val optsArr = qObj.getJSONArray("options")
            val options = (0 until optsArr.length()).map { optsArr.getString(it).trim() }
            if (questionText.isBlank() || options.size < 2) return@mapNotNull null
            val correctIdx = qObj.optInt("correctIndex", 0).coerceIn(0, options.lastIndex)
            val explanation = qObj.optString("explanation", "Review the cybersecurity principle behind this question.")
            QuizQuestion(
                question = questionText,
                options = options,
                correctIndex = correctIdx,
                explanation = explanation,
            )
        }
        if (questions.isEmpty()) {
            throw IllegalStateException("Generated quiz contained no valid questions.")
        }
        return QuizTopic(
            id = "ai_${topicName.lowercase().replace(Regex("[^a-z0-9]+"), "_").take(30)}",
            title = title,
            subtitle = "AI-Generated • $learningLevel",
            questions = questions,
        )
    }
}
