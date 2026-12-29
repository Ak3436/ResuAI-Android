package com.alok.resumemind.presentation.history

import com.alok.resumemind.domain.model.ResumeHistory

data class ResumeHistoryUiState(
    val isLoading: Boolean = true,
    val historyList: List<ResumeHistory> = emptyList(),
    val errorMessage: String? = null
)
