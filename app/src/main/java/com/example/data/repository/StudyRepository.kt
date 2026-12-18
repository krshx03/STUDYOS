package com.example.data.repository

import com.example.core.OperationType
import com.example.core.handleFirestoreError
import com.example.data.model.ChapterProgress
import com.example.data.model.ChatMessage
import com.example.data.model.ExamAttempt
import com.example.data.model.GeneratedTaskDraft
import com.example.data.model.SavedNote
import com.example.data.model.StudySession
import com.example.data.model.StudyTask
import com.example.data.model.UserProfile
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.Calendar

class StudyRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")

    private fun userDoc(uid: String) = db.collection("users").document(uid)

    private fun <T> Flow<T>.logFirestoreErrors(op: OperationType, path: String, uid: String): Flow<T> =
        this.catch { error ->
            val fsError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (fsError == null && error is CancellationException) throw error
            val root = fsError ?: (error as? Exception)
            if (root != null && auth.currentUser?.uid == uid) {
                handleFirestoreError(root, op, path)
            }
            throw error
        }

    // --- Real-time Streams ---

    fun observeProfile(uid: String): Flow<UserProfile?> = flow {
        val path = "users/$uid"
        emitAll(
            userDoc(uid).snapshots()
                .map { snap ->
                    snap.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .logFirestoreErrors(OperationType.GET, path, uid)
        )
    }

    fun observeChatMessages(uid: String): Flow<List<ChatMessage>> = flow {
        val path = "users/$uid/chat_messages"
        emitAll(
            userDoc(uid).collection("chat_messages")
                .orderBy("createdAt", Query.Direction.ASCENDING)
                .limitToLast(100)
                .snapshots()
                .map { snap ->
                    snap.toObjects(ChatMessage::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .logFirestoreErrors(OperationType.LIST, path, uid)
        )
    }

    fun observeTasks(uid: String): Flow<List<StudyTask>> = flow {
        val path = "users/$uid/study_tasks"
        emitAll(
            userDoc(uid).collection("study_tasks")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(50)
                .snapshots()
                .map { snap ->
                    snap.toObjects(StudyTask::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .logFirestoreErrors(OperationType.LIST, path, uid)
        )
    }

    fun observeNotes(uid: String): Flow<List<SavedNote>> = flow {
        val path = "users/$uid/notes"
        emitAll(
            userDoc(uid).collection("notes")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(50)
                .snapshots()
                .map { snap ->
                    snap.toObjects(SavedNote::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .logFirestoreErrors(OperationType.LIST, path, uid)
        )
    }

    fun observeChapterProgress(uid: String): Flow<List<ChapterProgress>> = flow {
        val path = "users/$uid/chapter_progress"
        emitAll(
            userDoc(uid).collection("chapter_progress")
                .snapshots()
                .map { snap ->
                    snap.toObjects(ChapterProgress::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .logFirestoreErrors(OperationType.LIST, path, uid)
        )
    }

    fun observeExamAttempts(uid: String): Flow<List<ExamAttempt>> = flow {
        val path = "users/$uid/exam_attempts"
        emitAll(
            userDoc(uid).collection("exam_attempts")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(30)
                .snapshots()
                .map { snap ->
                    snap.toObjects(ExamAttempt::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .logFirestoreErrors(OperationType.LIST, path, uid)
        )
    }

    fun observeStudySessions(uid: String): Flow<List<StudySession>> = flow {
        val path = "users/$uid/study_sessions"
        emitAll(
            userDoc(uid).collection("study_sessions")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(100)
                .snapshots()
                .map { snap ->
                    snap.toObjects(StudySession::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .logFirestoreErrors(OperationType.LIST, path, uid)
        )
    }

    // --- Profile Mutations ---

    suspend fun ensureProfileExists(displayName: String, email: String): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unknown"}"
        return try {
            val uid = requireUserId()
            val ref = userDoc(uid)
            path = ref.path
            val snap = ref.get().await()
            if (!snap.exists()) {
                val safeName = displayName.trim().ifBlank { "Student" }.take(80)
                val safeEmail = email.trim().take(120)
                val payload = mapOf(
                    "userId" to uid,
                    "displayName" to safeName,
                    "email" to safeEmail,
                    "studentClass" to "Class 12",
                    "board" to "CBSE",
                    "subjects" to listOf("Physics", "Chemistry", "Mathematics", "Biology"),
                    "language" to "English",
                    "onboardingDone" to false,
                    "streakDays" to 1,
                    "xp" to 50,
                    "totalStudyMinutes" to 0,
                    "lessonsCompleted" to 0,
                    "dailyGoalMinutes" to 120,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                ref.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun saveOnboarding(
        displayName: String,
        studentClass: String,
        board: String,
        subjects: List<String>,
        language: String,
        dailyGoalMinutes: Int
    ): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unknown"}"
        return try {
            val uid = requireUserId()
            val ref = userDoc(uid)
            path = ref.path
            val safeLang = if (language in listOf("English", "Hindi", "Hinglish")) language else "English"
            val safeSubjects = subjects.take(12).ifEmpty { listOf("Physics", "Mathematics") }
            val safeGoal = dailyGoalMinutes.coerceIn(10, 720)
            ref.update(
                mapOf(
                    "displayName" to displayName.trim().ifBlank { "Student" }.take(80),
                    "studentClass" to studentClass.trim().ifBlank { "Class 12" }.take(40),
                    "board" to board.trim().ifBlank { "CBSE" }.take(40),
                    "subjects" to safeSubjects,
                    "language" to safeLang,
                    "onboardingDone" to true,
                    "dailyGoalMinutes" to safeGoal,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updatePreferences(
        studentClass: String,
        board: String,
        language: String,
        dailyGoalMinutes: Int
    ): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unknown"}"
        return try {
            val uid = requireUserId()
            val ref = userDoc(uid)
            path = ref.path
            val safeLang = if (language in listOf("English", "Hindi", "Hinglish")) language else "English"
            ref.update(
                mapOf(
                    "studentClass" to studentClass.take(40),
                    "board" to board.take(40),
                    "language" to safeLang,
                    "dailyGoalMinutes" to dailyGoalMinutes.coerceIn(10, 720),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun addStudyMetrics(xpDelta: Long, minutesDelta: Long, lessonDelta: Long = 0L): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unknown"}"
        return try {
            val uid = requireUserId()
            val ref = userDoc(uid)
            path = ref.path
            val updates = mutableMapOf<String, Any>(
                "xp" to FieldValue.increment(xpDelta.coerceAtLeast(0L)),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (minutesDelta > 0L) {
                updates["totalStudyMinutes"] = FieldValue.increment(minutesDelta)
            }
            if (lessonDelta > 0L) {
                updates["lessonsCompleted"] = FieldValue.increment(lessonDelta)
            }
            ref.update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- Chat Messages ---

    suspend fun saveChatMessage(
        role: String,
        text: String,
        subject: String,
        mode: String,
        language: String,
        attachmentLabel: String? = null
    ): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unknown"}/chat_messages"
        return try {
            val uid = requireUserId()
            val safeRole = if (role == "model") "model" else "user"
            val safeMode = if (mode in listOf("tutor", "notes", "quiz", "ncert", "scan")) mode else "tutor"
            val safeLang = if (language in listOf("English", "Hindi", "Hinglish")) language else "English"
            val ref = userDoc(uid).collection("chat_messages").document()
            path = ref.path
            val payload = mutableMapOf<String, Any>(
                "userId" to uid,
                "sessionId" to "main",
                "role" to safeRole,
                "text" to text.trim().ifBlank { " " }.take(20000),
                "subject" to subject.trim().ifBlank { "General" }.take(60),
                "mode" to safeMode,
                "language" to safeLang,
                "createdAt" to FieldValue.serverTimestamp()
            )
            if (!attachmentLabel.isNullOrBlank()) {
                payload["attachmentLabel"] = attachmentLabel.trim().take(160)
            }
            ref.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun clearChatHistory(messages: List<ChatMessage>): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unknown"}/chat_messages"
        return try {
            val uid = requireUserId()
            path = "users/$uid/chat_messages"
            val batch = db.batch()
            messages.filter { it.id.isNotBlank() }.take(400).forEach { msg ->
                batch.delete(userDoc(uid).collection("chat_messages").document(msg.id))
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- Study Tasks ---

    suspend fun addStudyTask(draft: GeneratedTaskDraft): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unknown"}/study_tasks"
        return try {
            val uid = requireUserId()
            val ref = userDoc(uid).collection("study_tasks").document()
            path = ref.path
            val safePriority = if (draft.priority in listOf("High", "Medium", "Low")) draft.priority else "Medium"
            val safeFocus = if (draft.focusType in listOf("Deep Work", "Notes", "Revision", "Exam Prep")) draft.focusType else "Revision"
            ref.set(
                mapOf(
                    "userId" to uid,
                    "title" to draft.title.trim().ifBlank { "Study Session" }.take(120),
                    "subject" to draft.subject.trim().ifBlank { "General" }.take(60),
                    "timeSlot" to draft.timeSlot.trim().ifBlank { "4:00 PM - 5:00 PM" }.take(60),
                    "priority" to safePriority,
                    "focusType" to safeFocus,
                    "durationMinutes" to draft.durationMinutes.coerceIn(5, 360),
                    "completed" to false,
                    "dayLabel" to draft.dayLabel.trim().ifBlank { "Today" }.take(30),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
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

    suspend fun addStudyTasksBatch(drafts: List<GeneratedTaskDraft>): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unknown"}/study_tasks"
        return try {
            val uid = requireUserId()
            path = "users/$uid/study_tasks"
            val batch = db.batch()
            drafts.take(12).forEach { draft ->
                val ref = userDoc(uid).collection("study_tasks").document()
                val safePriority = if (draft.priority in listOf("High", "Medium", "Low")) draft.priority else "Medium"
                val safeFocus = if (draft.focusType in listOf("Deep Work", "Notes", "Revision", "Exam Prep")) draft.focusType else "Revision"
                batch.set(
                    ref,
                    mapOf(
                        "userId" to uid,
                        "title" to draft.title.trim().ifBlank { "Study Block" }.take(120),
                        "subject" to draft.subject.trim().ifBlank { "General" }.take(60),
                        "timeSlot" to draft.timeSlot.trim().ifBlank { "5:00 PM - 5:45 PM" }.take(60),
                        "priority" to safePriority,
                        "focusType" to safeFocus,
                        "durationMinutes" to draft.durationMinutes.coerceIn(5, 360),
                        "completed" to false,
                        "dayLabel" to draft.dayLabel.trim().ifBlank { "Today" }.take(30),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleTaskCompleted(taskId: String, completed: Boolean): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unknown"}/study_tasks/$taskId"
        return try {
            val uid = requireUserId()
            require(taskId.isNotBlank()) { "Task ID required" }
            val ref = userDoc(uid).collection("study_tasks").document(taskId)
            path = ref.path
            ref.update(
                mapOf(
                    "completed" to completed,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            if (completed) {
                addStudyMetrics(xpDelta = 25L, minutesDelta = 0L)
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteTask(taskId: String): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unknown"}/study_tasks/$taskId"
        return try {
            val uid = requireUserId()
            require(taskId.isNotBlank())
            val ref = userDoc(uid).collection("study_tasks").document(taskId)
            path = ref.path
            ref.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- Saved Notes ---

    suspend fun saveNote(title: String, subject: String, content: String, source: String): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unknown"}/notes"
        return try {
            val uid = requireUserId()
            val ref = userDoc(uid).collection("notes").document()
            path = ref.path
            val safeSource = if (source in listOf("AI Tutor", "Scan & Solve", "Chapter")) source else "AI Tutor"
            ref.set(
                mapOf(
                    "userId" to uid,
                    "title" to title.trim().ifBlank { "Study Note" }.take(120),
                    "subject" to subject.trim().ifBlank { "General" }.take(60),
                    "content" to content.trim().ifBlank { " " }.take(20000),
                    "source" to safeSource,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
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

    suspend fun deleteNote(noteId: String): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unknown"}/notes/$noteId"
        return try {
            val uid = requireUserId()
            require(noteId.isNotBlank())
            val ref = userDoc(uid).collection("notes").document(noteId)
            path = ref.path
            ref.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- Chapter Progress ---

    suspend fun upsertChapterProgress(
        subjectId: String,
        chapterId: String,
        masteryPercent: Int,
        completed: Boolean,
        addedMinutes: Int
    ): Result<Unit> {
        val docId = "${subjectId}_$chapterId".replace(Regex("[^a-zA-Z0-9_\\-]"), "_")
        var path = "users/${auth.currentUser?.uid ?: "unknown"}/chapter_progress/$docId"
        return try {
            val uid = requireUserId()
            val ref = userDoc(uid).collection("chapter_progress").document(docId)
            path = ref.path
            val existing = ref.get().await()
            val safeMastery = masteryPercent.coerceIn(0, 100)
            if (existing.exists()) {
                val prevCompleted = existing.getBoolean("completed") ?: false
                val prevMinutes = (existing.getLong("timeSpentMinutes") ?: 0L).toInt()
                val prevMastery = (existing.getLong("masteryPercent") ?: 0L).toInt()
                ref.update(
                    mapOf(
                        "masteryPercent" to maxOf(prevMastery, safeMastery),
                        "completed" to (prevCompleted || completed),
                        "timeSpentMinutes" to (prevMinutes + addedMinutes.coerceAtLeast(0)),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
                if (!prevCompleted && completed) {
                    addStudyMetrics(xpDelta = 100L, minutesDelta = addedMinutes.toLong(), lessonDelta = 1L)
                } else if (addedMinutes > 0) {
                    addStudyMetrics(xpDelta = 20L, minutesDelta = addedMinutes.toLong())
                }
            } else {
                ref.set(
                    mapOf(
                        "userId" to uid,
                        "subjectId" to subjectId.take(60),
                        "chapterId" to chapterId.take(60),
                        "masteryPercent" to safeMastery,
                        "completed" to completed,
                        "timeSpentMinutes" to addedMinutes.coerceIn(0, 100000),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
                addStudyMetrics(
                    xpDelta = if (completed) 100L else 25L,
                    minutesDelta = addedMinutes.toLong(),
                    lessonDelta = if (completed) 1L else 0L
                )
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    // --- Exam Attempts & Study Sessions ---

    suspend fun saveExamAttempt(
        subject: String,
        title: String,
        totalQuestions: Int,
        correctAnswers: Int,
        durationSeconds: Int,
        weakTopics: List<String>
    ): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unknown"}/exam_attempts"
        return try {
            val uid = requireUserId()
            val ref = userDoc(uid).collection("exam_attempts").document()
            path = ref.path
            val safeTotal = totalQuestions.coerceIn(1, 100)
            val safeCorrect = correctAnswers.coerceIn(0, safeTotal)
            val percent = ((safeCorrect.toFloat() / safeTotal.toFloat()) * 100f).toInt().coerceIn(0, 100)
            ref.set(
                mapOf(
                    "userId" to uid,
                    "subject" to subject.trim().ifBlank { "General" }.take(60),
                    "title" to title.trim().ifBlank { "Mock Test" }.take(120),
                    "totalQuestions" to safeTotal,
                    "correctAnswers" to safeCorrect,
                    "scorePercent" to percent,
                    "durationSeconds" to durationSeconds.coerceIn(0, 14400),
                    "weakTopics" to weakTopics.distinct().take(15).map { it.take(80) },
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            val minutes = (durationSeconds / 60).coerceAtLeast(1)
            addStudyMetrics(xpDelta = (safeCorrect * 25L).coerceAtLeast(30L), minutesDelta = minutes.toLong())
            logStudySession(subject, minutes, "Exam")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun logStudySession(
        subject: String,
        durationMinutes: Int,
        sessionType: String
    ): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unknown"}/study_sessions"
        return try {
            val uid = requireUserId()
            val ref = userDoc(uid).collection("study_sessions").document()
            path = ref.path
            val safeType = if (sessionType in listOf("Pomodoro", "Chapter", "Exam", "Tutor")) sessionType else "Pomodoro"
            val cal = Calendar.getInstance()
            val javaDay = cal.get(Calendar.DAY_OF_WEEK) // Sun=1..Sat=7
            val isoDay = if (javaDay == Calendar.SUNDAY) 7 else javaDay - 1 // Mon=1..Sun=7
            val mins = durationMinutes.coerceIn(1, 600)
            ref.set(
                mapOf(
                    "userId" to uid,
                    "subject" to subject.trim().ifBlank { "General" }.take(60),
                    "durationMinutes" to mins,
                    "dayOfWeek" to isoDay,
                    "sessionType" to safeType,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            if (safeType == "Pomodoro") {
                addStudyMetrics(xpDelta = (mins * 2L).coerceAtLeast(10L), minutesDelta = mins.toLong())
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }
}
