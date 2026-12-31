
package com.alok.resumemind.presentation.skilllearning

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.alok.resumemind.domain.usecase.GetSkillLearningUseCase

class SkillLearningViewModelFactory(
    private val getSkillLearningUseCase: GetSkillLearningUseCase
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(
        modelClass: Class<T>
    ): T {

        if (modelClass.isAssignableFrom(SkillLearningViewModel::class.java)) {
            return SkillLearningViewModel(
                getSkillLearningUseCase = getSkillLearningUseCase
            ) as T
        }

        throw IllegalArgumentException(
            "Unknown ViewModel class: ${modelClass.name}"
        )
    }
}
