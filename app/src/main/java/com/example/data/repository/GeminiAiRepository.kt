package com.example.data.repository

import android.graphics.Bitmap
import android.util.Log
import com.example.data.model.AiModelOption
import com.example.data.model.AiRecommendationItem
import com.example.data.model.ChatMessage
import com.example.data.model.ExamQuestion
import com.example.data.model.GeneratedTaskDraft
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

private const val TAG = "GeminiAiRepo"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_PHRASES = listOf(
    "unavailable", "overloaded", "high demand", "resource exhausted",
    "resource_exhausted", "quota", "rate limit", "too many requests", "deadline exceeded"
)

class GeminiAiRepository {

    private fun thinkingFor(modelId: String): ThinkingLevel = when (modelId) {
        "gemini-3.5-flash-lite" -> ThinkingLevel.MINIMAL
        else -> ThinkingLevel.LOW // gemini-4-hydrogen & gemini-3.8-flash reject MINIMAL (HTTP 400)
    }

    private fun createGeneralModel(modelId: String): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelId,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = thinkingFor(modelId)
                }
            }
        )

    private val fallbackGeneralModel by lazy {
        createGeneralModel("gemini-3.5-flash-lite")
    }

    // Schemas for structured JSON generation
    private val scheduleSchema by lazy {
        Schema.obj(
            properties = mapOf(
                "tasks" to Schema.array(
                    items = Schema.obj(
                        properties = mapOf(
                            "title" to Schema.string("Actionable concise study task title"),
                            "subject" to Schema.string("Subject name"),
                            "timeSlot" to Schema.string("Time window e.g. 5:00 PM - 5:45 PM"),
                            "priority" to Schema.enumeration(listOf("High", "Medium", "Low")),
                            "focusType" to Schema.enumeration(listOf("Deep Work", "Notes", "Revision", "Exam Prep")),
                            "durationMinutes" to Schema.integer("Duration in minutes between 15 and 120"),
                            "dayLabel" to Schema.string("Day label such as Today, Tomorrow, Wed")
                        )
                    ),
                    description = "4 to 6 personalized study tasks"
                )
            )
        )
    }

    private val examSchema by lazy {
        Schema.obj(
            properties = mapOf(
                "questions" to Schema.array(
                    items = Schema.obj(
                        properties = mapOf(
                            "question" to Schema.string("Clear CBSE-style exam question"),
                            "isSubjective" to Schema.boolean("True for short answer, false for MCQ"),
                            "options" to Schema.array(items = Schema.string(), description = "4 options for MCQ or empty for subjective"),
                            "correctIndex" to Schema.integer("0-3 for MCQ, -1 for subjective"),
                            "topic" to Schema.string("Short topic tag"),
                            "rubricOrExplanation" to Schema.string("Step-by-step explanation or marking rubric"),
                            "marks" to Schema.integer("Marks value: 2 for MCQ, 3 for subjective")
                        )
                    )
                )
            )
        )
    }

    private val recommendationSchema by lazy {
        Schema.obj(
            properties = mapOf(
                "recommendations" to Schema.array(
                    items = Schema.obj(
                        properties = mapOf(
                            "title" to Schema.string("Concise actionable study recommendation"),
                            "subtitle" to Schema.string("Specific reason or best time to practice"),
                            "confidencePercent" to Schema.integer("Priority percentage 40 to 99"),
                            "actionSubject" to Schema.string("Subject name")
                        )
                    )
                )
            )
        )
    }

    private fun createStructuredModel(modelId: String, schema: Schema, maxTokens: Int = 4096): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelId,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = schema
                maxOutputTokens = maxTokens
                thinkingConfig = thinkingConfig {
                    thinkingLevel = thinkingFor(modelId)
                }
            }
        )

    private val primaryScheduleModel by lazy { createStructuredModel("gemini-4-hydrogen", scheduleSchema, 4096) }
    private val fallbackScheduleModel by lazy { createStructuredModel("gemini-3.5-flash-lite", scheduleSchema, 4096) }

    private val primaryExamModel by lazy { createStructuredModel("gemini-4-hydrogen", examSchema, 6144) }
    private val fallbackExamModel by lazy { createStructuredModel("gemini-3.5-flash-lite", examSchema, 6144) }

    private val primaryRecModel by lazy { createStructuredModel("gemini-4-hydrogen", recommendationSchema, 2048) }
    private val fallbackRecModel by lazy { createStructuredModel("gemini-3.5-flash-lite", recommendationSchema, 2048) }

    private fun isTransientFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val msg = e.message.orEmpty().lowercase()
            if ("app check" in msg || NON_TRANSIENT_HTTP_REGEX.containsMatchIn(msg)) return false
            return TRANSIENT_HTTP_REGEX.containsMatchIn(msg) || TRANSIENT_PHRASES.any { it in msg }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out; falling back to flash-lite", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientFailure(e)) throw e
            Log.w(TAG, "Primary model hit transient error; falling back to flash-lite", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    suspend fun streamTutorReply(
        selectedModel: AiModelOption,
        historyMessages: List<ChatMessage>,
        userPrompt: String,
        subject: String,
        language: String,
        ncertMode: Boolean,
        mode: String,
        attachedImage: Bitmap? = null,
        attachedPdfBytes: ByteArray? = null,
        onChunk: (String) -> Unit
    ): String {
        val systemStyle = buildString {
            append("You are STUDYOS AI Tutor, a friendly, precise, exam-focused tutor for school students. ")
            append("Subject focus: $subject. ")
            append("Respond in $language (if Hindi, write clear Devanagari Hindi with standard math/science symbols; if Hinglish, blend Hindi and English smoothly). ")
            if (ncertMode) {
                append("Strictly align explanations, terminology, and steps with NCERT/CBSE syllabus textbooks. ")
            }
            when (mode) {
                "notes" -> append("Produce crisp, structured Quick Notes with bullet points, key definitions, and highlighted formulas.")
                "quiz" -> append("Generate a 4-question practice quiz with options (A-D) and a concise Answer Key with explanations at the end.")
                else -> append("Explain step by step clearly with intuition, formula/concept, and a short takeaway. Keep formatting clean using simple bullets and headings (no cluttered raw markdown symbols).")
            }
        }

        val chatHistory: List<Content> = historyMessages.takeLast(8).map { msg ->
            content(role = if (msg.role == "model") "model" else "user") {
                text(msg.text.take(2000))
            }
        }

        val promptContent = content("user") {
            text("$systemStyle\n\nStudent request: $userPrompt")
            if (attachedImage != null) {
                image(attachedImage)
            }
            if (attachedPdfBytes != null && attachedPdfBytes.size < 18 * 1024 * 1024) {
                inlineData(attachedPdfBytes, "application/pdf")
            }
        }

        val primary = createGeneralModel(selectedModel.modelId)
        val fallback = fallbackGeneralModel

        return runWithFallback(primary, fallback) { model ->
            val accumulated = StringBuilder()
            val stream = if (attachedImage == null && attachedPdfBytes == null && chatHistory.isNotEmpty()) {
                model.startChat(history = chatHistory).sendMessageStream(promptContent)
            } else {
                model.generateContentStream(promptContent)
            }
            stream.collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    accumulated.append(delta)
                    onChunk(accumulated.toString())
                }
            }
            accumulated.toString()
        }
    }

    suspend fun solveScannedContent(
        bitmap: Bitmap?,
        pdfBytes: ByteArray?,
        extraPrompt: String,
        language: String,
        onChunk: (String) -> Unit
    ): String {
        val promptText = buildString {
            append("Act as an OCR + step-by-step exam solver for STUDYOS. ")
            append("Language: $language. ")
            append("1. First write 'EXTRACTED QUESTION:' and transcribe the visible text/math/diagram accurately. ")
            append("2. Next write 'KEY CONCEPT / FORMULA:' naming the governing law or formula. ")
            append("3. Next write 'STEP-BY-STEP SOLUTION:' breaking down every algebraic or logical step cleanly. ")
            append("4. Finish with 'FINAL ANSWER:' concisely. ")
            if (extraPrompt.isNotBlank()) append("Student note: $extraPrompt")
        }

        val payload = content("user") {
            text(promptText)
            if (bitmap != null) image(bitmap)
            if (pdfBytes != null && pdfBytes.size < 18 * 1024 * 1024) {
                inlineData(pdfBytes, "application/pdf")
            }
        }

        return runWithFallback(
            createGeneralModel("gemini-4-hydrogen"),
            fallbackGeneralModel
        ) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(payload).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                    onChunk(buffer.toString())
                }
            }
            buffer.toString()
        }
    }

    suspend fun generateStudySchedule(
        goal: String,
        hoursPerDay: String,
        focusTypes: List<String>,
        subjects: List<String>,
        upcomingExam: String,
        attachmentBitmap: Bitmap? = null,
        attachmentPdfBytes: ByteArray? = null
    ): List<GeneratedTaskDraft> {
        val promptText = buildString {
            append("Create a realistic, high-impact student study schedule with 5 tasks. ")
            append("Goal: $goal. ")
            append("Available time: $hoursPerDay. ")
            append("Focus modes: ${focusTypes.joinToString(", ").ifBlank { "Revision" }}. ")
            append("Subjects: ${subjects.joinToString(", ").ifBlank { "Physics, Chemistry, Mathematics" }}. ")
            if (upcomingExam.isNotBlank()) append("Upcoming exam: $upcomingExam. ")
            append("Use realistic time slots (like '5:00 PM - 5:45 PM'), durations 20-90 mins, and dayLabel values like 'Today' or 'Tomorrow'.")
        }

        val payload = content("user") {
            text(promptText)
            if (attachmentBitmap != null) image(attachmentBitmap)
            if (attachmentPdfBytes != null && attachmentPdfBytes.size < 18 * 1024 * 1024) {
                inlineData(attachmentPdfBytes, "application/pdf")
            }
        }

        val jsonStr = runWithFallback(primaryScheduleModel, fallbackScheduleModel) { model ->
            val buf = StringBuilder()
            model.generateContentStream(payload).collect { chunk ->
                buf.append(chunk.text.orEmpty())
            }
            buf.toString()
        }

        val root = JSONObject(jsonStr)
        val arr = root.getJSONArray("tasks")
        return (0 until arr.length()).map { i ->
            val obj = arr.getJSONObject(i)
            GeneratedTaskDraft(
                title = obj.optString("title", "Focused Study Block"),
                subject = obj.optString("subject", subjects.firstOrNull() ?: "General"),
                timeSlot = obj.optString("timeSlot", "5:00 PM - 5:45 PM"),
                priority = obj.optString("priority", "Medium"),
                focusType = obj.optString("focusType", "Revision"),
                durationMinutes = obj.optInt("durationMinutes", 45).coerceIn(15, 120),
                dayLabel = obj.optString("dayLabel", "Today")
            )
        }
    }

    suspend fun generateMockExam(
        subject: String,
        studentClass: String,
        board: String,
        questionCount: Int,
        difficulty: String
    ): List<ExamQuestion> {
        val count = questionCount.coerceIn(4, 10)
        val prompt = "Generate a $count-question $board $studentClass mock test in $subject ($difficulty difficulty). " +
            "Include ${count - 1} MCQs (isSubjective=false, 4 crisp options, correctIndex 0-3, marks=2) " +
            "and 1 short-answer subjective question (isSubjective=true, options=[], correctIndex=-1, marks=3). " +
            "Include accurate topic tags and clear rubricOrExplanation."

        val jsonStr = runWithFallback(primaryExamModel, fallbackExamModel) { model ->
            val buf = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                buf.append(chunk.text.orEmpty())
            }
            buf.toString()
        }

        val root = JSONObject(jsonStr)
        val arr = root.getJSONArray("questions")
        return (0 until arr.length()).map { i ->
            val o = arr.getJSONObject(i)
            val optsArr = o.optJSONArray("options")
            val opts = if (optsArr != null) {
                (0 until optsArr.length()).map { optsArr.getString(it) }
            } else emptyList()
            ExamQuestion(
                id = "ai_q_$i",
                question = o.getString("question"),
                isSubjective = o.optBoolean("isSubjective", false),
                options = opts,
                correctIndex = o.optInt("correctIndex", 0),
                topic = o.optString("topic", subject),
                rubricOrExplanation = o.optString("rubricOrExplanation", ""),
                marks = o.optInt("marks", if (o.optBoolean("isSubjective", false)) 3 else 2)
            )
        }
    }

    suspend fun evaluateSubjectiveAnswer(
        question: String,
        rubric: String,
        studentAnswer: String,
        maxMarks: Int
    ): String {
        val prompt = "Grade this CBSE student answer concisely out of $maxMarks marks.\n" +
            "Question: $question\nModel rubric: $rubric\nStudent answer: $studentAnswer\n" +
            "Respond in 3 short lines: Score (X/$maxMarks), Strengths, and What to improve."
        return runWithFallback(fallbackGeneralModel, fallbackGeneralModel) { model ->
            val buf = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                buf.append(chunk.text.orEmpty())
            }
            buf.toString()
        }
    }

    suspend fun generateProgressRecommendations(
        studentClass: String,
        subjects: List<String>,
        weakTopics: List<String>,
        totalMinutes: Long,
        lessonsDone: Long
    ): List<AiRecommendationItem> {
        val prompt = "Given a $studentClass student with $totalMinutes total study minutes, $lessonsDone lessons completed, " +
            "subjects ${subjects.joinToString(", ")}, and weak topics ${weakTopics.joinToString(", ").ifBlank { "none yet" }}, " +
            "provide 3 concise, high-impact Smart Suggestions with priority confidencePercent (55-96)."
        val jsonStr = runWithFallback(primaryRecModel, fallbackRecModel) { model ->
            val buf = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                buf.append(chunk.text.orEmpty())
            }
            buf.toString()
        }
        val arr = JSONObject(jsonStr).getJSONArray("recommendations")
        return (0 until arr.length()).map { i ->
            val o = arr.getJSONObject(i)
            AiRecommendationItem(
                title = o.optString("title", "Revise key formulas"),
                subtitle = o.optString("subtitle", "Best time: Morning 8–10 AM"),
                confidencePercent = o.optInt("confidencePercent", 80).coerceIn(40, 99),
                actionSubject = o.optString("actionSubject", subjects.firstOrNull() ?: "Physics")
            )
        }
    }
}
