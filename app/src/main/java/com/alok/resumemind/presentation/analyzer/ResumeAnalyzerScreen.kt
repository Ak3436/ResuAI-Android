package com.alok.resumemind.presentation.analyzer

import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.database.Cursor
import android.net.Uri
import android.provider.OpenableColumns
import android.speech.RecognizerIntent
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.ActivityResult
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.alok.resumemind.domain.model.Resume
import com.alok.resumemind.domain.model.ResumeAnalysis
import com.alok.resumemind.presentation.analyzer.components.AnalysisErrorView
import com.alok.resumemind.presentation.analyzer.components.AnalysisLoadingIndicator
import kotlinx.coroutines.delay
import java.util.Locale

/**
 * Main screen for uploading a resume PDF and displaying AI evaluation results.
 *
 * Features:
 * - PDF Picking & Text extraction display with copy action.
 * - Job Description input.
 * - AI Analysis with auto-scrolling when results complete.
 * - Attractive Material 3 styling with chips, color-coded score gauge, and copy buttons.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ResumeAnalyzerScreen(
    viewModel: ResumeAnalyzerViewModel,
    onHistoryClick: () -> Unit = {},
    onMissingSkillClick: (String, String) -> Unit = { _, _ -> }
) {
    val context = LocalContext.current
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val scrollState = rememberScrollState()

    var showFullTextDialog by remember {
        mutableStateOf(false)
    }

    var targetJobRoleError by remember {
        mutableStateOf(false)
    }

    var isInputCollapsed by remember {
        mutableStateOf(false)
    }

    var isListeningTargetRole by remember { mutableStateOf(false) }
    var isListeningJobDesc by remember { mutableStateOf(false) }

    // Speech-to-Text Launcher for Target Job Role
    val roleSpeechLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result: ActivityResult ->
        isListeningTargetRole = false
        if (result.resultCode == Activity.RESULT_OK) {
            val spokenText = result.data
                ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                ?.firstOrNull()
            if (!spokenText.isNullOrBlank()) {
                viewModel.onTargetJobRoleChanged(spokenText)
                targetJobRoleError = false
            }
        }
    }

    // Speech-to-Text Launcher for Job Description
    val descSpeechLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result: ActivityResult ->
        isListeningJobDesc = false
        if (result.resultCode == Activity.RESULT_OK) {
            val spokenText = result.data
                ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                ?.firstOrNull()
            if (!spokenText.isNullOrBlank()) {
                val currentText = state.jobDescription
                val newText = if (currentText.isBlank()) spokenText else "$currentText $spokenText"
                viewModel.onJobDescriptionChanged(newText)
            }
        }
    }

    fun launchSpeechToText(
        launcher: ActivityResultLauncher<Intent>,
        onListeningStateChange: (Boolean) -> Unit
    ) {
        try {
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(
                    RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                    RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
                )
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault())
                putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak clearly into microphone...")
            }
            onListeningStateChange(true)
            launcher.launch(intent)
        } catch (_: Exception) {
            onListeningStateChange(false)
            Toast.makeText(
                context,
                "Speech recognition is not supported on this device.",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    // Automatically scroll down to show the result section when analysis completes
    LaunchedEffect(state.analysisResult) {
        if (state.analysisResult != null) {
            isInputCollapsed = true
            delay(100)
            scrollState.animateScrollTo(scrollState.maxValue)
        }
    }

    // PDF Picker launcher
    val pdfPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        uri?.let {
            val fileName = getFileName(context, it)
            val fileSize = getFileSize(context, it)
            val mimeType = context.contentResolver.getType(it) ?: "application/pdf"

            val resume = Resume(
                uri = it,
                fileName = fileName,
                fileSize = fileSize,
                mimeType = mimeType
            )

            viewModel.onResumeSelected(resume)
        }
    }

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "ResuAI",
                            fontWeight = FontWeight.Bold
                        )
                    }
                },
                actions = {
                    IconButton(onClick = onHistoryClick) {
                        Icon(
                            imageVector = Icons.Default.History,
                            contentDescription = "Resume History"
                        )
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .consumeWindowInsets(paddingValues)
                .verticalScroll(scrollState)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Hero Header Card
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                tonalElevation = 2.dp
            ) {
                Row(
                    modifier = Modifier.padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Smart Resume Evaluation",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Upload your resume PDF to get instant feedback, score & skill insights powered by AI.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                        modifier = Modifier.size(54.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.Psychology,
                                contentDescription = null,
                                modifier = Modifier.size(32.dp),
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }

            // Full-Screen Semi-Transparent Overlay Dialog during Active Analysis
            if (state.isAnalyzing) {
                Dialog(
                    onDismissRequest = {},
                    properties = DialogProperties(
                        dismissOnBackPress = false,
                        dismissOnClickOutside = false,
                        usePlatformDefaultWidth = false
                    )
                ) {
                    Surface(
                        modifier = Modifier.fillMaxSize(),
                        color = Color.Black.copy(alpha = 0.68f)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Card(
                                modifier = Modifier.fillMaxWidth(0.88f),
                                shape = RoundedCornerShape(24.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.surface
                                ),
                                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(28.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(16.dp)
                                ) {
                                    Surface(
                                        shape = CircleShape,
                                        color = MaterialTheme.colorScheme.primaryContainer,
                                        modifier = Modifier.size(72.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            CircularProgressIndicator(
                                                modifier = Modifier.size(48.dp),
                                                strokeWidth = 3.5.dp,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                            Icon(
                                                imageVector = Icons.Default.AutoAwesome,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(24.dp)
                                            )
                                        }
                                    }

                                    Text(
                                        text = "Analyzing Resume...",
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold,
                                        textAlign = TextAlign.Center
                                    )

                                    Text(
                                        text = if (state.targetJobRole.isNotBlank()) {
                                            "AI is evaluating skills, strengths & match score for '${state.targetJobRole.trim()}'..."
                                        } else {
                                            "AI is evaluating skills, strengths & calculating overall match score..."
                                        },
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        textAlign = TextAlign.Center,
                                        lineHeight = 20.sp
                                    )

                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Psychology,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Text(
                                                text = "Generating personalized AI feedback...",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.SemiBold,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Compact Collapsed Input Summary Bar (shown after Analysis Result is generated)
            AnimatedVisibility(
                visible = isInputCollapsed && state.analysisResult != null,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                                    modifier = Modifier.size(38.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Default.Description,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = state.selectedResume?.fileName ?: "Selected Resume PDF",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (state.targetJobRole.isNotBlank()) {
                                        Text(
                                            text = "Role: ${state.targetJobRole.trim()}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.primary,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                // Select Another PDF Button
                                OutlinedButton(
                                    onClick = { pdfPicker.launch(arrayOf("application/pdf")) },
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.PictureAsPdf,
                                        contentDescription = null,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Select Another PDF", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }

                                // Expand Button
                                IconButton(
                                    onClick = { isInputCollapsed = false },
                                    modifier = Modifier.size(34.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.ExpandMore,
                                        contentDescription = "Expand Inputs",
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Full Expanded Inputs Container (shown before analysis or when manually expanded)
            AnimatedVisibility(
                visible = !isInputCollapsed || state.analysisResult == null,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // PDF Selection Card
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainer
                        ),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.PictureAsPdf,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = "Select Resume PDF",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }

                                if (state.analysisResult != null) {
                                    IconButton(
                                        onClick = { isInputCollapsed = true },
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.ExpandLess,
                                            contentDescription = "Collapse Inputs",
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                            }

                            Button(
                                onClick = {
                                    pdfPicker.launch(arrayOf("application/pdf"))
                                },
                                enabled = !state.isLoading && !state.isAnalyzing,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.PictureAsPdf,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(if (state.selectedResume == null) "Choose PDF File" else "Change PDF File")
                            }

                            state.selectedResume?.let { resume ->
                                HorizontalDivider()

                                Surface(
                                    onClick = {
                                        openPdfUri(context, resume.uri)
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                                            modifier = Modifier.padding(end = 12.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Description,
                                                contentDescription = null,
                                                modifier = Modifier
                                                    .padding(8.dp)
                                                    .size(24.dp),
                                                tint = MaterialTheme.colorScheme.primary
                                            )
                                        }

                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = resume.fileName,
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                text = "Size: ${formatFileSize(resume.fileSize)} • Tap to view PDF",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                        }

                                        IconButton(
                                            onClick = {
                                                openPdfUri(context, resume.uri)
                                            }
                                        ) {
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                                                contentDescription = "Open PDF",
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // PDF Extraction Loading State
                    if (state.isLoading) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(24.dp),
                                    strokeWidth = 2.5.dp
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = "Extracting resume text...",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }

                    // PDF Extraction Error
                    state.errorMessage?.let { error ->
                        Text(
                            text = error,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }

                    // Extracted Text Card with Copy Option & Custom Pop-up Dialog
                    state.extractedText?.let { extractedText ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { showFullTextDialog = true },
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                            )
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Description,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Text(
                                            text = "Extracted Resume Text",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }

                                    Row(
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        IconButton(
                                            onClick = {
                                                copyToClipboard(context, "Extracted Resume Text", extractedText)
                                            },
                                            modifier = Modifier.size(32.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.ContentCopy,
                                                contentDescription = "Copy Text",
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }

                                        IconButton(
                                            onClick = { showFullTextDialog = true },
                                            modifier = Modifier.size(32.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Fullscreen,
                                                contentDescription = "View Full Extracted Text",
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                }

                                Text(
                                    text = extractedText,
                                    style = MaterialTheme.typography.bodySmall,
                                    maxLines = 5,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${extractedText.length} characters extracted",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )

                                    Text(
                                        text = "Tap to view full text 🔍",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }

                    OutlinedTextField(
                        value = state.targetJobRole,
                        onValueChange = { value ->
                            viewModel.onTargetJobRoleChanged(value)

                            if (value.isNotBlank()) {
                                targetJobRoleError = false
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        label = {
                            Text("Target Job Role *")
                        },
                        placeholder = {
                            Text("e.g. Android Developer, Data Analyst, HR Manager")
                        },
                        singleLine = true,
                        enabled = !state.isAnalyzing,
                        isError = targetJobRoleError,
                        trailingIcon = {
                            IconButton(
                                onClick = {
                                    launchSpeechToText(roleSpeechLauncher) { isListening ->
                                        isListeningTargetRole = isListening
                                    }
                                },
                                enabled = !state.isAnalyzing
                            ) {
                                Icon(
                                    imageVector = if (isListeningTargetRole) Icons.Default.MicOff else Icons.Default.Mic,
                                    contentDescription = "Voice Input for Target Job Role",
                                    tint = if (isListeningTargetRole) {
                                        MaterialTheme.colorScheme.error
                                    } else if (state.targetJobRole.isNotBlank()) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    }
                                )
                            }
                        },
                        supportingText = {
                            Text(
                                text = if (targetJobRoleError) {
                                    "Please enter your target job role."
                                } else {
                                    "Tap mic icon to speak your role."
                                },
                                color = if (targetJobRoleError) {
                                    MaterialTheme.colorScheme.error
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                }
                            )
                        }
                    )

                    // Job Description Text Field
                    OutlinedTextField(
                        value = state.jobDescription,
                        onValueChange = {
                            viewModel.onJobDescriptionChanged(it)
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        label = {
                            Text("Target Job Description (Optional)")
                        },
                        placeholder = {
                            Text("Paste or speak the job description here for targeted matching...")
                        },
                        minLines = 3,
                        maxLines = 6,
                        enabled = !state.isAnalyzing,
                        trailingIcon = {
                            IconButton(
                                onClick = {
                                    launchSpeechToText(descSpeechLauncher) { isListening ->
                                        isListeningJobDesc = isListening
                                    }
                                },
                                enabled = !state.isAnalyzing
                            ) {
                                Icon(
                                    imageVector = if (isListeningJobDesc) Icons.Default.MicOff else Icons.Default.Mic,
                                    contentDescription = "Voice Input for Job Description",
                                    tint = if (isListeningJobDesc) {
                                        MaterialTheme.colorScheme.error
                                    } else if (state.jobDescription.isNotBlank()) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    }
                                )
                            }
                        },
                        supportingText = {
                            Text("Tap mic icon to dictate job description.")
                        }
                    )

                    // Analyze Action Button
                    Button(
                        onClick = {
                            if (state.targetJobRole.isBlank()) {
                                targetJobRoleError = true
                            } else {
                                targetJobRoleError = false
                                viewModel.analyzeResume()
                            }
                        },
                        enabled = !state.isAnalyzing &&
                                !state.isLoading &&
                                !state.extractedText.isNullOrBlank(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp),
                        shape = RoundedCornerShape(14.dp),
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Analyze Resume",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Analysis Loading Indicator
            if (state.isAnalyzing) {
                AnalysisLoadingIndicator()
            }

            // Analysis Error View
            state.analysisError?.let { error ->
                AnalysisErrorView(
                    message = error,
                    onRetry = {
                        if (state.targetJobRole.isBlank()) {
                            targetJobRoleError = true
                        } else {
                            targetJobRoleError = false
                            viewModel.analyzeResume()
                        }
                    }
                )
            }

            // Analysis Result Output Section with Animation
            state.analysisResult?.let { result ->
                AnimatedVisibility(
                    visible = true,
                    enter = fadeIn() + slideInVertically(initialOffsetY = { 40 })
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {

                        ResumeAnalysisResultSection(
                            analysis = result,
                            targetJobRole = state.targetJobRole,
                            onCopyClick = {
                                copyToClipboard(
                                    context,
                                    "Resume Analysis Result",
                                    formatAnalysisForCopy(result)
                                )
                            },
                            onMissingSkillClick = { skillName, jobRole ->
                                if (jobRole.isBlank()) {
                                    targetJobRoleError = true
                                } else {
                                    targetJobRoleError = false
                                    onMissingSkillClick(skillName, jobRole)
                                }
                            }
                        )

//                        ResumeAnalysisResultSection(
//                            analysis = result,
//                            onCopyClick = {
//                                copyToClipboard(
//                                    context,
//                                    "Resume Analysis Result",
//                                    formatAnalysisForCopy(result)
//                                )
//                            }
//                        )

                        // Room Database Save Status
                        state.historySaveMessage?.let { message ->
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.secondaryContainer
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        text = message,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Opens the specified PDF Uri using external viewer apps installed on the phone (or browser).
 */
