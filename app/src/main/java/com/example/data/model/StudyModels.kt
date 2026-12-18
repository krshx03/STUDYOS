package com.example.data.model

import androidx.annotation.Keep
import androidx.compose.ui.graphics.Color
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

sealed interface AiTaskState<out T> {
    data object Idle : AiTaskState<Nothing>
    data object Loading : AiTaskState<Nothing>
    data class Streaming(val partialText: String) : AiTaskState<Nothing>
    data class Success<T>(val data: T) : AiTaskState<T>
    data class Error(val message: String) : AiTaskState<Nothing>
}

enum class AiModelOption(val modelId: String, val label: String, val badge: String) {
    HYDROGEN("gemini-4-hydrogen", "Gemini 4 Hydrogen", "Balanced"),
    FLASH_LITE("gemini-3.5-flash-lite", "Gemini 3.5 Flash-Lite", "Fast"),
    FLASH_38("gemini-3.8-flash", "Gemini 3.8 Flash", "Smart")
}

// --- Firestore Persisted Models (1:1 parity with firestore.rules) ---

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "Student",
    val email: String = "",
    val studentClass: String = "Class 12",
    val board: String = "CBSE",
    val subjects: List<String> = listOf("Physics", "Chemistry", "Mathematics", "Biology"),
    val language: String = "English",
    val onboardingDone: Boolean = false,
    val streakDays: Long = 1L,
    val xp: Long = 0L,
    val totalStudyMinutes: Long = 0L,
    val lessonsCompleted: Long = 0L,
    val dailyGoalMinutes: Long = 120L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ChatMessage(
    @DocumentId val id: String = "",
    val userId: String = "",
    val sessionId: String = "default",
    val role: String = "user",
    val text: String = "",
    val subject: String = "General",
    val mode: String = "tutor",
    val language: String = "English",
    val attachmentLabel: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class StudyTask(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val subject: String = "Physics",
    val timeSlot: String = "4:00 PM - 5:00 PM",
    val priority: String = "Medium",
    val focusType: String = "Revision",
    val durationMinutes: Long = 45L,
    val completed: Boolean = false,
    val dayLabel: String = "Today",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SavedNote(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val subject: String = "General",
    val content: String = "",
    val source: String = "AI Tutor",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ChapterProgress(
    @DocumentId val id: String = "",
    val userId: String = "",
    val subjectId: String = "",
    val chapterId: String = "",
    val masteryPercent: Long = 0L,
    val completed: Boolean = false,
    val timeSpentMinutes: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ExamAttempt(
    @DocumentId val id: String = "",
    val userId: String = "",
    val subject: String = "Physics",
    val title: String = "Mock Test",
    val totalQuestions: Long = 5L,
    val correctAnswers: Long = 0L,
    val scorePercent: Long = 0L,
    val durationSeconds: Long = 0L,
    val weakTopics: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class StudySession(
    @DocumentId val id: String = "",
    val userId: String = "",
    val subject: String = "General",
    val durationMinutes: Long = 25L,
    val dayOfWeek: Long = 1L,
    val sessionType: String = "Pomodoro",
    @ServerTimestamp val createdAt: Timestamp? = null
)

// --- Bundled Curriculum & AI Structured Response Models ---

data class DefinitionItem(val term: String, val definition: String)

data class FormulaItem(val label: String, val expression: String, val note: String)

data class McqItem(
    val id: String,
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String,
    val topic: String = ""
)

data class QaItem(val question: String, val answer: String, val marks: Int)

data class DiagramSpec(val title: String, val caption: String, val nodes: List<String>)

data class ChapterDetail(
    val id: String,
    val subjectId: String,
    val number: Int,
    val title: String,
    val summary: String,
    val estimatedMinutes: Int,
    val explanation: List<String>,
    val definitions: List<DefinitionItem>,
    val formulas: List<FormulaItem>,
    val keyNotes: List<String>,
    val diagram: DiagramSpec,
    val mcqs: List<McqItem>,
    val shortAnswers: List<QaItem>,
    val longAnswers: List<QaItem>
)

data class SubjectCurriculum(
    val id: String,
    val name: String,
    val shortTag: String,
    val description: String,
    val accentColor: Color,
    val chapters: List<ChapterDetail>
)

data class GeneratedTaskDraft(
    val title: String,
    val subject: String,
    val timeSlot: String,
    val priority: String,
    val focusType: String,
    val durationMinutes: Int,
    val dayLabel: String
)

data class ExamQuestion(
    val id: String,
    val question: String,
    val isSubjective: Boolean,
    val options: List<String>,
    val correctIndex: Int,
    val topic: String,
    val rubricOrExplanation: String,
    val marks: Int
)

data class AiRecommendationItem(
    val title: String,
    val subtitle: String,
    val confidencePercent: Int,
    val actionSubject: String
)
