
package com.alok.resumemind.domain.usecase

import com.alok.resumemind.domain.model.SkillLearning
import com.alok.resumemind.domain.repository.SkillLearningRepository

class GetSkillLearningUseCase(
    private val repository: SkillLearningRepository
) {

    suspend operator fun invoke(
        skillName: String,
        jobRole: String
    ): Result<SkillLearning> {

        return repository.getSkillLearning(
            skillName = skillName,
            jobRole = jobRole
        )
    }
}
