package com.alok.resumemind.domain.usecase

import com.alok.resumemind.domain.model.Resource
import com.alok.resumemind.domain.model.ResumeAnalysis
import com.alok.resumemind.domain.repository.ResumeRepository

class AnalyzeResumeUseCase(
    private val repository: ResumeRepository
) {

    suspend operator fun invoke(
        resumeText: String,
        targetJobRole: String? = null,
        jobDescription: String? = null
    ): Resource<ResumeAnalysis> {

        if (resumeText.isBlank()) {
            return Resource.Error(
                message = "Resume text cannot be empty."
            )
        }

        return repository.analyzeResume(
            resumeText = resumeText,
            targetJobRole = targetJobRole,
            jobDescription = jobDescription
        )
    }
}
