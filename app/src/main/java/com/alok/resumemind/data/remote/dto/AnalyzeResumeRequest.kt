package com.alok.resumemind.data.remote.dto


import com.google.gson.annotations.SerializedName

data class AnalyzeResumeRequest(

    @SerializedName("resumeText")
    val resumeText: String,

    @SerializedName("jobDescription")
    val jobDescription: String? = null
)
