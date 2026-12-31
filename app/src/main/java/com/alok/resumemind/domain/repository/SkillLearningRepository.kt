
package com.alok.resumemind.domain.repository

import com.alok.resumemind.domain.model.SkillLearning

interface SkillLearningRepository {

    suspend fun getSkillLearning(
        skillName: String,
        jobRole: String
    ): Result<SkillLearning>
}
