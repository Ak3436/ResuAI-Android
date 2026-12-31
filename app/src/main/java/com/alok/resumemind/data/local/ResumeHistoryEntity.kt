package com.alok.resumemind.data.local


import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "resume_history")
data class ResumeHistoryEntity(

    @PrimaryKey(autoGenerate = true)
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

    val analyzedAt: Long = System.currentTimeMillis()
)
