
package com.alok.resumemind.presentation.skilllearning

import com.alok.resumemind.domain.model.SkillLearning

data class SkillLearningUiState(
    val isLoading: Boolean = false,
    val skillLearning: SkillLearning? = null,
    val errorMessage: String? = null
)
