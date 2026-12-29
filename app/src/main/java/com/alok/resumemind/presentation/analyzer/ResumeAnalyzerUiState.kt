package com.alok.resumemind.presentation.analyzer

import com.alok.resumemind.domain.model.Resume
import com.alok.resumemind.domain.model.ResumeAnalysis

data class ResumeAnalyzerUiState(

    // PDF selection and extraction
    val isLoading: Boolean = false,
    val selectedResume: Resume? = null,
    val extractedText: String? = null,
    val errorMessage: String? = null,

    // Resume analysis
    val isAnalyzing: Boolean = false,
    val analysisResult: ResumeAnalysis? = null,
    val analysisError: String? = null,

    // Job description
    val jobDescription: String = "",

    val historySaveMessage: String? = null
)
