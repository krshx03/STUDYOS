package com.example.viewmodel

import android.graphics.Bitmap
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.AiModelOption
import com.example.data.model.AiRecommendationItem
import com.example.data.model.AiTaskState
import com.example.data.model.ChapterProgress
import com.example.data.model.ChatMessage
import com.example.data.model.CurriculumCatalog
import com.example.data.model.ExamAttempt
import com.example.data.model.ExamQuestion
import com.example.data.model.GeneratedTaskDraft
import com.example.data.model.SavedNote
import com.example.data.model.StudySession
import com.example.data.model.StudyTask
import com.example.data.model.UiState
import com.example.data.model.UserProfile
import com.example.data.repository.GeminiAiRepository
import com.example.data.repository.StudyRepository
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private const val TAG = "StudyViewModel"
private const val STOP_TIMEOUT_MS = 5000L

class StudyViewModel(
    private val repository: StudyRepository,
    private val aiRepository: GeminiAiRepository,
    val currentUserId: String,
    private val initialDisplayName: String,
    private val initialEmail: String
) : ViewModel() {

    private fun <T> Flow<T>.toUiState(label: String): StateFlow<UiState<T>> =
        this.map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val fsError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (fsError == null && error is CancellationException) throw error
                val root = fsError ?: error
                Log.w(TAG, "Error observing $label", root)
                emit(UiState.Error(root.message ?: "Failed to load $label"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                initialValue = UiState.Loading
            )

    val profileState: StateFlow<UiState<UserProfile?>> =
        repository.observeProfile(currentUserId).toUiState("profile")

    val chatMessagesState: StateFlow<UiState<List<ChatMessage>>> =
        repository.observeChatMessages(currentUserId).toUiState("chat messages")

    val tasksState: StateFlow<UiState<List<StudyTask>>> =
        repository.observeTasks(currentUserId).toUiState("study tasks")

    val notesState: StateFlow<UiState<List<SavedNote>>> =
        repository.observeNotes(currentUserId).toUiState("notes")

    val chapterProgressState: StateFlow<UiState<List<ChapterProgress>>> =
        repository.observeChapterProgress(currentUserId).toUiState("chapter progress")

    val examAttemptsState: StateFlow<UiState<List<ExamAttempt>>> =
        repository.observeExamAttempts(currentUserId).toUiState("exam attempts")

    val studySessionsState: StateFlow<UiState<List<StudySession>>> =
        repository.observeStudySessions(currentUserId).toUiState("study sessions")

    // User toast / snackbar feedback
    private val _bannerMessage = MutableStateFlow<String?>(null)
    val bannerMessage: StateFlow<String?> = _bannerMessage.asStateFlow()

    // AI Tutor state
    private val _selectedModel = MutableStateFlow(AiModelOption.HYDROGEN)
    val selectedModel: StateFlow<AiModelOption> = _selectedModel.asStateFlow()

    private val _tutorState = MutableStateFlow<AiTaskState<String>>(AiTaskState.Idle)
    val tutorState: StateFlow<AiTaskState<String>> = _tutorState.asStateFlow()

    private val _tutorSubject = MutableStateFlow("Physics")
    val tutorSubject: StateFlow<String> = _tutorSubject.asStateFlow()

    private val _tutorLanguage = MutableStateFlow("English")
    val tutorLanguage: StateFlow<String> = _tutorLanguage.asStateFlow()

    private val _ncertMode = MutableStateFlow(true)
    val ncertMode: StateFlow<Boolean> = _ncertMode.asStateFlow()

    // Scan & Solve state
    private val _scanState = MutableStateFlow<AiTaskState<String>>(AiTaskState.Idle)
    val scanState: StateFlow<AiTaskState<String>> = _scanState.asStateFlow()

    // Study Planner AI generation state
    private val _scheduleState = MutableStateFlow<AiTaskState<List<GeneratedTaskDraft>>>(AiTaskState.Idle)
    val scheduleState: StateFlow<AiTaskState<List<GeneratedTaskDraft>>> = _scheduleState.asStateFlow()

    // Progress AI Recommendations
    private val _recommendationsState = MutableStateFlow<AiTaskState<List<AiRecommendationItem>>>(AiTaskState.Idle)
    val recommendationsState: StateFlow<AiTaskState<List<AiRecommendationItem>>> = _recommendationsState.asStateFlow()

    // Mock Exam generation + subjective grading state
    private val _examQuestionsState = MutableStateFlow<AiTaskState<List<ExamQuestion>>>(AiTaskState.Idle)
    val examQuestionsState: StateFlow<AiTaskState<List<ExamQuestion>>> = _examQuestionsState.asStateFlow()

    private val _subjectiveGradeState = MutableStateFlow<AiTaskState<String>>(AiTaskState.Idle)
    val subjectiveGradeState: StateFlow<AiTaskState<String>> = _subjectiveGradeState.asStateFlow()

    // Pomodoro Timer State
    private val _timerTotalSeconds = MutableStateFlow(25 * 60)
    val timerTotalSeconds: StateFlow<Int> = _timerTotalSeconds.asStateFlow()

    private val _timerRemainingSeconds = MutableStateFlow(25 * 60)
    val timerRemainingSeconds: StateFlow<Int> = _timerRemainingSeconds.asStateFlow()

    private val _timerRunning = MutableStateFlow(false)
    val timerRunning: StateFlow<Boolean> = _timerRunning.asStateFlow()

    private val _timerSubject = MutableStateFlow("Physics")
    val timerSubject: StateFlow<String> = _timerSubject.asStateFlow()

    private var timerJob: Job? = null

    init {
        viewModelScope.launch {
            repository.ensureProfileExists(initialDisplayName, initialEmail)
                .onFailure { _bannerMessage.value = "Could not sync profile: ${it.localizedMessage}" }
        }
    }

    fun clearBanner() {
        _bannerMessage.value = null
    }

    fun setBanner(msg: String) {
        _bannerMessage.value = msg
    }

    fun setSelectedModel(option: AiModelOption) {
        _selectedModel.value = option
    }

    fun setTutorSubject(subject: String) {
        _tutorSubject.value = subject
    }

    fun setTutorLanguage(lang: String) {
        _tutorLanguage.value = lang
    }

    fun toggleNcertMode() {
        _ncertMode.value = !_ncertMode.value
    }

    // --- Onboarding & Profile ---

    fun completeOnboarding(
        displayName: String,
        studentClass: String,
        board: String,
        subjects: List<String>,
        language: String,
        dailyGoalMinutes: Int
    ) {
        viewModelScope.launch {
            repository.saveOnboarding(
                displayName = displayName,
                studentClass = studentClass,
                board = board,
                subjects = subjects,
                language = language,
                dailyGoalMinutes = dailyGoalMinutes
            ).onSuccess {
                _tutorLanguage.value = language
                subjects.firstOrNull()?.let { _tutorSubject.value = it; _timerSubject.value = it }
                _bannerMessage.value = "Welcome to StudyOS!"
            }.onFailure {
                _bannerMessage.value = it.localizedMessage ?: "Failed to save onboarding."
            }
        }
    }

    fun updatePreferences(studentClass: String, board: String, language: String, dailyGoalMinutes: Int) {
        viewModelScope.launch {
            repository.updatePreferences(studentClass, board, language, dailyGoalMinutes)
                .onSuccess {
                    _tutorLanguage.value = language
                    _bannerMessage.value = "Preferences updated"
                }
                .onFailure { _bannerMessage.value = it.localizedMessage ?: "Update failed" }
        }
    }

    // --- AI Tutor ---

    fun sendTutorMessage(
        prompt: String,
        mode: String = "tutor",
        attachedImage: Bitmap? = null,
        attachedPdfBytes: ByteArray? = null,
        attachmentLabel: String? = null
    ) {
        val cleanPrompt = prompt.trim()
        if (cleanPrompt.isBlank() && attachedImage == null && attachedPdfBytes == null) return

        val effectivePrompt = cleanPrompt.ifBlank { "Explain and solve the attached document step by step." }
        val subject = _tutorSubject.value
        val language = _tutorLanguage.value
        val history = (chatMessagesState.value as? UiState.Success)?.data ?: emptyList()

        viewModelScope.launch {
            _tutorState.value = AiTaskState.Loading
            repository.saveChatMessage(
                role = "user",
                text = effectivePrompt,
                subject = subject,
                mode = mode,
                language = language,
                attachmentLabel = attachmentLabel
            )

            try {
                val reply = aiRepository.streamTutorReply(
                    selectedModel = _selectedModel.value,
                    historyMessages = history,
                    userPrompt = effectivePrompt,
                    subject = subject,
                    language = language,
                    ncertMode = _ncertMode.value,
                    mode = mode,
                    attachedImage = attachedImage,
                    attachedPdfBytes = attachedPdfBytes,
                    onChunk = { partial ->
                        _tutorState.value = AiTaskState.Streaming(partial)
                    }
                )
                if (reply.isNotBlank()) {
                    _tutorState.value = AiTaskState.Success(reply)
                    repository.saveChatMessage(
                        role = "model",
                        text = reply,
                        subject = subject,
                        mode = mode,
                        language = language
                    )
                    repository.addStudyMetrics(xpDelta = 15L, minutesDelta = 0L)
                } else {
                    _tutorState.value = AiTaskState.Error("Empty response received. Please try again.")
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "AI Tutor timed out", e)
                _tutorState.value = AiTaskState.Error("Request timed out. Please retry with a shorter prompt.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI Tutor failed", e)
                _tutorState.value = AiTaskState.Error(e.localizedMessage ?: "AI Tutor request failed.")
            }
        }
    }

    fun resetTutorState() {
        _tutorState.value = AiTaskState.Idle
    }

    fun clearChatHistory() {
        val msgs = (chatMessagesState.value as? UiState.Success)?.data ?: return
        if (msgs.isEmpty()) return
        viewModelScope.launch {
            repository.clearChatHistory(msgs)
                .onSuccess { _bannerMessage.value = "Chat history cleared" }
                .onFailure { _bannerMessage.value = it.localizedMessage ?: "Failed to clear chat" }
        }
    }

    // --- Scan & Solve ---

    fun solveScan(
        bitmap: Bitmap?,
        pdfBytes: ByteArray?,
        extraPrompt: String,
        language: String
    ) {
        if (bitmap == null && pdfBytes == null && extraPrompt.isBlank()) {
            _scanState.value = AiTaskState.Error("Attach an image, PDF, or enter a question first.")
            return
        }
        viewModelScope.launch {
            _scanState.value = AiTaskState.Loading
            try {
                val result = aiRepository.solveScannedContent(
                    bitmap = bitmap,
                    pdfBytes = pdfBytes,
                    extraPrompt = extraPrompt,
                    language = language,
                    onChunk = { partial -> _scanState.value = AiTaskState.Streaming(partial) }
                )
                if (result.isNotBlank()) {
                    _scanState.value = AiTaskState.Success(result)
                    repository.addStudyMetrics(xpDelta = 25L, minutesDelta = 5L)
                } else {
                    _scanState.value = AiTaskState.Error("Could not extract content. Try a clearer image.")
                }
            } catch (e: TimeoutCancellationException) {
                _scanState.value = AiTaskState.Error("Scan timed out. Please try again.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Scan & Solve failed", e)
                _scanState.value = AiTaskState.Error(e.localizedMessage ?: "Failed to solve scanned file.")
            }
        }
    }

    fun resetScanState() {
        _scanState.value = AiTaskState.Idle
    }

    // --- Study Planner & Tasks ---

    fun generateSmartSchedule(
        goal: String,
        hoursPerDay: String,
        focusTypes: List<String>,
        upcomingExam: String,
        attachmentBitmap: Bitmap? = null,
        attachmentPdfBytes: ByteArray? = null
    ) {
        val profile = (profileState.value as? UiState.Success)?.data
        val subjects = profile?.subjects ?: listOf("Physics", "Chemistry", "Mathematics")
        viewModelScope.launch {
            _scheduleState.value = AiTaskState.Loading
            try {
                val drafts = aiRepository.generateStudySchedule(
                    goal = goal.ifBlank { "Prepare for upcoming exams" },
                    hoursPerDay = hoursPerDay,
                    focusTypes = focusTypes,
                    subjects = subjects,
                    upcomingExam = upcomingExam,
                    attachmentBitmap = attachmentBitmap,
                    attachmentPdfBytes = attachmentPdfBytes
                )
                _scheduleState.value = AiTaskState.Success(drafts)
                repository.addStudyTasksBatch(drafts)
                    .onSuccess { _bannerMessage.value = "Generated ${drafts.size} smart study blocks!" }
                    .onFailure { _bannerMessage.value = it.localizedMessage ?: "Could not save schedule." }
            } catch (e: TimeoutCancellationException) {
                _scheduleState.value = AiTaskState.Error("Schedule generation timed out.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Schedule generation failed", e)
                _scheduleState.value = AiTaskState.Error(e.localizedMessage ?: "Failed to generate schedule.")
            }
        }
    }

    fun addCustomTask(draft: GeneratedTaskDraft) {
        viewModelScope.launch {
            repository.addStudyTask(draft)
                .onSuccess { _bannerMessage.value = "Task added" }
                .onFailure { _bannerMessage.value = it.localizedMessage ?: "Failed to add task" }
        }
    }

    fun toggleTaskCompleted(task: StudyTask) {
        if (task.id.isBlank()) return
        viewModelScope.launch {
            repository.toggleTaskCompleted(task.id, !task.completed)
                .onFailure { _bannerMessage.value = it.localizedMessage ?: "Failed to update task" }
        }
    }

    fun deleteTask(task: StudyTask) {
        if (task.id.isBlank()) return
        viewModelScope.launch {
            repository.deleteTask(task.id)
                .onFailure { _bannerMessage.value = it.localizedMessage ?: "Failed to delete task" }
        }
    }

    // --- Saved Notes ---

    fun saveNote(title: String, subject: String, content: String, source: String) {
        viewModelScope.launch {
            repository.saveNote(title, subject, content, source)
                .onSuccess { _bannerMessage.value = "Saved to Notes!" }
                .onFailure { _bannerMessage.value = it.localizedMessage ?: "Could not save note" }
        }
    }

    fun deleteNote(note: SavedNote) {
        if (note.id.isBlank()) return
        viewModelScope.launch {
            repository.deleteNote(note.id)
                .onFailure { _bannerMessage.value = it.localizedMessage ?: "Could not delete note" }
        }
    }

    // --- Chapter Progress ---

    fun markChapterProgress(subjectId: String, chapterId: String, masteryPercent: Int, completed: Boolean, addedMinutes: Int = 10) {
        viewModelScope.launch {
            repository.upsertChapterProgress(subjectId, chapterId, masteryPercent, completed, addedMinutes)
                .onSuccess {
                    if (completed) {
                        val subjectName = CurriculumCatalog.findSubject(subjectId).name
                        repository.logStudySession(subjectName, addedMinutes.coerceAtLeast(10), "Chapter")
                        _bannerMessage.value = "Chapter marked complete (+100 XP)!"
                    }
                }
                .onFailure { _bannerMessage.value = it.localizedMessage ?: "Failed to save progress" }
        }
    }

    // --- Progress AI Recommendations ---

    fun refreshRecommendations() {
        val profile = (profileState.value as? UiState.Success)?.data
        val exams = (examAttemptsState.value as? UiState.Success)?.data ?: emptyList()
        val weakTopics = exams.flatMap { it.weakTopics }.distinct().take(6)
        viewModelScope.launch {
            _recommendationsState.value = AiTaskState.Loading
            try {
                val recs = aiRepository.generateProgressRecommendations(
                    studentClass = profile?.studentClass ?: "Class 12",
                    subjects = profile?.subjects ?: listOf("Physics", "Chemistry", "Mathematics"),
                    weakTopics = weakTopics,
                    totalMinutes = profile?.totalStudyMinutes ?: 0L,
                    lessonsDone = profile?.lessonsCompleted ?: 0L
                )
                _recommendationsState.value = AiTaskState.Success(recs)
            } catch (e: TimeoutCancellationException) {
                _recommendationsState.value = AiTaskState.Error("Timed out refreshing suggestions.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Progress recommendation failed", e)
                _recommendationsState.value = AiTaskState.Error(e.localizedMessage ?: "Could not fetch AI insights.")
            }
        }
    }

    // --- Exam Preparation ---

    fun loadExamQuestions(subject: String, questionCount: Int, difficulty: String, useAi: Boolean) {
        if (!useAi) {
            _examQuestionsState.value = AiTaskState.Success(CurriculumCatalog.defaultExamQuestions(subject))
            return
        }
        val profile = (profileState.value as? UiState.Success)?.data
        viewModelScope.launch {
            _examQuestionsState.value = AiTaskState.Loading
            try {
                val qs = aiRepository.generateMockExam(
                    subject = subject,
                    studentClass = profile?.studentClass ?: "Class 12",
                    board = profile?.board ?: "CBSE",
                    questionCount = questionCount,
                    difficulty = difficulty
                )
                _examQuestionsState.value = AiTaskState.Success(qs)
            } catch (e: TimeoutCancellationException) {
                _examQuestionsState.value = AiTaskState.Error("Exam generation timed out. Try again or use Standard CBSE paper.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Exam generation failed", e)
                _examQuestionsState.value = AiTaskState.Error(e.localizedMessage ?: "Failed to generate mock exam.")
            }
        }
    }

    fun gradeSubjectiveAnswer(question: ExamQuestion, answer: String) {
        if (answer.isBlank()) return
        viewModelScope.launch {
            _subjectiveGradeState.value = AiTaskState.Loading
            try {
                val feedback = aiRepository.evaluateSubjectiveAnswer(
                    question = question.question,
                    rubric = question.rubricOrExplanation,
                    studentAnswer = answer,
                    maxMarks = question.marks
                )
                _subjectiveGradeState.value = AiTaskState.Success(feedback)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _subjectiveGradeState.value = AiTaskState.Error(e.localizedMessage ?: "Grading failed.")
            }
        }
    }

    fun resetExamState() {
        _examQuestionsState.value = AiTaskState.Idle
        _subjectiveGradeState.value = AiTaskState.Idle
    }

    fun submitExamAttempt(
        subject: String,
        title: String,
        totalQuestions: Int,
        correctAnswers: Int,
        durationSeconds: Int,
        weakTopics: List<String>
    ) {
        viewModelScope.launch {
            repository.saveExamAttempt(subject, title, totalQuestions, correctAnswers, durationSeconds, weakTopics)
                .onSuccess { _bannerMessage.value = "Exam report saved!" }
                .onFailure { _bannerMessage.value = it.localizedMessage ?: "Could not save exam report" }
        }
    }

    // --- Pomodoro Focus Timer ---

    fun setTimerDurationMinutes(minutes: Int) {
        timerJob?.cancel()
        _timerRunning.value = false
        _timerTotalSeconds.value = minutes * 60
        _timerRemainingSeconds.value = minutes * 60
    }

    fun setTimerSubject(subject: String) {
        _timerSubject.value = subject
    }

    fun toggleTimer() {
        if (_timerRunning.value) {
            timerJob?.cancel()
            _timerRunning.value = false
        } else {
            _timerRunning.value = true
            timerJob = viewModelScope.launch {
                while (_timerRemainingSeconds.value > 0) {
                    delay(1000L)
                    _timerRemainingSeconds.value -= 1
                }
                _timerRunning.value = false
                val completedMinutes = (_timerTotalSeconds.value / 60).coerceAtLeast(1)
                repository.logStudySession(_timerSubject.value, completedMinutes, "Pomodoro")
                    .onSuccess { _bannerMessage.value = "Focus session logged! (+${completedMinutes * 2} XP)" }
            }
        }
    }

    fun resetTimer() {
        timerJob?.cancel()
        _timerRunning.value = false
        _timerRemainingSeconds.value = _timerTotalSeconds.value
    }

    fun logPartialFocusAndReset() {
        val elapsedSec = _timerTotalSeconds.value - _timerRemainingSeconds.value
        val mins = elapsedSec / 60
        timerJob?.cancel()
        _timerRunning.value = false
        _timerRemainingSeconds.value = _timerTotalSeconds.value
        if (mins >= 1) {
            viewModelScope.launch {
                repository.logStudySession(_timerSubject.value, mins, "Pomodoro")
                    .onSuccess { _bannerMessage.value = "Logged $mins min focus session!" }
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
    }
}
