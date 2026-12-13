package com.example.data

import android.content.Context
import android.util.Log
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.R
import com.example.firebase.OperationType
import com.example.firebase.handleFirestoreError
import com.example.model.AiChatMessage
import com.example.model.AppLanguage
import com.example.model.CertificateRecord
import com.example.model.LearningLevel
import com.example.model.QuizAttempt
import com.example.model.UserProfile
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.FirebaseFirestoreSettings
import com.google.firebase.firestore.PersistentCacheSettings
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

private val Context.samarthPrefs by preferencesDataStore(name = "samarth_prefs")

class SamarthRepository(
    private val db: FirebaseFirestore,
    private val appContext: Context,
    private val auth: FirebaseAuth = Firebase.auth,
) {
    constructor(context: Context) : this(
        db = createConfiguredFirestore(context),
        appContext = context.applicationContext,
    )

    companion object {
        private const val TAG = "SamarthRepo"
        private val KEY_OFFLINE_CACHE = booleanPreferencesKey("offline_mode_enabled")
        private val KEY_PREFERRED_LANG = stringPreferencesKey("preferred_language")

        fun createConfiguredFirestore(context: Context): FirebaseFirestore {
            val db = FirebaseFirestore.getInstance(
                context.applicationContext.getString(R.string.firestore_database_id)
            )
            try {
                val settings = FirebaseFirestoreSettings.Builder()
                    .setLocalCacheSettings(PersistentCacheSettings.newBuilder().build())
                    .build()
                db.firestoreSettings = settings
            } catch (e: Exception) {
                Log.w(TAG, "Firestore settings already initialized: ${e.message}")
            }
            return db
        }
    }

    private fun requireSignedInUid(expectedUid: String): String {
        val current = auth.currentUser?.uid
            ?: throw IllegalStateException("Student must be signed in with Google.")
        check(current == expectedUid) { "Active user changed; refusing cross-user access." }
        return current
    }

    fun observeLocalOfflinePreference(): Flow<Boolean> =
        appContext.samarthPrefs.data.map { it[KEY_OFFLINE_CACHE] ?: true }

    fun observeLocalLanguagePreference(): Flow<AppLanguage> =
        appContext.samarthPrefs.data.map { AppLanguage.fromStored(it[KEY_PREFERRED_LANG]) }

    fun observeProfile(userId: String): Flow<UserProfile?> = flow {
        require(userId.isNotBlank()) { "userId must not be blank" }
        val docRef = db.collection("users").document(userId)
        emitAll(
            docRef.snapshots()
                .map { snapshot ->
                    if (!snapshot.exists()) {
                        null
                    } else {
                        snapshot.toObject(
                            UserProfile::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        )
                    }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(exceptionToLog, OperationType.GET, docRef.path)
                    }
                    throw error
                }
        )
    }

    suspend fun ensureProfileInitialized(userId: String): Result<Unit> {
        val docPath = "users/$userId"
        return try {
            val uid = requireSignedInUid(userId)
            val docRef = db.collection("users").document(uid)
            val snap = docRef.get().await()
            if (!snap.exists()) {
                val firebaseUser = auth.currentUser
                // Dynamically retrieve the student's actual profile name from Firebase Auth; never hardcode a name.
                val rawAuthName = firebaseUser?.displayName?.trim().orEmpty().take(60)
                val email = firebaseUser?.email?.trim().orEmpty().take(120)
                val phone = firebaseUser?.phoneNumber?.trim().orEmpty().take(25)
                val payload = mapOf(
                    "userId" to uid,
                    "displayName" to rawAuthName,
                    "email" to email,
                    "phone" to phone,
                    "avatarId" to "cyber_shield",
                    "language" to AppLanguage.English.name,
                    "offlineModeEnabled" to true,
                    "xpPoints" to 0,
                    "learningLevel" to LearningLevel.Beginner.label,
                    "completedLessonIds" to emptyList<String>(),
                    "watchedVideoIds" to emptyList<String>(),
                    "completedLabIds" to emptyList<String>(),
                    "completedChallengeIds" to emptyList<String>(),
                    "totalQuizzesTaken" to 0,
                    "averageQuizScore" to 0,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateProfileIdentity(
        userId: String,
        displayName: String,
        phone: String,
        avatarId: String,
        photoUri: String?,
    ): Result<Unit> {
        val docPath = "users/$userId"
        return try {
            val uid = requireSignedInUid(userId)
            val cleanName = displayName.trim().take(60)
            val cleanPhone = phone.trim().take(25)
            val cleanAvatar = avatarId.trim().ifBlank { "cyber_shield" }.take(40)
            val cleanPhotoUri = photoUri?.trim()?.take(300).orEmpty()

            val updateMap = mutableMapOf<String, Any>(
                "displayName" to cleanName,
                "phone" to cleanPhone,
                "avatarId" to cleanAvatar,
                "photoUri" to cleanPhotoUri,
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            db.collection("users").document(uid).update(updateMap).await()

            // Synchronize verified display name onto all earned certificates so certificates always match profile
            val verifiedCertName = cleanName.ifBlank { "Student" }
            val certSnap = db.collection("users").document(uid)
                .collection("certificates")
                .get()
                .await()
            if (!certSnap.isEmpty) {
                val batch = db.batch()
                certSnap.documents.forEach { doc ->
                    batch.update(
                        doc.reference,
                        mapOf(
                            "recipientName" to verifiedCertName,
                            "updatedAt" to FieldValue.serverTimestamp(),
                        )
                    )
                }
                batch.commit().await()
            }

            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateLanguage(userId: String, language: AppLanguage): Result<Unit> {
        val docPath = "users/$userId"
        return try {
            appContext.samarthPrefs.edit { it[KEY_PREFERRED_LANG] = language.name }
            val uid = requireSignedInUid(userId)
            db.collection("users").document(uid).update(
                mapOf(
                    "language" to language.name,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateOfflineMode(userId: String, enabled: Boolean): Result<Unit> {
        val docPath = "users/$userId"
        return try {
            appContext.samarthPrefs.edit { it[KEY_OFFLINE_CACHE] = enabled }
            val uid = requireSignedInUid(userId)
            db.collection("users").document(uid).update(
                mapOf(
                    "offlineModeEnabled" to enabled,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun recordModuleProgress(
        userId: String,
        profile: UserProfile,
        lessonId: String? = null,
        videoId: String? = null,
        labId: String? = null,
        challengeId: String? = null,
        xpEarned: Int = 0,
    ): Result<Unit> {
        val docPath = "users/$userId"
        return try {
            val uid = requireSignedInUid(userId)
            val newLessons = if (lessonId != null && lessonId !in profile.completedLessonIds) {
                (profile.completedLessonIds + lessonId).take(50)
            } else {
                profile.completedLessonIds
            }
            val newVideos = if (videoId != null && videoId !in profile.watchedVideoIds) {
                (profile.watchedVideoIds + videoId).take(50)
            } else {
                profile.watchedVideoIds
            }
            val newLabs = if (labId != null && labId !in profile.completedLabIds) {
                (profile.completedLabIds + labId).take(50)
            } else {
                profile.completedLabIds
            }
            val newChallenges = if (challengeId != null && challengeId !in profile.completedChallengeIds) {
                (profile.completedChallengeIds + challengeId).take(50)
            } else {
                profile.completedChallengeIds
            }

            val actuallyNew = newLessons.size > profile.completedLessonIds.size ||
                newVideos.size > profile.watchedVideoIds.size ||
                newLabs.size > profile.completedLabIds.size ||
                newChallenges.size > profile.completedChallengeIds.size

            val updatedXp = if (actuallyNew) {
                (profile.xpPoints + xpEarned.coerceAtLeast(0)).coerceAtMost(1_000_000)
            } else {
                profile.xpPoints
            }
            val newTier = LearningLevel.fromXp(updatedXp).label

            db.collection("users").document(uid).update(
                mapOf(
                    "xpPoints" to updatedXp,
                    "learningLevel" to newTier,
                    "completedLessonIds" to newLessons,
                    "watchedVideoIds" to newVideos,
                    "completedLabIds" to newLabs,
                    "completedChallengeIds" to newChallenges,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()

            val updatedProfile = profile.copy(
                xpPoints = updatedXp,
                learningLevel = newTier,
                completedLessonIds = newLessons,
                watchedVideoIds = newVideos,
                completedLabIds = newLabs,
                completedChallengeIds = newChallenges,
            )
            checkAndIssueCertificates(uid, updatedProfile)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun recordQuizAttempt(
        userId: String,
        profile: UserProfile,
        topicId: String,
        topicTitle: String,
        correctCount: Int,
        totalQuestions: Int,
        aiGenerated: Boolean,
    ): Result<Unit> {
        val attemptPath = "users/$userId/quizAttempts"
        return try {
            val uid = requireSignedInUid(userId)
            val safeTotal = totalQuestions.coerceIn(1, 50)
            val safeCorrect = correctCount.coerceIn(0, safeTotal)
            val scorePercent = ((safeCorrect.toFloat() / safeTotal.toFloat()) * 100f).toInt().coerceIn(0, 100)

            val docRef = db.collection("users").document(uid)
                .collection("quizAttempts").document()
            docRef.set(
                mapOf(
                    "userId" to uid,
                    "topicId" to topicId.take(80).ifBlank { "cyber_quiz" },
                    "topicTitle" to topicTitle.take(120).ifBlank { "Cybersecurity Quiz" },
                    "scorePercent" to scorePercent,
                    "correctCount" to safeCorrect,
                    "totalQuestions" to safeTotal,
                    "aiGenerated" to aiGenerated,
                    "createdAt" to FieldValue.serverTimestamp(),
                )
            ).await()

            val prevCount = profile.totalQuizzesTaken.coerceAtLeast(0)
            val newCount = (prevCount + 1).coerceAtMost(10_000)
            val newAvg = (((profile.averageQuizScore * prevCount) + scorePercent) / newCount).coerceIn(0, 100)
            val xpBonus = (safeCorrect * 15).coerceAtLeast(20)
            val newXp = (profile.xpPoints + xpBonus).coerceAtMost(1_000_000)
            val newTier = LearningLevel.fromXp(newXp).label

            db.collection("users").document(uid).update(
                mapOf(
                    "totalQuizzesTaken" to newCount,
                    "averageQuizScore" to newAvg,
                    "xpPoints" to newXp,
                    "learningLevel" to newTier,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()

            val updatedProfile = profile.copy(
                totalQuizzesTaken = newCount,
                averageQuizScore = newAvg,
                xpPoints = newXp,
                learningLevel = newTier,
            )
            checkAndIssueCertificates(uid, updatedProfile)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, attemptPath)
            Result.failure(e)
        }
    }

    private suspend fun checkAndIssueCertificates(uid: String, profile: UserProfile) {
        val completedCount = profile.completedLessonIds.distinct().size +
            profile.completedLabIds.distinct().size +
            profile.completedChallengeIds.distinct().size +
            (if (profile.totalQuizzesTaken > 0) 1 else 0)

        val recipientName = profile.certificateDisplayName().take(60)
        val overallScore = maxOf(
            profile.averageQuizScore,
            profile.overallProgressPercent(
                totalLessons = CurriculumCatalog.modules.size,
                totalVideos = CurriculumCatalog.modules.size,
                totalLabs = CurriculumCatalog.labs.size,
                totalChallenges = CurriculumCatalog.challenges.size,
            )
        ).coerceIn(0, 100)

        val certCol = db.collection("users").document(uid).collection("certificates")
        val existingSnap = certCol.get().await()
        val existingIds = existingSnap.documents.map { it.id }.toSet()

        CurriculumCatalog.certificateTracks.forEach { track ->
            if (completedCount >= track.requiredCompletedCount && track.id !in existingIds) {
                val code = "SAM-${uid.take(4).uppercase()}-${track.id.takeLast(4).uppercase()}"
                certCol.document(track.id).set(
                    mapOf(
                        "userId" to uid,
                        "trackId" to track.id,
                        "trackTitle" to track.title,
                        "recipientName" to recipientName,
                        "scorePercent" to overallScore.coerceAtLeast(70),
                        "credentialCode" to code,
                        "issuedAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            }
        }
    }

    fun observeQuizAttempts(userId: String): Flow<List<QuizAttempt>> = flow {
        require(userId.isNotBlank()) { "userId must not be blank" }
        val col = db.collection("users").document(userId).collection("quizAttempts")
        emitAll(
            col.orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(20)
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        QuizAttempt::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, col.path)
                    }
                    throw error
                }
        )
    }

    fun observeCertificates(userId: String): Flow<List<CertificateRecord>> = flow {
        require(userId.isNotBlank()) { "userId must not be blank" }
        val col = db.collection("users").document(userId).collection("certificates")
        emitAll(
            col.snapshots()
                .map { snap ->
                    snap.toObjects(
                        CertificateRecord::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, col.path)
                    }
                    throw error
                }
        )
    }

    fun observeChatMessages(userId: String): Flow<List<AiChatMessage>> = flow {
        require(userId.isNotBlank()) { "userId must not be blank" }
        val col = db.collection("users").document(userId).collection("chatMessages")
        emitAll(
            col.orderBy("createdAt", Query.Direction.ASCENDING)
                .limit(60)
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        AiChatMessage::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, col.path)
                    }
                    throw error
                }
        )
    }

    suspend fun saveChatMessage(
        userId: String,
        role: String,
        tutorId: String,
        content: String,
    ): Result<Unit> {
        val path = "users/$userId/chatMessages"
        return try {
            val uid = requireSignedInUid(userId)
            val cleanContent = content.trim().take(8000)
            if (cleanContent.isEmpty()) return Result.success(Unit)
            db.collection("users").document(uid)
                .collection("chatMessages")
                .document()
                .set(
                    mapOf(
                        "userId" to uid,
                        "role" to if (role == "model") "model" else "user",
                        "tutorId" to tutorId.take(40).ifBlank { "samarth_ai" },
                        "content" to cleanContent,
                        "createdAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun clearChatHistory(userId: String): Result<Unit> {
        val path = "users/$userId/chatMessages"
        return try {
            val uid = requireSignedInUid(userId)
            val docs = db.collection("users").document(uid)
                .collection("chatMessages")
                .get()
                .await()
            if (!docs.isEmpty) {
                val batch = db.batch()
                docs.documents.forEach { batch.delete(it.reference) }
                batch.commit().await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }
}
