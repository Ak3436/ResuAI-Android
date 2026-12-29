package com.alok.resumemind.data.repository

import android.net.Uri
import com.alok.resumemind.data.pdf.ResumePdfExtractor
import com.alok.resumemind.data.remote.RetryHelper
import com.alok.resumemind.data.remote.api.ResumeApiService
import com.alok.resumemind.data.remote.dto.AnalyzeResumeRequest
import com.alok.resumemind.data.remote.dto.toDomain
import com.alok.resumemind.domain.model.Resource
import com.alok.resumemind.domain.model.ResumeAnalysis
import com.alok.resumemind.domain.repository.ResumeRepository
import kotlin.coroutines.cancellation.CancellationException

class ResumeRepositoryImpl(
    private val pdfExtractor: ResumePdfExtractor,
    private val apiService: ResumeApiService
) : ResumeRepository {

    override suspend fun extractResumeText(
        uri: Uri
    ): String {
        return pdfExtractor.extractText(uri)
    }

    override suspend fun analyzeResume(
        resumeText: String,
        jobDescription: String?
    ): Resource<ResumeAnalysis> {
        return try {
            val response = RetryHelper.executeWithRetry(
                maxRetries = 3
            ) {
                apiService.analyzeResume(
                    AnalyzeResumeRequest(
                        resumeText = resumeText,
                        jobDescription = jobDescription
                    )
                )
            }

            if (!response.success || response.data == null) {
                Resource.Error(
                    message = response.message ?: "Invalid analysis response"
                )
            } else {
                Resource.Success(
                    data = response.data.toDomain()
                )
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Resource.Error(
                message = e.localizedMessage ?: "An unexpected error occurred"
            )
        }
    }
}
