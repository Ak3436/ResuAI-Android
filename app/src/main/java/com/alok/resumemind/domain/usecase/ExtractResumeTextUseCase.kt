package com.alok.resumemind.domain.usecase

import android.net.Uri
import com.alok.resumemind.data.pdf.ResumePdfExtractor
import com.alok.resumemind.domain.repository.ResumeRepository

class ExtractResumeTextUseCase(
    private val repository: ResumeRepository
) {
    suspend operator fun invoke(uri: Uri): String {
        return repository.extractResumeText(uri)
    }
}
