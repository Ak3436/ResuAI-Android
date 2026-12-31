
package com.alok.resumemind.data.remote.api

import com.alok.resumemind.data.remote.dto.SkillLearningRequest
import com.alok.resumemind.data.remote.dto.SkillLearningResponse
import retrofit2.http.Body
import retrofit2.http.POST

interface SkillLearningApiService {

    @POST("api/v1/skills/learn")
    suspend fun getSkillLearning(
        @Body request: SkillLearningRequest
    ): SkillLearningResponse
}
