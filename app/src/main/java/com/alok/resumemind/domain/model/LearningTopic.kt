
package com.alok.resumemind.domain.model

data class LearningTopic(
    val title: String,
    val description: String,
    val estimatedDuration: String,
    val isCompleted: Boolean = false
)
