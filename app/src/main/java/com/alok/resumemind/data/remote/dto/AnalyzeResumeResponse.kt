package com.alok.resumemind.data.remote.dto

import com.alok.resumemind.domain.model.ResumeAnalysis
import com.google.gson.annotations.SerializedName

data class AnalyzeResumeResponse(

    @SerializedName("success")
    val success: Boolean,

    @SerializedName("message")
    val message: String? = null,

    @SerializedName("data")
    val data: ResumeAnalysisDto? = null
)

data class ResumeAnalysisDto(

    @SerializedName("score")
    val score: Int,

    @SerializedName("summary")
    val summary: String,

    @SerializedName("strengths")
    val strengths: List<String>,

    @SerializedName("technicalSkills")
    val technicalSkills: List<String>,

    @SerializedName("missingSkills")
    val missingSkills: List<String>,

    @SerializedName("suggestions")
    val suggestions: List<String>
)

fun ResumeAnalysisDto.toDomain(): ResumeAnalysis {
    return ResumeAnalysis(
        score = score,
        summary = summary,
        strengths = strengths,
        technicalSkills = technicalSkills,
        missingSkills = missingSkills,
        suggestions = suggestions
    )
}
