
package com.alok.resumemind.data.remote.dto

sealed class SkillLearningValidationResult {

    data class Success(
        val data: SkillLearningDto
    ) : SkillLearningValidationResult()

    data class Error(
        val message: String
    ) : SkillLearningValidationResult()
}

object SkillLearningResponseValidator {

    fun validate(
        response: SkillLearningResponse
    ): SkillLearningValidationResult {

        // Check API success status
        if (!response.success) {
            return SkillLearningValidationResult.Error(
                response.message ?: "Unable to load skill learning data."
            )
        }

        // Check response data
        val data = response.data
            ?: return SkillLearningValidationResult.Error(
                "Skill learning data is missing."
            )

        // Check skill name
        if (data.skillName.isBlank()) {
            return SkillLearningValidationResult.Error(
                "Skill name is missing."
            )
        }

        // Check job role
        if (data.jobRole.isBlank()) {
            return SkillLearningValidationResult.Error(
                "Job role is missing."
            )
        }

        // Check description
        if (data.description.isBlank()) {
            return SkillLearningValidationResult.Error(
                "Skill description is missing."
            )
        }

        // Check learning topics
        if (data.topics.isEmpty()) {
            return SkillLearningValidationResult.Error(
                "Learning topics are not available."
            )
        }

        // Check learning resources
        if (data.resources.isEmpty()) {
            return SkillLearningValidationResult.Error(
                "Learning resources are not available."
            )
        }

        // Check interview questions count
        if (data.interviewQuestions.size != 30) {
            return SkillLearningValidationResult.Error(
                "Expected 30 interview questions, but received ${data.interviewQuestions.size}."
            )
        }

        // Check difficulty distribution
        val beginnerCount = data.interviewQuestions.count {
            it.difficulty.equals("Beginner", ignoreCase = true)
        }

        val intermediateCount = data.interviewQuestions.count {
            it.difficulty.equals("Intermediate", ignoreCase = true)
        }

        val advancedCount = data.interviewQuestions.count {
            it.difficulty.equals("Advanced", ignoreCase = true)
        }

        if (
            beginnerCount != 10 ||
            intermediateCount != 10 ||
            advancedCount != 10
        ) {
            return SkillLearningValidationResult.Error(
                "Interview questions must contain 10 Beginner, 10 Intermediate and 10 Advanced questions."
            )
        }

        // Check question fields
        val hasInvalidQuestion = data.interviewQuestions.any {
            it.id.isBlank() ||
                    it.question.isBlank() ||
                    it.answer.isBlank()
        }

        if (hasInvalidQuestion) {
            return SkillLearningValidationResult.Error(
                "Some interview questions contain incomplete information."
            )
        }

        // Check resource URLs
        val hasInvalidResource = data.resources.any {
            val url = it.url.trim()
            url.isBlank() ||
                    !(url.startsWith("https://", ignoreCase = true) ||
                            url.startsWith("http://", ignoreCase = true))
        }

        if (hasInvalidResource) {
            return SkillLearningValidationResult.Error(
                "Some learning resources contain invalid URLs."
            )
        }

        return SkillLearningValidationResult.Success(data)
    }
}
