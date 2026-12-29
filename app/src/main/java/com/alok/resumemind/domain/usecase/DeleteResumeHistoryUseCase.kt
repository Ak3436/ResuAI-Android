package com.alok.resumemind.domain.usecase

import com.alok.resumemind.domain.repository.ResumeHistoryRepository

class DeleteResumeHistoryUseCase(
    private val repository: ResumeHistoryRepository
) {

    suspend operator fun invoke(
        id: Int
    ) {

        repository.deleteHistory(id)
    }
}
