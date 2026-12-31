package com.alok.resumemind.domain.model

data class ResumeHistory(

    val id: Int = 0,

    val fileName: String,

    val score: Int,

    val summary: String,

    val strengths: List<String>,

    val technicalSkills: List<String>,

    val missingSkills: List<String>,

    val suggestions: List<String>,

    val jobDescription: String? = null,

    val targetJobRole: String? = null,

    val analyzedAt: Long

)
