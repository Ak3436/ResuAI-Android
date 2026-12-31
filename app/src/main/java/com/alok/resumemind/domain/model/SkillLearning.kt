
package com.alok.resumemind.domain.model

data class SkillLearning(
    val skillName: String,
    val jobRole: String,
    val description: String,
    val topics: List<LearningTopic>,
    val resources: List<LearningResource>,
    val interviewQuestions: List<InterviewQuestion>
)
