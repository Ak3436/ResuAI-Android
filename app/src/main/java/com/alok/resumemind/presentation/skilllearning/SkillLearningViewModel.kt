
package com.alok.resumemind.presentation.skilllearning

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.alok.resumemind.domain.usecase.GetSkillLearningUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class SkillLearningViewModel(
    private val getSkillLearningUseCase: GetSkillLearningUseCase
) : ViewModel() {

    private val _uiState =
        MutableStateFlow(SkillLearningUiState())

    val uiState: StateFlow<SkillLearningUiState> =
        _uiState.asStateFlow()

    private var currentSkillName: String = ""
    private var currentJobRole: String = ""

    fun loadSkillLearning(
        skillName: String,
        jobRole: String
    ) {

        currentSkillName = skillName
        currentJobRole = jobRole

        if (skillName.isBlank()) {
            _uiState.value = SkillLearningUiState(
                errorMessage = "Skill name cannot be empty."
            )
            return
        }

        if (jobRole.isBlank()) {
            _uiState.value = SkillLearningUiState(
                errorMessage = "Job role cannot be empty."
            )
            return
        }

        viewModelScope.launch {

            _uiState.value = SkillLearningUiState(
                isLoading = true
            )

            getSkillLearningUseCase(
                skillName = skillName.trim(),
                jobRole = jobRole.trim()
            ).fold(

                onSuccess = { learningData ->

                    _uiState.value = SkillLearningUiState(
                        isLoading = false,
                        skillLearning = learningData
                    )
                },

                onFailure = { exception ->

                    _uiState.value = SkillLearningUiState(
                        isLoading = false,
                        errorMessage = exception.message
                            ?: "Something went wrong. Please try again."
                    )
                }
            )
        }
    }

    fun retry() {

        val skill = currentSkillName
        val role = currentJobRole

        if (skill.isNotBlank() && role.isNotBlank()) {
            loadSkillLearning(
                skillName = skill,
                jobRole = role
            )
        }
    }
}
