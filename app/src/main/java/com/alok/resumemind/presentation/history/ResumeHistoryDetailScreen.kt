package com.alok.resumemind.presentation.history

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.alok.resumemind.domain.model.ResumeHistory
import com.alok.resumemind.presentation.analyzer.copyToClipboard
import com.alok.resumemind.presentation.analyzer.getScoreColor
import com.alok.resumemind.presentation.analyzer.getScoreLabel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Screen displaying the full analysis details for a selected history item with copy & attractive styling.
 *
 * @param viewModel ViewModel retrieving analysis history by ID.
 * @param onBackClick Action to execute when navigating back.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ResumeHistoryDetailScreen(
    viewModel: ResumeHistoryDetailViewModel,
    onBackClick: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Analysis Details",
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back to History"
                        )
                    }
                },
                actions = {
                    state.history?.let { history ->
                        IconButton(onClick = {
                            copyToClipboard(context, "Resume Analysis Detail", formatHistoryForCopy(history))
                        }) {
                            Icon(
                                imageVector = Icons.Default.ContentCopy,
                                contentDescription = "Copy Full Detail"
                            )
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            when {
                state.isLoading -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }

                state.errorMessage != null -> {
                    Text(
                        text = state.errorMessage ?: "Something went wrong.",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyLarge
                    )
                }

                state.history != null -> {
                    ResumeHistoryDetailContent(
                        history = state.history!!,
                        onCopyClick = {
                            copyToClipboard(context, "Resume Analysis Detail", formatHistoryForCopy(state.history!!))
                        }
                    )
                }
            }
        }
    }
}

