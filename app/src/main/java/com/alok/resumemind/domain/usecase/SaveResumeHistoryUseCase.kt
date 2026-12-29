package com.alok.resumemind.domain.usecase

import com.alok.resumemind.domain.model.ResumeHistory
import com.alok.resumemind.domain.repository.ResumeHistoryRepository

class SaveResumeHistoryUseCase(
    private val repository: ResumeHistoryRepository
) {

    suspend operator fun invoke(
        history: ResumeHistory
    ): Long {

        return repository.saveHistory(history)
    }
}
