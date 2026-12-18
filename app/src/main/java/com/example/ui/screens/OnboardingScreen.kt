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
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.components.AmbientMidnightBackground
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassChip
import com.example.ui.components.GradientPillButton
import com.example.ui.components.StudyOSLogo
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.GlassFillSubtle
import com.example.ui.theme.LimeAccent
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OnboardingScreen(
    initialName: String,
    onComplete: (
        displayName: String,
        studentClass: String,
        board: String,
        subjects: List<String>,
        language: String,
        dailyGoalMinutes: Int
    ) -> Unit
) {
    var displayName by remember { mutableStateOf(initialName.ifBlank { "Student" }) }
    var selectedClass by remember { mutableStateOf("Class 12") }
    var selectedBoard by remember { mutableStateOf("CBSE") }
    var selectedLanguage by remember { mutableStateOf("English") }
    var goalMinutes by remember { mutableFloatStateOf(120f) }

    val availableSubjects = listOf("Physics", "Chemistry", "Mathematics", "Biology", "Computer Sci", "English")
    val selectedSubjects = remember { mutableStateListOf("Physics", "Chemistry", "Mathematics") }

    val classes = listOf("Class 9", "Class 10", "Class 11", "Class 12", "JEE Prep", "NEET Prep")
    val boards = listOf("CBSE", "ICSE", "State Board", "IB")
    val languages = listOf("English", "Hindi", "Hinglish")

    AmbientMidnightBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .align(Alignment.Center)
                .windowInsetsPadding(WindowInsets.statusBars)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            StudyOSLogo()

            Column {
                Text(
                    text = "Personalize your StudyOS",
                    style = MaterialTheme.typography.headlineLarge,
                    color = TextPrimary
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "We tailor NCERT chapters, AI Tutor explanations, and mock exams to your goals.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            }

            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Text("Your Name", style = MaterialTheme.typography.titleSmall, color = ElectricCyan)
                    OutlinedTextField(
                        value = displayName,
                        onValueChange = { displayName = it.take(40) },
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

                    Text("Class / Exam Track", style = MaterialTheme.typography.titleSmall, color = ElectricCyan)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        classes.forEach { cls ->
                            GlassChip(
                                label = cls,
                                selected = selectedClass == cls,
                                onClick = { selectedClass = cls }
                            )
                        }
                    }

                    Text("Board", style = MaterialTheme.typography.titleSmall, color = ElectricCyan)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        boards.forEach { brd ->
                            GlassChip(
                                label = brd,
                                selected = selectedBoard == brd,
                                onClick = { selectedBoard = brd }
                            )
                        }
                    }
                }
            }

            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Text("Core Subjects (Pick 1 or more)", style = MaterialTheme.typography.titleSmall, color = ElectricCyan)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        availableSubjects.forEach { subj ->
                            val isSelected = selectedSubjects.contains(subj)
                            GlassChip(
                                label = subj,
                                selected = isSelected,
                                leadingIcon = if (isSelected) Icons.Filled.Check else null,
                                onClick = {
                                    if (isSelected && selectedSubjects.size > 1) selectedSubjects.remove(subj)
                                    else if (!isSelected) selectedSubjects.add(subj)
                                }
                            )
                        }
                    }

                    Text("Preferred AI Tutor Language", style = MaterialTheme.typography.titleSmall, color = ElectricCyan)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        languages.forEach { lang ->
                            GlassChip(
                                label = lang,
                                selected = selectedLanguage == lang,
                                onClick = { selectedLanguage = lang },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Daily Study Goal", style = MaterialTheme.typography.titleSmall, color = ElectricCyan)
                        Text(
                            text = "${goalMinutes.toInt()} min/day",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = LimeAccent
                        )
                    }
                    Slider(
                        value = goalMinutes,
                        onValueChange = { goalMinutes = it },
                        valueRange = 30f..300f,
                        steps = 8,
                        colors = SliderDefaults.colors(
                            thumbColor = LimeAccent,
                            activeTrackColor = LimeAccent,
                            inactiveTrackColor = Color.White.copy(alpha = 0.16f)
                        )
                    )
                }
            }

            GradientPillButton(
                text = "Launch My StudyOS",
                icon = Icons.AutoMirrored.Filled.ArrowForward,
                testTag = "onboarding_launch_button",
                onClick = {
                    onComplete(
                        displayName.trim().ifBlank { "Student" },
                        selectedClass,
                        selectedBoard,
                        selectedSubjects.toList(),
                        selectedLanguage,
                        goalMinutes.toInt()
                    )
                },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(12.dp))
        }
    }
}
