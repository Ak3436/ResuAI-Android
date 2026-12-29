
package com.alok.resumemind.presentation.analyzer

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.alok.resumemind.domain.usecase.AnalyzeResumeUseCase
import com.alok.resumemind.domain.usecase.ExtractResumeTextUseCase
import com.alok.resumemind.domain.usecase.SaveResumeHistoryUseCase

class ResumeAnalyzerViewModelFactory(
    private val extractResumeTextUseCase: ExtractResumeTextUseCase,
    private val analyzeResumeUseCase: AnalyzeResumeUseCase,
    private val saveResumeHistoryUseCase: SaveResumeHistoryUseCase
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(
        modelClass: Class<T>
    ): T {

        if (modelClass.isAssignableFrom(
                ResumeAnalyzerViewModel::class.java
            )
        ) {
            return ResumeAnalyzerViewModel(
                extractResumeTextUseCase = extractResumeTextUseCase,
                analyzeResumeUseCase = analyzeResumeUseCase,
                saveResumeHistoryUseCase = saveResumeHistoryUseCase
            ) as T
        }

        throw IllegalArgumentException(
            "Unknown ViewModel class: ${modelClass.name}"
        )
    }
}
