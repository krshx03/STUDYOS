package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.core.configureAppCheck
import com.example.core.signOut
import com.example.data.model.SubjectCurriculum
import com.example.data.model.UiState
import com.example.data.model.UserProfile
import com.example.data.repository.GeminiAiRepository
import com.example.data.repository.StudyRepository
import com.example.ui.components.AmbientMidnightBackground
import com.example.ui.components.FloatingGlassBottomBar
import com.example.ui.components.MainTab
import com.example.ui.screens.AiTutorScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.ExamScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LearnScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.PlannerScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.ProgressScreen
import com.example.ui.screens.ScanSolveScreen
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.MidnightElevated
import com.example.ui.theme.StudyOSTheme
import com.example.ui.theme.TextPrimary
import com.example.viewmodel.StudyViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import java.util.Calendar

enum class OverlayScreen {
    NONE,
    PLANNER,
    SCAN,
    EXAM
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // CRITICAL: Configure Firebase App Check with launch intent BEFORE setContent or ViewModels
        configureAppCheck(this, intent)

        enableEdgeToEdge()

        setContent {
            StudyOSTheme {
                StudyOSAppRoot()
            }
        }
    }
}

@Composable
private fun StudyOSAppRoot() {
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    val user = currentUser
    if (user == null) {
        AuthScreen(onAuthSuccess = { currentUser = Firebase.auth.currentUser })
    } else {
        val uid = user.uid
        // Key composition & ViewModel strictly by uid so sign-out/account-switch never leaks listeners
        key(uid) {
            val viewModel: StudyViewModel = viewModel(
                key = uid,
                factory = viewModelFactory {
                    initializer {
                        val app = checkNotNull(this[APPLICATION_KEY])
                        val databaseId = app.getString(R.string.firestore_database_id)
                        val db = FirebaseFirestore.getInstance(databaseId)
                        StudyViewModel(
                            repository = StudyRepository(db),
                            aiRepository = GeminiAiRepository(),
                            currentUserId = uid,
                            initialDisplayName = user.displayName.orEmpty().ifBlank { "Student" },
                            initialEmail = user.email.orEmpty()
                        )
                    }
                }
            )
            StudyOSMainShell(viewModel = viewModel)
        }
    }
}

