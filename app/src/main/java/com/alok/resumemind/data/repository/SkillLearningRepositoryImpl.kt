
package com.alok.resumemind.data.repository

import com.alok.resumemind.data.remote.api.SkillLearningApiService
import com.alok.resumemind.data.remote.dto.SkillLearningRequest
import com.alok.resumemind.data.remote.dto.SkillLearningResponseValidator
import com.alok.resumemind.data.remote.dto.SkillLearningValidationResult
import com.alok.resumemind.data.remote.dto.toDomain
import com.alok.resumemind.domain.model.SkillLearning
import com.alok.resumemind.domain.repository.SkillLearningRepository
import java.io.IOException

class SkillLearningRepositoryImpl(
    private val apiService: SkillLearningApiService
) : SkillLearningRepository {

    override suspend fun getSkillLearning(
        skillName: String,
        jobRole: String
    ): Result<SkillLearning> {

        return try {

            // Validate input
            if (skillName.isBlank()) {
                return Result.failure(
                    IllegalArgumentException("Skill name cannot be empty.")
                )
            }

            if (jobRole.isBlank()) {
                return Result.failure(
                    IllegalArgumentException("Job role cannot be empty.")
                )
            }

            // Call backend API
            val response = apiService.getSkillLearning(
                request = SkillLearningRequest(
                    skillName = skillName.trim(),
                    jobRole = jobRole.trim()
                )
            )

            // Validate API response
            when (
                val validationResult =
                    SkillLearningResponseValidator.validate(response)
            ) {

                is SkillLearningValidationResult.Success -> {
                    Result.success(
                        validationResult.data.toDomain()
                    )
                }

                is SkillLearningValidationResult.Error -> {
                    Result.failure(
                        Exception(validationResult.message)
                    )
                }
            }

        } catch (exception: IOException) {

            Result.failure(
                IOException(
                    "Unable to connect to server. Please check your internet connection.",
                    exception
                )
            )

        } catch (exception: retrofit2.HttpException) {

            Result.failure(
                Exception(
                    "Server error (${exception.code()}). Please try again later.",
                    exception
                )
            )

        } catch (exception: Exception) {

            Result.failure(
                exception
            )
        }
    }
}
