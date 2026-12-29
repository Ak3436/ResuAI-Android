package com.alok.resumemind.presentation.analyzer

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.alok.resumemind.domain.model.ResumeAnalysis

@Composable
fun ResumeAnalysisResult(
    analysis: ResumeAnalysis,
    modifier: Modifier = Modifier
) {

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        Text(
            text = "AI Resume Analysis",
            style = MaterialTheme.typography.headlineSmall
        )

        // Resume Score
        Card(
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(20.dp)
            ) {

                Text(
                    text = "Resume Score",
                    style = MaterialTheme.typography.titleMedium
                )

                Text(
                    text = "${analysis.score}/100",
                    style = MaterialTheme.typography.displayMedium,
                    color = MaterialTheme.colorScheme.primary
                )

                LinearProgressIndicator(
                    progress = {
                        analysis.score.coerceIn(0, 100) / 100f
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        // Summary
        AnalysisSection(
            title = "Summary",
            items = listOf(analysis.summary)
        )

        // Strengths
        AnalysisSection(
            title = "Strengths",
            items = analysis.strengths
        )

        // Technical Skills
        AnalysisSection(
            title = "Technical Skills",
            items = analysis.technicalSkills
        )

        // Missing Skills
        AnalysisSection(
            title = "Missing Skills",
            items = analysis.missingSkills
        )

        // Suggestions
        AnalysisSection(
            title = "Improvement Suggestions",
            items = analysis.suggestions
        )
    }
}

@Composable
private fun AnalysisSection(
    title: String,
    items: List<String>
) {

    Card(
        modifier = Modifier.fillMaxWidth()
    ) {

        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {

            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium
            )

            if (items.isEmpty()) {

                Text(
                    text = "No information available.",
                    style = MaterialTheme.typography.bodyMedium
                )

            } else {

                items.forEach { item ->

                    Text(
                        text = "• $item",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }
    }
}