/**
 * Content UI rendering all sections of the resume analysis detail.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ResumeHistoryDetailContent(
    history: ResumeHistory,
    onCopyClick: () -> Unit
) {
    val context = LocalContext.current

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
            // Header with Filename & Copy Action
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = history.fileName,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Analyzed on ${formatDate(history.analyzedAt)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                OutlinedButton(
                    onClick = onCopyClick,
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.ContentCopy,
                        contentDescription = "Copy Analysis",
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Copy")
                }
            }

            // Score Banner
            val scoreColor = getScoreColor(history.score)
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = scoreColor.copy(alpha = 0.12f)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "Resume Evaluation Score",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = getScoreLabel(history.score),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = scoreColor
                        )
                    }

                    Surface(
                        shape = CircleShape,
                        color = scoreColor,
                        modifier = Modifier.size(64.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = "${history.score}",
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )
                        }
                    }
                }
            }

            HorizontalDivider()

            // Summary Section with Copy
            DetailCardSection(
                title = "Summary",
                icon = Icons.Default.Description,
                iconColor = MaterialTheme.colorScheme.primary,
                onCopyClick = {
                    copyToClipboard(context, "Summary", history.summary)
                }
            ) {
                Text(
                    text = history.summary,
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            // Strengths Section with Copy
            DetailCardSection(
                title = "Strengths",
                icon = Icons.Default.CheckCircle,
                iconColor = Color(0xFF2E7D32),
                onCopyClick = if (history.strengths.isNotEmpty()) {
                    {
                        val textToCopy = history.strengths.joinToString("\n") { "• $it" }
                        copyToClipboard(context, "Strengths", textToCopy)
                    }
                } else null
            ) {
                if (history.strengths.isEmpty()) {
                    Text("No information available.", style = MaterialTheme.typography.bodyMedium)
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        history.strengths.forEach { item ->
                            Row(verticalAlignment = Alignment.Top) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = null,
                                    tint = Color(0xFF2E7D32),
                                    modifier = Modifier
                                        .size(18.dp)
                                        .padding(top = 2.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = item,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }
                    }
                }
            }

            // Technical Skills Section with Copy
            DetailCardSection(
                title = "Technical Skills",
                icon = Icons.Default.Psychology,
                iconColor = MaterialTheme.colorScheme.secondary,
                onCopyClick = if (history.technicalSkills.isNotEmpty()) {
                    {
                        val textToCopy = history.technicalSkills.joinToString(", ")
                        copyToClipboard(context, "Technical Skills", textToCopy)
                    }
                } else null
            ) {
                if (history.technicalSkills.isEmpty()) {
                    Text("No technical skills recorded.", style = MaterialTheme.typography.bodyMedium)
                } else {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        history.technicalSkills.forEach { skill ->
                            AssistChip(
                                onClick = {},
                                label = { Text(skill, fontWeight = FontWeight.Medium) },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Default.Star,
                                        contentDescription = null,
                                        modifier = Modifier.size(14.dp)
                                    )
                                },
                                colors = AssistChipDefaults.assistChipColors(
                                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                                    labelColor = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            )
                        }
                    }
                }
            }

            // Missing Skills Section with Copy
            DetailCardSection(
                title = "Missing Skills",
                icon = Icons.Default.Warning,
                iconColor = MaterialTheme.colorScheme.error,
                onCopyClick = if (history.missingSkills.isNotEmpty()) {
                    {
                        val textToCopy = history.missingSkills.joinToString("\n") { "• $it" }
                        copyToClipboard(context, "Missing Skills", textToCopy)
                    }
                } else null
            ) {
                if (history.missingSkills.isEmpty()) {
                    Text("No missing skills recorded.", style = MaterialTheme.typography.bodyMedium)
                } else {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        history.missingSkills.forEach { missing ->
                            AssistChip(
                                onClick = {},
                                label = { Text(missing, fontWeight = FontWeight.Medium) },
                                colors = AssistChipDefaults.assistChipColors(
                                    containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.7f),
                                    labelColor = MaterialTheme.colorScheme.onErrorContainer
                                )
                            )
                        }
                    }
                }
            }

            // Suggestions Section with Copy
            DetailCardSection(
                title = "Suggestions",
                icon = Icons.Default.Lightbulb,
                iconColor = Color(0xFFF57F17),
                onCopyClick = if (history.suggestions.isNotEmpty()) {
                    {
                        val textToCopy = history.suggestions.joinToString("\n") { "• $it" }
                        copyToClipboard(context, "Improvement Suggestions", textToCopy)
                    }
                } else null
            ) {
                if (history.suggestions.isEmpty()) {
                    Text("No suggestions recorded.", style = MaterialTheme.typography.bodyMedium)
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        history.suggestions.forEach { suggestion ->
                            Row(verticalAlignment = Alignment.Top) {
                                Icon(
                                    imageVector = Icons.Default.Lightbulb,
                                    contentDescription = null,
                                    tint = Color(0xFFF57F17),
                                    modifier = Modifier
                                        .size(18.dp)
                                        .padding(top = 2.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = suggestion,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }
                    }
                }
            }

            // Job Description Section if present
            history.jobDescription?.takeIf { it.isNotBlank() }?.let { jd ->
                DetailCardSection(
                    title = "Target Job Description",
                    icon = Icons.Default.AutoAwesome,
                    iconColor = MaterialTheme.colorScheme.tertiary,
                    onCopyClick = {
                        copyToClipboard(context, "Job Description", jd)
                    }
                ) {
                    Text(
                        text = jd,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

/**
 * Reusable section container with title, icon, optional copy button, and custom content composable.
 */
@Composable
private fun DetailCardSection(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconColor: Color,
    onCopyClick: (() -> Unit)? = null,
    content: @Composable () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface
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

/**
 * Formats a [ResumeHistory] entity into plain text for clipboard sharing.
 */
private fun formatHistoryForCopy(history: ResumeHistory): String {
    return buildString {
        appendLine("=== Resume Analysis Detail ===")
        appendLine("File: ${history.fileName}")
        appendLine("Score: ${history.score}/100")
        appendLine()
        appendLine("SUMMARY:")
        appendLine(history.summary)
        appendLine()
        if (history.strengths.isNotEmpty()) {
            appendLine("STRENGTHS:")
            history.strengths.forEach { appendLine("• $it") }
            appendLine()
        }
        if (history.technicalSkills.isNotEmpty()) {
            appendLine("TECHNICAL SKILLS:")
            appendLine(history.technicalSkills.joinToString(", "))
            appendLine()
        }
        if (history.missingSkills.isNotEmpty()) {
            appendLine("MISSING SKILLS:")
            history.missingSkills.forEach { appendLine("• $it") }
            appendLine()
        }
        if (history.suggestions.isNotEmpty()) {
            appendLine("IMPROVEMENT SUGGESTIONS:")
            history.suggestions.forEach { appendLine("• $it") }
        }
    }
}

private fun formatDate(timestamp: Long): String {
    val formatter = SimpleDateFormat(
        "dd MMM yyyy, hh:mm a",
        Locale.getDefault()
    )
    return formatter.format(Date(timestamp))
}