fun openPdfUri(context: Context, uri: Uri) {
    try {
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/pdf")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "Open Resume PDF"))
    } catch (_: Exception) {
        Toast.makeText(context, "No app available to open PDF file", Toast.LENGTH_SHORT).show()
    }
}

/**
 * Copies text to system Clipboard and shows a user notification Toast.
 */
fun copyToClipboard(context: Context, label: String, text: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    val clip = ClipData.newPlainText(label, text)
    clipboard.setPrimaryClip(clip)
    Toast.makeText(context, "Copied to clipboard!", Toast.LENGTH_SHORT).show()
}

/**
 * Formats a [ResumeAnalysis] object into clean plain text for clipboard sharing.
 */
fun formatAnalysisForCopy(analysis: ResumeAnalysis): String {
    return buildString {
        appendLine("=== Resume Analysis Result ===")
        appendLine("Score: ${analysis.score}/100")
        appendLine()
        appendLine("SUMMARY:")
        appendLine(analysis.summary)
        appendLine()
        if (analysis.strengths.isNotEmpty()) {
            appendLine("STRENGTHS:")
            analysis.strengths.forEach { appendLine("• $it") }
            appendLine()
        }
        if (analysis.technicalSkills.isNotEmpty()) {
            appendLine("TECHNICAL SKILLS:")
            appendLine(analysis.technicalSkills.joinToString(", "))
            appendLine()
        }
        if (analysis.missingSkills.isNotEmpty()) {
            appendLine("MISSING SKILLS:")
            analysis.missingSkills.forEach { appendLine("• $it") }
            appendLine()
        }
        if (analysis.suggestions.isNotEmpty()) {
            appendLine("IMPROVEMENT SUGGESTIONS:")
            analysis.suggestions.forEach { appendLine("• $it") }
        }
    }
}

