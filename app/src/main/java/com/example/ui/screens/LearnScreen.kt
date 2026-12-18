package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Science
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import com.example.data.model.ChapterDetail
import com.example.data.model.ChapterProgress
import com.example.data.model.CurriculumCatalog
import com.example.data.model.SubjectCurriculum
import com.example.ui.components.AmbientMidnightBackground
import com.example.ui.components.CircularProgressRing
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassChip
import com.example.ui.components.GradientPillButton
import com.example.ui.components.StatusBadge
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.ErrorCoral
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LimeAccent
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun LearnScreen(
    chapterProgressList: List<ChapterProgress>,
    initialSubject: SubjectCurriculum?,
    onConsumeInitialSubject: () -> Unit,
    onMarkChapter: (subjectId: String, chapterId: String, mastery: Int, completed: Boolean) -> Unit,
    onAskAi: (subject: String, prompt: String) -> Unit,
    onSaveNote: (title: String, subject: String, content: String) -> Unit
) {
    var selectedSubject by remember { mutableStateOf<SubjectCurriculum?>(null) }
    var selectedChapter by remember { mutableStateOf<ChapterDetail?>(null) }

    if (initialSubject != null) {
        selectedSubject = initialSubject
        selectedChapter = null
        onConsumeInitialSubject()
    }

    if (selectedChapter != null && selectedSubject != null) {
        BackHandler { selectedChapter = null }
        ChapterDetailView(
            subject = selectedSubject!!,
            chapter = selectedChapter!!,
            progress = chapterProgressList.firstOrNull { it.chapterId == selectedChapter!!.id },
            onBack = { selectedChapter = null },
            onMarkComplete = { mastery ->
                onMarkChapter(selectedSubject!!.id, selectedChapter!!.id, mastery, true)
            },
            onAskAi = { prompt -> onAskAi(selectedSubject!!.name, prompt) },
            onSaveNote = { content ->
                onSaveNote("${selectedChapter!!.title} Notes", selectedSubject!!.name, content)
            }
        )
        return
    }

    if (selectedSubject != null) {
        BackHandler { selectedSubject = null }
        SubjectChaptersView(
            subject = selectedSubject!!,
            chapterProgressList = chapterProgressList,
            onBack = { selectedSubject = null },
            onOpenChapter = { selectedChapter = it }
        )
        return
    }

    // Subject Grid Browser (Ref 4)
    AmbientMidnightBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp)
                .align(Alignment.TopCenter)
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(horizontal = 18.dp, vertical = 14.dp)
        ) {
            Text(
                text = "Subject Learning",
                style = MaterialTheme.typography.headlineLarge,
                color = TextPrimary
            )
            Text(
                text = "NCERT chapters, formula sheets, diagrams, MCQs & revision mode",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
            Spacer(Modifier.height(16.dp))

            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 156.dp),
                contentPadding = PaddingValues(bottom = 112.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(CurriculumCatalog.subjects) { subj ->
                    val completedCount = chapterProgressList.count {
                        it.subjectId == subj.id && it.completed
                    }
                    val progressRatio = (completedCount.toFloat() / subj.chapters.size.coerceAtLeast(1))
                    GlassCard(
                        borderColor = subj.accentColor.copy(alpha = 0.5f),
                        onClick = { selectedSubject = subj }
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(subj.accentColor.copy(alpha = 0.2f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Science,
                                        contentDescription = subj.name,
                                        tint = subj.accentColor,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .size(30.dp)
                                        .clip(CircleShape)
                                        .border(1.dp, GlassBorder, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                        contentDescription = null,
                                        tint = TextPrimary,
                                        modifier = Modifier.size(15.dp)
                                    )
                                }
                            }
                            Text(
                                text = subj.name,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = TextPrimary
                            )
                            Text(
                                text = subj.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary,
                                maxLines = 2
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                StatusBadge(text = "${subj.chapters.size} Ch", color = subj.accentColor)
                                CircularProgressRing(
                                    progress = progressRatio,
                                    size = 36.dp,
                                    strokeWidth = 4.dp,
                                    activeColor = subj.accentColor,
                                    centerText = "${(progressRatio * 100).toInt()}%"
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
private fun SubjectChaptersView(
    subject: SubjectCurriculum,
    chapterProgressList: List<ChapterProgress>,
    onBack: () -> Unit,
    onOpenChapter: (ChapterDetail) -> Unit
) {
    AmbientMidnightBackground {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp)
                .align(Alignment.TopCenter)
                .windowInsetsPadding(WindowInsets.statusBars),
            contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 12.dp, bottom = 112.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back to subjects",
                            tint = TextPrimary
                        )
                    }
                    Column {
                        Text(subject.name, style = MaterialTheme.typography.headlineMedium, color = TextPrimary)
                        Text(subject.description, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    }
                }
            }
            items(subject.chapters) { chapter ->
                val prog = chapterProgressList.firstOrNull { it.chapterId == chapter.id }
                GlassCard(
                    borderColor = subject.accentColor.copy(alpha = 0.45f),
                    onClick = { onOpenChapter(chapter) }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(subject.accentColor.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "0${chapter.number}",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                color = subject.accentColor
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = chapter.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary
                            )
                            Text(
                                text = chapter.summary,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary,
                                maxLines = 2
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "${chapter.estimatedMinutes} min • ${chapter.formulas.size} formulas • ${chapter.mcqs.size} MCQs",
                                style = MaterialTheme.typography.labelSmall,
                                color = subject.accentColor
                            )
                        }
                        if (prog?.completed == true) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = "Completed",
                                tint = LimeAccent
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ChapterDetailView(
    subject: SubjectCurriculum,
    chapter: ChapterDetail,
    progress: ChapterProgress?,
    onBack: () -> Unit,
    onMarkComplete: (Int) -> Unit,
    onAskAi: (String) -> Unit,
    onSaveNote: (String) -> Unit
) {
    val tabs = listOf("Explain", "Definitions", "Formulas", "Notes", "MCQs", "Q&A", "Revision")
    var selectedTab by remember { mutableIntStateOf(0) }
    val selectedMcqAnswers = remember { mutableStateMapOf<String, Int>() }
    var flashcardIdx by remember { mutableIntStateOf(0) }
    var flashcardFlipped by remember { mutableStateOf(false) }

    AmbientMidnightBackground {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp)
                .align(Alignment.TopCenter)
                .windowInsetsPadding(WindowInsets.statusBars),
            contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 12.dp, bottom = 112.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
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
                                contentDescription = "Back to chapters",
                                tint = TextPrimary
                            )
                        }
                        Column {
                            Text("Chapter ${chapter.number}", style = MaterialTheme.typography.labelSmall, color = subject.accentColor)
                            Text(chapter.title, style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                        }
                    }
                    IconButton(
                        onClick = {
                            val compiled = buildString {
                                appendLine(chapter.title)
                                chapter.keyNotes.forEach { appendLine("• $it") }
                                chapter.formulas.forEach { appendLine("${it.label}: ${it.expression}") }
                            }
                            onSaveNote(compiled)
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Filled.BookmarkAdd,
                            contentDescription = "Save chapter note",
                            tint = ElectricCyan
                        )
                    }
                }
            }

            // Tab Strip
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    tabs.forEachIndexed { idx, label ->
                        GlassChip(
                            label = label,
                            selected = selectedTab == idx,
                            onClick = { selectedTab = idx }
                        )
                    }
                }
            }

            when (selectedTab) {
                0 -> {
                    // Explanations + Diagram Concept Map
                    items(chapter.explanation) { paragraph ->
                        GlassCard {
                            Text(paragraph, style = MaterialTheme.typography.bodyLarge, color = TextPrimary)
                        }
                    }
                    item {
                        GlassCard(borderColor = subject.accentColor.copy(alpha = 0.55f)) {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                StatusBadge(text = "Visual Concept Diagram", color = subject.accentColor)
                                Text(chapter.diagram.title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                                Text(chapter.diagram.caption, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                chapter.diagram.nodes.forEachIndexed { idx, node ->
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(26.dp)
                                                .clip(CircleShape)
                                                .background(subject.accentColor.copy(alpha = 0.25f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                "${idx + 1}",
                                                fontFamily = JetBrainsMonoFontFamily,
                                                fontSize = 12.sp,
                                                color = subject.accentColor,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                        Text(node, style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                                    }
                                }
                            }
                        }
                    }
                }

                1 -> items(chapter.definitions) { def ->
                    GlassCard {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(def.term, style = MaterialTheme.typography.titleMedium, color = ElectricCyan)
                            Text(def.definition, style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                        }
                    }
                }

                2 -> items(chapter.formulas) { f ->
                    GlassCard(borderColor = LimeAccent.copy(alpha = 0.45f)) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(f.label, style = MaterialTheme.typography.labelMedium, color = LimeAccent)
                            Text(
                                f.expression,
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 17.sp,
                                color = TextPrimary
                            )
                            Text(f.note, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        }
                    }
                }

                3 -> items(chapter.keyNotes) { note ->
                    GlassCard {
                        Text("• $note", style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                    }
                }

                4 -> items(chapter.mcqs) { mcq ->
                    val chosen = selectedMcqAnswers[mcq.id]
                    GlassCard {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(mcq.question, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                            mcq.options.forEachIndexed { idx, opt ->
                                val isChosen = chosen == idx
                                val isCorrect = idx == mcq.correctIndex
                                val bgColor = when {
                                    chosen == null -> Color(0x281B355C)
                                    isCorrect -> EmeraldAccent.copy(alpha = 0.25f)
                                    isChosen -> ErrorCoral.copy(alpha = 0.25f)
                                    else -> Color(0x181B355C)
                                }
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(bgColor)
                                        .border(1.dp, if (isChosen || (chosen != null && isCorrect)) Color.White.copy(alpha = 0.35f) else GlassBorder.copy(alpha = 0.3f), RoundedCornerShape(14.dp))
                                        .clickable { selectedMcqAnswers[mcq.id] = idx }
                                        .padding(12.dp)
                                ) {
                                    Text("${('A' + idx)}. $opt", style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                                }
                            }
                            if (chosen != null) {
                                Text(
                                    text = mcq.explanation,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (chosen == mcq.correctIndex) LimeAccent else WarningColor()
                                )
                            }
                        }
                    }
                }

                5 -> {
                    item { Text("Short Answer Questions", style = MaterialTheme.typography.titleMedium, color = ElectricCyan) }
                    items(chapter.shortAnswers) { qa ->
                        GlassCard {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                StatusBadge(text = "${qa.marks} Marks", color = ElectricCyan)
                                Text(qa.question, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                                Text(qa.answer, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            }
                        }
                    }
                    item { Text("Long Answer Questions", style = MaterialTheme.typography.titleMedium, color = ElectricViolet) }
                    items(chapter.longAnswers) { qa ->
                        GlassCard {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                StatusBadge(text = "${qa.marks} Marks", color = ElectricViolet)
                                Text(qa.question, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                                Text(qa.answer, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            }
                        }
                    }
                }

                6 -> {
                    // Interactive Revision Flashcard Mode
                    val cards = chapter.definitions.map { it.term to it.definition } +
                        chapter.formulas.map { it.label to "${it.expression}\n${it.note}" }
                    if (cards.isNotEmpty()) {
                        val safeIdx = flashcardIdx % cards.size
                        val card = cards[safeIdx]
                        item {
                            GlassCard(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(210.dp),
                                borderColor = ElectricCyan.copy(alpha = 0.6f),
                                onClick = { flashcardFlipped = !flashcardFlipped }
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxSize(),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    StatusBadge(
                                        text = if (flashcardFlipped) "Answer" else "Card ${safeIdx + 1}/${cards.size} • Tap to flip",
                                        color = if (flashcardFlipped) LimeAccent else ElectricCyan
                                    )
                                    Spacer(Modifier.height(14.dp))
                                    Text(
                                        text = if (flashcardFlipped) card.second else card.first,
                                        style = if (flashcardFlipped) MaterialTheme.typography.bodyLarge else MaterialTheme.typography.headlineMedium,
                                        color = TextPrimary
                                    )
                                }
                            }
                        }
                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                GradientPillButton(
                                    text = "Previous",
                                    colors = listOf(Color(0xFF1F2F4C), Color(0xFF283A56)),
                                    onClick = {
                                        flashcardIdx = (safeIdx - 1 + cards.size) % cards.size
                                        flashcardFlipped = false
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                                GradientPillButton(
                                    text = "Next Card",
                                    onClick = {
                                        flashcardIdx = (safeIdx + 1) % cards.size
                                        flashcardFlipped = false
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }

            // Bottom Actions: Ask AI Tutor + Mark Complete
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    GradientPillButton(
                        text = "Ask AI",
                        icon = Icons.Filled.AutoAwesome,
                        colors = listOf(ElectricViolet, ElectricCyan),
                        onClick = { onAskAi("Explain ${chapter.title} (${subject.name}) simply with exam tips") },
                        modifier = Modifier.weight(1f)
                    )
                    GradientPillButton(
                        text = if (progress?.completed == true) "Completed ✓" else "Mark Done",
                        icon = Icons.Filled.CheckCircle,
                        colors = listOf(EmeraldAccent, LimeAccent),
                        textColor = Color(0xFF06150E),
                        onClick = { onMarkComplete(90) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun WarningColor() = com.example.ui.theme.WarningAmber
