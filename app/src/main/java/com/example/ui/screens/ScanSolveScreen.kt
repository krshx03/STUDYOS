package com.example.ui.screens

import android.graphics.Bitmap
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.DocumentScanner
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import com.example.core.MediaUtils
import com.example.data.model.AiTaskState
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
import com.example.ui.theme.LimeAccent
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun ScanSolveScreen(
    scanState: AiTaskState<String>,
    defaultLanguage: String,
    onBack: () -> Unit,
    onSolve: (Bitmap?, ByteArray?, String, String) -> Unit,
    onSaveNote: (title: String, subject: String, content: String) -> Unit,
    onAskFollowUp: (String) -> Unit
) {
    BackHandler { onBack() }

    val context = LocalContext.current
    var selectedBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var selectedPdfBytes by remember { mutableStateOf<ByteArray?>(null) }
    var fileLabel by remember { mutableStateOf<String?>(null) }
    var extraQuestion by remember { mutableStateOf("") }
    var language by remember { mutableStateOf(defaultLanguage) }
    var pendingCameraUri by remember { mutableStateOf<Uri?>(null) }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        val uri = pendingCameraUri
        if (success && uri != null) {
            selectedBitmap = MediaUtils.loadScaledBitmap(context, uri)
            selectedPdfBytes = null
            fileLabel = "Camera capture ready"
        }
    }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            selectedBitmap = MediaUtils.loadScaledBitmap(context, uri)
            selectedPdfBytes = null
            fileLabel = "Gallery photo ready"
        }
    }

    val pdfLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            selectedPdfBytes = MediaUtils.readPdfBytes(context, uri)
            selectedBitmap = null
            fileLabel = MediaUtils.getDisplayName(context, uri)
        }
    }

    val resultText = when (scanState) {
        is AiTaskState.Streaming -> scanState.partialText
        is AiTaskState.Success -> scanState.data
        else -> null
    }
    val isBusy = scanState is AiTaskState.Loading || scanState is AiTaskState.Streaming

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
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextPrimary)
                    }
                    Column {
                        Text("Scan & Solve", style = MaterialTheme.typography.headlineMedium, color = TextPrimary)
                        Text("OCR extraction + step-by-step AI solutions", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    }
                }
            }

            // Capture / Upload Actions
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    GlassCard(
                        cornerRadius = 20.dp,
                        borderColor = ElectricCyan.copy(alpha = 0.5f),
                        contentPadding = PaddingValues(vertical = 16.dp, horizontal = 8.dp),
                        onClick = {
                            val file = MediaUtils.createScanTempFile(context)
                            val uri = FileProvider.getUriForFile(
                                context,
                                "${context.packageName}.fileprovider",
                                file
                            )
                            pendingCameraUri = uri
                            try {
                                cameraLauncher.launch(uri)
                            } catch (_: Exception) {
                            }
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Filled.CameraAlt, contentDescription = "Take photo", tint = ElectricCyan, modifier = Modifier.size(26.dp))
                            Text("Camera", style = MaterialTheme.typography.labelMedium, color = TextPrimary)
                        }
                    }

                    GlassCard(
                        cornerRadius = 20.dp,
                        borderColor = ElectricViolet.copy(alpha = 0.5f),
                        contentPadding = PaddingValues(vertical = 16.dp, horizontal = 8.dp),
                        onClick = {
                            galleryLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Filled.AddPhotoAlternate, contentDescription = "Gallery image", tint = ElectricViolet, modifier = Modifier.size(26.dp))
                            Text("Gallery", style = MaterialTheme.typography.labelMedium, color = TextPrimary)
                        }
                    }

                    GlassCard(
                        cornerRadius = 20.dp,
                        borderColor = EmeraldAccent.copy(alpha = 0.5f),
                        contentPadding = PaddingValues(vertical = 16.dp, horizontal = 8.dp),
                        onClick = {
                            pdfLauncher.launch(arrayOf("application/pdf"))
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Filled.PictureAsPdf, contentDescription = "Upload PDF", tint = EmeraldAccent, modifier = Modifier.size(26.dp))
                            Text("PDF", style = MaterialTheme.typography.labelMedium, color = TextPrimary)
                        }
                    }
                }
            }

            // Image / PDF Preview Box
            item {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (selectedBitmap != null) {
                            Image(
                                bitmap = selectedBitmap!!.asImageBitmap(),
                                contentDescription = "Scanned question preview",
                                contentScale = ContentScale.Fit,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(210.dp)
                                    .clip(RoundedCornerShape(16.dp))
                            )
                        } else if (selectedPdfBytes != null) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(120.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(Color(0x281E3A63))
                                    .border(1.dp, EmeraldAccent.copy(alpha = 0.5f), RoundedCornerShape(16.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(Icons.Filled.PictureAsPdf, contentDescription = null, tint = EmeraldAccent, modifier = Modifier.size(36.dp))
                                    Spacer(Modifier.height(6.dp))
                                    Text(fileLabel ?: "PDF Document Ready", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                                }
                            }
                        } else {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(140.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(Color(0x221B355C))
                                    .border(1.dp, GlassBorder.copy(alpha = 0.4f), RoundedCornerShape(16.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(Icons.Filled.DocumentScanner, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(38.dp))
                                    Spacer(Modifier.height(8.dp))
                                    Text("Capture a question or paste text below", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                }
                            }
                        }

                        OutlinedTextField(
                            value = extraQuestion,
                            onValueChange = { extraQuestion = it },
                            placeholder = { Text("Optional context or paste a question here…", color = TextSecondary) },
                            maxLines = 3,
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

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("English", "Hindi", "Hinglish").forEach { lang ->
                                GlassChip(
                                    label = if (lang == "Hindi") "हिंदी" else lang,
                                    selected = language == lang,
                                    onClick = { language = lang },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        GradientPillButton(
                            text = if (isBusy) "Extracting & Solving…" else "Extract & Solve",
                            icon = Icons.Filled.AutoAwesome,
                            enabled = !isBusy,
                            colors = listOf(ElectricViolet, ElectricBlue, ElectricCyan),
                            testTag = "scan_solve_button",
                            onClick = {
                                onSolve(selectedBitmap, selectedPdfBytes, extraQuestion, language)
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            if (scanState is AiTaskState.Loading) {
                item {
                    GlassCard {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            CircularProgressIndicator(color = ElectricCyan, strokeWidth = 2.dp, modifier = Modifier.size(22.dp))
                            Text("Reading text & preparing step-by-step solution…", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                        }
                    }
                }
            }

            if (scanState is AiTaskState.Error) {
                item {
                    GlassCard(borderColor = ErrorCoral.copy(alpha = 0.6f)) {
                        Text(scanState.message, style = MaterialTheme.typography.bodySmall, color = ErrorCoral)
                    }
                }
            }

            if (!resultText.isNullOrBlank()) {
                item {
                    GlassCard(borderColor = LimeAccent.copy(alpha = 0.55f)) {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                StatusBadge(
                                    text = if (scanState is AiTaskState.Streaming) "Solving…" else "Step-by-Step Solution",
                                    color = LimeAccent
                                )
                                if (scanState is AiTaskState.Success) {
                                    IconButton(
                                        onClick = {
                                            onSaveNote("Scanned Solution", "General", resultText)
                                        }
                                    ) {
                                        Icon(Icons.Filled.BookmarkAdd, contentDescription = "Save note", tint = ElectricCyan)
                                    }
                                }
                            }
                            Text(resultText, style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                            if (scanState is AiTaskState.Success) {
                                GradientPillButton(
                                    text = "Ask Follow-Up in AI Tutor",
                                    colors = listOf(ElectricBlue, ElectricCyan),
                                    onClick = { onAskFollowUp("Explain this solution more simply:\n${resultText.take(600)}") },
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
