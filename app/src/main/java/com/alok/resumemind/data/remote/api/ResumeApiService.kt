package com.alok.resumemind.data.remote.api

import com.alok.resumemind.data.remote.dto.AnalyzeResumeRequest
import com.alok.resumemind.data.remote.dto.AnalyzeResumeResponse
import retrofit2.http.Body
import retrofit2.http.POST

interface ResumeApiService {

    @POST("api/v1/resume/analyze")
    suspend fun analyzeResume(
        @Body request: AnalyzeResumeRequest
    ): AnalyzeResumeResponse
}
