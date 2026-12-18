package com.example.ui.screens

import android.graphics.Bitmap
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.MediaUtils
import com.example.data.model.AiTaskState
import com.example.data.model.GeneratedTaskDraft
import com.example.data.model.StudyTask
import com.example.ui.components.AmbientMidnightBackground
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
import com.example.ui.theme.LimeBright
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PlannerScreen(
    tasks: List<StudyTask>,
    scheduleState: AiTaskState<List<GeneratedTaskDraft>>,
    timerTotalSeconds: Int,
    timerRemainingSeconds: Int,
    timerRunning: Boolean,
    timerSubject: String,
    onBack: () -> Unit,
    onGenerateSchedule: (String, String, List<String>, String, Bitmap?, ByteArray?) -> Unit,
    onAddCustomTask: (GeneratedTaskDraft) -> Unit,
    onToggleTask: (StudyTask) -> Unit,
    onDeleteTask: (StudyTask) -> Unit,
    onSetTimerMinutes: (Int) -> Unit,
    onSetTimerSubject: (String) -> Unit,
    onToggleTimer: () -> Unit,
    onResetTimer: () -> Unit,
    onLogPartialAndReset: () -> Unit
) {
    BackHandler { onBack() }

    val context = LocalContext.current
    var activeSegment by remember { mutableIntStateOf(0) } // 0 = AI Planner, 1 = Focus Mode
    var goalText by remember { mutableStateOf("Prepare for Physics & Calculus exam") }
    var upcomingExam by remember { mutableStateOf("Unit Test - Next Friday") }
    var selectedHours by remember { mutableStateOf("2 hours/day") }
    val focusChoices = listOf("Deep Work", "Notes", "Revision", "Exam Prep")
    val selectedFocus = remember { mutableStateListOf("Deep Work", "Revision") }
    var attachedBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var attachedPdfBytes by remember { mutableStateOf<ByteArray?>(null) }
    var attachmentLabel by remember { mutableStateOf<String?>(null) }
    var showAddDialog by remember { mutableStateOf(false) }

    val photoPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            attachedBitmap = MediaUtils.loadScaledBitmap(context, uri)
            attachedPdfBytes = null
            attachmentLabel = "Syllabus image attached"
        }
    }

    val pdfPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            attachedPdfBytes = MediaUtils.readPdfBytes(context, uri)
            attachedBitmap = null
            attachmentLabel = MediaUtils.getDisplayName(context, uri)
        }
    }

    if (showAddDialog) {
        AddTaskDialog(
            onDismiss = { showAddDialog = false },
            onSave = { draft ->
                onAddCustomTask(draft)
                showAddDialog = false
            }
        )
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
                        IconButton(onClick = onBack) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = TextPrimary
                            )
                        }
                        Column {
                            Text(
                                text = if (activeSegment == 0) "AI Study Planner" else "Focus Mode",
                                style = MaterialTheme.typography.headlineMedium,
                                color = TextPrimary
                            )
                            Text(
                                text = if (activeSegment == 0) "Let AI build your schedule" else "Pomodoro Session • $timerSubject",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                    }
                    IconButton(onClick = { showAddDialog = true }) {
                        Icon(
                            imageVector = Icons.Filled.Add,
                            contentDescription = "Add manual task",
                            tint = ElectricCyan
                        )
                    }
                }
            }

            // Segmented Tabs
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    GlassChip(
                        label = "Smart Schedule",
                        selected = activeSegment == 0,
                        onClick = { activeSegment = 0 },
                        modifier = Modifier.weight(1f)
                    )
                    GlassChip(
                        label = "Focus Timer",
                        selected = activeSegment == 1,
                        onClick = { activeSegment = 1 },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            if (activeSegment == 0) {
                // Ref 1: Blue glass AI Study Planner form
                item {
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            Text("What do you want to study?", style = MaterialTheme.typography.titleSmall, color = ElectricCyan)
                            OutlinedTextField(
                                value = goalText,
                                onValueChange = { goalText = it },
                                singleLine = true,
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

                            Text("Upcoming Exam / Deadline", style = MaterialTheme.typography.titleSmall, color = ElectricCyan)
                            OutlinedTextField(
                                value = upcomingExam,
                                onValueChange = { upcomingExam = it },
                                singleLine = true,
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

                            Text("Available Time", style = MaterialTheme.typography.titleSmall, color = ElectricCyan)
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                listOf("1 hour/day", "2 hours/day", "3 hours/day", "5 hours/day").forEach { hr ->
                                    GlassChip(
                                        label = hr,
                                        selected = selectedHours == hr,
                                        onClick = { selectedHours = hr }
                                    )
                                }
                            }

                            Text("Focus Type", style = MaterialTheme.typography.titleSmall, color = ElectricCyan)
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                focusChoices.forEach { ft ->
                                    val sel = selectedFocus.contains(ft)
                                    GlassChip(
                                        label = ft,
                                        selected = sel,
                                        leadingIcon = if (sel) Icons.Filled.Check else null,
                                        onClick = {
                                            if (sel && selectedFocus.size > 1) selectedFocus.remove(ft)
                                            else if (!sel) selectedFocus.add(ft)
                                        }
                                    )
                                }
                            }

                            // Upload syllabus / PDF dashed glass zone (Ref 1)
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(Color(0x281B355C))
                                    .border(1.dp, GlassBorder.copy(alpha = 0.6f), RoundedCornerShape(18.dp))
                                    .clickable { pdfPicker.launch(arrayOf("application/pdf")) }
                                    .padding(vertical = 18.dp, horizontal = 14.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(
                                        imageVector = Icons.Filled.UploadFile,
                                        contentDescription = "Upload document",
                                        tint = ElectricCyan,
                                        modifier = Modifier.size(28.dp)
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = attachmentLabel ?: "Tap to upload syllabus PDF",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = TextPrimary
                                    )
                                    Text(
                                        text = "or tap here to pick image",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ElectricCyan,
                                        modifier = Modifier.clickable {
                                            photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                                        }
                                    )
                                }
                            }

                            if (scheduleState is AiTaskState.Error) {
                                Text(scheduleState.message, style = MaterialTheme.typography.bodySmall, color = ErrorCoral)
                            }

                            GradientPillButton(
                                text = if (scheduleState is AiTaskState.Loading) "Generating…" else "Generate Schedule",
                                icon = Icons.Filled.AutoAwesome,
                                enabled = scheduleState !is AiTaskState.Loading,
                                colors = listOf(Color(0xFF0EA5E9), LimeAccent),
                                textColor = Color(0xFF061522),
                                testTag = "generate_schedule_button",
                                onClick = {
                                    onGenerateSchedule(
                                        goalText,
                                        selectedHours,
                                        selectedFocus.toList(),
                                        upcomingExam,
                                        attachedBitmap,
                                        attachedPdfBytes
                                    )
                                },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }

                // Task List
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Your Study Schedule (${tasks.size})", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                        if (scheduleState is AiTaskState.Loading) {
                            CircularProgressIndicator(color = ElectricCyan, strokeWidth = 2.dp, modifier = Modifier.size(18.dp))
                        }
                    }
                }

                items(tasks, key = { it.id.ifBlank { it.title } }) { task ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(modifier = Modifier.weight(1f)) {
                            TaskSummaryRow(task = task, onToggle = { onToggleTask(task) })
                        }
                        IconButton(onClick = { onDeleteTask(task) }) {
                            Icon(
                                imageVector = Icons.Filled.DeleteOutline,
                                contentDescription = "Delete task",
                                tint = TextSecondary
                            )
                        }
                    }
                }
            } else {
                // Ref 1: Focus Mode Pomodoro Timer!
                val elapsedRatio = if (timerTotalSeconds > 0) {
                    (timerTotalSeconds - timerRemainingSeconds).toFloat() / timerTotalSeconds.toFloat()
                } else 0f
                val mm = timerRemainingSeconds / 60
                val ss = timerRemainingSeconds % 60
                val timeDisplay = String.format("%02d:%02d", mm, ss)

                item {
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(18.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 10.dp)
                        ) {
                            // Session Progress Bar (green like Ref 1)
                            Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("Session Progress", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                                    Text("${(elapsedRatio * 100).toInt()}%", fontFamily = JetBrainsMonoFontFamily, fontSize = 12.sp, color = LimeBright)
                                }
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(10.dp)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(Color.White.copy(alpha = 0.12f))
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth(elapsedRatio.coerceAtLeast(0.03f))
                                            .height(10.dp)
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(Brush.horizontalGradient(listOf(EmeraldAccent, LimeAccent, LimeBright)))
                                    )
                                }
                            }

                            Text("Study Time", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                            Text(
                                text = timeDisplay,
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 54.sp,
                                color = TextPrimary
                            )

                            // Preset Duration Chips
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf(15, 25, 30, 50).forEach { m ->
                                    GlassChip(
                                        label = "${m}m",
                                        selected = timerTotalSeconds == m * 60,
                                        onClick = { onSetTimerMinutes(m) }
                                    )
                                }
                            }

                            // Play / Reset / Complete Controls (Ref 1 spherical glass button)
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(24.dp)
                            ) {
                                IconButton(
                                    onClick = onResetTimer,
                                    modifier = Modifier
                                        .size(52.dp)
                                        .clip(CircleShape)
                                        .background(Color(0x381E3A63))
                                        .border(1.dp, GlassBorder, CircleShape)
                                ) {
                                    Icon(Icons.Filled.RestartAlt, contentDescription = "Reset timer", tint = TextPrimary)
                                }

                                Box(
                                    modifier = Modifier
                                        .size(76.dp)
                                        .shadow(16.dp, CircleShape, ambientColor = ElectricCyan, spotColor = ElectricBlue)
                                        .clip(CircleShape)
                                        .background(Brush.linearGradient(listOf(ElectricCyan, ElectricBlue, ElectricViolet)))
                                        .border(2.dp, Color.White.copy(alpha = 0.5f), CircleShape)
                                        .testTag("pomodoro_play_pause")
                                        .clickable { onToggleTimer() },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = if (timerRunning) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                        contentDescription = if (timerRunning) "Pause timer" else "Start timer",
                                        tint = Color.White,
                                        modifier = Modifier.size(36.dp)
                                    )
                                }

                                IconButton(
                                    onClick = onLogPartialAndReset,
                                    modifier = Modifier
                                        .size(52.dp)
                                        .clip(CircleShape)
                                        .background(Color(0x381E3A63))
                                        .border(1.dp, GlassBorder, CircleShape)
                                ) {
                                    Icon(Icons.Filled.SkipNext, contentDescription = "Finish and log session", tint = TextPrimary)
                                }
                            }

                            // Subject Selector
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                listOf("Physics", "Chemistry", "Mathematics", "Biology").forEach { subj ->
                                    GlassChip(
                                        label = subj,
                                        selected = timerSubject == subj,
                                        onClick = { onSetTimerSubject(subj) }
                                    )
                                }
                            }
                        }
                    }
                }

                // Current Focus Card (Ref 1)
                val nextTask = tasks.firstOrNull { !it.completed }
                item {
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("Current Focus", style = MaterialTheme.typography.labelMedium, color = ElectricCyan)
                            Text(
                                text = nextTask?.title ?: "Deep Focus: $timerSubject Concepts",
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary
                            )
                            Text(
                                text = nextTask?.timeSlot ?: "Stay distraction-free until the timer finishes.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                StatusBadge(text = nextTask?.priority ?: "High", color = EmeraldAccent)
                                StatusBadge(text = nextTask?.focusType ?: "Deep Work", color = ElectricCyan)
                            }
                        }
                    }
                }

                // AI Study Tip Card (Ref 1)
                item {
                    GlassCard(borderColor = ElectricCyan.copy(alpha = 0.5f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = ElectricCyan, modifier = Modifier.size(22.dp))
                            Column {
                                Text("AI Study Tip", style = MaterialTheme.typography.labelMedium, color = ElectricCyan)
                                Text(
                                    "Break complex problems into smaller steps and recall formulas from memory before checking notes.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextPrimary
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AddTaskDialog(
    onDismiss: () -> Unit,
    onSave: (GeneratedTaskDraft) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var subject by remember { mutableStateOf("Physics") }
    var timeSlot by remember { mutableStateOf("6:00 PM - 6:45 PM") }
    var priority by remember { mutableStateOf("High") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF0E1F3A),
        title = { Text("Add Study Task", color = TextPrimary) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Task title") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = subject,
                    onValueChange = { subject = it },
                    label = { Text("Subject") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = timeSlot,
                    onValueChange = { timeSlot = it },
                    label = { Text("Time slot") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("High", "Medium", "Low").forEach { p ->
                        GlassChip(
                            label = p,
                            selected = priority == p,
                            onClick = { priority = p },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (title.isNotBlank()) {
                        onSave(
                            GeneratedTaskDraft(
                                title = title,
                                subject = subject.ifBlank { "General" },
                                timeSlot = timeSlot.ifBlank { "Today" },
                                priority = priority,
                                focusType = "Revision",
                                durationMinutes = 45,
                                dayLabel = "Today"
                            )
                        )
                    }
                }
            ) {
                Text("Save", color = ElectricCyan, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = TextSecondary) }
        }
    )
}
