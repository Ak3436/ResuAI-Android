package com.alok.resumemind.data.repository

import android.net.Uri
import android.util.Log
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
        targetJobRole: String?,
        jobDescription: String?
    ): Resource<ResumeAnalysis> {
        return try {
            val request = AnalyzeResumeRequest(
                resumeText = resumeText,
                targetJobRole = targetJobRole,
                jobRole = targetJobRole,
                targetJobRoleSnake = targetJobRole,
                jobDescription = jobDescription
            )

            Log.d("AnalyzeResumeAPI", "Sending Request to api/v1/resume/analyze:")
            Log.d("AnalyzeResumeAPI", "Request Body -> targetJobRole='$targetJobRole', jobDescription='$jobDescription', textLength=${resumeText.length}")

            val response = RetryHelper.executeWithRetry(
                maxRetries = 2
            ) {
                apiService.analyzeResume(request)
            }

            Log.d("AnalyzeResumeAPI", "Received Response: success=${response.success}, message=${response.message}, data=${response.data}")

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
            Log.e("AnalyzeResumeAPI", "API Call Failed: ${e.message}", e)
            Resource.Error(
                message = e.localizedMessage ?: "An unexpected error occurred"
            )
        }
    }
}
