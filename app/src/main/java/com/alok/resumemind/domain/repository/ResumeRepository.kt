package com.alok.resumemind.domain.repository

import android.net.Uri
import com.alok.resumemind.domain.model.Resource
import com.alok.resumemind.domain.model.ResumeAnalysis

interface ResumeRepository {

    suspend fun extractResumeText(uri: Uri): String

    suspend fun analyzeResume(
        resumeText: String,
        targetJobRole: String? = null,
        jobDescription: String? = null
    ): Resource<ResumeAnalysis>
}