/**
 * Extracts display filename from Content Uri.
 */
private fun getFileName(
    context: Context,
    uri: Uri
): String {
    var fileName = "Selected Resume.pdf"
    val cursor: Cursor? = context.contentResolver.query(
        uri,
        arrayOf(OpenableColumns.DISPLAY_NAME),
        null,
        null,
        null
    )

    cursor?.use {
        if (it.moveToFirst()) {
            val index = it.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            if (index >= 0) {
                fileName = it.getString(index) ?: fileName
            }
        }
    }

    return fileName
}

/**
 * Extracts file size in bytes from Content Uri.
 */
private fun getFileSize(
    context: Context,
    uri: Uri
): Long {
    var fileSize = -1L
    val cursor = context.contentResolver.query(
        uri,
        arrayOf(OpenableColumns.SIZE),
        null,
        null,
        null
    )

    cursor?.use {
        if (it.moveToFirst()) {
            val index = it.getColumnIndex(OpenableColumns.SIZE)
            if (index >= 0 && !it.isNull(index)) {
                fileSize = it.getLong(index)
            }
        }
    }

    return fileSize
}

/**
 * Formats byte size into human-readable B, KB, or MB format.
 */
private fun formatFileSize(size: Long): String {
    if (size < 0L) return "Unknown"
    return when {
        size < 1024 -> "$size B"
        size < 1024 * 1024 -> "${size / 1024} KB"
        else -> String.format(Locale.getDefault(), "%.2f MB", size / (1024.0 * 1024.0))
    }
}

