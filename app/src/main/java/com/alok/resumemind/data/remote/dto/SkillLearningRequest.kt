
package com.alok.resumemind.data.remote.dto

import com.google.gson.annotations.SerializedName

data class SkillLearningRequest(

    @SerializedName("skillName")
    val skillName: String,

    @SerializedName("jobRole")
    val jobRole: String = "Android Developer"
)
