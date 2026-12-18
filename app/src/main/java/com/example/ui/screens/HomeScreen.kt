package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DocumentScanner
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.CurriculumCatalog
import com.example.data.model.StudyTask
import com.example.data.model.SubjectCurriculum
import com.example.data.model.UserProfile
import com.example.ui.components.AmbientMidnightBackground
import com.example.ui.components.GlassCard
import com.example.ui.components.GradientPillButton
import com.example.ui.components.StatusBadge
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LimeAccent
import com.example.ui.theme.LimeBright
import com.example.ui.theme.NeonPink
import com.example.ui.theme.StreakAmber
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun HomeScreen(
    profile: UserProfile,
    tasks: List<StudyTask>,
    todayMinutes: Int,
    onOpenScan: () -> Unit,
    onOpenAiTutor: (String?) -> Unit,
    onOpenPlanner: () -> Unit,
    onOpenExam: () -> Unit,
    onOpenSubject: (SubjectCurriculum) -> Unit,
    onToggleTask: (StudyTask) -> Unit
) {
    val goalMinutes = profile.dailyGoalMinutes.toInt().coerceAtLeast(30)
    val goalProgress = (todayMinutes.toFloat() / goalMinutes.toFloat()).coerceIn(0f, 1f)
    val animatedGoal by animateFloatAsState(
        targetValue = goalProgress,
        animationSpec = tween(700),
        label = "goal_progress"
    )
    val completedTasksCount = tasks.count { it.completed }
    val pendingTasks = tasks.filter { !it.completed }.take(3)
    val displayTasks = if (pendingTasks.isNotEmpty()) pendingTasks else tasks.take(3)

    val hoursStudied = String.format("%.1f h", profile.totalStudyMinutes / 60f)

    AmbientMidnightBackground {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .align(Alignment.TopCenter)
                .windowInsetsPadding(WindowInsets.statusBars),
            contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 14.dp, bottom = 112.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Greeting Header + Avatar + Streak Pill (Ref 1 & Ref 2)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_student_avatar_1797611404738),
                            contentDescription = "Student avatar",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .border(1.5.dp, ElectricCyan.copy(alpha = 0.7f), CircleShape)
                        )
                        Column {
                            Text(
                                text = "Good morning,",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                            Text(
                                text = profile.displayName.substringBefore(" "),
                                style = MaterialTheme.typography.headlineMedium,
                                color = TextPrimary
                            )
                        }
                    }

                    GlassCard(
                        cornerRadius = 20.dp,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.LocalFireDepartment,
                                contentDescription = "Daily streak",
                                tint = StreakAmber,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "${profile.streakDays}d",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = TextPrimary
                            )
                        }
                    }
                }
            }

            // Hero Prompt Title
            item {
                Text(
                    text = "Ready to\nstart learning?",
                    style = MaterialTheme.typography.headlineLarge.copy(fontSize = 28.sp, lineHeight = 33.sp),
                    color = TextPrimary
                )
            }

            // Today's Progress Glass Card with glowing lime bar (Ref 1)
            item {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Today's Progress",
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary
                            )
                            Text(
                                text = "${profile.xp} XP",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = LimeBright
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(14.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color.White.copy(alpha = 0.12f))
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(animatedGoal.coerceAtLeast(0.06f))
                                        .height(14.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(
                                            Brush.horizontalGradient(listOf(EmeraldAccent, LimeAccent, LimeBright))
                                        )
                                )
                            }
                            Text(
                                text = "${(goalProgress * 100).toInt()}%",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                color = LimeBright,
                                fontSize = 13.sp
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "$completedTasksCount of ${tasks.size.coerceAtLeast(1)} tasks done",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                            Text(
                                text = "$todayMinutes / $goalMinutes min today",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                    }
                }
            }

            // Dual Primary Action Cards: Scan & Ask AI (Ref 2)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    QuickHeroTile(
                        title = "Scan & Solve",
                        subtitle = "Photo / PDF OCR",
                        icon = Icons.Filled.DocumentScanner,
                        gradient = listOf(Color(0x5538BDF8), Color(0x331E3A8A)),
                        accent = ElectricCyan,
                        testTag = "home_scan_card",
                        onClick = onOpenScan,
                        modifier = Modifier.weight(1f)
                    )
                    QuickHeroTile(
                        title = "Ask AI Tutor",
                        subtitle = "EN • हिंदी • NCERT",
                        icon = Icons.Filled.AutoAwesome,
                        gradient = listOf(Color(0x558B5CF6), Color(0x33312E81)),
                        accent = ElectricViolet,
                        testTag = "home_ask_ai_card",
                        onClick = { onOpenAiTutor(null) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // KPI Trio (Ref 1)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    KpiMiniGlass(
                        value = hoursStudied,
                        label = "Total Hours",
                        accent = ElectricCyan,
                        modifier = Modifier.weight(1f)
                    )
                    KpiMiniGlass(
                        value = "${profile.lessonsCompleted}",
                        label = "Completed",
                        accent = EmeraldAccent,
                        modifier = Modifier.weight(1f)
                    )
                    KpiMiniGlass(
                        value = "${profile.subjects.size}",
                        label = "Subjects",
                        accent = ElectricViolet,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Dual Gradient Action Pills: Study Planner & Practice Quiz (Ref 1)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    GradientPillButton(
                        text = "Study Planner",
                        icon = Icons.Filled.CalendarMonth,
                        colors = listOf(Color(0xFF0EA5E9), Color(0xFF2563EB)),
                        testTag = "home_planner_button",
                        onClick = onOpenPlanner,
                        modifier = Modifier.weight(1f)
                    )
                    GradientPillButton(
                        text = "Mock Exam",
                        icon = Icons.Filled.Quiz,
                        colors = listOf(ElectricViolet, NeonPink),
                        testTag = "home_exam_button",
                        onClick = onOpenExam,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Subject Cards Horizontal Carousel (Ref 2 & 4)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Your Subjects",
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary
                    )
                    Text(
                        text = "${profile.studentClass} • ${profile.board}",
                        style = MaterialTheme.typography.labelMedium,
                        color = ElectricCyan
                    )
                }
            }

            item {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(CurriculumCatalog.subjects) { subj ->
                        GlassCard(
                            modifier = Modifier.width(156.dp),
                            borderColor = subj.accentColor.copy(alpha = 0.45f),
                            onClick = { onOpenSubject(subj) }
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                StatusBadge(text = subj.shortTag, color = subj.accentColor)
                                Text(
                                    text = subj.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextPrimary,
                                    maxLines = 1
                                )
                                Text(
                                    text = "${subj.chapters.size} chapters • NCERT",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextSecondary
                                )
                            }
                        }
                    }
                }
            }

            // AI Recommendation Callout
            item {
                GlassCard(
                    borderColor = ElectricCyan.copy(alpha = 0.55f),
                    onClick = {
                        onOpenAiTutor("Give me a quick 5-minute revision summary for ${profile.subjects.firstOrNull() ?: "Physics"}")
                    }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    Brush.linearGradient(listOf(ElectricCyan, ElectricBlue))
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AutoAwesome,
                                contentDescription = "AI Recommendation",
                                tint = Color.White,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "AI Study Tip",
                                style = MaterialTheme.typography.labelMedium,
                                color = ElectricCyan
                            )
                            Text(
                                text = "Tap to start a 5-min active recall sprint in ${profile.subjects.firstOrNull() ?: "Physics"}.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextPrimary
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            tint = TextSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            // Upcoming Tasks (Ref 1)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Upcoming Tasks",
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary
                    )
                    Text(
                        text = "Manage",
                        style = MaterialTheme.typography.labelMedium,
                        color = ElectricCyan,
                        modifier = Modifier
                            .clickable { onOpenPlanner() }
                            .padding(vertical = 8.dp, horizontal = 4.dp)
                    )
                }
            }

            if (displayTasks.isEmpty()) {
                item {
                    GlassCard(onClick = onOpenPlanner) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CalendarMonth,
                                contentDescription = null,
                                tint = TextSecondary,
                                modifier = Modifier.size(24.dp)
                            )
                            Column {
                                Text(
                                    text = "No study tasks scheduled yet",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = TextPrimary
                                )
                                Text(
                                    text = "Tap to generate an AI-personalized timetable.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                        }
                    }
                }
            } else {
                items(displayTasks, key = { it.id.ifBlank { it.title } }) { task ->
                    TaskSummaryRow(task = task, onToggle = { onToggleTask(task) })
                }
            }
        }
    }
}