/**
 * Returns dynamic color evaluation based on score.
 */
@Composable
fun getScoreColor(score: Int): Color {
    return when {
        score >= 80 -> Color(0xFF2E7D32) // Soft Green
        score >= 60 -> Color(0xFF0277BD) // Soft Blue
        score >= 40 -> Color(0xFFE65100) // Soft Orange
        else -> MaterialTheme.colorScheme.error
    }
}

/**
 * Returns descriptive evaluation text for score.
 */
fun getScoreLabel(score: Int): String {
    return when {
        score >= 80 -> "Excellent Match"
        score >= 60 -> "Good Match"
        score >= 40 -> "Average Match"
        else -> "Needs Improvement"
    }
}

/**
 * Visual section containing detailed scores, summary, strengths, skills, and suggestions.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ResumeAnalysisResultSection(
    analysis: ResumeAnalysis,
    targetJobRole: String = "",
    onCopyClick: () -> Unit,
    onMissingSkillClick: (String, String) -> Unit
) {
    val context = LocalContext.current
    val scoreColor = getScoreColor(analysis.score)

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header with Copy Action Button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Analysis Result",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                }

                FilledTonalButton(
                    onClick = onCopyClick,
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.ContentCopy,
                        contentDescription = "Copy Analysis",
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Copy Report")
                }
            }

            // Score Banner Card
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = scoreColor.copy(alpha = 0.12f)
            ) {
                Row(
                    modifier = Modifier.padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "OVERALL RESUME SCORE",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.5.sp
                        )
                        Text(
                            text = getScoreLabel(analysis.score),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = scoreColor
                        )
                    }

                    Surface(
                        shape = CircleShape,
                        color = scoreColor,
                        modifier = Modifier.size(68.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "${analysis.score}",
                                    style = MaterialTheme.typography.headlineMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White
                                )
                                Text(
                                    text = "/100",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White.copy(alpha = 0.85f),
                                    fontSize = 10.sp
                                )
                            }
                        }
                    }
                }
            }

            HorizontalDivider()

            // Summary Section
            AnalysisCardSection(
                title = "Summary Overview",
                icon = Icons.Default.Description,
                iconColor = MaterialTheme.colorScheme.primary,
                onCopyClick = {
                    copyToClipboard(context, "Summary", analysis.summary)
                    Toast.makeText(context, "Summary copied!", Toast.LENGTH_SHORT).show()
                }
            ) {
                Text(
                    text = analysis.summary,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    lineHeight = 22.sp
                )
            }

            // Strengths Section
            AnalysisCardSection(
                title = "Key Strengths",
                icon = Icons.Default.CheckCircle,
                iconColor = Color(0xFF2E7D32),
                onCopyClick = if (analysis.strengths.isNotEmpty()) {
                    {
                        val textToCopy = analysis.strengths.joinToString("\n") { "• $it" }
                        copyToClipboard(context, "Strengths", textToCopy)
                        Toast.makeText(context, "Strengths copied!", Toast.LENGTH_SHORT).show()
                    }
                } else null
            ) {
                if (analysis.strengths.isEmpty()) {
                    Text("No specific strengths identified.", style = MaterialTheme.typography.bodyMedium)
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        analysis.strengths.forEach { strength ->
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = Color(0xFF2E7D32).copy(alpha = 0.08f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = null,
                                        tint = Color(0xFF2E7D32),
                                        modifier = Modifier
                                            .size(18.dp)
                                            .padding(top = 2.dp)
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        text = strength,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Technical Skills Section with Chips
            AnalysisCardSection(
                title = "Technical Skills Found",
                icon = Icons.Default.Psychology,
                iconColor = MaterialTheme.colorScheme.secondary,
                onCopyClick = if (analysis.technicalSkills.isNotEmpty()) {
                    {
                        val textToCopy = analysis.technicalSkills.joinToString(", ")
                        copyToClipboard(context, "Technical Skills", textToCopy)
                        Toast.makeText(context, "Skills copied!", Toast.LENGTH_SHORT).show()
                    }
                } else null
            ) {
                if (analysis.technicalSkills.isEmpty()) {
                    Text("No technical skills detected.", style = MaterialTheme.typography.bodyMedium)
                } else {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        analysis.technicalSkills.forEach { skill ->
                            AssistChip(
                                onClick = {},
                                label = { Text(skill, fontWeight = FontWeight.SemiBold) },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Default.Star,
                                        contentDescription = null,
                                        modifier = Modifier.size(14.dp)
                                    )
                                },
                                colors = AssistChipDefaults.assistChipColors(
                                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
                                    labelColor = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            )
                        }
                    }
                }
            }

            // Missing Skills Section with Chips & Copy
            AnalysisCardSection(
                title = "Missing Skills & Skill Gap",
                icon = Icons.Default.Warning,
                iconColor = MaterialTheme.colorScheme.error,
                onCopyClick = if (analysis.missingSkills.isNotEmpty()) {
                    {
                        val textToCopy = analysis.missingSkills.joinToString("\n") { "• $it" }
                        copyToClipboard(context, "Missing Skills", textToCopy)
                        Toast.makeText(context, "Missing skills copied!", Toast.LENGTH_SHORT).show()
                    }
                } else null
            ) {
                if (analysis.missingSkills.isEmpty()) {
                    Text("No missing skills identified! Great job.", style = MaterialTheme.typography.bodyMedium)
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = "💡 Tap any missing skill chip below to open its AI Skill Learning Guide ↗",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold
                        )

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            analysis.missingSkills.forEach { missing ->
                                AssistChip(
                                    onClick = {
                                        onMissingSkillClick(
                                            missing,
                                            targetJobRole.trim()
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = "$missing ↗",
                                            fontWeight = FontWeight.Bold
                                        )
                                    },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Default.School,
                                            contentDescription = null,
                                            modifier = Modifier.size(14.dp)
                                        )
                                    },
                                    colors = AssistChipDefaults.assistChipColors(
                                        containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.7f),
                                        labelColor = MaterialTheme.colorScheme.onErrorContainer
                                    )
                                )
                            }
                        }
                    }
                }
            }

            // Improvement Suggestions Section with Copy
            AnalysisCardSection(
                title = "Improvement Suggestions",
                icon = Icons.Default.Lightbulb,
                iconColor = Color(0xFFF57F17),
                onCopyClick = if (analysis.suggestions.isNotEmpty()) {
                    {
                        val textToCopy = analysis.suggestions.joinToString("\n") { "• $it" }
                        copyToClipboard(context, "Improvement Suggestions", textToCopy)
                        Toast.makeText(context, "Suggestions copied!", Toast.LENGTH_SHORT).show()
                    }
                } else null
            ) {
                if (analysis.suggestions.isEmpty()) {
                    Text("No suggestions available.", style = MaterialTheme.typography.bodyMedium)
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        analysis.suggestions.forEach { suggestion ->
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = Color(0xFFF57F17).copy(alpha = 0.08f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Lightbulb,
                                        contentDescription = null,
                                        tint = Color(0xFFF57F17),
                                        modifier = Modifier
                                            .size(18.dp)
                                            .padding(top = 2.dp)
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        text = suggestion,
                                        style = MaterialTheme.typography.bodyMedium,
                                        lineHeight = 20.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Reusable section container with title, icon, optional copy button, and custom content composable.
 */
@Composable
private fun AnalysisCardSection(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconColor: Color,
    onCopyClick: (() -> Unit)? = null,
    content: @Composable () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = iconColor,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                onCopyClick?.let { onCopy ->
                    IconButton(
                        onClick = onCopy,
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.ContentCopy,
                            contentDescription = "Copy $title",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
            content()
        }
    }
}
