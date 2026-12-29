
package com.alok.resumemind.domain.usecase

import com.alok.resumemind.domain.model.ResumeHistory
import com.alok.resumemind.domain.repository.ResumeHistoryRepository

class GetResumeHistoryByIdUseCase(
    private val repository: ResumeHistoryRepository
) {
    suspend operator fun invoke(id: Int): ResumeHistory? {
        return repository.getHistoryById(id)
    }
}