@Composable
private fun StudyOSMainShell(viewModel: StudyViewModel) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val profileState by viewModel.profileState.collectAsStateWithLifecycle()
    val chatState by viewModel.chatMessagesState.collectAsStateWithLifecycle()
    val tasksState by viewModel.tasksState.collectAsStateWithLifecycle()
    val notesState by viewModel.notesState.collectAsStateWithLifecycle()
    val chapterProgressState by viewModel.chapterProgressState.collectAsStateWithLifecycle()
    val examAttemptsState by viewModel.examAttemptsState.collectAsStateWithLifecycle()
    val studySessionsState by viewModel.studySessionsState.collectAsStateWithLifecycle()

    val selectedModel by viewModel.selectedModel.collectAsStateWithLifecycle()
    val tutorState by viewModel.tutorState.collectAsStateWithLifecycle()
    val tutorSubject by viewModel.tutorSubject.collectAsStateWithLifecycle()
    val tutorLanguage by viewModel.tutorLanguage.collectAsStateWithLifecycle()
    val ncertMode by viewModel.ncertMode.collectAsStateWithLifecycle()
    val scanState by viewModel.scanState.collectAsStateWithLifecycle()
    val scheduleState by viewModel.scheduleState.collectAsStateWithLifecycle()
    val recommendationsState by viewModel.recommendationsState.collectAsStateWithLifecycle()
    val examQuestionsState by viewModel.examQuestionsState.collectAsStateWithLifecycle()
    val subjectiveGradeState by viewModel.subjectiveGradeState.collectAsStateWithLifecycle()

    val timerTotal by viewModel.timerTotalSeconds.collectAsStateWithLifecycle()
    val timerRemaining by viewModel.timerRemainingSeconds.collectAsStateWithLifecycle()
    val timerRunning by viewModel.timerRunning.collectAsStateWithLifecycle()
    val timerSubject by viewModel.timerSubject.collectAsStateWithLifecycle()
    val bannerMessage by viewModel.bannerMessage.collectAsStateWithLifecycle()

    var currentTab by remember { mutableStateOf(MainTab.HOME) }
    var overlay by remember { mutableStateOf(OverlayScreen.NONE) }
    var pendingSubject by remember { mutableStateOf<SubjectCurriculum?>(null) }
    var pendingTutorDraft by remember { mutableStateOf<String?>(null) }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(bannerMessage) {
        val msg = bannerMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearBanner()
        }
    }

    // Wait for initial profile fetch so we show Onboarding cleanly for brand-new users
    if (profileState is UiState.Loading) {
        AmbientMidnightBackground {
            CircularProgressIndicator(
                color = ElectricCyan,
                modifier = Modifier.align(Alignment.Center)
            )
        }
        return
    }

    val profile = (profileState as? UiState.Success)?.data ?: UserProfile(
        userId = viewModel.currentUserId,
        displayName = "Student",
        onboardingDone = false
    )

    if (!profile.onboardingDone) {
        OnboardingScreen(
            initialName = profile.displayName,
            onComplete = { name, cls, brd, subjs, lang, goal ->
                viewModel.completeOnboarding(name, cls, brd, subjs, lang, goal)
            }
        )
        return
    }

    val tasks = (tasksState as? UiState.Success)?.data ?: emptyList()
    val messages = (chatState as? UiState.Success)?.data ?: emptyList()
    val notes = (notesState as? UiState.Success)?.data ?: emptyList()
    val chapterProgress = (chapterProgressState as? UiState.Success)?.data ?: emptyList()
    val examAttempts = (examAttemptsState as? UiState.Success)?.data ?: emptyList()
    val studySessions = (studySessionsState as? UiState.Success)?.data ?: emptyList()

    val todayIso = remember {
        val javaDay = Calendar.getInstance().get(Calendar.DAY_OF_WEEK)
        if (javaDay == Calendar.SUNDAY) 7 else javaDay - 1
    }
    val todayMinutes = remember(studySessions, todayIso) {
        studySessions.filter { it.dayOfWeek.toInt() == todayIso }.sumOf { it.durationMinutes.toInt() }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        if (overlay != OverlayScreen.NONE) {
            when (overlay) {
                OverlayScreen.PLANNER -> PlannerScreen(
                    tasks = tasks,
                    scheduleState = scheduleState,
                    timerTotalSeconds = timerTotal,
                    timerRemainingSeconds = timerRemaining,
                    timerRunning = timerRunning,
                    timerSubject = timerSubject,
                    onBack = { overlay = OverlayScreen.NONE },
                    onGenerateSchedule = viewModel::generateSmartSchedule,
                    onAddCustomTask = viewModel::addCustomTask,
                    onToggleTask = viewModel::toggleTaskCompleted,
                    onDeleteTask = viewModel::deleteTask,
                    onSetTimerMinutes = viewModel::setTimerDurationMinutes,
                    onSetTimerSubject = viewModel::setTimerSubject,
                    onToggleTimer = viewModel::toggleTimer,
                    onResetTimer = viewModel::resetTimer,
                    onLogPartialAndReset = viewModel::logPartialFocusAndReset
                )

                OverlayScreen.SCAN -> ScanSolveScreen(
                    scanState = scanState,
                    defaultLanguage = tutorLanguage,
                    onBack = { overlay = OverlayScreen.NONE },
                    onSolve = viewModel::solveScan,
                    onSaveNote = { title, subj, content ->
                        viewModel.saveNote(title, subj, content, "Scan & Solve")
                    },
                    onAskFollowUp = { prompt ->
                        pendingTutorDraft = prompt
                        overlay = OverlayScreen.NONE
                        currentTab = MainTab.AI_TUTOR
                    }
                )

                OverlayScreen.EXAM -> ExamScreen(
                    examQuestionsState = examQuestionsState,
                    subjectiveGradeState = subjectiveGradeState,
                    onBack = { overlay = OverlayScreen.NONE },
                    onGenerateExam = viewModel::loadExamQuestions,
                    onGradeSubjective = viewModel::gradeSubjectiveAnswer,
                    onSubmitAttempt = viewModel::submitExamAttempt,
                    onResetExam = viewModel::resetExamState
                )

                OverlayScreen.NONE -> Unit
            }
        } else {
            Crossfade(targetState = currentTab, label = "main_tab") { tab ->
                when (tab) {
                    MainTab.HOME -> HomeScreen(
                        profile = profile,
                        tasks = tasks,
                        todayMinutes = todayMinutes,
                        onOpenScan = { overlay = OverlayScreen.SCAN },
                        onOpenAiTutor = { draft ->
                            if (!draft.isNullOrBlank()) pendingTutorDraft = draft
                            currentTab = MainTab.AI_TUTOR
                        },
                        onOpenPlanner = { overlay = OverlayScreen.PLANNER },
                        onOpenExam = { overlay = OverlayScreen.EXAM },
                        onOpenSubject = { subj ->
                            pendingSubject = subj
                            currentTab = MainTab.LEARN
                        },
                        onToggleTask = viewModel::toggleTaskCompleted
                    )

                    MainTab.LEARN -> LearnScreen(
                        chapterProgressList = chapterProgress,
                        initialSubject = pendingSubject,
                        onConsumeInitialSubject = { pendingSubject = null },
                        onMarkChapter = { subjId, chId, mastery, done ->
                            viewModel.markChapterProgress(subjId, chId, mastery, done)
                        },
                        onAskAi = { subj, prompt ->
                            viewModel.setTutorSubject(subj)
                            pendingTutorDraft = prompt
                            currentTab = MainTab.AI_TUTOR
                        },
                        onSaveNote = { title, subj, content ->
                            viewModel.saveNote(title, subj, content, "Chapter")
                        }
                    )

                    MainTab.AI_TUTOR -> AiTutorScreen(
                        messages = messages,
                        tutorState = tutorState,
                        selectedModel = selectedModel,
                        subject = tutorSubject,
                        language = tutorLanguage,
                        ncertMode = ncertMode,
                        initialDraftPrompt = pendingTutorDraft,
                        onConsumeDraftPrompt = { pendingTutorDraft = null },
                        onSelectModel = viewModel::setSelectedModel,
                        onSelectSubject = viewModel::setTutorSubject,
                        onSelectLanguage = viewModel::setTutorLanguage,
                        onToggleNcertMode = viewModel::toggleNcertMode,
                        onSendMessage = viewModel::sendTutorMessage,
                        onSaveNote = { title, subj, content ->
                            viewModel.saveNote(title, subj, content, "AI Tutor")
                        },
                        onClearChat = viewModel::clearChatHistory
                    )

                    MainTab.PROGRESS -> ProgressScreen(
                        profile = profile,
                        chapterProgress = chapterProgress,
                        examAttempts = examAttempts,
                        studySessions = studySessions,
                        recommendationsState = recommendationsState,
                        onRefreshRecommendations = viewModel::refreshRecommendations,
                        onPracticeSubject = { subjName ->
                            viewModel.setTutorSubject(subjName)
                            pendingTutorDraft = "Help me master weak concepts in $subjName with practice questions."
                            currentTab = MainTab.AI_TUTOR
                        }
                    )

                    MainTab.PROFILE -> ProfileScreen(
                        profile = profile,
                        notes = notes,
                        exams = examAttempts,
                        selectedModel = selectedModel,
                        onSelectModel = viewModel::setSelectedModel,
                        onUpdatePreferences = viewModel::updatePreferences,
                        onDeleteNote = viewModel::deleteNote,
                        onSignOut = {
                            signOut(credentialManager = credentialManager, scope = scope)
                        }
                    )
                }
            }

            FloatingGlassBottomBar(
                currentTab = currentTab,
                onSelectTab = { currentTab = it },
                modifier = Modifier.align(Alignment.BottomCenter)
            )
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(bottom = 86.dp, start = 16.dp, end = 16.dp)
        ) { data ->
            Snackbar(
                snackbarData = data,
                containerColor = MidnightElevated,
                contentColor = TextPrimary
            )
        }
    }
}
