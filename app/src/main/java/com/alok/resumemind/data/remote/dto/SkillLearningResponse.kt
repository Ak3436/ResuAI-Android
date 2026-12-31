
package com.alok.resumemind.data.remote.dto

import com.alok.resumemind.domain.model.InterviewQuestion
import com.alok.resumemind.domain.model.LearningResource
import com.alok.resumemind.domain.model.LearningTopic
import com.alok.resumemind.domain.model.SkillLearning
import com.google.gson.annotations.SerializedName

data class SkillLearningResponse(

    @SerializedName("success")
    val success: Boolean,

    @SerializedName("message")
    val message: String? = null,

    @SerializedName("data")
    val data: SkillLearningDto? = null
)

data class SkillLearningDto(

    @SerializedName("skillName")
    val skillName: String,

    @SerializedName("jobRole")
    val jobRole: String,

    @SerializedName("description")
    val description: String,

    @SerializedName("topics")
    val topics: List<LearningTopicDto>,

    @SerializedName("resources")
    val resources: List<LearningResourceDto>,

    @SerializedName("interviewQuestions")
    val interviewQuestions: List<InterviewQuestionDto>
)

data class LearningTopicDto(

    @SerializedName("title")
    val title: String,

    @SerializedName("description")
    val description: String,

    @SerializedName("estimatedDuration")
    val estimatedDuration: String,

    @SerializedName("isCompleted")
    val isCompleted: Boolean = false
)

data class LearningResourceDto(

    @SerializedName("title")
    val title: String,

    @SerializedName("description")
    val description: String,

    @SerializedName("url")
    val url: String,

    @SerializedName("resourceType")
    val resourceType: String,

    @SerializedName("provider")
    val provider: String
)

data class InterviewQuestionDto(

    @SerializedName("id")
    val id: String,

    @SerializedName("question")
    val question: String,

    @SerializedName("answer")
    val answer: String,

    @SerializedName("difficulty")
    val difficulty: String,

    @SerializedName("practicalExample")
    val practicalExample: String? = null,

    @SerializedName("codeExample")
    val codeExample: String? = null
)

fun SkillLearningDto.toDomain(): SkillLearning {
    return SkillLearning(
        skillName = skillName,
        jobRole = jobRole,
        description = description,

        topics = topics.map { topic ->
            LearningTopic(
                title = topic.title,
                description = topic.description,
                estimatedDuration = topic.estimatedDuration,
                isCompleted = topic.isCompleted
            )
        },

        resources = resources.map { resource ->
            LearningResource(
                title = resource.title,
                description = resource.description,
                url = resource.url,
                resourceType = resource.resourceType,
                provider = resource.provider
            )
        },

        interviewQuestions = interviewQuestions.map { question ->
            InterviewQuestion(
                id = question.id,
                question = question.question,
                answer = question.answer,
                difficulty = question.difficulty,
                practicalExample = question.practicalExample,
                codeExample = question.codeExample
            )
        }
    )
}
