package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AiRecommendationItem
import com.example.data.model.AiTaskState
import com.example.data.model.ChapterProgress
import com.example.data.model.CurriculumCatalog
import com.example.data.model.ExamAttempt
import com.example.data.model.StudySession
import com.example.data.model.UserProfile
import com.example.ui.components.AmbientGreenBackground
import com.example.ui.components.CircularProgressRing
import com.example.ui.components.GlowingWeeklyBarChart
import com.example.ui.components.GreenGlassCard
import com.example.ui.components.StatusBadge
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.ErrorCoral
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LimeAccent
import com.example.ui.theme.LimeBright
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.WarningAmber

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProgressScreen(
    profile: UserProfile,
    chapterProgress: List<ChapterProgress>,
    examAttempts: List<ExamAttempt>,
    studySessions: List<StudySession>,
    recommendationsState: AiTaskState<List<AiRecommendationItem>>,
    onRefreshRecommendations: () -> Unit,
    onPracticeSubject: (String) -> Unit
) {
    // Compute 7-day weekly bar minutes from real study_sessions (Mon=1..Sun=7)
    val weeklyMinutes = remember(studySessions) {
        val bins = MutableList(7) { 0 }
        studySessions.forEach { s ->
            val idx = (s.dayOfWeek.toInt() - 1).coerceIn(0, 6)
            bins[idx] += s.durationMinutes.toInt()
        }
        bins
    }
    val weeklyTotalHours = String.format("%.1f", weeklyMinutes.sum() / 60f)
    val totalHoursAll = String.format("%.1f", profile.totalStudyMinutes / 60f)

    // Subject mastery averages from chapter_progress
    val subjectMasteryList = remember(chapterProgress) {
        CurriculumCatalog.subjects.map { subj ->
            val records = chapterProgress.filter { it.subjectId.equals(subj.id, ignoreCase = true) }
            val avg = if (records.isNotEmpty()) {
                records.map { it.masteryPercent.toInt() }.average().toInt()
            } else 0
            subj.name to avg
        }
    }

    val weakTopics = remember(examAttempts) {
        examAttempts.flatMap { it.weakTopics }.distinct().take(6)
    }

    val defaultSuggestions = remember(profile, weakTopics) {
        listOf(
            AiRecommendationItem(
                title = "Strengthen ${weakTopics.firstOrNull() ?: profile.subjects.firstOrNull() ?: "Physics"}",
                subtitle = "Targeted 20-min practice improves retention fast",
                confidencePercent = 88,
                actionSubject = profile.subjects.firstOrNull() ?: "Physics"
            ),
            AiRecommendationItem(
                title = "Morning Deep Work (8–10 AM)",
                subtitle = "Ideal slot for formulas & NCERT derivations",
                confidencePercent = 76,
                actionSubject = profile.subjects.getOrNull(1) ?: "Mathematics"
            ),
            AiRecommendationItem(
                title = "Take a Quick Mock Test",
                subtitle = "Check exam pacing with instant AI grading",
                confidencePercent = 65,
                actionSubject = profile.subjects.getOrNull(2) ?: "Chemistry"
            )
        )
    }

    val suggestions = (recommendationsState as? AiTaskState.Success)?.data ?: defaultSuggestions

    AmbientGreenBackground {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .align(Alignment.TopCenter)
                .windowInsetsPadding(WindowInsets.statusBars),
            contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 14.dp, bottom = 112.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Your Progress",
                            style = MaterialTheme.typography.headlineLarge,
                            color = TextPrimary
                        )
                        Text(
                            text = "Live analytics across sessions, chapters & exams",
                            style = MaterialTheme.typography.bodySmall,
                            color = LimeBright.copy(alpha = 0.8f)
                        )
                    }
                    StatusBadge(text = "${profile.streakDays}d Streak", color = LimeAccent)
                }
            }

            // Hero KPI Row: Total Hours & Lessons Done (Ref 3)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    GreenGlassCard(modifier = Modifier.weight(1f)) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Schedule,
                                    contentDescription = "Total hours",
                                    tint = LimeBright,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text("All Time", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                            }
                            Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = totalHoursAll,
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 30.sp,
                                    color = TextPrimary
                                )
                                Text(
                                    text = "hrs",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = LimeBright,
                                    modifier = Modifier.padding(bottom = 5.dp)
                                )
                            }
                            Text("Total Hours", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                        }
                    }
                    GreenGlassCard(modifier = Modifier.weight(1f)) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.CheckCircle,
                                    contentDescription = "Lessons completed",
                                    tint = EmeraldAccent,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text("Mastered", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                            }
                            Text(
                                text = "${profile.lessonsCompleted}",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 30.sp,
                                color = TextPrimary
                            )
                            Text("Lessons Done", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                        }
                    }
                }
            }

            // Weekly Activity Glowing Green Bar Chart (Ref 3)
            item {
                GreenGlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Weekly Activity",
                                style = MaterialTheme.typography.titleLarge,
                                color = TextPrimary
                            )
                            StatusBadge(text = "This Week", color = LimeAccent)
                        }
                        GlowingWeeklyBarChart(dayMinutes = weeklyMinutes)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Total this week",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                            Text(
                                text = "$weeklyTotalHours Hours",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                color = LimeBright,
                                fontSize = 13.sp
                            )
                        }
                    }
                }
            }

            // Subject Skill Mastery Rings (Ref 3)
            item {
                Text(
                    text = "Skill Mastery",
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary
                )
            }

            items(subjectMasteryList) { (subjName, mastery) ->
                GreenGlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 20.dp,
                    contentPadding = PaddingValues(14.dp),
                    onClick = { onPracticeSubject(subjName) }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        CircularProgressRing(
                            progress = mastery / 100f,
                            size = 56.dp,
                            strokeWidth = 6.dp,
                            activeColor = LimeAccent,
                            centerText = "$mastery%"
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = subjName,
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary
                            )
                            Text(
                                text = if (mastery > 0) "$mastery% mastered" else "Start a chapter to build mastery",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                        StatusBadge(
                            text = if (mastery >= 75) "Strong" else if (mastery >= 40) "Growing" else "Focus",
                            color = if (mastery >= 75) LimeAccent else if (mastery >= 40) EmeraldAccent else WarningAmber
                        )
                    }
                }
            }

            // Weak Topics Section
            if (weakTopics.isNotEmpty()) {
                item {
                    GreenGlassCard(modifier = Modifier.fillMaxWidth()) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.WarningAmber,
                                    contentDescription = "Weak topics",
                                    tint = WarningAmber,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = "Weak Topics to Review",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextPrimary
                                )
                            }
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                weakTopics.forEach { topic ->
                                    StatusBadge(text = topic, color = WarningAmber)
                                }
                            }
                        }
                    }
                }
            }

            // AI Smart Suggestions (Ref 3)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Smart Suggestions",
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary
                    )
                    IconButton(onClick = onRefreshRecommendations) {
                        if (recommendationsState is AiTaskState.Loading) {
                            CircularProgressIndicator(
                                color = LimeAccent,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(18.dp)
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Filled.Refresh,
                                contentDescription = "Refresh AI suggestions",
                                tint = LimeBright
                            )
                        }
                    }
                }
            }

            if (recommendationsState is AiTaskState.Error) {
                item {
                    GreenGlassCard {
                        Text(
                            text = recommendationsState.message,
                            style = MaterialTheme.typography.bodySmall,
                            color = ErrorCoral
                        )
                    }
                }
            }

            items(suggestions) { rec ->
                GreenGlassCard(
                    cornerRadius = 20.dp,
                    contentPadding = PaddingValues(14.dp),
                    onClick = { onPracticeSubject(rec.actionSubject) }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AutoAwesome,
                            contentDescription = null,
                            tint = LimeBright,
                            modifier = Modifier.size(22.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = rec.title,
                                style = MaterialTheme.typography.titleSmall,
                                color = TextPrimary
                            )
                            Text(
                                text = rec.subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                        StatusBadge(text = "${rec.confidencePercent}%", color = LimeAccent)
                    }
                }
            }

            // Recent Exam / Learning History
            item {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.History,
                        contentDescription = null,
                        tint = LimeBright,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = "Learning History",
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary
                    )
                }
            }

            if (examAttempts.isEmpty() && studySessions.isEmpty()) {
                item {
                    GreenGlassCard {
                        Text(
                            text = "Complete a Pomodoro focus session, chapter, or mock test to populate your history.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }
            } else {
                items(examAttempts.take(5)) { attempt ->
                    GreenGlassCard(
                        cornerRadius = 18.dp,
                        contentPadding = PaddingValues(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = attempt.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = TextPrimary
                                )
                                Text(
                                    text = "${attempt.subject} • ${attempt.correctAnswers}/${attempt.totalQuestions} correct",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextSecondary
                                )
                            }
                            StatusBadge(
                                text = "${attempt.scorePercent}%",
                                color = if (attempt.scorePercent >= 70) LimeAccent else WarningAmber
                            )
                        }
                    }
                }
                items(studySessions.take(4)) { session ->
                    GreenGlassCard(
                        cornerRadius = 18.dp,
                        contentPadding = PaddingValues(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${session.sessionType} • ${session.subject}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextPrimary
                            )
                            Text(
                                text = "${session.durationMinutes} min",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                color = EmeraldAccent,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }
        }
    }
}
