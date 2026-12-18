package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.AiModelOption
import com.example.data.model.ExamAttempt
import com.example.data.model.SavedNote
import com.example.data.model.UserProfile
import com.example.ui.components.AmbientMidnightBackground
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassChip
import com.example.ui.components.GradientPillButton
import com.example.ui.components.StatusBadge
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.ErrorCoral
import com.example.ui.theme.LimeAccent
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileScreen(
    profile: UserProfile,
    notes: List<SavedNote>,
    exams: List<ExamAttempt>,
    selectedModel: AiModelOption,
    onSelectModel: (AiModelOption) -> Unit,
    onUpdatePreferences: (String, String, String, Int) -> Unit,
    onDeleteNote: (SavedNote) -> Unit,
    onSignOut: () -> Unit
) {
    var selectedLang by remember(profile.language) { mutableStateOf(profile.language) }
    var selectedClass by remember(profile.studentClass) { mutableStateOf(profile.studentClass) }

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
            item {
                Text("Profile & Library", style = MaterialTheme.typography.headlineLarge, color = TextPrimary)
            }

            // Student Identity Card
            item {
                GlassCard(borderColor = ElectricCyan.copy(alpha = 0.5f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_student_avatar_1797611404738),
                            contentDescription = "Profile avatar",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(62.dp)
                                .clip(CircleShape)
                                .border(2.dp, ElectricCyan, CircleShape)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(profile.displayName, style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                            if (profile.email.isNotBlank()) {
                                Text(profile.email, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            }
                            Spacer(Modifier.height(4.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                StatusBadge(text = "${profile.studentClass} • ${profile.board}", color = ElectricCyan)
                                StatusBadge(text = "${profile.xp} XP", color = LimeAccent)
                            }
                        }
                    }
                }
            }

            // AI & Learning Preferences
            item {
                GlassCard {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Filled.Settings, contentDescription = null, tint = ElectricCyan, modifier = Modifier.size(18.dp))
                            Text("Learning Preferences", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                        }

                        Text("Tutor Language", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("English", "Hindi", "Hinglish").forEach { lang ->
                                GlassChip(
                                    label = if (lang == "Hindi") "हिंदी" else lang,
                                    selected = selectedLang == lang,
                                    onClick = {
                                        selectedLang = lang
                                        onUpdatePreferences(selectedClass, profile.board, lang, profile.dailyGoalMinutes.toInt())
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        Text("AI Engine", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            AiModelOption.entries.forEach { opt ->
                                GlassChip(
                                    label = "${opt.badge} (${opt.label.substringAfter(" ")})",
                                    selected = selectedModel == opt,
                                    onClick = { onSelectModel(opt) }
                                )
                            }
                        }
                    }
                }
            }

            // Saved Notes Library
            item {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Filled.Bookmark, contentDescription = null, tint = ElectricViolet, modifier = Modifier.size(20.dp))
                    Text("Saved Notes (${notes.size})", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                }
            }

            if (notes.isEmpty()) {
                item {
                    GlassCard {
                        Text(
                            "Notes saved from AI Tutor, Scan & Solve, or Chapters will appear here.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }
            } else {
                items(notes, key = { it.id.ifBlank { it.title } }) { note ->
                    GlassCard {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    StatusBadge(text = note.subject, color = ElectricCyan)
                                    StatusBadge(text = note.source, color = ElectricViolet)
                                }
                                IconButton(onClick = { onDeleteNote(note) }) {
                                    Icon(Icons.Filled.DeleteOutline, contentDescription = "Delete note", tint = TextSecondary)
                                }
                            }
                            Text(note.title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = TextPrimary)
                            Text(note.content, style = MaterialTheme.typography.bodySmall, color = TextSecondary, maxLines = 4)
                        }
                    }
                }
            }

            // Exam Summary
            item {
                GlassCard {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Exam History (${exams.size})", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                        if (exams.isEmpty()) {
                            Text("Take a mock exam to record scores and track improvement.", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        } else {
                            exams.take(5).forEach { ex ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("${ex.subject} • ${ex.title}", style = MaterialTheme.typography.bodySmall, color = TextPrimary)
                                    StatusBadge(text = "${ex.scorePercent}%", color = LimeAccent)
                                }
                            }
                        }
                    }
                }
            }

            // Sign Out
            item {
                GradientPillButton(
                    text = "Sign Out",
                    icon = Icons.AutoMirrored.Filled.Logout,
                    colors = listOf(Color(0xFF4C1D24), ErrorCoral.copy(alpha = 0.85f)),
                    testTag = "profile_sign_out_button",
                    onClick = onSignOut,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}
