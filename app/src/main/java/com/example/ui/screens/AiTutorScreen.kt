package com.example.ui.screens

import android.app.Activity
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.NoteAdd
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.MediaUtils
import com.example.data.model.AiModelOption
import com.example.data.model.AiTaskState
import com.example.data.model.ChatMessage
import com.example.ui.components.AmbientMidnightBackground
import com.example.ui.components.GlassCard
import com.example.ui.components.StatusBadge
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.ErrorCoral
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.GlassFillStrong
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import java.util.Locale

@Composable
fun AiTutorScreen(
    messages: List<ChatMessage>,
    tutorState: AiTaskState<String>,
    selectedModel: AiModelOption,
    subject: String,
    language: String,
    ncertMode: Boolean,
    initialDraftPrompt: String?,
    onConsumeDraftPrompt: () -> Unit,
    onSelectModel: (AiModelOption) -> Unit,
    onSelectSubject: (String) -> Unit,
    onSelectLanguage: (String) -> Unit,
    onToggleNcertMode: () -> Unit,
    onSendMessage: (String, String, Bitmap?, ByteArray?, String?) -> Unit,
    onSaveNote: (String, String, String) -> Unit,
    onClearChat: () -> Unit
) {
    val context = LocalContext.current
    var inputText by remember { mutableStateOf("") }
    var attachedBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var attachedPdfBytes by remember { mutableStateOf<ByteArray?>(null) }
    var attachmentLabel by remember { mutableStateOf<String?>(null) }
    var modelMenuOpen by remember { mutableStateOf(false) }

    val listState = rememberLazyListState()

    // On-device Text-to-Speech for voice playback
    val tts = remember {
        var instance: TextToSpeech? = null
        instance = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                instance?.language = Locale.US
            }
        }
        instance
    }
    DisposableEffect(Unit) {
        onDispose { tts.stop(); tts.shutdown() }
    }

    LaunchedEffect(initialDraftPrompt) {
        if (!initialDraftPrompt.isNullOrBlank()) {
            inputText = initialDraftPrompt
            onConsumeDraftPrompt()
        }
    }

    LaunchedEffect(messages.size, tutorState) {
        val total = messages.size + 1
        if (total > 1) {
            listState.animateScrollToItem(total - 1)
        }
    }

    // Zero-permission Photo Picker
    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            val bmp = MediaUtils.loadScaledBitmap(context, uri)
            if (bmp != null) {
                attachedBitmap = bmp
                attachedPdfBytes = null
                attachmentLabel = "Image attached"
            }
        }
    }

    // PDF Picker via SAF
    val pdfPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            val bytes = MediaUtils.readPdfBytes(context, uri)
            if (bytes != null) {
                attachedPdfBytes = bytes
                attachedBitmap = null
                attachmentLabel = MediaUtils.getDisplayName(context, uri)
            }
        }
    }

    // System Voice Recognizer (no RECORD_AUDIO permission needed!)
    val voiceLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { res ->
        if (res.resultCode == Activity.RESULT_OK) {
            val spoken = res.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()
            if (!spoken.isNullOrBlank()) {
                inputText = if (inputText.isBlank()) spoken else "$inputText $spoken"
            }
        }
    }

    val subjects = listOf("Physics", "Chemistry", "Mathematics", "Biology", "Computer Sci", "English")
    val languages = listOf("English", "Hindi", "Hinglish")
    val isBusy = tutorState is AiTaskState.Loading || tutorState is AiTaskState.Streaming

    AmbientMidnightBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp)
                .align(Alignment.TopCenter)
                .windowInsetsPadding(WindowInsets.statusBars)
                .imePadding()
                .padding(bottom = 90.dp)
        ) {
            // Top AI Tutor Header (Ref 2 & 4)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_ai_tutor_orb_1797611404000),
                        contentDescription = "StudyOS AI Tutor avatar",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .border(1.5.dp, ElectricCyan, CircleShape)
                    )
                    Column {
                        Text(
                            text = "AI Tutor",
                            style = MaterialTheme.typography.titleLarge,
                            color = TextPrimary
                        )
                        Box {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                modifier = Modifier.clickable { modelMenuOpen = true }
                            ) {
                                Text(
                                    text = "${selectedModel.label} • ${selectedModel.badge} ▾",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ElectricCyan
                                )
                            }
                            DropdownMenu(
                                expanded = modelMenuOpen,
                                onDismissRequest = { modelMenuOpen = false }
                            ) {
                                AiModelOption.entries.forEach { opt ->
                                    DropdownMenuItem(
                                        text = { Text("${opt.label} (${opt.badge})") },
                                        onClick = {
                                            onSelectModel(opt)
                                            modelMenuOpen = false
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                IconButton(onClick = onClearChat) {
                    Icon(
                        imageVector = Icons.Filled.DeleteOutline,
                        contentDescription = "Clear chat history",
                        tint = TextSecondary
                    )
                }
            }

            // Subject, Language & NCERT Mode Strip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                languages.forEach { lang ->
                    CompactFilterPill(
                        label = if (lang == "Hindi") "हिंदी" else lang,
                        selected = language == lang,
                        accent = ElectricViolet,
                        onClick = { onSelectLanguage(lang) }
                    )
                }
                CompactFilterPill(
                    label = if (ncertMode) "NCERT ✓" else "NCERT Mode",
                    selected = ncertMode,
                    accent = EmeraldAccent,
                    onClick = onToggleNcertMode
                )
                subjects.forEach { subj ->
                    CompactFilterPill(
                        label = subj,
                        selected = subject == subj,
                        accent = ElectricCyan,
                        onClick = { onSelectSubject(subj) }
                    )
                }
            }

            // Conversation List
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (messages.isEmpty() && tutorState is AiTaskState.Idle) {
                    item {
                        GlassCard(
                            modifier = Modifier.fillMaxWidth(),
                            borderColor = ElectricCyan.copy(alpha = 0.45f)
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.img_ai_tutor_orb_1797611404000),
                                    contentDescription = "AI orb welcome",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(72.dp)
                                        .clip(CircleShape)
                                        .border(2.dp, ElectricCyan, CircleShape)
                                )
                                Text(
                                    text = "Hello! How can I help you learn today?",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextPrimary
                                )
                                Text(
                                    text = "Ask doubts in English or Hindi, upload textbook photos or PDFs, generate Quick Notes or quizzes.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                        }
                    }
                }

                items(messages, key = { it.id.ifBlank { "${it.role}_${it.text.hashCode()}" } }) { msg ->
                    ChatBubble(
                        message = msg,
                        onSpeak = {
                            tts.language = if (msg.language == "Hindi") Locale("hi", "IN") else Locale.US
                            tts.speak(msg.text.take(1000), TextToSpeech.QUEUE_FLUSH, null, "tutor_msg")
                        },
                        onSaveNote = {
                            onSaveNote(
                                "${msg.subject} AI Note",
                                msg.subject,
                                msg.text
                            )
                        }
                    )
                }

                // Live streaming / loading / error bubble
                when (tutorState) {
                    is AiTaskState.Loading -> {
                        item {
                            GlassCard(
                                cornerRadius = 20.dp,
                                borderColor = ElectricCyan.copy(alpha = 0.5f),
                                contentPadding = PaddingValues(14.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    CircularProgressIndicator(
                                        color = ElectricCyan,
                                        strokeWidth = 2.dp,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = "Thinking through your question…",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = TextSecondary
                                    )
                                }
                            }
                        }
                    }

                    is AiTaskState.Streaming -> {
                        item {
                            ChatBubble(
                                message = ChatMessage(
                                    role = "model",
                                    text = tutorState.partialText,
                                    subject = subject,
                                    language = language
                                ),
                                onSpeak = {},
                                onSaveNote = {},
                                isStreaming = true
                            )
                        }
                    }

                    is AiTaskState.Error -> {
                        item {
                            GlassCard(
                                cornerRadius = 18.dp,
                                borderColor = ErrorCoral.copy(alpha = 0.65f),
                                contentPadding = PaddingValues(14.dp)
                            ) {
                                Text(
                                    text = tutorState.message,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ErrorCoral
                                )
                            }
                        }
                    }

                    else -> Unit
                }
            }

            // Attachment preview chip
            AnimatedVisibility(visible = attachmentLabel != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StatusBadge(text = attachmentLabel.orEmpty(), color = ElectricCyan)
                    IconButton(
                        onClick = {
                            attachedBitmap = null
                            attachedPdfBytes = null
                            attachmentLabel = null
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "Remove attachment",
                            tint = TextSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            // Action Chips Bar: Quick Notes, Generate Quiz, Step-by-Step (Ref 2)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CompactFilterPill(
                    label = "Quick Notes",
                    selected = false,
                    accent = ElectricCyan,
                    icon = Icons.Filled.NoteAdd,
                    onClick = {
                        val topic = inputText.ifBlank { "$subject important concepts" }
                        onSendMessage(topic, "notes", attachedBitmap, attachedPdfBytes, attachmentLabel)
                        inputText = ""
                        attachedBitmap = null
                        attachedPdfBytes = null
                        attachmentLabel = null
                    }
                )
                CompactFilterPill(
                    label = "Generate Quiz",
                    selected = false,
                    accent = ElectricViolet,
                    icon = Icons.Filled.Quiz,
                    onClick = {
                        val topic = inputText.ifBlank { subject }
                        onSendMessage("Quiz me on $topic", "quiz", attachedBitmap, attachedPdfBytes, attachmentLabel)
                        inputText = ""
                        attachedBitmap = null
                        attachedPdfBytes = null
                        attachmentLabel = null
                    }
                )
                CompactFilterPill(
                    label = "Photo",
                    selected = false,
                    accent = EmeraldAccent,
                    icon = Icons.Filled.AddPhotoAlternate,
                    onClick = {
                        photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    }
                )
                CompactFilterPill(
                    label = "PDF",
                    selected = false,
                    accent = ElectricBlue,
                    icon = Icons.Filled.PictureAsPdf,
                    onClick = {
                        pdfPicker.launch(arrayOf("application/pdf"))
                    }
                )
            }

            // Message Input Composer Bar (Ref 2 & 4)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = inputText,
                    onValueChange = { inputText = it },
                    placeholder = { Text("Ask anything in $language…", color = TextSecondary) },
                    maxLines = 3,
                    shape = RoundedCornerShape(24.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ElectricCyan,
                        unfocusedBorderColor = GlassBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        focusedContainerColor = GlassFillStrong,
                        unfocusedContainerColor = GlassFillStrong
                    ),
                    trailingIcon = {
                        IconButton(
                            onClick = {
                                val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                                    putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                                    putExtra(RecognizerIntent.EXTRA_LANGUAGE, if (language == "Hindi") "hi-IN" else "en-IN")
                                    putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak your study question")
                                }
                                try {
                                    voiceLauncher.launch(intent)
                                } catch (_: Exception) {
                                }
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Mic,
                                contentDescription = "Voice input",
                                tint = ElectricCyan
                            )
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("ai_tutor_input")
                )

                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("ai_tutor_send_button")
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(
                                listOf(ElectricBlue, ElectricCyan)
                            )
                        )
                        .clickable(enabled = !isBusy) {
                            onSendMessage(inputText, "tutor", attachedBitmap, attachedPdfBytes, attachmentLabel)
                            inputText = ""
                            attachedBitmap = null
                            attachedPdfBytes = null
                            attachmentLabel = null
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Send,
                        contentDescription = "Send message",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun ChatBubble(
    message: ChatMessage,
    onSpeak: () -> Unit,
    onSaveNote: () -> Unit,
    isStreaming: Boolean = false
) {
    val isUser = message.role == "user"
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
    ) {
        val bubbleShape = RoundedCornerShape(
            topStart = 20.dp,
            topEnd = 20.dp,
            bottomStart = if (isUser) 20.dp else 6.dp,
            bottomEnd = if (isUser) 6.dp else 20.dp
        )
        Box(
            modifier = Modifier
                .widthIn(max = 310.dp)
                .clip(bubbleShape)
                .background(
                    if (isUser) Brush.linearGradient(listOf(Color(0xFF1F2F4C), Color(0xFF19263E)))
                    else Brush.linearGradient(listOf(Color(0xFF1D4ED8), Color(0xFF3B82F6), Color(0xFF4F46E5)))
                )
                .border(
                    width = 1.dp,
                    color = if (isUser) GlassBorder.copy(alpha = 0.4f) else Color.White.copy(alpha = 0.25f),
                    shape = bubbleShape
                )
                .padding(horizontal = 14.dp, vertical = 11.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                if (!isUser) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AutoAwesome,
                            contentDescription = null,
                            tint = Color(0xFFBAE6FD),
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = if (isStreaming) "StudyOS AI • typing…" else "StudyOS AI",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = Color(0xFFBAE6FD)
                        )
                    }
                }
                if (message.attachmentLabel.isNotBlank()) {
                    StatusBadge(text = message.attachmentLabel, color = Color.White)
                }
                Text(
                    text = message.text,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextPrimary
                )
                if (!isUser && !isStreaming) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        IconButton(onClick = onSpeak) {
                            Icon(
                                imageVector = Icons.Filled.VolumeUp,
                                contentDescription = "Read aloud",
                                tint = Color(0xFFDBEAFE),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        IconButton(onClick = onSaveNote) {
                            Icon(
                                imageVector = Icons.Filled.BookmarkAdd,
                                contentDescription = "Save as note",
                                tint = Color(0xFFDBEAFE),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CompactFilterPill(
    label: String,
    selected: Boolean,
    accent: Color,
    icon: androidx.compose.ui.graphics.vector.ImageVector? = null,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(18.dp)
    Row(
        modifier = Modifier
            .height(38.dp)
            .clip(shape)
            .background(if (selected) accent.copy(alpha = 0.25f) else Color(0x281B355C))
            .border(1.dp, if (selected) accent else GlassBorder.copy(alpha = 0.35f), shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) accent else TextSecondary,
                modifier = Modifier.size(15.dp)
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
            ),
            color = if (selected) TextPrimary else TextSecondary
        )
    }
}
