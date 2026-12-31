package com.alok.resumemind.presentation.history

import android.widget.Toast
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.WorkOutline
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
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.alok.resumemind.domain.model.ResumeHistory
import com.alok.resumemind.presentation.analyzer.copyToClipboard
import com.alok.resumemind.presentation.analyzer.getScoreColor
import com.alok.resumemind.presentation.analyzer.getScoreLabel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ResumeHistoryDetailScreen(
    viewModel: ResumeHistoryDetailViewModel,
    onBackClick: () -> Unit,
    onMissingSkillClick: (String, String?) -> Unit = { _, _ -> }
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = state.history?.fileName ?: "Analysis Detail",
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        state.history?.let { history ->
                            Text(
                                text = "Evaluated on ${formatDate(history.analyzedAt)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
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
                            Toast.makeText(context, "Full report copied to clipboard!", Toast.LENGTH_SHORT).show()
                        }) {
                            Icon(
                                imageVector = Icons.Default.ContentCopy,
                                contentDescription = "Copy Full Detail"
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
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
                            .padding(top = 48.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                            Text(
                                text = "Loading analysis detail...",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                state.errorMessage != null -> {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.5f)
                    ) {
                        Text(
                            text = state.errorMessage ?: "Something went wrong.",
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.padding(20.dp)
                        )
                    }
                }

                state.history != null -> {
                    ResumeHistoryDetailContent(
                        history = state.history!!,
                        onCopyClick = {
                            copyToClipboard(
                                context,
                                "Resume Analysis Detail",
                                formatHistoryForCopy(state.history!!)
                            )
                            Toast.makeText(context, "Analysis copied to clipboard!", Toast.LENGTH_SHORT).show()
                        },
                        onMissingSkillClick = onMissingSkillClick
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ResumeHistoryDetailContent(
    history: ResumeHistory,
    onCopyClick: () -> Unit,
    onMissingSkillClick: (String, String?) -> Unit
) {
    val context = LocalContext.current
    val scoreColor = getScoreColor(history.score)

    Column(
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Hero Score & Meta Card
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.primaryContainer,
            tonalElevation = 2.dp
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = history.fileName,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        if (!history.targetJobRole.isNullOrBlank()) {
                            AssistChip(
                                onClick = {},
                                label = {
                                    Text(
                                        text = "Target Role: ${history.targetJobRole}",
                                        fontWeight = FontWeight.SemiBold
                                    )
                                },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Default.WorkOutline,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                colors = AssistChipDefaults.assistChipColors(
                                    containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.6f),
                                    labelColor = MaterialTheme.colorScheme.onSurface
                                ),
                                border = null
                            )
                        } else {
                            Text(
                                text = "Evaluated on ${formatDate(history.analyzedAt)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    // Circular Score Badge
                    Surface(
                        shape = CircleShape,
                        color = scoreColor,
                        modifier = Modifier.size(70.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "${history.score}",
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

                HorizontalDivider(color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.2f))

                // Score Label Row & Copy Button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "EVALUATION RATING",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f),
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.5.sp
                        )
                        Text(
                            text = getScoreLabel(history.score),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = scoreColor
                        )
                    }

                    FilledTonalButton(
                        onClick = onCopyClick,
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.ContentCopy,
                            contentDescription = "Copy Report",
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Copy Report")
                    }
                }
            }
        }

        // 1. Summary Section
        DetailCardSection(
            title = "Summary Overview",
            icon = Icons.Default.Description,
            iconColor = MaterialTheme.colorScheme.primary,
            onCopyClick = {
                copyToClipboard(context, "Summary Overview", history.summary)
                Toast.makeText(context, "Summary copied!", Toast.LENGTH_SHORT).show()
            }
        ) {
            Text(
                text = history.summary,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
                lineHeight = 22.sp
            )
        }

        // 2. Strengths Section
        DetailCardSection(
            title = "Key Strengths",
            icon = Icons.Default.CheckCircle,
            iconColor = Color(0xFF2E7D32),
            onCopyClick = if (history.strengths.isNotEmpty()) {
                {
                    val textToCopy = history.strengths.joinToString("\n") { "• $it" }
                    copyToClipboard(context, "Key Strengths", textToCopy)
                    Toast.makeText(context, "Strengths copied!", Toast.LENGTH_SHORT).show()
                }
            } else null
        ) {
            if (history.strengths.isEmpty()) {
                Text(
                    text = "No key strengths recorded.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    history.strengths.forEach { item ->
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
                                    text = item,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                }
            }
        }

        // 3. Technical Skills Section
        DetailCardSection(
            title = "Technical Skills Found",
            icon = Icons.Default.Psychology,
            iconColor = MaterialTheme.colorScheme.secondary,
            onCopyClick = if (history.technicalSkills.isNotEmpty()) {
                {
                    val textToCopy = history.technicalSkills.joinToString(", ")
                    copyToClipboard(context, "Technical Skills", textToCopy)
                    Toast.makeText(context, "Skills copied!", Toast.LENGTH_SHORT).show()
                }
            } else null
        ) {
            if (history.technicalSkills.isEmpty()) {
                Text(
                    text = "No technical skills recorded.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    history.technicalSkills.forEach { skill ->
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

        // 4. Missing Skills Section (With Skill Masterclass Navigation)
        DetailCardSection(
            title = "Missing Skills & Skill Gap",
            icon = Icons.Default.Warning,
            iconColor = MaterialTheme.colorScheme.error,
            onCopyClick = if (history.missingSkills.isNotEmpty()) {
                {
                    val textToCopy = history.missingSkills.joinToString("\n") { "• $it" }
                    copyToClipboard(context, "Missing Skills", textToCopy)
                    Toast.makeText(context, "Missing skills copied!", Toast.LENGTH_SHORT).show()
                }
            } else null
        ) {
            if (history.missingSkills.isEmpty()) {
                Text(
                    text = "No missing skills identified! Great job.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "💡 Tap any missing skill chip below to open its AI Skill Learning Guide:",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        history.missingSkills.forEach { missing ->
                            AssistChip(
                                onClick = {
                                    onMissingSkillClick(
                                        missing,
                                        history.targetJobRole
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

        // 5. Improvement Suggestions Section
        DetailCardSection(
            title = "Improvement Suggestions",
            icon = Icons.Default.Lightbulb,
            iconColor = Color(0xFFF57F17),
            onCopyClick = if (history.suggestions.isNotEmpty()) {
                {
                    val textToCopy = history.suggestions.joinToString("\n") { "• $it" }
                    copyToClipboard(context, "Improvement Suggestions", textToCopy)
                    Toast.makeText(context, "Suggestions copied!", Toast.LENGTH_SHORT).show()
                }
            } else null
        ) {
            if (history.suggestions.isEmpty()) {
                Text(
                    text = "No suggestions recorded.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    history.suggestions.forEach { suggestion ->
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
                                    color = MaterialTheme.colorScheme.onSurface,
                                    lineHeight = 20.sp
                                )
                            }
                        }
                    }
                }
            }
        }

        // 6. Job Description Section (if present)
        history.jobDescription?.takeIf { it.isNotBlank() }?.let { jd ->
            DetailCardSection(
                title = "Target Job Description",
                icon = Icons.Default.AutoAwesome,
                iconColor = MaterialTheme.colorScheme.tertiary,
                onCopyClick = {
                    copyToClipboard(context, "Job Description", jd)
                    Toast.makeText(context, "Job description copied!", Toast.LENGTH_SHORT).show()
                }
            ) {
                Text(
                    text = jd,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    lineHeight = 20.sp
                )
            }
        }
    }
}

@Composable
private fun DetailCardSection(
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

private fun formatHistoryForCopy(history: ResumeHistory): String {
    return buildString {
        appendLine("=== Resume Evaluation Detail ===")
        appendLine("File: ${history.fileName}")
        appendLine("Score: ${history.score}/100 (${getScoreLabel(history.score)})")
        if (!history.targetJobRole.isNullOrBlank()) {
            appendLine("Target Job Role: ${history.targetJobRole}")
        }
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
