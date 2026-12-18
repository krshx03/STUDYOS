package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AiTaskState
import com.example.data.model.ExamQuestion
import com.example.ui.components.AmbientMidnightBackground
import com.example.ui.components.CircularProgressRing
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassChip
import com.example.ui.components.GradientPillButton
import com.example.ui.components.StatusBadge
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.ErrorCoral
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.GlassFillSubtle
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LimeAccent
import com.example.ui.theme.NeonPink
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.WarningAmber
import kotlinx.coroutines.delay

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ExamScreen(
    examQuestionsState: AiTaskState<List<ExamQuestion>>,
    subjectiveGradeState: AiTaskState<String>,
    onBack: () -> Unit,
    onGenerateExam: (subject: String, count: Int, difficulty: String, useAi: Boolean) -> Unit,
    onGradeSubjective: (ExamQuestion, String) -> Unit,
    onSubmitAttempt: (subject: String, title: String, total: Int, correct: Int, durationSec: Int, weakTopics: List<String>) -> Unit,
    onResetExam: () -> Unit
) {
    BackHandler {
        onResetExam()
        onBack()
    }

    var selectedSubject by remember { mutableStateOf("Physics") }
    var selectedCount by remember { mutableIntStateOf(5) }
    var difficulty by remember { mutableStateOf("Board Level") }

    var currentIndex by remember { mutableIntStateOf(0) }
    var submitted by remember { mutableStateOf(false) }
    var elapsedSeconds by remember { mutableIntStateOf(0) }
    val mcqSelections = remember { mutableStateMapOf<String, Int>() }
    val subjectiveAnswers = remember { mutableStateMapOf<String, String>() }

    val questions = (examQuestionsState as? AiTaskState.Success)?.data
    val inExam = questions != null && !submitted
    val totalAllowedSec = (questions?.size ?: 5) * 90

    LaunchedEffect(inExam) {
        if (inExam) {
            elapsedSeconds = 0
            while (elapsedSeconds < totalAllowedSec) {
                delay(1000L)
                elapsedSeconds += 1
            }
        }
    }

    AmbientMidnightBackground {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .align(Alignment.TopCenter)
                .windowInsetsPadding(WindowInsets.statusBars),
            contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 12.dp, bottom = 112.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = {
                            onResetExam()
                            onBack()
                        }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextPrimary)
                        }
                        Column {
                            Text("CBSE Mock Exam", style = MaterialTheme.typography.headlineMedium, color = TextPrimary)
                            Text(
                                text = if (inExam) "$selectedSubject • ${questions!!.size} Questions" else "Timed MCQs + AI-graded subjective paper",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                    }
                    if (inExam) {
                        val rem = (totalAllowedSec - elapsedSeconds).coerceAtLeast(0)
                        StatusBadge(
                            text = String.format("%02d:%02d", rem / 60, rem % 60),
                            color = if (rem < 60) ErrorCoral else LimeAccent
                        )
                    }
                }
            }

            if (questions == null) {
                // Exam Builder Setup Screen
                item {
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            Text("Select Subject", style = MaterialTheme.typography.titleSmall, color = ElectricCyan)
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                listOf("Physics", "Chemistry", "Mathematics", "Biology", "Computer Sci", "English").forEach { s ->
                                    GlassChip(label = s, selected = selectedSubject == s, onClick = { selectedSubject = s })
                                }
                            }

                            Text("Paper Length", style = MaterialTheme.typography.titleSmall, color = ElectricCyan)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf(4, 5, 8).forEach { c ->
                                    GlassChip(
                                        label = "$c Qs",
                                        selected = selectedCount == c,
                                        onClick = { selectedCount = c },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }

                            Text("Difficulty", style = MaterialTheme.typography.titleSmall, color = ElectricCyan)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf("Easy", "Board Level", "JEE/Hard").forEach { d ->
                                    GlassChip(
                                        label = d,
                                        selected = difficulty == d,
                                        onClick = { difficulty = d },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }

                            if (examQuestionsState is AiTaskState.Error) {
                                Text(examQuestionsState.message, style = MaterialTheme.typography.bodySmall, color = ErrorCoral)
                            }

                            GradientPillButton(
                                text = if (examQuestionsState is AiTaskState.Loading) "Generating AI Paper…" else "Generate AI Mock Test",
                                icon = Icons.Filled.AutoAwesome,
                                enabled = examQuestionsState !is AiTaskState.Loading,
                                colors = listOf(ElectricViolet, NeonPink),
                                testTag = "exam_generate_ai_button",
                                onClick = {
                                    submitted = false
                                    currentIndex = 0
                                    mcqSelections.clear()
                                    subjectiveAnswers.clear()
                                    onGenerateExam(selectedSubject, selectedCount, difficulty, true)
                                },
                                modifier = Modifier.fillMaxWidth()
                            )

                            GradientPillButton(
                                text = "Start Instant Standard CBSE Paper",
                                icon = Icons.Filled.Quiz,
                                enabled = examQuestionsState !is AiTaskState.Loading,
                                colors = listOf(ElectricBlue, ElectricCyan),
                                onClick = {
                                    submitted = false
                                    currentIndex = 0
                                    mcqSelections.clear()
                                    subjectiveAnswers.clear()
                                    onGenerateExam(selectedSubject, selectedCount, difficulty, false)
                                },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
                if (examQuestionsState is AiTaskState.Loading) {
                    item {
                        GlassCard {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                CircularProgressIndicator(color = ElectricCyan, strokeWidth = 2.dp, modifier = Modifier.size(20.dp))
                                Text("Crafting CBSE-style questions & rubrics…", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                            }
                        }
                    }
                }
            } else if (!submitted) {
                // Active Exam Runner
                val q = questions[currentIndex.coerceIn(questions.indices)]

                // Question Palette
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        questions.forEachIndexed { idx, item ->
                            val answered = if (item.isSubjective) !subjectiveAnswers[item.id].isNullOrBlank() else mcqSelections.containsKey(item.id)
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(CircleShape)
                                    .background(
                                        when {
                                            idx == currentIndex -> ElectricCyan
                                            answered -> EmeraldAccent.copy(alpha = 0.4f)
                                            else -> Color(0x381E3A63)
                                        }
                                    )
                                    .border(1.dp, GlassBorder, CircleShape)
                                    .clickable { currentIndex = idx },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    "${idx + 1}",
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    color = if (idx == currentIndex) Color(0xFF061522) else TextPrimary
                                )
                            }
                        }
                    }
                }

                item {
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                StatusBadge(text = if (q.isSubjective) "Subjective • ${q.marks}M" else "MCQ • ${q.marks}M", color = ElectricCyan)
                                StatusBadge(text = q.topic, color = ElectricViolet)
                            }
                            Text(
                                text = "Q${currentIndex + 1}. ${q.question}",
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary
                            )

                            if (!q.isSubjective) {
                                q.options.forEachIndexed { idx, opt ->
                                    val chosen = mcqSelections[q.id] == idx
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(if (chosen) ElectricBlue.copy(alpha = 0.4f) else Color(0x281B355C))
                                            .border(1.dp, if (chosen) ElectricCyan else GlassBorder.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
                                            .clickable { mcqSelections[q.id] = idx }
                                            .padding(14.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text("${('A' + idx)}. $opt", style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                                    }
                                }
                            } else {
                                val ans = subjectiveAnswers[q.id].orEmpty()
                                OutlinedTextField(
                                    value = ans,
                                    onValueChange = { subjectiveAnswers[q.id] = it },
                                    placeholder = { Text("Write your concise CBSE answer here…", color = TextSecondary) },
                                    minLines = 4,
                                    shape = RoundedCornerShape(16.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = ElectricCyan,
                                        unfocusedBorderColor = GlassBorder,
                                        focusedTextColor = TextPrimary,
                                        unfocusedTextColor = TextPrimary,
                                        focusedContainerColor = GlassFillSubtle,
                                        unfocusedContainerColor = GlassFillSubtle
                                    ),
                                    modifier = Modifier.fillMaxWidth()
                                )
                                GradientPillButton(
                                    text = if (subjectiveGradeState is AiTaskState.Loading) "AI Grading…" else "Instant AI Feedback",
                                    enabled = ans.isNotBlank() && subjectiveGradeState !is AiTaskState.Loading,
                                    colors = listOf(ElectricViolet, ElectricCyan),
                                    onClick = { onGradeSubjective(q, ans) },
                                    modifier = Modifier.fillMaxWidth()
                                )
                                if (subjectiveGradeState is AiTaskState.Success) {
                                    GlassCard(cornerRadius = 14.dp, borderColor = LimeAccent.copy(alpha = 0.5f)) {
                                        Text(subjectiveGradeState.data, style = MaterialTheme.typography.bodySmall, color = TextPrimary)
                                    }
                                }
                            }
                        }
                    }
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (currentIndex > 0) {
                            GradientPillButton(
                                text = "Previous",
                                colors = listOf(Color(0xFF1F2F4C), Color(0xFF283A56)),
                                onClick = { currentIndex -= 1 },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (currentIndex < questions.lastIndex) {
                            GradientPillButton(
                                text = "Next",
                                onClick = { currentIndex += 1 },
                                modifier = Modifier.weight(1f)
                            )
                        } else {
                            GradientPillButton(
                                text = "Submit Exam",
                                icon = Icons.Filled.CheckCircle,
                                colors = listOf(EmeraldAccent, LimeAccent),
                                textColor = Color(0xFF06150E),
                                onClick = {
                                    val mcqs = questions.filter { !it.isSubjective }
                                    val correct = mcqs.count { mcqSelections[it.id] == it.correctIndex }
                                    val totalAttemptable = mcqs.size.coerceAtLeast(1)
                                    val weak = mcqs.filter { mcqSelections[it.id] != it.correctIndex }.map { it.topic }.distinct()
                                    onSubmitAttempt(
                                        selectedSubject,
                                        "$selectedSubject $difficulty Test",
                                        totalAttemptable,
                                        correct,
                                        elapsedSeconds,
                                        weak
                                    )
                                    submitted = true
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            } else {
                // Performance Report
                val mcqs = questions.filter { !it.isSubjective }
                val correct = mcqs.count { mcqSelections[it.id] == it.correctIndex }
                val total = mcqs.size.coerceAtLeast(1)
                val percent = (correct * 100) / total
                item {
                    GlassCard(borderColor = LimeAccent.copy(alpha = 0.6f)) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text("Exam Report Saved!", style = MaterialTheme.typography.headlineMedium, color = LimeAccent)
                            CircularProgressRing(
                                progress = percent / 100f,
                                size = 96.dp,
                                strokeWidth = 10.dp,
                                activeColor = if (percent >= 70) LimeAccent else WarningAmber,
                                centerText = "$percent%"
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceEvenly
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("$correct / $total", fontFamily = JetBrainsMonoFontFamily, fontWeight = FontWeight.Bold, color = TextPrimary)
                                    Text("MCQs Correct", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                                }
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(String.format("%02d:%02d", elapsedSeconds / 60, elapsedSeconds % 60), fontFamily = JetBrainsMonoFontFamily, fontWeight = FontWeight.Bold, color = ElectricCyan)
                                    Text("Time Taken", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                                }
                            }
                            GradientPillButton(
                                text = "Take Another Mock Test",
                                onClick = {
                                    submitted = false
                                    onResetExam()
                                },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }

                itemsIndexed(questions) { idx, q ->
                    val chosen = mcqSelections[q.id]
                    val ok = !q.isSubjective && chosen == q.correctIndex
                    GlassCard(borderColor = if (q.isSubjective) ElectricCyan.copy(alpha = 0.4f) else if (ok) EmeraldAccent.copy(alpha = 0.5f) else ErrorCoral.copy(alpha = 0.5f)) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            StatusBadge(
                                text = if (q.isSubjective) "Model Rubric" else if (ok) "Correct" else "Review Topic: ${q.topic}",
                                color = if (q.isSubjective) ElectricCyan else if (ok) EmeraldAccent else ErrorCoral
                            )
                            Text("Q${idx + 1}. ${q.question}", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                            Text(q.rubricOrExplanation, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        }
                    }
                }
            }
        }
    }
}
