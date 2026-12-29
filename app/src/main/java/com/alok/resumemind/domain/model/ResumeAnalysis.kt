package com.alok.resumemind.domain.model

data class ResumeAnalysis(

    val score: Int,

    val summary: String,

    val strengths: List<String>,

    val technicalSkills: List<String>,

    val missingSkills: List<String>,

    val suggestions: List<String>
)
