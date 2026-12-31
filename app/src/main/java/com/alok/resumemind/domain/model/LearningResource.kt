package com.alok.resumemind.domain.model

data class LearningResource(
    val title: String,
    val description: String,
    val url: String,
    val resourceType: String,
    val provider: String
)