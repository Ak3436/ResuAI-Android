
package com.alok.resumemind.domain.model

data class InterviewQuestion(
    val id: String,
    val question: String,
    val answer: String,
    val difficulty: String,
    val practicalExample: String? = null,
    val codeExample: String? = null
)