@Composable
private fun QuickHeroTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    gradient: List<Color>,
    accent: Color,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(22.dp)
    Box(
        modifier = modifier
            .height(112.dp)
            .testTag(testTag)
            .clip(shape)
            .background(Brush.linearGradient(gradient))
            .border(1.dp, accent.copy(alpha = 0.55f), shape)
            .clickable(onClick = onClick)
            .padding(14.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(accent.copy(alpha = 0.22f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = accent,
                    modifier = Modifier.size(20.dp)
                )
            }
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = TextPrimary
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary
                )
            }
        }
    }
}

@Composable
private fun KpiMiniGlass(
    value: String,
    label: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    GlassCard(
        modifier = modifier,
        cornerRadius = 18.dp,
        contentPadding = PaddingValues(vertical = 12.dp, horizontal = 10.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = accent
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary,
                maxLines = 1
            )
        }
    }
}

@Composable
fun TaskSummaryRow(
    task: StudyTask,
    onToggle: () -> Unit
) {
    val priorityColor = when (task.priority) {
        "High" -> NeonPink
        "Low" -> EmeraldAccent
        else -> ElectricCyan
    }
    GlassCard(
        cornerRadius = 18.dp,
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
        onClick = onToggle
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = if (task.completed) Icons.Filled.CheckCircle else Icons.Filled.RadioButtonUnchecked,
                contentDescription = if (task.completed) "Completed" else "Mark complete",
                tint = if (task.completed) LimeAccent else TextMuted,
                modifier = Modifier.size(24.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = task.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = if (task.completed) TextSecondary else TextPrimary,
                    maxLines = 1
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Schedule,
                        contentDescription = null,
                        tint = TextMuted,
                        modifier = Modifier.size(12.dp)
                    )
                    Text(
                        text = "${task.timeSlot} • ${task.subject}",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary,
                        maxLines = 1
                    )
                }
            }
            StatusBadge(text = task.priority, color = priorityColor)
        }
    }
}
