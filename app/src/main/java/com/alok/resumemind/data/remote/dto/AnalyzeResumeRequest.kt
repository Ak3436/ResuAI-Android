package com.alok.resumemind.data.remote.dto

import com.google.gson.annotations.SerializedName

data class AnalyzeResumeRequest(

    @SerializedName("resumeText")
    val resumeText: String,

    @SerializedName("targetJobRole")
    val targetJobRole: String? = null,

    @SerializedName("jobRole")
    val jobRole: String? = null,

    @SerializedName("target_job_role")
    val targetJobRoleSnake: String? = null,

    @SerializedName("jobDescription")
    val jobDescription: String? = null
)
