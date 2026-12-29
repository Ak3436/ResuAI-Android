package com.alok.resumemind.domain.usecase

import com.alok.resumemind.domain.model.ResumeHistory
import com.alok.resumemind.domain.repository.ResumeHistoryRepository
import kotlinx.coroutines.flow.Flow

class GetResumeHistoryUseCase(
    private val repository: ResumeHistoryRepository
) {

    operator fun invoke(): Flow<List<ResumeHistory>> {

        return repository.getAllHistory()
    }
}
